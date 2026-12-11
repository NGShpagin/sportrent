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
public class UpdateUserCartResponse {
    private UUID cartId;
    private LocalDate rentStartDate;
    private Integer rentDurationHours;
    private List<CartItemDto> cartItemList;


    public static UpdateUserCartResponse fromEntity(Cart cart, List<CartItemDto> cartItemList) {
        return UpdateUserCartResponse.builder()
                .cartId(cart.getId())
                .rentStartDate(cart.getRentalStart())
                .rentDurationHours(cart.getRentDurationHours())
                .cartItemList(cartItemList)
                .build();
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CartItemDto {
        private UUID id;
        private String name;
        private Integer quantity;
        private Float price;
    }
}

