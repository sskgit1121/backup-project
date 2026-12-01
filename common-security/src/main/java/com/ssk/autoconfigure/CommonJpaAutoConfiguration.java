package com.ssk.autoconfigure;

import com.ssk.config.SecurityAuditorAware;
import com.ssk.config.TenantSecurityAspect;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;

/**
 * AutoConfiguration for JPA/Hibernate tenant filtering and JWT auditing.
 */
@AutoConfiguration
@ConditionalOnClass({EntityManager.class, Session.class, AuditorAware.class})
public class CommonJpaAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBean(EntityManager.class)
    public TenantSecurityAspect tenantSecurityAspect(EntityManager entityManager) {
        return new TenantSecurityAspect(entityManager);
    }

    @Bean
    @ConditionalOnMissingBean(AuditorAware.class)
    public AuditorAware<String> auditorProvider() {
        return new SecurityAuditorAware();
    }
}
