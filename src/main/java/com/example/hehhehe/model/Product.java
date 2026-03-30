package com.example.hehhehe.model;

import java.math.BigDecimal;

public record Product(Long id, String name, BigDecimal price, String category, String imageUrl, String description) {
}
