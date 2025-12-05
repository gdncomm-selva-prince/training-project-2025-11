package com.blibli.cart.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItemEntity {

    private String productId;
    private int quantity;
    private Double price;
}
