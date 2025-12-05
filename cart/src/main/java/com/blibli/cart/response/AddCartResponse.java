package com.blibli.cart.response;

import com.blibli.cart.entity.CartItemEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddCartResponse {
    private String status;
    private String message;
    private List<CartItemEntity> items = new ArrayList<>();
    private double totalPrice;
    private Instant updatedAt = Instant.now();

    public static AddCartResponse error(String message) {
        AddCartResponse resp = new AddCartResponse();
        resp.setStatus("error");
        resp.setMessage(message);
        resp.setItems(new ArrayList<>());
        resp.setTotalPrice(0);
        resp.setUpdatedAt(Instant.now());
        return resp;
    }
}
