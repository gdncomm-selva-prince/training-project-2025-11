package com.blibli.product.controller;

import com.blibli.product.dto.SearchResponseDTO;
import com.blibli.product.service.ProductSolrService;
import org.apache.solr.client.solrj.SolrServerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/products")
public class SearchController {

    @Autowired
    private ProductSolrService productSolrService;


    @GetMapping("/search")
    public SearchResponseDTO searchProducts(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) throws SolrServerException, IOException {

        Pageable pageable = PageRequest.of(page, size);

        return productSolrService.searchProducts(q,pageable);
    }
}
