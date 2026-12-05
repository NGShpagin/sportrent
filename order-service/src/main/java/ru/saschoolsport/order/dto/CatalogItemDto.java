package ru.saschoolsport.order.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CatalogItemDto {

    @JsonProperty("item_name")
    private String itemName;

    @JsonProperty("price_per_hour")
    private BigDecimal pricePerHour;
}

