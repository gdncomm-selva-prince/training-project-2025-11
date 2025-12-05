package com.blibli.product.service;

import com.blibli.product.dto.SearchResponseDTO;
import com.blibli.product.dto.SearchResultDTO;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.common.SolrDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public interface ProductSolrService {
    public void saveProduct(String id, String name, String description, double price) throws SolrServerException, IOException;
    SearchResponseDTO searchProducts(String keyword, Pageable pageable) throws IOException;
}
