package ru.saschoolsport.catalog.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.saschoolsport.catalog.entity.PickupPoint;

import java.util.Optional;
import java.util.UUID;

public interface PickupPointRepository extends JpaRepository<PickupPoint, UUID> {

    Page<PickupPoint> findAllByDeletedAtIsNull(Pageable pageable);

    Optional<PickupPoint> findByIdAndDeletedAtIsNull(UUID id);
}
