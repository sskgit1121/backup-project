package com.ssk.product.repository;

import com.ssk.product.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends MongoRepository<Product, String> {

    Optional<Product> findByIdAndTenantId(String id, String tenantId);

    List<Product> findAllByTenantId(String tenantId);
}
