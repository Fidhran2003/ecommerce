package com.fidhran.ecommerce.service.impl;

import com.fidhran.ecommerce.dto.ProductDTO;
import com.fidhran.ecommerce.entity.Product;
import com.fidhran.ecommerce.repository.ProductRepository;
import com.fidhran.ecommerce.repository.spec.ProductSpecification;
import com.fidhran.ecommerce.service.ProductService;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.function.Function;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    // mapping util (Product -> ProductDTO and vice versa)
    private final Function<Product, ProductDTO> toDto = product -> {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());
        dto.setCategory(product.getCategory());
        return dto;
    };

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public ProductDTO createProduct(ProductDTO dto) {
        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setCategory(dto.getCategory());
        Product saved = productRepository.save(product);
        return toDto.apply(saved);
    }

    @Override
    public ProductDTO updateProduct(Long id, ProductDTO dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));

        if (dto.getName() != null) product.setName(dto.getName());
        if (dto.getDescription() != null) product.setDescription(dto.getDescription());
        if (dto.getPrice() != null) product.setPrice(dto.getPrice());
        if (dto.getStock() != null) product.setStock(dto.getStock());
        if (dto.getCategory() != null) product.setCategory(dto.getCategory());

        product.setUpdatedAt(java.time.Instant.now());
        Product saved = productRepository.save(product);
        return toDto.apply(saved);
    }

    @Override
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));
        return toDto.apply(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> searchProducts(String q, String category, BigDecimal minPrice, BigDecimal maxPrice, Integer page, Integer size, String sort) {
        int pageIdx = (page == null || page < 0) ? 0 : page;
        int pageSize = (size == null || size <= 0) ? 10 : size;

        Sort sortObj = parseSortString(sort);

        Pageable pageable = PageRequest.of(pageIdx, pageSize, sortObj);

        Specification<Product> spec = Specification.where(ProductSpecification.hasNameLike(q))
                .and(ProductSpecification.inCategory(category))
                .and(ProductSpecification.priceBetween(minPrice, maxPrice));

        Page<Product> productPage = productRepository.findAll(spec, pageable);

        return productPage.map(toDto);
    }

    private Sort parseSortString(String sort) {
        if (sort == null || sort.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        try {
            // format: property,dir e.g. price,asc or name,desc
            String[] parts = sort.split(",");
            String prop = parts[0].trim();
            Sort.Direction dir = parts.length > 1 && parts[1].trim().equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
            return Sort.by(dir, prop);
        } catch (Exception ex) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
    }
}

