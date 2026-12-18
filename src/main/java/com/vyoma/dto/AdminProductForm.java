package com.vyoma.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class AdminProductForm {

    @NotBlank(message = "Product name is required.")
    @Size(max = 120, message = "Product name must be 120 characters or fewer.")
    private String name;

    @Size(max = 2000, message = "Description must be 2000 characters or fewer.")
    private String description;

    @NotNull(message = "Enter a price.")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero.")
    @Digits(integer = 10, fraction = 2, message = "Price can have at most 2 decimal places.")
    private BigDecimal price;

    @NotNull(message = "Enter the available stock.")
    @Min(value = 0, message = "Stock cannot be negative.")
    private Integer stockQuantity;

    @DecimalMin(value = "0.0", message = "Rating cannot be less than 0.")
    @DecimalMax(value = "5.0", message = "Rating cannot be greater than 5.")
    @Digits(integer = 1, fraction = 2, message = "Rating can have at most 2 decimal places.")
    private BigDecimal rating;

    @Size(max = 500, message = "Image URL must be 500 characters or fewer.")
    private String imageUrl;

    @NotNull(message = "Choose a category.")
    private Long categoryId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
