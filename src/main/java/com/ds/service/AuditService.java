package com.ds.service;

import com.ds.dao.AuditLogDao;
import com.ds.dao.UserAccountDao;
import com.ds.dao.entity.AuditLogEntity;
import com.ds.dao.entity.UserAccountEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Records administrative actions into audit_log. Failures here are swallowed
 * (logged at WARN) so a broken audit table never blocks the real operation.
 */
@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    @Autowired private AuditLogDao auditDao;
    @Autowired private UserAccountDao userDao;

    public void record(String actorUsername,
                       String action,
                       String targetType,
                       Long targetId,
                       String targetLabel,
                       String payload) {
        try {
            Long actorId = null;
            if (actorUsername != null && !actorUsername.isBlank() && !"SYSTEM".equals(actorUsername)) {
                UserAccountEntity actor = userDao.findByUsername(actorUsername);
                if (actor != null) actorId = actor.getId();
            }
            AuditLogEntity row = AuditLogEntity.builder()
                    .actorUserId(actorId)
                    .actorUsername(actorUsername == null ? "SYSTEM" : actorUsername)
                    .action(action)
                    .targetType(targetType)
                    .targetId(targetId)
                    .targetLabel(targetLabel)
                    .payload(payload)
                    .build();
            auditDao.insert(row);
        } catch (Exception e) {
            log.warn("Failed to write audit_log row (action={}, target={}/{}, actor={})",
                    action, targetType, targetId, actorUsername, e);
        }
    }

    public List<AuditLogEntity> recent(int limit) {
        // Clamp to a sensible range so a malicious / typo'd query can't
        // request millions of rows.
        int capped = Math.max(1, Math.min(limit, 500));
        return auditDao.recent(capped);
    }
}
