package ru.saschoolsport.catalog.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.saschoolsport.catalog.dto.GetPickupPointResponse;
import ru.saschoolsport.catalog.entity.PickupPoint;
import ru.saschoolsport.catalog.repository.PickupPointRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PickupPointService {

    private final PickupPointRepository pickupPointRepository;

    @Transactional(readOnly = true)
    public Page<PickupPoint> getPickupPoints(int page, int size, String sortBy, String sortDir) {
        if (page < 1) {
            throw new IllegalArgumentException("page must be >= 1 (1-indexed)");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("size must be between 1 and 100");
        }
        if (sortBy != null && !sortBy.isBlank() && !"name".equals(sortBy)) {
            throw new IllegalArgumentException("Invalid sort property: " + sortBy + ". Allowed: [name]");
        }
        Sort.Direction direction = Sort.Direction.fromOptionalString(sortDir)
                .orElseThrow(() -> new IllegalArgumentException("sort_dir must be 'asc' or 'desc'"));
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(direction, "name"));
        return pickupPointRepository.findAllByDeletedAtIsNull(pageable);
    }

    @Transactional(readOnly = true)
    public GetPickupPointResponse getActive(UUID id) {
        return pickupPointRepository.findByIdAndDeletedAtIsNull(id)
                .map(GetPickupPointResponse::fromEntity)
                .orElseThrow(() -> new EntityNotFoundException("Pickup point not found"));
    }
}
