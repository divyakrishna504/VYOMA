package com.vyoma.controller;

import com.vyoma.dto.CheckoutForm;
import com.vyoma.dto.OrderConfirmation;
import com.vyoma.service.CartService;
import com.vyoma.service.OrderNotFoundException;
import com.vyoma.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class CheckoutController {

    private static final String CART_SESSION_KEY = "vyomaCart";

    private final CartService cartService;
    private final OrderService orderService;

    public CheckoutController(CartService cartService, OrderService orderService) {
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Map<Long, Integer> cart = getCart(session);
        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Add a product to your cart before checkout.");
            return "redirect:/cart";
        }

        model.addAttribute("checkoutForm", new CheckoutForm());
        model.addAttribute("cart", cartService.getCart(cart));
        return "checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(
            @Valid @ModelAttribute("checkoutForm") CheckoutForm form,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {
        Map<Long, Integer> cart = getCart(session);
        if (bindingResult.hasErrors()) {
            model.addAttribute("cart", cartService.getCart(cart));
            return "checkout";
        }
        if (cart.isEmpty()) {
            model.addAttribute("checkoutError", "Your cart is empty.");
            model.addAttribute("cart", cartService.getCart(cart));
            return "checkout";
        }

        try {
            OrderConfirmation order = orderService.placeOrder(cart, form);
            session.removeAttribute(CART_SESSION_KEY);
            return "redirect:/orders/" + order.orderNumber() + "/confirmation";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("checkoutError", exception.getMessage());
            model.addAttribute("cart", cartService.getCart(cart));
            return "checkout";
        }
    }

    @GetMapping("/orders/{orderNumber}/confirmation")
    public String confirmation(@PathVariable String orderNumber, Model model) {
        model.addAttribute("order", orderService.getConfirmation(orderNumber));
        return "order-confirmation";
    }

    private Map<Long, Integer> getCart(HttpSession session) {
        @SuppressWarnings("unchecked")
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }
}
