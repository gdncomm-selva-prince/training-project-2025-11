package com.blibli.product.data;

import com.blibli.product.entity.ProductEntity;
import lombok.Data;
import lombok.SneakyThrows;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.common.SolrInputDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;

@Component
public class ProductDataGenerator {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private SolrClient solrClient;

    private static final Random random = new Random();
    private static final String[] CATEGORIES = {"Electronics", "Books", "Clothing", "Home & Kitchen", "Sports", "Toys"};
    private static final Map<String, String[]> PRODUCTS_MAP = Map.of(
            "Electronics", new String[]{"Smartphone", "Laptop", "Headphones", "Smartwatch", "Camera"},
            "Books", new String[]{"Novel", "Science Book", "Biography", "Comics"},
            "Clothing", new String[]{"T-shirt", "Jeans", "Jacket", "Sneakers"},
            "Home & Kitchen", new String[]{"Blender", "Coffee Maker", "Chair", "Lamp"},
            "Sports", new String[]{"Football", "Tennis Racket", "Yoga Mat"},
            "Toys", new String[]{"Action Figure", "Puzzle", "Board Game"}
    );


    public void generateProducts(int count) throws IOException, SolrServerException {
        List<ProductEntity> batch = new ArrayList<>();
        List<SolrInputDocument> solrBatch = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            String category = CATEGORIES[random.nextInt(CATEGORIES.length)];
            String name = PRODUCTS_MAP.get(category)[random.nextInt(PRODUCTS_MAP.get(category).length)];
            String description = "High-quality " + name + " perfect for " + category.toLowerCase();
            double price = Math.round((50 + random.nextDouble() * 500) * 100.0) / 100.0;

            ProductEntity product = new ProductEntity("SKU_" + i, name, description, price);
            batch.add(product);

            // Create Solr document
            SolrInputDocument doc = new SolrInputDocument();
            doc.addField("id", product.getSku());
            doc.addField("sku", product.getSku());
            doc.addField("name", product.getName());
            doc.addField("description", product.getDescription());
            doc.addField("price", product.getPrice());
            solrBatch.add(doc);

            if (batch.size() % 100 == 0) {
                saveBatch(batch, solrBatch);
                batch.clear();
                solrBatch.clear();
            }
        }

        if (!batch.isEmpty()) {
            saveBatch(batch, solrBatch);
        }
    }


    private void saveBatch(List<ProductEntity> batch, List<SolrInputDocument> solrBatch) throws IOException, SolrServerException {
        // Save to Mongo
        mongoTemplate.insertAll(batch);

        // Save to Solr
        solrClient.add(solrBatch);
        solrClient.commit();
    }

}

