package com.blibli.cart.client;

import com.blibli.cart.client.response.ApiResponse;
import com.blibli.cart.dto.ProductDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service", url = "http://localhost:8088")

public interface ProductServiceClient {
        @GetMapping("/product/{sku}")
        ApiResponse<ProductDTO> getById(@PathVariable String sku);
}
