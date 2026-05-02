package com.ecommerce.product.service;

import com.ecommerce.product.domain.Category;
import com.ecommerce.product.dto.CategoryRequest;
import com.ecommerce.product.dto.CategoryResponse;
import com.ecommerce.product.exception.CategoryNotFoundException;
import com.ecommerce.product.mapper.ProductMapper;
import com.ecommerce.product.repository.CategoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock private CategoryRepository categoryRepository;
    @Mock private ProductMapper productMapper;

    @InjectMocks private CategoryService categoryService;

    private final UUID categoryId = UUID.randomUUID();

    private Category buildCategory(UUID id, String name) {
        Category c = new Category();
        c.setId(id);
        c.setName(name);
        c.setDescription("desc");
        return c;
    }

    private CategoryResponse buildResponse(UUID id, String name) {
        return new CategoryResponse(id, name, "desc", null);
    }

    @Nested
    @DisplayName("createCategory")
    class CreateCategory {

        @Test
        @DisplayName("maps request to entity, saves, and returns response")
        void savesAndReturnsResponse() {
            CategoryRequest request = new CategoryRequest("Electronics", "Electronic goods", null);
            Category entity = buildCategory(categoryId, "Electronics");
            CategoryResponse response = buildResponse(categoryId, "Electronics");

            when(productMapper.toCategoryEntity(request)).thenReturn(entity);
            when(categoryRepository.save(entity)).thenReturn(entity);
            when(productMapper.toCategoryResponse(entity)).thenReturn(response);

            CategoryResponse result = categoryService.createCategory(request);

            assertThat(result).isEqualTo(response);
            verify(categoryRepository).save(entity);
        }

        @Test
        @DisplayName("creates subcategory with parent ID")
        void createsSubcategoryWithParentId() {
            UUID parentId = UUID.randomUUID();
            CategoryRequest request = new CategoryRequest("Phones", null, parentId);
            Category entity = buildCategory(categoryId, "Phones");
            entity.setParentCategoryId(parentId);
            CategoryResponse response = new CategoryResponse(categoryId, "Phones", null, parentId);

            when(productMapper.toCategoryEntity(request)).thenReturn(entity);
            when(categoryRepository.save(entity)).thenReturn(entity);
            when(productMapper.toCategoryResponse(entity)).thenReturn(response);

            CategoryResponse result = categoryService.createCategory(request);

            assertThat(result.parentCategoryId()).isEqualTo(parentId);
        }
    }

    @Nested
    @DisplayName("getCategoryById")
    class GetCategoryById {

        @Test
        @DisplayName("returns response when category exists")
        void returnsResponseWhenFound() {
            Category entity = buildCategory(categoryId, "Electronics");
            CategoryResponse response = buildResponse(categoryId, "Electronics");

            when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(entity));
            when(productMapper.toCategoryResponse(entity)).thenReturn(response);

            CategoryResponse result = categoryService.getCategoryById(categoryId);

            assertThat(result).isEqualTo(response);
        }

        @Test
        @DisplayName("throws CategoryNotFoundException when not found")
        void throwsWhenNotFound() {
            when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> categoryService.getCategoryById(categoryId))
                    .isInstanceOf(CategoryNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getAllCategories")
    class GetAllCategories {

        @Test
        @DisplayName("returns all categories")
        void returnsAll() {
            List<Category> entities = List.of(buildCategory(categoryId, "Electronics"));
            List<CategoryResponse> responses = List.of(buildResponse(categoryId, "Electronics"));

            when(categoryRepository.findAll()).thenReturn(entities);
            when(productMapper.toCategoryResponseList(entities)).thenReturn(responses);

            List<CategoryResponse> result = categoryService.getAllCategories();

            assertThat(result).hasSize(1).containsExactlyElementsOf(responses);
        }

        @Test
        @DisplayName("returns empty list when no categories")
        void returnsEmptyList() {
            when(categoryRepository.findAll()).thenReturn(List.of());
            when(productMapper.toCategoryResponseList(List.of())).thenReturn(List.of());

            assertThat(categoryService.getAllCategories()).isEmpty();
        }
    }

    @Nested
    @DisplayName("getRootCategories")
    class GetRootCategories {

        @Test
        @DisplayName("delegates to findByParentCategoryIdIsNull")
        void delegatesToRootQuery() {
            List<Category> roots = List.of(buildCategory(categoryId, "Root"));
            List<CategoryResponse> responses = List.of(buildResponse(categoryId, "Root"));

            when(categoryRepository.findByParentCategoryIdIsNull()).thenReturn(roots);
            when(productMapper.toCategoryResponseList(roots)).thenReturn(responses);

            List<CategoryResponse> result = categoryService.getRootCategories();

            assertThat(result).containsExactlyElementsOf(responses);
            verify(categoryRepository).findByParentCategoryIdIsNull();
        }
    }

    @Nested
    @DisplayName("updateCategory")
    class UpdateCategory {

        @Test
        @DisplayName("updates only non-null fields and saves")
        void updatesOnlyNonNullFields() {
            Category existing = buildCategory(categoryId, "Old Name");
            existing.setDescription("Old Desc");
            CategoryRequest request = new CategoryRequest("New Name", null, null);
            CategoryResponse response = new CategoryResponse(categoryId, "New Name", "Old Desc", null);

            when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(existing));
            when(categoryRepository.save(existing)).thenReturn(existing);
            when(productMapper.toCategoryResponse(existing)).thenReturn(response);

            CategoryResponse result = categoryService.updateCategory(categoryId, request);

            assertThat(existing.getName()).isEqualTo("New Name");
            assertThat(existing.getDescription()).isEqualTo("Old Desc"); // null field not overwritten
            assertThat(result).isEqualTo(response);
        }

        @Test
        @DisplayName("throws CategoryNotFoundException when category does not exist")
        void throwsWhenNotFound() {
            when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> categoryService.updateCategory(categoryId,
                    new CategoryRequest("Name", null, null)))
                    .isInstanceOf(CategoryNotFoundException.class);

            verify(categoryRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("deleteCategory")
    class DeleteCategory {

        @Test
        @DisplayName("deletes category when it exists")
        void deletesWhenExists() {
            when(categoryRepository.existsById(categoryId)).thenReturn(true);

            categoryService.deleteCategory(categoryId);

            verify(categoryRepository).deleteById(categoryId);
        }

        @Test
        @DisplayName("throws CategoryNotFoundException and does not delete when absent")
        void throwsAndDoesNotDeleteWhenAbsent() {
            when(categoryRepository.existsById(categoryId)).thenReturn(false);

            assertThatThrownBy(() -> categoryService.deleteCategory(categoryId))
                    .isInstanceOf(CategoryNotFoundException.class);

            verify(categoryRepository, never()).deleteById(any());
        }
    }
}
