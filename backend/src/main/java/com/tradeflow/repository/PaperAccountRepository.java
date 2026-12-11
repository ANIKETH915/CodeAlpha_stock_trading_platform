package com.tradeflow.repository;

import com.tradeflow.entity.PaperAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface PaperAccountRepository extends JpaRepository<PaperAccount, UUID> {}
