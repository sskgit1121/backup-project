package com.ssk.context;

import com.ssk.dto.ApiResponse;
import com.ssk.repository.InMemoryTenantRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommonSecurityPatternsTest {

    record SampleItem(String id, String tenantId, String value) {}

    @AfterEach
    void cleanup() {
        TenantContext.clear();
    }

    @Test
    void tenantContextRequiresNonBlankTenant() {
        assertThrows(IllegalStateException.class, TenantContext::requireTenantId);
        TenantContext.setTenantId("tenant-alpha");
        assertEquals("tenant-alpha", TenantContext.requireTenantId());
    }

    @Test
    void inMemoryTenantRepositoryIsolatesTenants() {
        InMemoryTenantRepository<SampleItem> repo =
                new InMemoryTenantRepository<>(SampleItem::id, SampleItem::tenantId);

        repo.save(new SampleItem("1", "tenant-a", "A1"));
        repo.save(new SampleItem("2", "tenant-b", "B1"));

        assertEquals(1, repo.findAllByTenantId("tenant-a").size());
        assertTrue(repo.findByIdAndTenantId("1", "tenant-b").isEmpty());
        assertTrue(repo.findByIdAndTenantId("1", "tenant-a").isPresent());
    }

    @Test
    void apiResponseSetsStatusAndDataOnly() {
        ApiResponse<String> body = ApiResponse.created("payload");
        assertEquals(201, body.status());
        assertNotNull(body.data());
        assertEquals("Created", body.data().message());
        assertEquals("payload", body.data().result());
    }
}
