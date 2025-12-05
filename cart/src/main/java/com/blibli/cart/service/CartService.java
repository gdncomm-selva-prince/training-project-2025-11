package com.blibli.cart.service;

import com.blibli.cart.request.AddCartRequest;
import com.blibli.cart.response.AddCartResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public interface CartService {
    //    CartDTO getCartDetails(String userId);
//    void deleteCartDetails(String userId,String sku);
    ResponseEntity<AddCartResponse> addToCart(String userId, AddCartRequest request);

    ResponseEntity<AddCartResponse> deleteCartItem(String userId, String productSku);

    ResponseEntity<AddCartResponse> viewCart(String userId);

}
