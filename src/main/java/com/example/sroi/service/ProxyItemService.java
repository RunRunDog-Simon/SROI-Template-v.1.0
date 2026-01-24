package com.example.sroi.service;

import com.example.sroi.domain.*;
import com.example.sroi.dto.proxyitem.ProxyItemCreateRequest;
import com.example.sroi.dto.proxyitem.ProxyItemResponse;
import com.example.sroi.dto.proxyitem.ProxyItemUpdateRequest;
import com.example.sroi.exception.BadRequestException;
import com.example.sroi.exception.NotFoundException;
import com.example.sroi.repo.OutcomeRepository;
import com.example.sroi.repo.ProjectRepository;
import com.example.sroi.repo.ProxyItemRepository;
import com.example.sroi.repo.ProxyVersionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProxyItemService {

    private final ProjectRepository projectRepo;
    private final ProxyItemRepository itemRepo;
    private final ProxyVersionRepository versionRepo;
    private final OutcomeRepository outcomeRepo;
    private final AuthzService authz;
    public ProxyItemService(ProjectRepository projectRepo,
                            ProxyItemRepository itemRepo,
                            ProxyVersionRepository versionRepo,
                            OutcomeRepository outcomeRepository,
                            AuthzService authz) {
        this.projectRepo = projectRepo;
        this.itemRepo = itemRepo;
        this.versionRepo = versionRepo;
        this.outcomeRepo = outcomeRepository;
        this.authz = authz;
    }

    @Transactional
    public ProxyItemResponse create(Long proxyVersionId, ProxyItemCreateRequest req, UserAccount actor) {
        authz.requireOwner(actor);

        ProxyVersion pv = versionRepo.findById(proxyVersionId)
                .orElseThrow(() -> new NotFoundException("ProxyVersion not found: " + proxyVersionId));

        itemRepo.findByProxyVersionIdAndCode(proxyVersionId, req.code).ifPresent(x -> {
            throw new BadRequestException("ProxyItem code already exists in this version: " + req.code);
        });

        ProxyItem saved = itemRepo.save(new ProxyItem(pv, req.code, req.name, req.unitValue, req.unit));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List list(Long proxyVersionId, UserAccount actor) {

        // 先確認父資源存在
        if (!versionRepo.existsById(proxyVersionId)) {
            throw new NotFoundException("ProxyVersion not found: " + proxyVersionId);
        }
        return itemRepo.findByProxyVersionIdOrderByIdAsc(proxyVersionId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ProxyItemResponse update(Long proxyVersionId, Long itemId, ProxyItemUpdateRequest req, UserAccount actor) {
        // 1. 權限檢查
        authz.requireOwner(actor);

        // 2. 找到舊的項目
        ProxyItem item = itemRepo.findById(itemId)
                .filter(i -> i.getProxyVersion().getId().equals(proxyVersionId))
                .orElseThrow(() -> new NotFoundException("找不到該 Proxy 項目"));

        String oldCode = item.getCode();
        String newCode = req.code;

        // 3. 如果代碼有變動，檢查新代碼是否已存在（避免重複）
        if (!oldCode.equals(newCode)) {
            itemRepo.findByProxyVersionIdAndCode(proxyVersionId, newCode).ifPresent(x -> {
                throw new BadRequestException("新代碼 " + newCode + " 已經存在於此版本中");
            });

            // [核心邏輯]：同步更新所有引用此代碼的 Outcome
            // 找出所有屬於此 ProxyVersion 且使用舊 code 的專案中的 Outcome
            // 這邊需要補一個 Repository 方法或邏輯
            syncOutcomeCodes(proxyVersionId, oldCode, newCode);
        }

        // 4. 更新項目資料
        item.setCode(newCode);
        item.setName(req.name);
        item.setUnitValue(req.unitValue);
        item.setUnit(req.unit);
        item.setActive(req.active);

        return toResponse(itemRepo.save(item));
    }

    // 私有方法：處理連鎖更新
    private void syncOutcomeCodes(Long pvId, String oldCode, String newCode) {
        // 找出所有綁定此 ProxyVersion 的專案
        List<Project> projects = projectRepo.findAll().stream()
                .filter(p -> p.getProxyVersion().getId().equals(pvId))
                .toList();

        for (Project p : projects) {
            List<Outcome> outcomes = outcomeRepo.findByProjectIdOrderByIdAsc(p.getId());
            for (Outcome o : outcomes) {
                if (o.getProxyCode().equals(oldCode)) {
                    o.setProxyCode(newCode); // 同步修改
                    outcomeRepo.save(o);
                }
            }
        }
    }


    private ProxyItemResponse toResponse(ProxyItem p) {
        ProxyItemResponse r = new ProxyItemResponse();
        r.id = p.getId();
        r.proxyVersionId = p.getProxyVersion().getId();
        r.code = p.getCode();
        r.name = p.getName();
        r.unitValue = p.getUnitValue();
        r.unit = p.getUnit();
        r.active = p.isActive();
        r.createdAt = p.getCreatedAt();
        return r;
    }
}
