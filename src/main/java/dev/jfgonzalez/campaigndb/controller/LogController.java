package dev.jfgonzalez.campaigndb.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import dev.jfgonzalez.campaigndb.model.AuditLog;
import dev.jfgonzalez.campaigndb.repository.AuditLogRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller 
@RequestMapping("/logs")
public class LogController {
    private final AuditLogRepository auditLogRepository;

    public LogController(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping
    public String getMethodName(
        @RequestParam(defaultValue = "0") int pageNumber,
        @RequestParam(defaultValue = "20") int pageSize,
        Model model
    ) {
        Page<AuditLog> logs = auditLogRepository.findAllByOrderByTimestampDesc(PageRequest.of(pageNumber, pageSize));
        model.addAttribute("logs", logs);
        return "logs";
    }
    
}
