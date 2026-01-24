package com.example.sroi.service;

import com.example.sroi.domain.Project;
import com.example.sroi.domain.ProxyVersion;
import com.example.sroi.domain.ReviewLog;
import com.example.sroi.domain.UserAccount;
import com.example.sroi.domain.enums.ProjectStatus;
import com.example.sroi.domain.enums.ReviewAction;
import com.example.sroi.dto.project.ProjectCreateRequest;
import com.example.sroi.dto.project.ProjectResponse;
import com.example.sroi.dto.project.ProjectUpdateRequest;
import com.example.sroi.exception.BadRequestException;
import com.example.sroi.exception.NotFoundException;
import com.example.sroi.repo.ProjectRepository;
import com.example.sroi.repo.ProxyVersionRepository;
import com.example.sroi.repo.ReviewLogRepository;
import com.example.sroi.repo.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepo;
    private final ProxyVersionRepository proxyRepo;
    private final ReviewLogRepository reviewRepo;
    private final UserAccountRepository userRepo;
    private final AuthzService authz;

    public ProjectService(ProjectRepository projectRepo,
                          ProxyVersionRepository proxyRepo,
                          ReviewLogRepository reviewRepo,
                          UserAccountRepository userRepo,
                          AuthzService authz) {
        this.projectRepo = projectRepo;
        this.proxyRepo = proxyRepo;
        this.reviewRepo = reviewRepo;
        this.userRepo = userRepo;
        this.authz = authz;
    }

    @Transactional
    public ProjectResponse create(ProjectCreateRequest req) {
        ProxyVersion pv = proxyRepo.findById(req.proxyVersionId)
                .orElseThrow(() -> new NotFoundException("ProxyVersion not found: " + req.proxyVersionId));

        Project p = new Project(req.name, pv);
        Project saved = projectRepo.save(p);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ProjectResponse get(Long projectId, UserAccount actor) {
        authz.requireProjectAccess(actor, projectId);
        Project p = projectRepo.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found: " + projectId));
        return toResponse(p);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> listAllForOwner(UserAccount actor) {
        authz.requireOwner(actor);
        return projectRepo.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public ProjectResponse updateBasic(Long projectId, ProjectUpdateRequest req, UserAccount actor) {
        authz.requireProjectAccess(actor, projectId);

        Project p = projectRepo.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found: " + projectId));

        // 切片1：只示範「寫入控制」：只有 DRAFT / RETURNED 可寫
        requireWritable(p);

        p.setName(req.name);
        return toResponse(p);
    }

    @Transactional
    public ProjectResponse submit(Long projectId, UserAccount actor) {
        authz.requireProjectAccess(actor, projectId);
        // assistant or owner? spec: assistant submits
        authz.requireAssistant(actor);

        Project p = projectRepo.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found: " + projectId));

        if (p.getStatus() != ProjectStatus.DRAFT && p.getStatus() != ProjectStatus.RETURNED) {
            throw new BadRequestException("Only DRAFT or RETURNED can be submitted.");
        }

        p.setStatus(ProjectStatus.SUBMITTED);
        reviewRepo.save(new ReviewLog(projectId, actor.getUsername(), ReviewAction.SUBMIT, null));
        return toResponse(p);
    }

    @Transactional
    public ProjectResponse approve(Long projectId, UserAccount actor) {
        authz.requireOwner(actor);

        Project p = projectRepo.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found: " + projectId));

        if (p.getStatus() != ProjectStatus.SUBMITTED) {
            throw new BadRequestException("Only SUBMITTED can be approved.");
        }

        p.setStatus(ProjectStatus.APPROVED);
        reviewRepo.save(new ReviewLog(projectId, actor.getUsername(), ReviewAction.APPROVE, null));
        return toResponse(p);
    }

    @Transactional
    public ProjectResponse returnForFix(Long projectId, String reason, UserAccount actor) {
        authz.requireOwner(actor);

        Project p = projectRepo.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found: " + projectId));

        if (p.getStatus() != ProjectStatus.SUBMITTED) {
            throw new BadRequestException("Only SUBMITTED can be returned.");
        }

        if (reason == null || reason.trim().isEmpty()) {
            throw new BadRequestException("Return reason is required.");
        }

        p.setStatus(ProjectStatus.RETURNED);
        reviewRepo.save(new ReviewLog(projectId, actor.getUsername(), ReviewAction.RETURN, reason));
        return toResponse(p);
    }

    @Transactional(readOnly = true)
    public List<ReviewLog> reviewLogs(Long projectId, UserAccount actor) {
        authz.requireProjectAccess(actor, projectId);
        return reviewRepo.findByProjectIdOrderByCreatedAtAsc(projectId);
    }

    private void requireWritable(Project p) {
        if (p.getStatus() == ProjectStatus.SUBMITTED || p.getStatus() == ProjectStatus.APPROVED) {
            throw new BadRequestException("Project is locked in status: " + p.getStatus());
        }
    }

    private ProjectResponse toResponse(Project p) {
        ProjectResponse r = new ProjectResponse();
        r.id = p.getId();
        r.name = p.getName();
        r.status = p.getStatus();
        r.proxyVersionId = p.getProxyVersion().getId();
        r.proxyVersionCode = p.getProxyVersion().getVersionCode();
        r.createdAt = p.getCreatedAt();
        r.updatedAt = p.getUpdatedAt();
        return r;
    }

    public UserAccount loadActor(String username) {
        return userRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found: " + username));
    }
}
