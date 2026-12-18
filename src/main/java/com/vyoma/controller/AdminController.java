package com.vyoma.controller;

import com.vyoma.dto.AdminProductForm;
import com.vyoma.service.AdminProductService;
import com.vyoma.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {

    private final AdminProductService productService;
    private final CategoryService categoryService;

    public AdminController(AdminProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/admin")
    public String adminHome() {
        return "redirect:/admin/products";
    }

    @GetMapping("/admin/products")
    public String products(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "admin/products";
    }

    @GetMapping("/admin/products/new")
    public String newProduct(Model model) {
        model.addAttribute("productForm", new AdminProductForm());
        addCategories(model);
        model.addAttribute("pageTitle", "Add a product");
        model.addAttribute("formAction", "/admin/products");
        return "admin/product-form";
    }

    @PostMapping("/admin/products")
    public String createProduct(
            @Valid @ModelAttribute("productForm") AdminProductForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            addCategories(model);
            model.addAttribute("pageTitle", "Add a product");
            model.addAttribute("formAction", "/admin/products");
            return "admin/product-form";
        }
        productService.createProduct(form);
        redirectAttributes.addFlashAttribute("successMessage", "Product added to the catalog.");
        return "redirect:/admin/products";
    }

    @GetMapping("/admin/products/{id}/edit")
    public String editProduct(@PathVariable Long id, Model model) {
        model.addAttribute("productForm", productService.getProductForm(id));
        addCategories(model);
        model.addAttribute("pageTitle", "Edit product");
        model.addAttribute("formAction", "/admin/products/" + id);
        return "admin/product-form";
    }

    @PostMapping("/admin/products/{id}")
    public String updateProduct(
            @PathVariable Long id,
            @Valid @ModelAttribute("productForm") AdminProductForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            addCategories(model);
            model.addAttribute("pageTitle", "Edit product");
            model.addAttribute("formAction", "/admin/products/" + id);
            return "admin/product-form";
        }
        productService.updateProduct(id, form);
        redirectAttributes.addFlashAttribute("successMessage", "Product details updated.");
        return "redirect:/admin/products";
    }

    @PostMapping("/admin/products/{id}/deactivate")
    public String deactivateProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deactivateProduct(id);
        redirectAttributes.addFlashAttribute("successMessage", "Product removed from the storefront.");
        return "redirect:/admin/products";
    }

    private void addCategories(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
    }
}
