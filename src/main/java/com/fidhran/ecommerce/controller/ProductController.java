package com.fidhran.ecommerce.controller;

import com.fidhran.ecommerce.dto.ProductDTO;
import com.fidhran.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    // constructor
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Admin-only: create product
     */
    @PostMapping
    public ResponseEntity<?> createProduct(@Valid @RequestBody ProductDTO dto) {
        try {
            ProductDTO created = productService.createProduct(dto);
            return ResponseEntity.created(URI.create("/api/products/" + created.getId())).body(created);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to create product", "details", ex.getMessage()));
        }
    }

    /**
     * Admin-only: update product
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
        try {
            ProductDTO updated = productService.updateProduct(id, dto);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to update product", "details", ex.getMessage()));
        }
    }

    /**
     * Admin-only: delete product
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to delete product", "details", ex.getMessage()));
        }
    }

    /**
     * Public: get product by id
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getProduct(@PathVariable Long id) {
        try {
            ProductDTO dto = productService.getProductById(id);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to fetch product", "details", ex.getMessage()));
        }
    }

    /**
     * Public: search + paginate + sort + filter
     *
     * Query params:
     * q - text search on name/description
     * category - category name
     * minPrice - minimum price
     * maxPrice - maximum price
     * page - 0-based page index
     * size - page size
     * sort - e.g. "price,asc" or "name,desc"
     */
    @GetMapping
    public ResponseEntity<?> searchProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort
    ) {
        try {
            Page<ProductDTO> result = productService.searchProducts(q, category, minPrice, maxPrice, page, size, sort);
            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to search products", "details", ex.getMessage()));
        }
    }
}

