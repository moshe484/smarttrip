package com.smarttrip.smarttrip.service;

import com.smarttrip.smarttrip.entity.AuditLog;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {
    private final EntityManager entityManager;

    public AuditLogService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(AuditLog entry) {
        entityManager.persist(entry);
        entityManager.flush();
    }
}
