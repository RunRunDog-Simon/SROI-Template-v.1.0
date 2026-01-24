package com.example.sroi.controller;

import com.example.sroi.domain.UserAccount;
import com.example.sroi.dto.proxyitem.ProxyItemCreateRequest;
import com.example.sroi.dto.proxyitem.ProxyItemResponse;
import com.example.sroi.dto.proxyitem.ProxyItemUpdateRequest;
import com.example.sroi.service.ProjectService;
import com.example.sroi.service.ProxyItemService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proxy-versions/{proxyVersionId}/items")
public class ProxyItemController {

    private final ProxyItemService service;
    private final ProjectService projectService;

    public ProxyItemController(ProxyItemService service, ProjectService projectService) {
        this.service = service;
        this.projectService = projectService;
    }

    @PostMapping
    public ProxyItemResponse create(@PathVariable Long proxyVersionId,
                                    @Valid @RequestBody ProxyItemCreateRequest req,
                                    Authentication auth) {
        UserAccount actor = projectService.loadActor(auth.getName());
        return service.create(proxyVersionId, req, actor);
    }

    @GetMapping
    public List list(@PathVariable Long proxyVersionId, Authentication auth) {
        UserAccount actor = projectService.loadActor(auth.getName());
        return service.list(proxyVersionId, actor);
    }

    @PutMapping("/{itemId}")
    public ProxyItemResponse update(@PathVariable Long proxyVersionId,
                                    @PathVariable Long itemId,
                                    @Valid @RequestBody ProxyItemUpdateRequest req,
                                    Authentication auth) {
        UserAccount actor = projectService.loadActor(auth.getName());
        return service.update(proxyVersionId, itemId, req, actor);
    }
}
