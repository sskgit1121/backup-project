package com.ssk.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * Maps tenant IDs to their registration invite keys. A tenant only exists once
 * it has an invite key configured; registration for any other tenant is rejected.
 */
@ConfigurationProperties(prefix = "app.tenants")
public class TenantInviteProperties {

    private Map<String, String> inviteKeys = new HashMap<>();

    public Map<String, String> getInviteKeys() {
        return inviteKeys;
    }

    public void setInviteKeys(Map<String, String> inviteKeys) {
        this.inviteKeys = inviteKeys;
    }
}
