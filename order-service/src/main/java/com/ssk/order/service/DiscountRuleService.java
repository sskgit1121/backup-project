package com.ssk.order.service;

import com.ssk.order.dto.DiscountRuleRequest;
import com.ssk.order.dto.DiscountRuleResponse;

import java.util.List;

public interface DiscountRuleService {

    DiscountRuleResponse createRule(DiscountRuleRequest request);

    List<DiscountRuleResponse> getAllRules();

    DiscountRuleResponse deactivateRule(Long id);
}
