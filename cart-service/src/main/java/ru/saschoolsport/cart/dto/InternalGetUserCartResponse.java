package ru.saschoolsport.cart.dto;

import lombok.*;
import ru.saschoolsport.cart.entity.Cart;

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

    public static InternalGetUserCartResponse fromEntity(Cart cart, List<Item> items) {
        return InternalGetUserCartResponse.builder()
                .cartId(cart.getId())
                .rentStartDate(cart.getRentalStart())
                .rentDurationHours(cart.getRentDurationHours())
                .pickupPointId(cart.getPickupPointId())
                .items(items)
                .build();
    }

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

