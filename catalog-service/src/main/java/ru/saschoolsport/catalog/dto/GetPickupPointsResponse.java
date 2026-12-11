package ru.saschoolsport.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;
import ru.saschoolsport.catalog.entity.PickupPoint;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetPickupPointsResponse {

    private List<PickupPointDto> data;
    private Pagination pagination;

    public static GetPickupPointsResponse from(Page<PickupPoint> page) {
        return GetPickupPointsResponse.builder()
                .data(page.getContent().stream().map(PickupPointDto::fromEntity).toList())
                .pagination(Pagination.from(page))
                .build();
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PickupPointDto {
        private UUID id;
        private String name;
        private String address;
        private String description;
        private String metroStation;
        private LocalTime openTime;
        private LocalTime closeTime;

        private static PickupPointDto fromEntity(PickupPoint pickupPoint) {
            return PickupPointDto.builder()
                    .id(pickupPoint.getId())
                    .name(pickupPoint.getName())
                    .address(pickupPoint.getAddress())
                    .description(pickupPoint.getDescription())
                    .metroStation(pickupPoint.getMetroStation())
                    .openTime(pickupPoint.getOpenTime())
                    .closeTime(pickupPoint.getCloseTime())
                    .build();
        }
    }
}
