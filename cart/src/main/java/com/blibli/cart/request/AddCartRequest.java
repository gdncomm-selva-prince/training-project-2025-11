package com.blibli.cart.request;

import lombok.Data;

@Data
public class AddCartRequest {
    private String productId;
    private int quantity;
}
