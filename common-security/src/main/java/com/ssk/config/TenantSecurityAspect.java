package com.ssk.config;

import com.ssk.context.TenantContext;
import jakarta.persistence.EntityManager;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.hibernate.Session;

/**
 * Aspect that binds the active tenant identifier to the Hibernate {@code tenantFilter}
 * before service or repository execution.
 */
@Aspect
public class TenantSecurityAspect {

    private final EntityManager entityManager;

    public TenantSecurityAspect(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Before("execution(* com.ssk..service..*.*(..)) || execution(* com.ssk..repository..*.*(..))")
    public void bindTenantFilterRuntimeContext() {
        String tenantId = TenantContext.getTenantId();
        if (tenantId == null || tenantId.isBlank()) {
            return;
        }

        Session session = entityManager.unwrap(Session.class);
        if (session.getSessionFactory().getDefinedFilterNames().contains("tenantFilter")) {
            session.enableFilter("tenantFilter").setParameter("tenantId", tenantId);
        }
    }
}
