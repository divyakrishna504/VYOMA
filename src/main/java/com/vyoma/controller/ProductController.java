package com.vyoma.controller;

import com.vyoma.service.CategoryService;
import com.vyoma.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/products")
    public String listProducts(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            Model model) {
        if (category != null && !category.isBlank()) {
            model.addAttribute("products", productService.getProductsByCategory(category));
        } else if (query != null && !query.isBlank()) {
            model.addAttribute("products", productService.searchProducts(query.trim()));
        } else {
            model.addAttribute("products", productService.getAllProducts());
        }

        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("query", query == null ? "" : query);
        model.addAttribute("selectedCategory", category == null ? "" : category);
        return "products";
    }

    @GetMapping("/products/{slug}")
    public String productDetails(@PathVariable String slug, Model model) {
        model.addAttribute("product", productService.getProductBySlug(slug));
        return "product-details";
    }
}
