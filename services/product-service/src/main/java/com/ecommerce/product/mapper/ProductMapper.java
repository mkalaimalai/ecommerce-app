package com.ecommerce.product.mapper;

import com.ecommerce.product.domain.Category;
import com.ecommerce.product.domain.Product;
import com.ecommerce.product.dto.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "categoryName", ignore = true)
    ProductResponse toResponse(Product product);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Product toEntity(CreateProductRequest request);

    List<ProductResponse> toResponseList(List<Product> products);

    CategoryResponse toCategoryResponse(Category category);

    @Mapping(target = "id", ignore = true)
    Category toCategoryEntity(CategoryRequest request);

    List<CategoryResponse> toCategoryResponseList(List<Category> categories);
}
