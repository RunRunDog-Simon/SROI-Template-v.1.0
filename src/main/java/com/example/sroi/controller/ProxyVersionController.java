package com.example.sroi.controller;

import com.example.sroi.domain.UserAccount;
import com.example.sroi.dto.proxy.ProxyVersionCreateRequest;
import com.example.sroi.dto.proxy.ProxyVersionResponse;
import com.example.sroi.service.ProjectService;
import com.example.sroi.service.ProxyVersionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proxy-versions")
public class ProxyVersionController {

    private final ProxyVersionService proxyService;
    private final ProjectService projectService;

    public ProxyVersionController(ProxyVersionService proxyService, ProjectService projectService) {
        this.proxyService = proxyService;
        this.projectService = projectService;
    }

    @PostMapping
    public ProxyVersionResponse create(@Valid @RequestBody ProxyVersionCreateRequest req, Authentication auth) {
        UserAccount actor = projectService.loadActor(auth.getName());
        return proxyService.create(req, actor);
    }

    @GetMapping
    public List<ProxyVersionResponse> list(Authentication auth) {
        UserAccount actor = projectService.loadActor(auth.getName());
        return proxyService.list(actor);
    }
}
