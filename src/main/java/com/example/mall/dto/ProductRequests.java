package com.example.mall.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public final class ProductRequests {
    private ProductRequests() { }
    public record Query(String keyword, Long categoryId, String brand, BigDecimal minPrice, BigDecimal maxPrice, String sort, long page, long size) { }
    public record Save(@NotBlank String name, @NotNull Long categoryId, String brand, String description, String mainImage, @NotNull @DecimalMin("0.01") BigDecimal price, @NotNull @Min(0) Integer stock) { }
}
