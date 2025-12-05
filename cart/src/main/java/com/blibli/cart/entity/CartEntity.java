package com.blibli.cart.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection =CartEntity.COLLECTION_NAME)

public class CartEntity {
    public static final String COLLECTION_NAME="carts";

    @Id
    private String id;

    @Indexed(unique = true)
    private String userId;

    private List<CartItemEntity> items = new ArrayList<>();

    private Instant updatedAt = Instant.now();

    }
