package com.personalfinance.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CurrencyExchangeService {
    @Value("${currency.api.url}")
    private String apiUrl;

    @Value("${currency.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    // Simple in-memory cache: base -> (timestamp, response)
    private final Map<String, CachedRates> cache = new ConcurrentHashMap<>();

    private static class CachedRates {
        final Instant timestamp;
        final Map<String, Object> body;

        CachedRates(Instant t, Map<String, Object> b) {
            this.timestamp = t;
            this.body = b;
        }
    }

    // TTL for cached rates (seconds)
    private static final long CACHE_TTL = 60 * 30; // 30 minutes

    public Map<String, Object> getExchangeRates(String baseCurrency) {
        try {
            // Return cached if fresh
            CachedRates cached = cache.get(baseCurrency);
            if (cached != null && Instant.now().minusSeconds(CACHE_TTL).isBefore(cached.timestamp)) {
                return cached.body;
            }

            String url = String.format("%s/%s/latest/%s", apiUrl, apiKey, baseCurrency);
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                cache.put(baseCurrency, new CachedRates(Instant.now(), body));
                return body;
            }
            return Collections.emptyMap();
        } catch (RestClientException e) {
            // Log and return empty map on error
            System.err.println("Error fetching exchange rates: " + e.getMessage());
            return Collections.emptyMap();
        }
    }
}
