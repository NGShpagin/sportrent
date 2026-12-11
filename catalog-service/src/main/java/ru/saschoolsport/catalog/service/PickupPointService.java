package ru.saschoolsport.catalog.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.saschoolsport.catalog.dto.GetPickupPointResponse;
import ru.saschoolsport.catalog.repository.PickupPointRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PickupPointService {

    private final PickupPointRepository pickupPointRepository;

    @Transactional(readOnly = true)
    public GetPickupPointResponse getActive(UUID id) {
        return pickupPointRepository.findByIdAndDeletedAtIsNull(id)
                .map(GetPickupPointResponse::fromEntity)
                .orElseThrow(() -> new EntityNotFoundException("Pickup point not found"));
    }
}
