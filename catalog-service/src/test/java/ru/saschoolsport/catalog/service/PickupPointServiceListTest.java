package ru.saschoolsport.catalog.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import ru.saschoolsport.catalog.dto.GetPickupPointsResponse;
import ru.saschoolsport.catalog.entity.PickupPoint;
import ru.saschoolsport.catalog.repository.PickupPointRepository;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PickupPointServiceListTest {

    private static final UUID POINT_ID = UUID.fromString("20000000-0000-4000-8000-000000000001");

    @Mock PickupPointRepository pickupPointRepository;
    @InjectMocks PickupPointService service;

    @Test
    void getPickupPoints_returnsActivePointsForTheClient() {
        PickupPoint point = new PickupPoint();
        point.setId(POINT_ID);
        point.setName("Школа №57");
        point.setAddress("Москва, ул. Хамовнический Вал, 26");
        point.setDescription("Выдача инвентаря в холле первого этажа");
        point.setMetroStation("Спортивная");
        point.setOpenTime(LocalTime.of(9, 0));
        point.setCloseTime(LocalTime.of(20, 0));
        when(pickupPointRepository.findAllByDeletedAtIsNull(any()))
                .thenReturn(new PageImpl<>(List.of(point), PageRequest.of(0, 10), 1));

        GetPickupPointsResponse response = GetPickupPointsResponse.from(
                service.getPickupPoints(1, 10, "name", "asc"));

        assertThat(response.getData()).hasSize(1);
        GetPickupPointsResponse.PickupPointDto dto = response.getData().get(0);
        assertThat(dto.getId()).isEqualTo(POINT_ID);
        assertThat(dto.getName()).isEqualTo("Школа №57");
        assertThat(dto.getAddress()).isEqualTo("Москва, ул. Хамовнический Вал, 26");
        assertThat(dto.getMetroStation()).isEqualTo("Спортивная");
        assertThat(dto.getOpenTime()).isEqualTo(LocalTime.of(9, 0));
        assertThat(dto.getCloseTime()).isEqualTo(LocalTime.of(20, 0));
        assertThat(response.getPagination().getTotalElements()).isEqualTo(1);
    }
}
