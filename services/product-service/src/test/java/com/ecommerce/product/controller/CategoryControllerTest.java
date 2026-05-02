package com.ecommerce.product.controller;

import com.ecommerce.product.dto.CategoryRequest;
import com.ecommerce.product.dto.CategoryResponse;
import com.ecommerce.product.exception.CategoryNotFoundException;
import com.ecommerce.product.exception.GlobalExceptionHandler;
import com.ecommerce.product.service.CategoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
@Import(GlobalExceptionHandler.class)
class CategoryControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private CategoryService categoryService;

    private final UUID categoryId = UUID.randomUUID();

    private CategoryResponse buildResponse(UUID id, String name) {
        return new CategoryResponse(id, name, "desc", null);
    }

    @Test
    @DisplayName("POST /api/categories → 201 Created with response body")
    void createCategory_returns201() throws Exception {
        CategoryRequest request = new CategoryRequest("Electronics", "Electronic goods", null);
        CategoryResponse response = buildResponse(categoryId, "Electronics");

        when(categoryService.createCategory(any(CategoryRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(categoryId.toString()))
                .andExpect(jsonPath("$.name").value("Electronics"));
    }

    @Test
    @DisplayName("POST /api/categories with blank name → 400 Bad Request")
    void createCategory_blankName_returns400() throws Exception {
        CategoryRequest request = new CategoryRequest("", null, null);

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(categoryService, never()).createCategory(any());
    }

    @Test
    @DisplayName("GET /api/categories/{id} → 200 OK with category")
    void getCategory_returnsCategory() throws Exception {
        CategoryResponse response = buildResponse(categoryId, "Electronics");
        when(categoryService.getCategoryById(categoryId)).thenReturn(response);

        mockMvc.perform(get("/api/categories/{id}", categoryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(categoryId.toString()))
                .andExpect(jsonPath("$.name").value("Electronics"));
    }

    @Test
    @DisplayName("GET /api/categories/{id} → 404 when category not found")
    void getCategory_notFound_returns404() throws Exception {
        when(categoryService.getCategoryById(categoryId))
                .thenThrow(new CategoryNotFoundException(categoryId));

        mockMvc.perform(get("/api/categories/{id}", categoryId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/categories → 200 OK with list")
    void getAllCategories_returnsList() throws Exception {
        List<CategoryResponse> responses = List.of(
                buildResponse(categoryId, "Electronics"),
                buildResponse(UUID.randomUUID(), "Clothing")
        );
        when(categoryService.getAllCategories()).thenReturn(responses);

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("PUT /api/categories/{id} → 200 OK with updated category")
    void updateCategory_returnsUpdated() throws Exception {
        CategoryRequest request = new CategoryRequest("Updated", "Updated desc", null);
        CategoryResponse response = new CategoryResponse(categoryId, "Updated", "Updated desc", null);

        when(categoryService.updateCategory(eq(categoryId), any(CategoryRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/categories/{id}", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"));
    }

    @Test
    @DisplayName("PUT /api/categories/{id} → 404 when category not found")
    void updateCategory_notFound_returns404() throws Exception {
        CategoryRequest request = new CategoryRequest("Updated", null, null);

        when(categoryService.updateCategory(eq(categoryId), any(CategoryRequest.class)))
                .thenThrow(new CategoryNotFoundException(categoryId));

        mockMvc.perform(put("/api/categories/{id}", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/categories/{id} → 204 No Content")
    void deleteCategory_returns204() throws Exception {
        doNothing().when(categoryService).deleteCategory(categoryId);

        mockMvc.perform(delete("/api/categories/{id}", categoryId))
                .andExpect(status().isNoContent());

        verify(categoryService).deleteCategory(categoryId);
    }

    @Test
    @DisplayName("DELETE /api/categories/{id} → 404 when category not found")
    void deleteCategory_notFound_returns404() throws Exception {
        doThrow(new CategoryNotFoundException(categoryId)).when(categoryService).deleteCategory(categoryId);

        mockMvc.perform(delete("/api/categories/{id}", categoryId))
                .andExpect(status().isNotFound());
    }
}
