package com.example.sroi.repo;

import com.example.sroi.domain.ProxyVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProxyVersionRepository extends JpaRepository<ProxyVersion, Long> {
    Optional<ProxyVersion> findByVersionCode(String versionCode);
}
