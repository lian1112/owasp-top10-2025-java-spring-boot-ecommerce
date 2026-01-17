package com.owasp.ecommerce.controller.api;

import com.owasp.ecommerce.dto.ApiResponse;
import com.owasp.ecommerce.dto.ProductDto.CategoryResponse;
import com.owasp.ecommerce.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Product category endpoints")
public class CategoryController {

    private final ProductService productService;

    @GetMapping
    @Operation(summary = "List all categories", description = "Returns all product categories")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {
        List<CategoryResponse> categories = productService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category details", description = "Returns details of a specific category")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(@PathVariable Long id) {
        CategoryResponse category = productService.getCategoryById(id);
        return ResponseEntity.ok(ApiResponse.success(category));
    }
}
