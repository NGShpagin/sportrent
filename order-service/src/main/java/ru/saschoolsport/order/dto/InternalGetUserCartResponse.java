package ru.saschoolsport.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InternalGetUserCartResponse {
    private UUID cartId;
    private LocalDate rentStartDate;
    private Integer rentDurationHours;
    private UUID pickupPointId;
    private List<Item> items;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private UUID modelId;
        private Integer quantity;
    }
}
