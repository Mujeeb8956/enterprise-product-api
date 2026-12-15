
package com.enterprise.product.service;

import com.enterprise.product.dto.ProductRequest;
import com.enterprise.product.dto.ProductResponse;
import com.enterprise.product.entity.Product;
import com.enterprise.product.entity.Category;
import com.enterprise.product.repository.ProductRepository;
import com.enterprise.product.repository.CategoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;

    public ProductService(
            ProductRepository repository,
            CategoryRepository categoryRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
    }

    public ProductResponse create(ProductRequest request) {

        Product product = new Product();

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());
        product.setCategory(findCategory(request.categoryId()));

        return toResponse(repository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAll() {

        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {

        Product product = repository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Product not found: " + id
                    )
                );

        return toResponse(product);
    }

    public ProductResponse update(
            Long id,
            ProductRequest request) {

        Product product = repository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Product not found: " + id
                    )
                );

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());
        product.setCategory(findCategory(request.categoryId()));

        return toResponse(repository.save(product));
    }

    public void delete(Long id) {

        if (!repository.existsById(id)) {
            throw new IllegalArgumentException(
                "Product not found: " + id
            );
        }

        repository.deleteById(id);
    }

    private Category findCategory(Long categoryId) {

        return categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Category not found: " + categoryId
                    )
                );
    }

    private ProductResponse toResponse(Product product) {

        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getPrice(),
            product.getQuantity(),
            product.getCategory().getId(),
            product.getCategory().getName(),
            product.getCreatedAt(),
            product.getUpdatedAt()
        );
    }
}
