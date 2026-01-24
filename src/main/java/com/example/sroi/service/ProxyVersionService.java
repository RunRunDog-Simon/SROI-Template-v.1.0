package com.example.sroi.service;

import com.example.sroi.domain.ProxyVersion;
import com.example.sroi.domain.UserAccount;
import com.example.sroi.dto.proxy.ProxyVersionCreateRequest;
import com.example.sroi.dto.proxy.ProxyVersionResponse;
import com.example.sroi.exception.BadRequestException;
import com.example.sroi.repo.ProxyVersionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProxyVersionService {

    private final ProxyVersionRepository repo;
    private final AuthzService authz;

    public ProxyVersionService(ProxyVersionRepository repo, AuthzService authz) {
        this.repo = repo;
        this.authz = authz;
    }

    @Transactional
    public ProxyVersionResponse create(ProxyVersionCreateRequest req, UserAccount actor) {
        authz.requireOwner(actor);

        repo.findByVersionCode(req.versionCode).ifPresent(v -> {
            throw new BadRequestException("versionCode already exists: " + req.versionCode);
        });

        ProxyVersion pv = repo.save(new ProxyVersion(req.versionCode));
        return toResponse(pv);
    }

    @Transactional(readOnly = true)
    public List<ProxyVersionResponse> list(UserAccount actor) {
        // assistant 可以讀取
        return repo.findAll().stream().map(this::toResponse).toList();
    }

    private ProxyVersionResponse toResponse(ProxyVersion pv) {
        ProxyVersionResponse r = new ProxyVersionResponse();
        r.id = pv.getId();
        r.versionCode = pv.getVersionCode();
        r.active = pv.isActive();
        r.createdAt = pv.getCreatedAt();
        return r;
    }
}
