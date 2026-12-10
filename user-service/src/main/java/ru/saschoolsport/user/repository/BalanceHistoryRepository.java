package ru.saschoolsport.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.saschoolsport.user.entity.BalanceHistory;

import java.util.UUID;

public interface BalanceHistoryRepository extends JpaRepository<BalanceHistory, UUID> {
}
