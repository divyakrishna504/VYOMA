package com.vyoma.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartView(
        List<CartLine> items,
        BigDecimal subtotal
) {
    public boolean isEmpty() {
        return items.isEmpty();
    }
}
