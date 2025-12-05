package com.blibli.product.service;

import com.blibli.product.dto.ProductDTO;
import com.blibli.product.entity.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public interface ProductService {

    ProductDTO getBySku(String id);
    void generateBulkProducts(int count);
    Page<ProductEntity> getAllProducts(Pageable pageable);
}
