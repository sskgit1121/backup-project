package com.ssk.product.service;

import com.ssk.product.dto.ProductRequest;
import com.ssk.product.dto.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    ProductResponse getProductById(String id);

    List<ProductResponse> getAllProducts();
}
