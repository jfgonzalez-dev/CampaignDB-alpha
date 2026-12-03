package dev.jfgonzalez.campaigndb.servicio;

import org.springframework.stereotype.Service;

import dev.jfgonzalez.campaigndb.model.AuditLog;
import dev.jfgonzalez.campaigndb.repository.AuditLogRepository;

@Service 
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String action, String entityName, String entityId, String details) {
        AuditLog auditLog = new AuditLog();
        auditLog.setAction(action);
        auditLog.setEntityName(entityName);
        auditLog.setEntityId(entityId);
        auditLog.setDetails(details);
        auditLogRepository.save(auditLog);
    }
}
