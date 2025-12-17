package com.fidhran.ecommerce.repository.spec;

import com.fidhran.ecommerce.entity.Product;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public final class ProductSpecification {

    private ProductSpecification() {}

    public static Specification<Product> hasNameLike(String text) {
        return (root, query, cb) -> {
            if (text == null || text.isBlank()) return cb.conjunction();
            String pattern = "%" + text.trim().toLowerCase() + "%";
            Expression<String> nameLower = cb.lower(root.get("name"));
            Expression<String> descLower = cb.lower(root.get("description"));
            return cb.or(cb.like(nameLower, pattern), cb.like(descLower, pattern));
        };
    }

    public static Specification<Product> inCategory(String category) {
        return (root, query, cb) -> {
            if (category == null || category.isBlank()) return cb.conjunction();
            return cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase());
        };
    }

    public static Specification<Product> priceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        return (root, query, cb) -> {
            if (minPrice == null && maxPrice == null) return cb.conjunction();
            if (minPrice == null) {
                return cb.le(root.get("price"), maxPrice);
            } else if (maxPrice == null) {
                return cb.ge(root.get("price"), minPrice);
            } else {
                return cb.between(root.get("price"), minPrice, maxPrice);
            }
        };
    }

    public static Specification<Product> hasStockGreaterThanOrEqual(Integer minStock) {
        return (root, query, cb) -> {
            if (minStock == null) return cb.conjunction();
            return cb.ge(root.get("stock"), minStock);
        };
    }
}

