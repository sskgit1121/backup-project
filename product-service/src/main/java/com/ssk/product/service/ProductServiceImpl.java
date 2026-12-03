package com.ssk.product.service;

import com.ssk.context.TenantContext;
import com.ssk.exception.NotFoundException;
import com.ssk.product.dto.ProductRequest;
import com.ssk.product.dto.ProductResponse;
import com.ssk.product.model.Product;
import com.ssk.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product(request.skuCode(), request.name(), request.price());
        product.setTenantId(TenantContext.requireTenantId());
        return ProductResponse.from(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(String id) {
        Product product = productRepository.findByIdAndTenantId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> new NotFoundException("Product not found with id: " + id));
        return ProductResponse.from(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAllByTenantId(TenantContext.requireTenantId()).stream()
                .map(ProductResponse::from)
                .toList();
    }
}
