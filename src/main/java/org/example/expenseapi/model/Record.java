package org.example.expenseapi.model;

import java.math.BigDecimal;
import java.time.Instant;

public record Record(Long id, Long userId, Long categoryId, Instant createdAt, BigDecimal amount) {
}
