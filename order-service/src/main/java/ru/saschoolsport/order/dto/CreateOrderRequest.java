package ru.saschoolsport.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {
    private UUID cartId;

    @NotNull(message = "customer is required")
    @Valid
    private Customer customer;

    private String promocode;
    private Boolean useBonus;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Customer {
        @NotBlank(message = "customer name is required")
        @Size(max = 100, message = "customer name must be at most 100 characters")
        private String name;

        @NotBlank(message = "customer phone is required")
        @Size(max = 20, message = "customer phone must be at most 20 characters")
        private String phone;
    }
}
