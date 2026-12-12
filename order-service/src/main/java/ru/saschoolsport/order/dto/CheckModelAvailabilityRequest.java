package ru.saschoolsport.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CheckModelAvailabilityRequest {
    private List<UUID> modelIds;
    private UUID pickupPointId;
}
