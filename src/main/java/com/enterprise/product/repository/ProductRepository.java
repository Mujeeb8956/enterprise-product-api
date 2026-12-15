
package com.enterprise.product.repository;

import com.enterprise.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository
        extends JpaRepository<Product, Long> {
boolean existsByCategory_Id(Long categoryId);           

}
