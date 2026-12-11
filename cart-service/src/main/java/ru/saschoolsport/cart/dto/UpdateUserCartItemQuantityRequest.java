package ru.saschoolsport.cart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserCartItemQuantityRequest {
    @NotNull(message = "totalQuantity is required")
    @Positive(message = "totalQuantity must be positive")
    private Integer totalQuantity;
}
