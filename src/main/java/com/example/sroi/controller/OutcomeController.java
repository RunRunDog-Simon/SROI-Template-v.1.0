package com.example.sroi.controller;

import com.example.sroi.domain.UserAccount;
import com.example.sroi.dto.outcome.OutcomeCreateRequest;
import com.example.sroi.dto.outcome.OutcomeResponse;
import com.example.sroi.dto.outcome.OutcomeUpdateRequest;
import com.example.sroi.service.ProjectService;
import com.example.sroi.service.OutcomeService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/outcomes")
public class OutcomeController {

    private final OutcomeService service;
    private final ProjectService projectService;

    public OutcomeController(OutcomeService service, ProjectService projectService) {
        this.service = service;
        this.projectService = projectService;
    }

    @PostMapping
    public OutcomeResponse create(@PathVariable Long projectId,
                                  @Valid @RequestBody OutcomeCreateRequest req,
                                  Authentication auth) {
        UserAccount actor = projectService.loadActor(auth.getName());
        return service.createWithSnapshot(projectId, req, actor);
    }

    @GetMapping
    public List list(@PathVariable Long projectId, Authentication auth) {
        UserAccount actor = projectService.loadActor(auth.getName());
        return service.list(projectId, actor);
    }

    @GetMapping("/{outcomeId}")
    public OutcomeResponse get(@PathVariable Long projectId, @PathVariable Long outcomeId, Authentication auth) {
        UserAccount actor = projectService.loadActor(auth.getName());
        return service.get(projectId, outcomeId, actor);
    }

    @PutMapping("/{outcomeId}")
    public OutcomeResponse update(@PathVariable Long projectId,
                                  @PathVariable Long outcomeId,
                                  @Valid @RequestBody OutcomeUpdateRequest req,
                                  Authentication auth) {
        UserAccount actor = projectService.loadActor(auth.getName());
        return service.update(projectId, outcomeId, req, actor);
    }

    @GetMapping("/{outcomeId}/snapshots")
    public List snapshots(@PathVariable Long projectId, @PathVariable Long outcomeId, Authentication auth) {
        UserAccount actor = projectService.loadActor(auth.getName());
        return service.snapshots(projectId, outcomeId, actor);
    }
}
