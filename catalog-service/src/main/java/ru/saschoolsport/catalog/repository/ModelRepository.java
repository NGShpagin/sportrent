package ru.saschoolsport.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.saschoolsport.catalog.entity.Model;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ModelRepository extends JpaRepository<Model, UUID> {

    @Query("""
            select model from Model model
            join fetch model.category
            where model.id in :ids
              and model.deletedAt is null
            """)
    List<Model> findActiveByIds(@Param("ids") Collection<UUID> ids);
}
