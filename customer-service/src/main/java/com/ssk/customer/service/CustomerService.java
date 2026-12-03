package com.ssk.customer.service;

import com.ssk.customer.dto.CustomerRequest;
import com.ssk.customer.dto.CustomerResponse;

import java.util.List;

public interface CustomerService {

    CustomerResponse createCustomer(CustomerRequest request);

    CustomerResponse getCustomerById(String id);

    List<CustomerResponse> getAllCustomers();

    CustomerResponse updateCustomer(String id, CustomerRequest request);
}
