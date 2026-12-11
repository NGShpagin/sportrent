package ru.saschoolsport.user.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccruePointsRequest {

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.00", message = "amount must be non-negative")
    private BigDecimal amount;

    @NotNull(message = "orderId is required")
    private UUID orderId;
}
