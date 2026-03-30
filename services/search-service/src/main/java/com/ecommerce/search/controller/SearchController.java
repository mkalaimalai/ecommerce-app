package com.ecommerce.search.controller;

import com.ecommerce.search.domain.SearchableProduct;
import com.ecommerce.search.dto.SearchRequest;
import com.ecommerce.search.dto.SearchResponse;
import com.ecommerce.search.dto.SearchableProductResponse;
import com.ecommerce.search.service.SearchService;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Product search and indexing")
public class SearchController {

    private final SearchService searchService;

    @Operation(summary = "Search products", description = "Search products by query, category, and price range.")
    @ApiResponse(responseCode = "200", description = "Search results returned")
    @GetMapping("/products")
    public ResponseEntity<SearchResponse> searchProducts(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        SearchRequest request = new SearchRequest(query, category, minPrice, maxPrice, page, size);
        return ResponseEntity.ok(searchService.search(request));
    }

    @Operation(summary = "Index a product", description = "Add or update a product in the search index.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Product indexed"),
            @ApiResponse(responseCode = "400", description = "Invalid product data")
    })
    @PostMapping("/index")
    public ResponseEntity<SearchableProductResponse> indexProduct(@RequestBody SearchableProduct product) {
        return ResponseEntity.status(HttpStatus.CREATED).body(searchService.indexProduct(product));
    }

    @Operation(summary = "Remove a product from index", description = "Delete a product from the search index.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Product removed"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @DeleteMapping("/index/{productId}")
    public ResponseEntity<Void> removeProduct(@PathVariable UUID productId) {
        searchService.removeProduct(productId);
        return ResponseEntity.noContent().build();
    }
}
