package com.ecommerce.search.controller;

import com.ecommerce.search.dto.SearchRequest;
import com.ecommerce.search.dto.SearchResponse;
import com.ecommerce.search.dto.SearchableProductResponse;
import com.ecommerce.search.exception.GlobalExceptionHandler;
import com.ecommerce.search.service.SearchService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SearchController.class)
@Import(GlobalExceptionHandler.class)
class SearchControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private SearchService searchService;

    @Test
    @DisplayName("GET /api/search?query=Widget → 200")
    void search_returnsResults() throws Exception {
        var product = new SearchableProductResponse(UUID.randomUUID(), "Widget", "A widget", "Electronics", BigDecimal.TEN, "/img.png");
        var response = new SearchResponse(List.of(product), 1L, 1, 0);
        when(searchService.search(any())).thenReturn(response);

        mockMvc.perform(get("/api/search/products")
                        .param("query", "Widget")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.products[0].name").value("Widget"));
    }
}
