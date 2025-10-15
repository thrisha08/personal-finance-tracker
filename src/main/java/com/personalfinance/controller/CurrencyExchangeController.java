package com.personalfinance.controller;

import com.personalfinance.service.CurrencyExchangeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class CurrencyExchangeController {
    @Autowired
    private CurrencyExchangeService currencyExchangeService;

    @GetMapping("/api/exchange-rates")
    public Map<String, Object> getExchangeRates(@RequestParam(defaultValue = "USD") String base) {
        return currencyExchangeService.getExchangeRates(base);
    }
}
