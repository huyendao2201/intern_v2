package org.internshipmanagement.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.AuditLog;
import org.internshipmanagement.model.User;
import org.internshipmanagement.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {
    
    private final AuditLogRepository auditLogRepository;
    private final UserService userService;
    private final ObjectMapper objectMapper;
    
    /**
     * Log an action synchronously (guaranteed to save)
     */
    @Transactional
    public void logAction(AuditLog.Action action, String entityType, Long entityId, 
                         String entityName, String description) {
        try {
            User currentUser = userService.getCurrentUser().orElse(null);
            if (currentUser == null) {
                log.warn("Cannot log action: No current user found");
                return;
            }
            
            AuditLog auditLog = new AuditLog();
            auditLog.setUser(currentUser);
            auditLog.setAction(action);
            auditLog.setEntityType(entityType);
            auditLog.setEntityId(entityId);
            auditLog.setEntityName(entityName);
            auditLog.setDescription(description);
            auditLog.setTimestamp(LocalDateTime.now());
            
            // Get request info if available
            try {
                ServletRequestAttributes attributes = 
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attributes != null) {
                    HttpServletRequest request = attributes.getRequest();
                    auditLog.setIpAddress(getClientIpAddress(request));
                    auditLog.setUserAgent(request.getHeader("User-Agent"));
                }
            } catch (Exception e) {
                log.debug("Could not get request attributes: {}", e.getMessage());
            }
            
            AuditLog saved = auditLogRepository.save(auditLog);
            log.info("Audit log created: ID={}, Action={}, Entity={}, User={}", 
                saved.getId(), action, entityType, currentUser.getEmail());
        } catch (Exception e) {
            log.error("Error creating audit log: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Log an action asynchronously (for non-critical logging)
     */
    @Async
    public void logActionAsync(AuditLog.Action action, String entityType, Long entityId, 
                         String entityName, String description) {
        logAction(action, entityType, entityId, entityName, description);
    }
    
    /**
     * Log an action with old and new values
     */
    @Async
    @Transactional
    public void logActionWithValues(AuditLog.Action action, String entityType, Long entityId,
                                    String entityName, String description, 
                                    Object oldValue, Object newValue) {
        try {
            User currentUser = userService.getCurrentUser().orElse(null);
            if (currentUser == null) {
                log.warn("Cannot log action: No current user found");
                return;
            }
            
            AuditLog auditLog = new AuditLog();
            auditLog.setUser(currentUser);
            auditLog.setAction(action);
            auditLog.setEntityType(entityType);
            auditLog.setEntityId(entityId);
            auditLog.setEntityName(entityName);
            auditLog.setDescription(description);
            
            // Convert values to JSON
            if (oldValue != null) {
                auditLog.setOldValue(toJson(oldValue));
            }
            if (newValue != null) {
                auditLog.setNewValue(toJson(newValue));
            }
            
            // Get request info
            try {
                ServletRequestAttributes attributes = 
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attributes != null) {
                    HttpServletRequest request = attributes.getRequest();
                    auditLog.setIpAddress(getClientIpAddress(request));
                    auditLog.setUserAgent(request.getHeader("User-Agent"));
                }
            } catch (Exception e) {
                log.debug("Could not get request attributes: {}", e.getMessage());
            }
            
            auditLogRepository.save(auditLog);
            log.debug("Audit log with values created: {} - {}", action, entityType);
        } catch (Exception e) {
            log.error("Error creating audit log with values", e);
        }
    }
    
    /**
     * Get audit logs with filters
     */
    @Transactional(readOnly = true)
    public Page<AuditLog> searchAuditLogs(Long userId, AuditLog.Action action, 
                                         String entityType, Long entityId,
                                         LocalDateTime startDate, LocalDateTime endDate,
                                         String keyword, Pageable pageable) {
        return auditLogRepository.searchAuditLogs(
            userId, action, entityType, entityId, startDate, endDate, keyword, pageable);
    }
    
    /**
     * Get entity history
     */
    @Transactional(readOnly = true)
    public List<AuditLog> getEntityHistory(String entityType, Long entityId) {
        return auditLogRepository.getEntityHistory(entityType, entityId);
    }
    
    /**
     * Get recent audit logs
     */
    @Transactional(readOnly = true)
    public List<AuditLog> getRecentLogs() {
        return auditLogRepository.findTop50ByOrderByTimestampDesc();
    }
    
    /**
     * Get user's audit logs
     */
    @Transactional(readOnly = true)
    public Page<AuditLog> getUserLogs(User user, Pageable pageable) {
        return auditLogRepository.findByUserOrderByTimestampDesc(user, pageable);
    }
    
    /**
     * Convert object to JSON string
     */
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("Error converting to JSON", e);
            return obj.toString();
        }
    }
    
    /**
     * Get client IP address from request
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String[] headerNames = {
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR",
            "HTTP_X_FORWARDED",
            "HTTP_X_CLUSTER_CLIENT_IP",
            "HTTP_CLIENT_IP",
            "HTTP_FORWARDED_FOR",
            "HTTP_FORWARDED",
            "HTTP_VIA",
            "REMOTE_ADDR"
        };
        
        for (String header : headerNames) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                // Get first IP if multiple
                if (ip.contains(",")) {
                    ip = ip.split(",")[0];
                }
                return ip.trim();
            }
        }
        
        return request.getRemoteAddr();
    }
}
