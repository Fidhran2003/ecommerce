package com.fidhran.ecommerce.service;

import com.fidhran.ecommerce.dto.ProductDTO;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    ProductDTO createProduct(ProductDTO dto);
    ProductDTO updateProduct(Long id, ProductDTO dto);
    void deleteProduct(Long id);
    ProductDTO getProductById(Long id);

    /**
     * Search & paginate products.
     *
     * @param q text search on name/description
     * @param category filter by category (exact match)
     * @param minPrice minimum price
     * @param maxPrice maximum price
     * @param page page index (0-based)
     * @param size page size
     * @param sort sort expression, e.g. "price,asc" or "name,desc"
     * @return Page of ProductDTO
     */
    Page<ProductDTO> searchProducts(String q, String category,
                                    BigDecimal minPrice, BigDecimal maxPrice,
                                    Integer page, Integer size, String sort);
}

