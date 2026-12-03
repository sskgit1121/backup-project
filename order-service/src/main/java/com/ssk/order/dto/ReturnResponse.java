package com.ssk.order.dto;

import com.ssk.order.model.ReturnCase;

import java.time.Instant;

public record ReturnResponse(
        Long id,
        String tenantId,
        String orderNumber,
        String reason,
        ReturnCase.Status status,
        String requestedBy,
        String decidedBy,
        Instant decidedAt,
        Instant createdAt
) {
    public static ReturnResponse from(ReturnCase returnCase) {
        return new ReturnResponse(
                returnCase.getId(),
                returnCase.getTenantId(),
                returnCase.getOrderNumber(),
                returnCase.getReason(),
                returnCase.getStatus(),
                returnCase.getRequestedBy(),
                returnCase.getDecidedBy(),
                returnCase.getDecidedAt(),
                returnCase.getCreatedAt()
        );
    }
}
