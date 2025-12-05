package com.blibli.product.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductSolrIndex {

    @Id
    private String id;
    private String sku;
    private String name;
    private String description;
    private double price;
}
