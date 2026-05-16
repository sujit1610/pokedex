package com.pokedex.controller;

import com.pokedex.dto.PokemonDTOs.CacheStats;
import com.pokedex.service.CacheStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller exposing cache internals.
 *
 *  GET  /api/v1/cache/stats  → per-cache hit/miss/eviction metrics
 *  DELETE /api/v1/cache      → evict all caches (admin use)
 */
@RestController
@RequestMapping("/api/v1/cache")
@RequiredArgsConstructor
public class CacheController {

    private final CacheStatsService cacheStatsService;

    @GetMapping("/stats")
    public ResponseEntity<List<CacheStats>> stats() {
        return ResponseEntity.ok(cacheStatsService.getAllStats());
    }

    @DeleteMapping
    public ResponseEntity<Map<String, String>> evictAll() {
        cacheStatsService.evictAll();
        return ResponseEntity.ok(Map.of("message", "All caches cleared"));
    }
}
