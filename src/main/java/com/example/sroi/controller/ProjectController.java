package com.example.sroi.controller;

import com.example.sroi.domain.ReviewLog;
import com.example.sroi.domain.UserAccount;
import com.example.sroi.dto.project.ProjectCreateRequest;
import com.example.sroi.dto.project.ProjectResponse;
import com.example.sroi.dto.project.ProjectUpdateRequest;
import com.example.sroi.dto.review.ReturnRequest;
import com.example.sroi.dto.review.ReviewLogResponse;
import com.example.sroi.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService service;

    public ProjectController(ProjectService service) {
        this.service = service;
    }

    @PostMapping
    public ProjectResponse create(@Valid @RequestBody ProjectCreateRequest req) {
        return service.create(req);
    }

    @GetMapping("/{id}")
    public ProjectResponse get(@PathVariable Long id, Authentication auth) {
        UserAccount actor = service.loadActor(auth.getName());
        return service.get(id, actor);
    }

    @GetMapping
    public List<ProjectResponse> listForOwner(Authentication auth) {
        UserAccount actor = service.loadActor(auth.getName());
        return service.listAllForOwner(actor);
    }

    @PutMapping("/{id}")
    public ProjectResponse update(@PathVariable Long id,
                                  @Valid @RequestBody ProjectUpdateRequest req,
                                  Authentication auth) {
        UserAccount actor = service.loadActor(auth.getName());
        return service.updateBasic(id, req, actor);
    }

    @PostMapping("/{id}/submit")
    public ProjectResponse submit(@PathVariable Long id, Authentication auth) {
        UserAccount actor = service.loadActor(auth.getName());
        return service.submit(id, actor);
    }

    @PostMapping("/{id}/approve")
    public ProjectResponse approve(@PathVariable Long id, Authentication auth) {
        UserAccount actor = service.loadActor(auth.getName());
        return service.approve(id, actor);
    }

    @PostMapping("/{id}/return")
    public ProjectResponse returnForFix(@PathVariable Long id,
                                        @Valid @RequestBody ReturnRequest req,
                                        Authentication auth) {
        UserAccount actor = service.loadActor(auth.getName());
        return service.returnForFix(id, req.reason, actor);
    }

    @GetMapping("/{id}/review-logs")
    public List<ReviewLogResponse> reviewLogs(@PathVariable Long id, Authentication auth) {
        UserAccount actor = service.loadActor(auth.getName());
        List<ReviewLog> logs = service.reviewLogs(id, actor);
        return logs.stream().map(l -> {
            ReviewLogResponse r = new ReviewLogResponse();
            r.id = l.getId();
            r.projectId = l.getProjectId();
            r.actorUsername = l.getActorUsername();
            r.action = l.getAction();
            r.reason = l.getReason();
            r.createdAt = l.getCreatedAt();
            return r;
        }).toList();
    }
}
