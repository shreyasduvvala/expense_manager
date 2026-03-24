package com.expensemanager.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BudgetDTO {
    private Long id;

    @NotBlank(message = "Category is required")
    private String category;

    @NotNull(message = "Monthly limit is required")
    @DecimalMin(value = "0.01", message = "Limit must be positive")
    private BigDecimal monthlyLimit;

    // calculated fields
    private BigDecimal spent;
    private BigDecimal remaining;
    private double percentageUsed;
    private String status; // "safe", "warning", "danger"
}
