package com.blibli.product;

import com.blibli.product.controller.ProductController;
import com.blibli.product.dto.ProductDTO;
import com.blibli.product.entity.ProductEntity;
import com.blibli.product.exceptions.ProductNotFoundException;
import com.blibli.product.response.ApiResponse;
import com.blibli.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)

public class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void test_GetSku_Success(){
        String sku ="SKU_01";
        ProductDTO expectedDTO=new ProductDTO("SKU_01","test name","test desc",9.0);;
        when(productService.getBySku(sku)).thenReturn(expectedDTO);
        ResponseEntity<ApiResponse<ProductDTO>> response = productController.getById(sku);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Product fetched successfully", response.getBody().getMessage());
        assertEquals(expectedDTO, response.getBody().getData());
        verify(productService).getBySku(sku);

    }

    @Test
    void test_GetSku_Failure(){
        String sku ="SKU_01";
        ProductDTO expectedDTO=null;;
        when(productService.getBySku(sku)).thenReturn(expectedDTO);

        assertEquals("Product not found: SKU_01",
                assertThrows(ProductNotFoundException.class, () -> productController.getById(sku)).getMessage());
        verify(productService).getBySku(sku);

    }


    @Test
    void test_GetAllProducts_Success() {

        int page=0;
        int size=2;
        ProductEntity product1 = new ProductEntity("SKU_01", "Name1", "Desc1", 9.0);
        ProductEntity product2 = new ProductEntity("SKU_02", "Name2", "Desc2", 19.0);

        List<ProductEntity> productList = Arrays.asList(product1, product2);
        Page<ProductEntity> entityPage = new PageImpl<>(productList);

        when(productService.getAllProducts(PageRequest.of(page,size))).thenReturn(entityPage);

        ResponseEntity<ApiResponse<Page<ProductDTO>>> response=productController.getAllProductList(page,size);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Product list fetched", response.getBody().getMessage());

        Page<ProductDTO> productDTOS=response.getBody().getData();
        assertNotNull(productDTOS);
        assertEquals("SKU_01",productDTOS.getContent().get(0).getSku());
        assertEquals("SKU_02",productDTOS.getContent().get(1).getSku());

        verify(productService).getAllProducts(PageRequest.of(page,size));

    }

}
