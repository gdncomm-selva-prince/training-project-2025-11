package com.blibli.product.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = ProductEntity.COLLECTION_NAME)
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ProductEntity {

    public static final String COLLECTION_NAME = "products";


    @Id
    private String id;

    @Indexed(unique = true)
    private String sku;

    @Indexed
    private String name;

    private String description;

    private Double price;

    public ProductEntity(String sku, String name, String description, double price) {
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.price = price;
    }
}
