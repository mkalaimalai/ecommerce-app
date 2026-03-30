package com.ecommerce.product.controller;

import com.ecommerce.product.dto.*;
import com.ecommerce.product.exception.GlobalExceptionHandler;
import com.ecommerce.product.exception.ProductNotFoundException;
import com.ecommerce.product.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private ProductService productService;

    private final UUID productId = UUID.randomUUID();
    private final ProductResponse sampleResponse = new ProductResponse(
            productId, "Widget", "A widget", "SKU-123", BigDecimal.TEN,
            UUID.randomUUID(), "Electronics", "/img.png", true,
            LocalDateTime.now(), LocalDateTime.now());

    @Test
    @DisplayName("POST /api/products → 201")
    void createProduct_returnsCreated() throws Exception {
        when(productService.createProduct(any())).thenReturn(sampleResponse);

        var request = new CreateProductRequest("Widget", "A widget", null, BigDecimal.TEN, UUID.randomUUID(), "/img.png");

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Widget"));
    }

    @Test
    @DisplayName("GET /api/products/{id} → 200")
    void getProductById_returnsOk() throws Exception {
        when(productService.getProductById(productId)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/products/{id}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId.toString()));
    }

    @Test
    @DisplayName("GET /api/products/{id} → 404")
    void getProductById_returnsNotFound() throws Exception {
        when(productService.getProductById(productId)).thenThrow(new ProductNotFoundException(productId));

        mockMvc.perform(get("/api/products/{id}", productId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/products → 200 paginated")
    void getAllProducts_returnsPaginated() throws Exception {
        Page<ProductResponse> page = new PageImpl<>(List.of(sampleResponse), PageRequest.of(0, 10), 1);
        when(productService.getAllProducts(any())).thenReturn(page);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Widget"));
    }

    @Test
    @DisplayName("DELETE /api/products/{id} → 204")
    void deleteProduct_returnsNoContent() throws Exception {
        doNothing().when(productService).deleteProduct(productId);

        mockMvc.perform(delete("/api/products/{id}", productId))
                .andExpect(status().isNoContent());
    }
}
