package com.example.sroi.repo;

import com.example.sroi.domain.ProxyItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProxyItemRepository extends JpaRepository<ProxyItem, Long> {
    Optional<ProxyItem> findByProxyVersionIdAndCode(Long proxyVersionId, String code);
    List<ProxyItem> findByProxyVersionIdOrderByIdAsc(Long proxyVersionId);
}
