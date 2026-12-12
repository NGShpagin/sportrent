package ru.saschoolsport.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.saschoolsport.catalog.entity.ModelPickupPoint;
import ru.saschoolsport.catalog.entity.ModelPickupPointId;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ModelPickupPointRepository extends JpaRepository<ModelPickupPoint, ModelPickupPointId> {

    @Query("""
            select link from ModelPickupPoint link
            join fetch link.model
            where link.model.id in :modelIds
              and link.pickupPoint.id = :pickupPointId
            """)
    List<ModelPickupPoint> findByModelIdsAndPickupPointId(
            @Param("modelIds") Collection<UUID> modelIds,
            @Param("pickupPointId") UUID pickupPointId);
}
