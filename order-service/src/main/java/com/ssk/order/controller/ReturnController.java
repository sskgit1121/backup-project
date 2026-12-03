package com.ssk.order.controller;

import com.ssk.dto.ApiResponse;
import com.ssk.order.dto.ReturnRequest;
import com.ssk.order.dto.ReturnResponse;
import com.ssk.order.service.ReturnService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders/returns")
public class ReturnController {

    private final ReturnService returnService;

    public ReturnController(ReturnService returnService) {
        this.returnService = returnService;
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('order:write', 'internal:service')")
    public ResponseEntity<ApiResponse<ReturnResponse>> createReturn(@Valid @RequestBody ReturnRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Return requested", returnService.createReturn(request)));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('order:read', 'internal:service')")
    public ResponseEntity<ApiResponse<List<ReturnResponse>>> getAllReturns() {
        return ResponseEntity.ok(ApiResponse.ok(returnService.getAllReturns()));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyAuthority('payment:write', 'internal:service')")
    public ResponseEntity<ApiResponse<ReturnResponse>> approveReturn(@PathVariable("id") Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Return approved, payment refunded and stock restored",
                returnService.approveReturn(id)));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyAuthority('order:write', 'internal:service')")
    public ResponseEntity<ApiResponse<ReturnResponse>> rejectReturn(@PathVariable("id") Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Return rejected", returnService.rejectReturn(id)));
    }
}
