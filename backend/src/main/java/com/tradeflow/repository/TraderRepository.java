package com.tradeflow.repository;

import com.tradeflow.entity.Trader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface TraderRepository extends JpaRepository<Trader, UUID> {
    Optional<Trader> findByEmail(String email);

    @Modifying
    @Query(value = """
            INSERT INTO traders (id, display_name, email, password_hash)
            VALUES (:id, :displayName, :email, :passwordHash)
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(UUID id, String displayName, String email, String passwordHash);
}
