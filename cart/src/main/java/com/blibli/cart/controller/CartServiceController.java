package com.blibli.cart.controller;

import com.blibli.cart.request.AddCartRequest;
import com.blibli.cart.response.AddCartResponse;
import com.blibli.cart.response.ApiResponse;
import com.blibli.cart.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
public class CartServiceController {

    @Autowired
    private CartService cartService;

    @DeleteMapping("/delete/{productId}")
    public ResponseEntity<ApiResponse<AddCartResponse>> deleteCartItem(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String productId) {

        AddCartResponse responseBody = cartService.deleteCartItem(userId, productId).getBody();

        if ("error".equals(responseBody.getStatus())) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(responseBody.getMessage()));
        }

        return ResponseEntity.ok(
                ApiResponse.success("Item deleted", responseBody)
        );
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<AddCartResponse>> addCart(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody AddCartRequest request) {

        ResponseEntity<AddCartResponse> response = cartService.addToCart(userId, request);
        AddCartResponse body = response.getBody();

        if ("error".equals(body.getStatus())) {
            return ResponseEntity
                    .status(response.getStatusCode())
                    .body(ApiResponse.error(body.getMessage()));
        }

        return ResponseEntity.ok(
                ApiResponse.success("Item added to cart", body)
        );
    }

    @GetMapping("/view")
    public ResponseEntity<ApiResponse<AddCartResponse>> viewCart(
            @RequestHeader("X-User-Id") String userId) {

        AddCartResponse body = cartService.viewCart(userId).getBody();

        if ("error".equals(body.getStatus())) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(body.getMessage()));
        }

        return ResponseEntity.ok(
                ApiResponse.success("Cart fetched", body)
        );
    }
}
