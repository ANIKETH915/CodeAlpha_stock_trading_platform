package com.tradeflow.repository;

import com.tradeflow.entity.StockQuote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockQuoteRepository extends JpaRepository<StockQuote, String> {
    List<StockQuote> findAllByOrderBySymbolAsc();
}
