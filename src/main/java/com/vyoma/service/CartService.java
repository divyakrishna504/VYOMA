package com.vyoma.service;

import com.vyoma.dto.CartLine;
import com.vyoma.dto.CartView;
import com.vyoma.dto.ProductResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CartService {

    private final ProductService productService;

    public CartService(ProductService productService) {
        this.productService = productService;
    }

    public void addProduct(Map<Long, Integer> cart, Long productId, int quantity) {
        if (quantity < 1 || quantity > 99) {
            throw new IllegalArgumentException("Choose a quantity between 1 and 99.");
        }

        ProductResponse product = productService.getProductById(productId);
        int updatedQuantity = cart.getOrDefault(productId, 0) + quantity;
        if (updatedQuantity > product.stockQuantity()) {
            throw new IllegalArgumentException("Only " + product.stockQuantity() + " item(s) are available.");
        }
        cart.put(productId, updatedQuantity);
    }

    public void updateQuantity(Map<Long, Integer> cart, Long productId, int quantity) {
        if (quantity < 1 || quantity > 99) {
            throw new IllegalArgumentException("Choose a quantity between 1 and 99.");
        }
        if (!cart.containsKey(productId)) {
            throw new IllegalArgumentException("That product is not in your cart.");
        }

        ProductResponse product = productService.getProductById(productId);
        if (quantity > product.stockQuantity()) {
            throw new IllegalArgumentException("Only " + product.stockQuantity() + " item(s) are available.");
        }
        cart.put(productId, quantity);
    }

    public void removeProduct(Map<Long, Integer> cart, Long productId) {
        cart.remove(productId);
    }

    public CartView getCart(Map<Long, Integer> cart) {
        List<CartLine> lines = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            ProductResponse product = productService.getProductById(entry.getKey());
            BigDecimal lineTotal = product.price().multiply(BigDecimal.valueOf(entry.getValue()));
            lines.add(new CartLine(product, entry.getValue(), lineTotal));
            subtotal = subtotal.add(lineTotal);
        }

        return new CartView(List.copyOf(lines), subtotal);
    }
}
