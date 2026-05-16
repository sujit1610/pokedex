package com.pokedex.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Cache configuration using Caffeine (high-performance LRU cache).
 *
 * Design decisions:
 * - Separate caches per entity type with independently tuned TTL and size limits
 * - pokemon-detail: 500 entries, 10 min TTL (Pokémon base data rarely changes)
 * - pokemon-species: 500 entries, 10 min TTL (flavor text, evolution chain refs)
 * - pokemon-list: 50 entries, 30 min TTL (list pages are heavy; change rarely)
 * - evolution-chain: 300 entries, 30 min TTL (chains are deeply reused)
 * - ability-detail: 300 entries, 30 min TTL (abilities are shared across many Pokémon)
 */
@Configuration
public class CacheConfig {

    public static final String CACHE_POKEMON       = "pokemon-detail";
    public static final String CACHE_SPECIES       = "pokemon-species";
    public static final String CACHE_LIST          = "pokemon-list";
    public static final String CACHE_EVOLUTION     = "evolution-chain";
    public static final String CACHE_ABILITY       = "ability-detail";

    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager manager = new SimpleCacheManager();
        manager.setCaches(List.of(
                buildCache(CACHE_POKEMON,   500, 10, TimeUnit.MINUTES),
                buildCache(CACHE_SPECIES,   500, 10, TimeUnit.MINUTES),
                buildCache(CACHE_LIST,       50, 30, TimeUnit.MINUTES),
                buildCache(CACHE_EVOLUTION, 300, 30, TimeUnit.MINUTES),
                buildCache(CACHE_ABILITY,   300, 30, TimeUnit.MINUTES)
        ));
        return manager;
    }

    private CaffeineCache buildCache(String name, int maxSize, long duration, TimeUnit unit) {
        return new CaffeineCache(name,
                Caffeine.newBuilder()
                        .maximumSize(maxSize)
                        .expireAfterWrite(duration, unit)
                        .recordStats()          // enables cache hit/miss metrics
                        .build());
    }
}
