package com.ssk.order.service;

import com.ssk.order.dto.ReturnResponse;

import java.util.List;

public interface ReturnService {

    ReturnResponse createReturn(com.ssk.order.dto.ReturnRequest request);

    List<ReturnResponse> getAllReturns();

    ReturnResponse approveReturn(Long id);

    ReturnResponse rejectReturn(Long id);
}
