package com.tradeflow.repository;

import com.tradeflow.entity.PaperAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;

public interface PaperAccountRepository extends JpaRepository<PaperAccount, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from PaperAccount a where a.traderId = :id")
    Optional<PaperAccount> findLockedByTraderId(@Param("id") UUID id);
}
