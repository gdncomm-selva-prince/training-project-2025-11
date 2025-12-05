package com.blibli.product.controller;

import com.blibli.product.dto.ProductDTO;
import com.blibli.product.dto.SearchResponseDTO;
import com.blibli.product.entity.ProductEntity;
import com.blibli.product.exceptions.ProductNotFoundException;
import com.blibli.product.response.ApiResponse;
import com.blibli.product.service.ProductService;
import com.blibli.product.service.ProductSolrService;
import org.apache.solr.client.solrj.SolrServerException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductSolrService productSolrService;

    @PostMapping("/generate")
    public ResponseEntity<String> generateProducts(@RequestParam int count) {
        productService.generateBulkProducts(count);
        return ResponseEntity.ok("Products generated");
    }

    @GetMapping("/search")
    public SearchResponseDTO searchProducts(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) throws SolrServerException, IOException {

        Pageable pageable = PageRequest.of(page, size);

        return productSolrService.searchProducts(q,pageable);
    }

    @GetMapping("/{sku}")
    public ResponseEntity<ApiResponse<ProductDTO>> getById(@PathVariable String sku) {
        ProductDTO productDTO = productService.getBySku(sku);

        if (productDTO == null) {
            throw new ProductNotFoundException(sku);
        }

        return ResponseEntity.ok(
                ApiResponse.success("Product fetched successfully", productDTO)
        );
    }

    @GetMapping("/getAllProducts")
    public ResponseEntity<ApiResponse<Page<ProductDTO>>> getAllProductList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ProductEntity> productEntityPage = productService.getAllProducts(pageable);
        Page<ProductDTO> dtoPage = productEntityPage.map(this::convertToDTO);

        return ResponseEntity.ok(
                ApiResponse.success("Product list fetched", dtoPage)
        );
    }

    private ProductDTO convertToDTO(ProductEntity productEntity) {
        ProductDTO productDTO=new ProductDTO();
        BeanUtils.copyProperties(productEntity,productDTO);
        return productDTO;
    }
}
