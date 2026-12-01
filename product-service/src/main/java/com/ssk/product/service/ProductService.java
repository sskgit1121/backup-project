package com.ssk.product.service;

import com.ssk.context.TenantContext;
import com.ssk.product.dto.ProductRequest;
import com.ssk.product.dto.ProductResponse;
import com.ssk.product.model.Product;
import com.ssk.product.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResponse createProduct(ProductRequest request) {
        if (request == null || request.skuCode() == null || request.skuCode().isBlank()) {
            throw new IllegalArgumentException("Product SKU code is required");
        }
        if (request.price() == null || request.price() < 0) {
            throw new IllegalArgumentException("Product price must be non-negative");
        }
        String tenantId = TenantContext.requireTenantId();

        Product product = new Product(request.skuCode(), request.name(), request.price());
        product.setTenantId(tenantId);
        return ProductResponse.from(productRepository.save(product));
    }

    public ProductResponse getProductById(String id) {
        String tenantId = TenantContext.requireTenantId();
        Product product = productRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Product not found with id: " + id));
        return ProductResponse.from(product);
    }

    public List<ProductResponse> getAllProducts() {
        String tenantId = TenantContext.requireTenantId();
        return productRepository.findAllByTenantId(tenantId).stream()
                .map(ProductResponse::from)
                .toList();
    }
}
