package com.tradeflow.service;

import com.tradeflow.dto.StockQuoteResponse;
import com.tradeflow.repository.StockQuoteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class StockQuoteService {
    private final StockQuoteRepository repository;

    public StockQuoteService(StockQuoteRepository repository) {
        this.repository = repository;
    }

    public List<StockQuoteResponse> listQuotes() {
        return repository.findAllByOrderBySymbolAsc().stream()
                .map(StockQuoteResponse::from)
                .toList();
    }

    public StockQuoteResponse getQuote(String symbol) {
        String normalized = symbol.strip().toUpperCase(Locale.ROOT);
        return repository.findById(normalized)
                .map(StockQuoteResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stock not found"));
    }
}
