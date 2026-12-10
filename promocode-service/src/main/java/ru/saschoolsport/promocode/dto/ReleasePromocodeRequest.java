package ru.saschoolsport.promocode.dto;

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
public class ReleasePromocodeRequest {

    @NotNull(message = "promocodeId is required")
    private UUID promocodeId;

    @NotNull(message = "userId is required")
    private UUID userId;
}
