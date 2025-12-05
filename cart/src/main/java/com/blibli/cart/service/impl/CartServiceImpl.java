package com.blibli.cart.service.impl;

import com.blibli.cart.client.response.ApiResponse;
import com.blibli.cart.client.ProductServiceClient;
import com.blibli.cart.dto.ProductDTO;
import com.blibli.cart.request.AddCartRequest;
import com.blibli.cart.response.AddCartResponse;
import com.blibli.cart.entity.CartEntity;
import com.blibli.cart.entity.CartItemEntity;
import com.blibli.cart.repo.CartRepo;
import com.blibli.cart.service.CartService;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepo cartRepository;

    @Autowired
    private ProductServiceClient productServiceClient;

//    @Override
//    public CartDTO getCartDetails(String userId) {
//        CartEntity cartEntity=cartRepository.findByUserId(userId)
//                .orElseThrow(() -> new RuntimeException("User has no products in cart"));
//        CartDTO cartDTO=new CartDTO();
//        BeanUtils.copyProperties(cartEntity,cartDTO);
//        return cartDTO;
//    }

//    @Override
//    public void deleteCartDetails(String userId, String sku) {
//        CartEntity cartEntity=cartRepository.findByUserId(userId)
//                .orElseThrow(() -> new RuntimeException("User has no products in cart"));
//
//        List<CartItemEntity> cartItemEntities=cartEntity.getItems();
//
//        for(CartItemEntity cartItemEntity:cartEntity.getItems()){
//            if(cartItemEntity.getProductId().equalsIgnoreCase(sku)){
//                cartItemEntities.remove(cartItemEntity);
//                break;
//            }
//        }
//        cartRepository.save(cartEntity);
//    }

    @Override
    public ResponseEntity<AddCartResponse> addToCart(String userId, AddCartRequest addCartRequest) {

        ProductDTO productDT = null;

        try {
            ApiResponse<ProductDTO> response = productServiceClient.getById(addCartRequest.getProductId());

             productDT = response.getData();
        } catch (FeignException.NotFound e) {
            return buildError("Product not found: " + addCartRequest.getProductId());
        }

        CartEntity cartEntity = cartRepository.findByUserId(userId)
                .orElseGet(() -> new CartEntity("", userId, new ArrayList<>(), Instant.now()));

        Optional<CartItemEntity> existing = cartEntity.getItems()
                .stream()
                .filter(i -> i.getProductId().equals(addCartRequest.getProductId()))
                .findFirst();



        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity() + addCartRequest.getQuantity());
            existing.get().setPrice(roundToDecimals(productDT.getPrice()));
        } else {
            cartEntity.getItems().add(new CartItemEntity
                    (addCartRequest.getProductId(), addCartRequest.getQuantity(), roundToDecimals(productDT.getPrice())));
        }

        cartEntity.setUpdatedAt(Instant.now());

        cartEntity=cartRepository.save(cartEntity);

        double totalPrice =calculateTotalPrice(cartEntity);

        return buildResponse(cartEntity, totalPrice, "Cart details");
    }

    @Override
    public ResponseEntity<AddCartResponse> deleteCartItem(String userId, String productSku) {
        CartEntity cartEntity = cartRepository.findByUserId(userId)
                .orElse(null);

        if (cartEntity == null || cartEntity.getItems().isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new AddCartResponse(
                            "error",
                            "Cart is empty",
                            Collections.emptyList(),
                            0.0,
                            Instant.now()
                    ));
        }

        Optional<CartItemEntity> itemOpt = cartEntity.getItems()
                .stream()
                .filter(i -> i.getProductId().equals(productSku))
                .findFirst();

        if (itemOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new AddCartResponse(
                            "error",
                            "Product not found in cart",
                            cartEntity.getItems(),
                            calculateTotalPrice(cartEntity),
                            cartEntity.getUpdatedAt()
                    ));
        }

        cartEntity.getItems().remove(itemOpt.get());
        cartEntity.setUpdatedAt(Instant.now());
        cartEntity=cartRepository.save(cartEntity);

        double totalPrice = calculateTotalPrice(cartEntity);

        return buildResponse(cartEntity, totalPrice, "Product removed from cart");
    }

    @Override
    public ResponseEntity<AddCartResponse> viewCart(String userId) {

        //get null check of userId

        if (userId == null || userId.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(AddCartResponse.error("UserId cannot be null or empty"));
        }

        CartEntity cartEntity = cartRepository.findByUserId(userId)
                .orElseGet(() -> new CartEntity("", userId, new ArrayList<>(), Instant.now()));

        double totalPrice = calculateTotalPrice(cartEntity);

        return buildResponse(cartEntity, totalPrice, "Cart details");
    }

    private double calculateTotalPrice(CartEntity cartEntity) {
        return cartEntity.getItems().stream()
                .mapToDouble(i -> i.getQuantity() * i.getPrice())
                .sum();
    }

private ResponseEntity<AddCartResponse> buildResponse(CartEntity cartEntity, double totalPrice, String message) {

    AddCartResponse response = new AddCartResponse(
            "success",
            message,
            cartEntity.getItems(),
            totalPrice,
            cartEntity.getUpdatedAt()
    );
    return new ResponseEntity<>(response,HttpStatus.OK);
}

    private double roundToDecimals(double value) {
        return BigDecimal.valueOf(value)
                .setScale(3, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private ResponseEntity<AddCartResponse> buildError(String message) {
        AddCartResponse response = new AddCartResponse();
        response.setStatus("error");
        response.setMessage(message);
        response.setItems(Collections.emptyList());
        response.setTotalPrice(0.0);
        response.setUpdatedAt(Instant.now());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
}
