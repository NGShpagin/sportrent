package ru.saschoolsport.promocode.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.saschoolsport.promocode.entity.PromocodeUsed;
import ru.saschoolsport.promocode.entity.PromocodeUsedId;

import java.util.UUID;

public interface PromocodeUsedRepository extends JpaRepository<PromocodeUsed, PromocodeUsedId> {

    long countByPromocode_Id(UUID promocodeId);

    boolean existsByPromocode_IdAndUserId(UUID promocodeId, UUID userId);

    long deleteByPromocode_IdAndUserId(UUID promocodeId, UUID userId);
}
