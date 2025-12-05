package com.blibli.product.service.impl;

import com.blibli.product.dto.SearchResponseDTO;
import com.blibli.product.dto.SearchResultDTO;
import com.blibli.product.service.ProductSolrService;
import lombok.SneakyThrows;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrQuery;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.response.QueryResponse;
import org.apache.solr.client.solrj.util.ClientUtils;
import org.apache.solr.common.SolrDocumentList;
import org.apache.solr.common.SolrInputDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductSolrServiceImpl implements ProductSolrService {

  @Autowired
  private SolrClient solrClient;


    @Override
    public void saveProduct(String id, String name, String description, double price) throws SolrServerException, IOException {
        SolrInputDocument doc = new SolrInputDocument();
        doc.addField("id", id);
        doc.addField("name", name);
        doc.addField("description", description);
        doc.addField("price", price);
        solrClient.add(doc);
        solrClient.commit();
    }


    @Override
    @SneakyThrows
    public SearchResponseDTO searchProducts(String keyword, Pageable pageable) {
        try {

            SolrQuery query = new SolrQuery();
            String escaped = ClientUtils.escapeQueryChars(keyword);

            String searchPattern =
                    "(" +"name:*" + escaped + "*^5 " +"name:" + escaped + "*^4 " + "name:" + escaped + "~2^2 " +
                            "description:*" + escaped + "*^2 " + "description:" + escaped + "*^1.5 " +"description:" + escaped + "~2 " +")";

        query.set("defType", "edismax");
        query.setQuery(searchPattern);
        query.set("qf", "name^5 description^2");
        query.set("pf", "name^10 description^4");
        query.setSort("score", SolrQuery.ORDER.desc);
        query.setStart(pageable.getPageNumber() * pageable.getPageSize());
        query.setRows(pageable.getPageSize());
        QueryResponse response = solrClient.query(query);
        SolrDocumentList results = response.getResults();
            long total = results.getNumFound();

            List<SearchResultDTO> list = new ArrayList<>();

            List<SearchResultDTO> mapped = results.stream().map(doc -> {
                SearchResultDTO dto = new SearchResultDTO();
                dto.setSku((String) doc.getFieldValue("id"));
                dto.setName((String) doc.getFieldValue("name"));
                dto.setDescription((String) doc.getFieldValue("description"));
                dto.setPrice((Double) doc.getFieldValue("price"));
                return dto;
            }).toList();

            int totalPages = (int) Math.ceil((double) total / pageable.getPageSize());

            return new SearchResponseDTO(
                    mapped,
                    total,
                    totalPages,
                    pageable.getPageNumber(),
                    pageable.getPageSize()
            );
        }catch (Exception e){
            throw new RuntimeException("Error in search: " + e.getMessage(), e);
        }
    }
}
