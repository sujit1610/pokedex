package com.pokedex.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.pokedex.dto.PokemonDTOs.CacheStats;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CacheStatsService {

    private final CacheManager cacheManager;

    public List<CacheStats> getAllStats() {
        return cacheManager.getCacheNames().stream()
                .map(name -> cacheManager.getCache(name))
                .filter(Objects::nonNull)
                .filter(c -> c instanceof CaffeineCache)
                .map(c -> (CaffeineCache) c)
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public void evictAll() {
        cacheManager.getCacheNames().forEach(name -> {
            var cache = cacheManager.getCache(name);
            if (cache != null) cache.clear();
        });
    }

    private CacheStats toDto(CaffeineCache spring) {
        Cache<Object, Object> native_ = spring.getNativeCache();
        var stats = native_.stats();
        return CacheStats.builder()
                .cacheName(spring.getName())
                .hitCount(stats.hitCount())
                .missCount(stats.missCount())
                .evictionCount(stats.evictionCount())
                .size(native_.estimatedSize())
                .hitRate(Math.round(stats.hitRate() * 10000.0) / 100.0)
                .build();
    }
}
