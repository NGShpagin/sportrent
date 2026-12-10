package ru.saschoolsport.user.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RestorePointsRequest {

    @NotNull(message = "points is required")
    @Positive(message = "points must be positive")
    private Integer points;

    @NotNull(message = "orderId is required")
    private UUID orderId;
}
