package com.manacommunity.sports.legacy.support;

import com.manacommunity.common.enums.AuditModule;
import com.manacommunity.common.model.Community;
import com.manacommunity.common.user.model.AppUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service("legacySportsAuditService")
public class AuditService {

    public void log(AuditModule module, AuditAction action, String targetType, Long targetId,
                    String description, AppUser actor, Community community) {
        log.info("[SPORTS AUDIT] module={} action={} target={}:{} actor={} community={} desc={}",
                module, action, targetType, targetId,
                actor != null ? actor.getId() : null,
                community != null ? community.getId() : null,
                description);
    }

    public void log(AuditModule module, AuditAction action, String targetType, String targetId,
                    String description, AppUser actor, Community community) {
        log.info("[SPORTS AUDIT] module={} action={} target={}:{} actor={} community={} desc={}",
                module, action, targetType, targetId,
                actor != null ? actor.getId() : null,
                community != null ? community.getId() : null,
                description);
    }

    public void logAction(AppUser actor, AuditModule module, AuditAction action, String description) {
        log.info("[SPORTS AUDIT] module={} action={} actor={} desc={}",
                module, action, actor != null ? actor.getId() : null, description);
    }

    public void record(AuditAction action, AuditModule module, String targetType, String targetId) {
        log.info("[SPORTS AUDIT] module={} action={} target={}:{}", module, action, targetType, targetId);
    }

    public void record(AuditAction action, AuditModule module, String targetType, String targetId,
                       String detail, String summary) {
        log.info("[SPORTS AUDIT] module={} action={} target={}:{} detail={} summary={}",
                module, action, targetType, targetId, detail, summary);
    }
}
