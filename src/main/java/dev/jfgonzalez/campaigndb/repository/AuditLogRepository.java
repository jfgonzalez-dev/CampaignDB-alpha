package dev.jfgonzalez.campaigndb.repository;

import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import dev.jfgonzalez.campaigndb.model.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog,UUID>{
    Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);
}
