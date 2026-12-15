
package com.enterprise.product.service;

import com.enterprise.product.dto.CategoryRequest;
import com.enterprise.product.dto.CategoryResponse;
import com.enterprise.product.entity.Category;
import com.enterprise.product.repository.CategoryRepository;
import com.enterprise.product.repository.ProductRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository repository;
    private final ProductRepository productRepository;

    public CategoryService(
            CategoryRepository repository,
            ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    public CategoryResponse create(CategoryRequest request) {

        if (repository.findByName(request.name()).isPresent()) {
            throw new IllegalArgumentException(
                "Category already exists: " + request.name()
            );
        }

        Category category = new Category();

        category.setName(request.name());
        category.setDescription(request.description());

        return toResponse(repository.save(category));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {

        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {

        Category category = repository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Category not found: " + id
                    )
                );

        return toResponse(category);
    }

    public CategoryResponse update(
            Long id,
            CategoryRequest request) {

        Category category = repository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Category not found: " + id
                    )
                );

        repository.findByName(request.name())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException(
                        "Category name already exists"
                    );
                });

        category.setName(request.name());
        category.setDescription(request.description());

        return toResponse(repository.save(category));
    }

    public void delete(Long id) {

        Category category = repository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Category not found: " + id
                    )
                );

        if (productRepository.existsByCategory_Id(id)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cannot delete category because products are associated with it"
            );
        }

        repository.delete(category);
    }

    private CategoryResponse toResponse(Category category) {

        return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getDescription()
        );
    }
}
