package com.blibli.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartDTO {

    private String id;
    private String userId;
    private List<CartItemDTO> items = new ArrayList<>();
    private Instant updatedAt = Instant.now();
}
