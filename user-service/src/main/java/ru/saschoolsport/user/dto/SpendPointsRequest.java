package ru.saschoolsport.user.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SpendPointsRequest {

    @NotNull(message = "maxPoints is required")
    @Min(value = 0, message = "maxPoints must be non-negative")
    private Integer maxPoints;

    @NotNull(message = "orderId is required")
    private UUID orderId;
}
