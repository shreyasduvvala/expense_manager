package com.expensemanager.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecurringTransactionDTO {
    private Long id;

    @NotBlank
    private String description;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;

    @NotBlank
    private String category;

    @NotBlank
    @Pattern(regexp = "income|expense")
    private String type;

    @NotBlank
    @Pattern(regexp = "daily|weekly|monthly|yearly")
    private String frequency;

    private String paymentMethod;

    @NotNull
    private LocalDate nextDueDate;

    private boolean active;
}
