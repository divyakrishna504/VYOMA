package com.vyoma.dto;

import java.math.BigDecimal;

public record CartLine(
        ProductResponse product,
        int quantity,
        BigDecimal lineTotal
) {
}
