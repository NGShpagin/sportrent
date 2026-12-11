package ru.saschoolsport.cart.dto;

import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserCartRequest {
    private LocalDate rentStartDate;
    @Positive(message = "rentDurationHours must be positive")
    private Integer rentDurationHours;

    private UUID pickupPointId;
}
