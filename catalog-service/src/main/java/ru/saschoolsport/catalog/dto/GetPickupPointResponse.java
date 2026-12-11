package ru.saschoolsport.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.saschoolsport.catalog.entity.PickupPoint;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GetPickupPointResponse {
    private UUID id;
    private String name;

    public static GetPickupPointResponse fromEntity(PickupPoint pickupPoint) {
        return new GetPickupPointResponse(pickupPoint.getId(), pickupPoint.getName());
    }
}
