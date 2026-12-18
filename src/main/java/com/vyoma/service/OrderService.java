package com.vyoma.service;

import com.vyoma.dto.CheckoutForm;
import com.vyoma.dto.OrderConfirmation;
import com.vyoma.entity.CustomerOrder;
import com.vyoma.entity.OrderItem;
import com.vyoma.entity.Product;
import com.vyoma.repository.CustomerOrderRepository;
import com.vyoma.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {

    private final CustomerOrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(CustomerOrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderConfirmation placeOrder(Map<Long, Integer> cart, CheckoutForm form) {
        if (cart.isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty.");
        }

        CustomerOrder order = new CustomerOrder(
                "VYO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                null,
                form.getCustomerName().trim(),
                form.getCustomerEmail().trim(),
                form.getPhoneNumber().trim(),
                form.getDeliveryAddress().trim(),
                BigDecimal.ZERO
        );

        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Product product = productRepository.findById(entry.getKey())
                    .filter(Product::isActive)
                    .orElseThrow(() -> new ProductNotFoundException(
                            "A product in your cart is no longer available."));

            int quantity = entry.getValue();
            if (quantity < 1 || quantity > product.getStockQuantity()) {
                throw new IllegalArgumentException(
                        product.getName() + " has only " + product.getStockQuantity() + " item(s) available.");
            }

            BigDecimal unitPrice = product.getPrice();
            total = total.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
            order.addItem(new OrderItem(product, product.getName(), unitPrice, quantity));
            product.setStockQuantity(product.getStockQuantity() - quantity);
        }

        order.setTotalAmount(total);
        CustomerOrder savedOrder = orderRepository.save(order);
        return toConfirmation(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderConfirmation getConfirmation(String orderNumber) {
        CustomerOrder order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderNumber));
        return toConfirmation(order);
    }

    private OrderConfirmation toConfirmation(CustomerOrder order) {
        List<OrderConfirmation.OrderLine> lines = order.getItems().stream()
                .map(item -> new OrderConfirmation.OrderLine(
                        item.getProductName(),
                        item.getUnitPrice(),
                        item.getQuantity(),
                        item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))))
                .toList();

        return new OrderConfirmation(
                order.getOrderNumber(),
                order.getCustomerName(),
                order.getCustomerEmail(),
                order.getDeliveryAddress(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                lines
        );
    }
}
