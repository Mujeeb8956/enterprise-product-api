
package com.enterprise.product.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(

    @NotBlank(message = "Product name is required")
    @Size(max = 150)
    String name,

    @Size(max = 1000)
    String description,

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01")
    @Digits(integer = 10, fraction = 2)
    BigDecimal price,

    @NotNull(message = "Quantity is required")
    @Min(0)
    Integer quantity,

    @NotNull(message = "Category ID is required")
    Long categoryId


) {}
