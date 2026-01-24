package com.example.sroi.service;

import com.example.sroi.domain.*;
import com.example.sroi.domain.enums.ProjectStatus;
import com.example.sroi.dto.calc.CalcSnapshotResponse;
import com.example.sroi.dto.outcome.OutcomeCreateRequest;
import com.example.sroi.dto.outcome.OutcomeResponse;
import com.example.sroi.dto.outcome.OutcomeUpdateRequest;
import com.example.sroi.exception.BadRequestException;
import com.example.sroi.exception.NotFoundException;
import com.example.sroi.repo.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OutcomeService {

    private final OutcomeRepository outcomeRepo;
    private final ProjectRepository projectRepo;
    private final ProxyItemRepository proxyItemRepo;
    private final CalcSnapshotRepository snapshotRepo;
    private final UserAccountRepository userRepo;
    private final AuthzService authz;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OutcomeService(OutcomeRepository outcomeRepo,
                          ProjectRepository projectRepo,
                          ProxyItemRepository proxyItemRepo,
                          CalcSnapshotRepository snapshotRepo,
                          UserAccountRepository userRepo,
                          AuthzService authz) {
        this.outcomeRepo = outcomeRepo;
        this.projectRepo = projectRepo;
        this.proxyItemRepo = proxyItemRepo;
        this.snapshotRepo = snapshotRepo;
        this.userRepo = userRepo;
        this.authz = authz;
    }

    public UserAccount loadActor(String username) {
        return userRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found: " + username));
    }

    @Transactional
    public OutcomeResponse create(Long projectId, OutcomeCreateRequest req, UserAccount actor) {
        authz.requireProjectAccess(actor, projectId);
        authz.requireAssistant(actor);

        Project project = projectRepo.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found: " + projectId));
        requireWritable(project);

        Outcome o = new Outcome(project, req.title, req.proxyCode, req.affectedCount);
        // 初始先算一次（比例預設 0 或 1）
        recalcAndSnapshot(project, o, actor.getUsername(), true);

        Outcome saved = outcomeRepo.save(o);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List list(Long projectId, UserAccount actor) {
        authz.requireProjectAccess(actor, projectId);
        return outcomeRepo.findByProjectIdOrderByIdAsc(projectId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OutcomeResponse get(Long projectId, Long outcomeId, UserAccount actor) {
        authz.requireProjectAccess(actor, projectId);
        Outcome o = outcomeRepo.findByIdAndProjectId(outcomeId, projectId)
                .orElseThrow(() -> new NotFoundException("Outcome not found: " + outcomeId));
        return toResponse(o);
    }

    @Transactional
    public OutcomeResponse update(Long projectId, Long outcomeId, OutcomeUpdateRequest req, UserAccount actor) {
        authz.requireProjectAccess(actor, projectId);
        authz.requireAssistant(actor);

        Project project = projectRepo.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found: " + projectId));
        requireWritable(project);

        Outcome o = outcomeRepo.findByIdAndProjectId(outcomeId, projectId)
                .orElseThrow(() -> new NotFoundException("Outcome not found: " + outcomeId));

        o.setTitle(req.title);
        o.setProxyCode(req.proxyCode);
        o.setAffectedCount(req.affectedCount);

        o.setDeadweight(req.deadweight);
        o.setAttribution(req.attribution);
        o.setDisplacement(req.displacement);
        o.setDropOff(req.dropOff);

        o.setOwnershipRate(req.ownershipRate);
        o.setChangeRate(req.changeRate);

        recalcAndSnapshot(project, o, actor.getUsername(), false);

        return toResponse(o);
    }

    @Transactional(readOnly = true)
    public List snapshots(Long projectId, Long outcomeId, UserAccount actor) {
        authz.requireProjectAccess(actor, projectId);
        // projectId 用於 access；outcomeId 查快照即可
        return snapshotRepo.findByOutcomeIdOrderByCreatedAtDesc(outcomeId)
                .stream().map(this::toSnapshotResponse).toList();
    }

    private void requireWritable(Project p) {
        if (p.getStatus() == ProjectStatus.SUBMITTED || p.getStatus() == ProjectStatus.APPROVED) {
            throw new BadRequestException("Project is locked in status: " + p.getStatus());
        }
    }

    private void recalcAndSnapshot(Project project, Outcome o, String actor, boolean isCreate) {
        // well-defined（MVP 規則：必填欄位齊全）
        boolean wd = notBlank(o.getTitle()) && notBlank(o.getProxyCode()) && o.getAffectedCount() != null;
        o.setWellDefined(wd);

        // 取 ProxyItem（由 Project 綁定的 proxyVersion 決定）
        Long pvId = project.getProxyVersion().getId();
        ProxyItem item = proxyItemRepo.findByProxyVersionIdAndCode(pvId, o.getProxyCode())
                .orElseThrow(() -> new BadRequestException("ProxyItem not found in project ProxyVersion. proxyCode="
                        + o.getProxyCode() + ", proxyVersionId=" + pvId));

        BigDecimal unitValue = item.getUnitValue();
        BigDecimal affected = BigDecimal.valueOf(o.getAffectedCount());

        BigDecimal base = affected
                .multiply(unitValue)
                .multiply(o.getChangeRate())
                .multiply(o.getOwnershipRate());

        BigDecimal net = base
                .multiply(oneMinus(o.getDeadweight()))
                .multiply(oneMinus(o.getAttribution()))
                .multiply(oneMinus(o.getDisplacement()))
                .multiply(oneMinus(o.getDropOff()));

        BigDecimal finalValue = net.setScale(2, RoundingMode.HALF_UP);

        o.setCalculatedValue(finalValue);
        o.setLastCalculatedAt(Instant.now());

        // 建 inputs/breakdown JSON（用 LinkedHashMap 保持順序，方便你在 Swagger 看）
        Map<String, Object> inputs = new LinkedHashMap<>();
        inputs.put("affectedCount", o.getAffectedCount());
        inputs.put("proxyVersionId", pvId);
        inputs.put("proxyCode", o.getProxyCode());
        inputs.put("unitValue", unitValue);
        inputs.put("changeRate", o.getChangeRate());
        inputs.put("ownershipRate", o.getOwnershipRate());
        inputs.put("deadweight", o.getDeadweight());
        inputs.put("attribution", o.getAttribution());
        inputs.put("displacement", o.getDisplacement());
        inputs.put("dropOff", o.getDropOff());

        Map<String, Object> breakdown = new LinkedHashMap<>();
        breakdown.put("base", base);
        breakdown.put("afterDeadweight", base.multiply(oneMinus(o.getDeadweight())));
        breakdown.put("afterAttribution", base.multiply(oneMinus(o.getDeadweight())).multiply(oneMinus(o.getAttribution())));
        breakdown.put("afterDisplacement", base.multiply(oneMinus(o.getDeadweight())).multiply(oneMinus(o.getAttribution())).multiply(oneMinus(o.getDisplacement())));
        breakdown.put("afterDropOff", net);
        breakdown.put("finalValue", finalValue);

        try {
            String inputsJson = objectMapper.writeValueAsString(inputs);
            String breakdownJson = objectMapper.writeValueAsString(breakdown);

            // 注意：create 時 Outcome 還沒 id，先存 outcome 後再存 snapshot 會比較乾淨
            // 但我們現在是在同一個方法裡，所以策略：
            // - 若是 create：先不存 snapshot（等 Outcome 有 id 後在 create() 結尾補存）
            // - 若是 update：Outcome 已有 id，直接存 snapshot
            if (!isCreate) {
                snapshotRepo.save(new CalcSnapshot(
                        project.getId(),
                        o.getId(),
                        actor,
                        pvId,
                        o.getProxyCode(),
                        finalValue,
                        inputsJson,
                        breakdownJson
                ));
            }
        } catch (Exception e) {
            throw new BadRequestException("Failed to serialize calc JSON: " + e.getMessage());
        }
    }

    // create() 需要 Outcome id，所以補一個 create 後存 snapshot 的小段
    @Transactional
    public OutcomeResponse createWithSnapshot(Long projectId, OutcomeCreateRequest req, UserAccount actor) {
        authz.requireProjectAccess(actor, projectId);
        authz.requireAssistant(actor);

        Project project = projectRepo.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found: " + projectId));
        requireWritable(project);

        Outcome o = outcomeRepo.save(new Outcome(project, req.title, req.proxyCode, req.affectedCount));

        // 再算一次 + 存 snapshot（現在 outcomeId 有了）
        recalcAndSnapshot(project, o, actor.getUsername(), false);
        return toResponse(o);
    }

    private CalcSnapshotResponse toSnapshotResponse(CalcSnapshot s) {
        CalcSnapshotResponse r = new CalcSnapshotResponse();
        r.id = s.getId();
        r.projectId = s.getProjectId();
        r.outcomeId = s.getOutcomeId();
        r.actor = s.getActor();
        r.proxyVersionId = s.getProxyVersionId();
        r.proxyCode = s.getProxyCode();
        r.finalValue = s.getFinalValue();
        r.createdAt = s.getCreatedAt();
        r.inputsJson = s.getInputsJson();
        r.breakdownJson = s.getBreakdownJson();
        return r;
    }

    private OutcomeResponse toResponse(Outcome o) {
        OutcomeResponse r = new OutcomeResponse();
        r.id = o.getId();
        r.projectId = o.getProject().getId();
        r.title = o.getTitle();
        r.proxyCode = o.getProxyCode();
        r.affectedCount = o.getAffectedCount();

        r.deadweight = o.getDeadweight();
        r.attribution = o.getAttribution();
        r.displacement = o.getDisplacement();
        r.dropOff = o.getDropOff();
        r.ownershipRate = o.getOwnershipRate();
        r.changeRate = o.getChangeRate();

        r.wellDefined = o.isWellDefined();
        r.calculatedValue = o.getCalculatedValue();
        r.lastCalculatedAt = o.getLastCalculatedAt();
        r.createdAt = o.getCreatedAt();
        r.updatedAt = o.getUpdatedAt();
        return r;
    }

    private BigDecimal oneMinus(BigDecimal v) {
        return BigDecimal.ONE.subtract(v);
    }

    private boolean notBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }
}
