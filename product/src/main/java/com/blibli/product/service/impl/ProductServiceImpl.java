package com.blibli.product.service.impl;

import com.blibli.product.data.ProductDataGenerator;
import com.blibli.product.dto.ProductDTO;
import com.blibli.product.entity.ProductEntity;
import com.blibli.product.repo.ProductRepo;
import com.blibli.product.service.ProductService;
import lombok.SneakyThrows;
import org.apache.solr.client.solrj.SolrClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private SolrClient solrClient;

    @Autowired
    private ProductDataGenerator productDataGenerator;

    @Override
    public ProductDTO getBySku(String sku) {
        ProductEntity productEntity=productRepo.findBySku(sku);

        if (productEntity == null) {
            return null;
        }
        ProductDTO productDTO=new ProductDTO();
        BeanUtils.copyProperties(productEntity,productDTO,"id");
        return productDTO;
    }

    @Override
    @SneakyThrows
    public void generateBulkProducts(int count) {
        productDataGenerator.generateProducts(count);
    }

    @Override
    public Page<ProductEntity> getAllProducts(Pageable pageable) {
        return productRepo.findAll(pageable);
    }

}
