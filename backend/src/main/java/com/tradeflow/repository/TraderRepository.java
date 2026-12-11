package com.tradeflow.repository;

import com.tradeflow.entity.Trader;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface TraderRepository extends JpaRepository<Trader, UUID> {
    Optional<Trader> findByEmail(String email);
    boolean existsByEmail(String email);
}
