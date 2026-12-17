package com.tradeflow.repository;

import com.tradeflow.entity.Holding;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HoldingRepository extends JpaRepository<Holding, UUID> {
    Optional<Holding> findByTraderIdAndSymbol(UUID traderId, String symbol);
    List<Holding> findAllByTraderIdOrderBySymbolAsc(UUID traderId);
}
