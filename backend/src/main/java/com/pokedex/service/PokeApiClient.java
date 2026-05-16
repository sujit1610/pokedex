package com.pokedex.service;

import com.pokedex.config.CacheConfig;
import com.pokedex.config.WebClientConfig;
import com.pokedex.exception.Exceptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Raw PokeAPI client.
 *
 * Each method is annotated with @Cacheable so Spring intercepts the call and
 * returns a cached value when available. Cache names and settings are defined
 * in {@link CacheConfig}.
 *
 * All upstream calls are synchronous (block()) because we want simple REST
 * semantics from the controllers. If throughput demands async, the methods can
 * be converted to return Mono<Map> without changing the cache layer.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PokeApiClient {

    private final WebClient pokeApiWebClient;
    private final WebClientConfig webClientConfig;

    // ─── Pokemon ─────────────────────────────────────────────────────────────

    @Cacheable(value = CacheConfig.CACHE_POKEMON, key = "#nameOrId.toLowerCase()")
    public Map<String, Object> fetchPokemon(String nameOrId) {
        log.debug("Cache MISS — fetching pokemon: {}", nameOrId);
        return get("/pokemon/" + nameOrId.toLowerCase(), nameOrId);
    }

    // ─── Species ─────────────────────────────────────────────────────────────

    @Cacheable(value = CacheConfig.CACHE_SPECIES, key = "#nameOrId.toLowerCase()")
    public Map<String, Object> fetchSpecies(String nameOrId) {
        log.debug("Cache MISS — fetching species: {}", nameOrId);
        return get("/pokemon-species/" + nameOrId.toLowerCase(), nameOrId);
    }

    // ─── Evolution chain ─────────────────────────────────────────────────────

    @Cacheable(value = CacheConfig.CACHE_EVOLUTION, key = "#chainId")
    public Map<String, Object> fetchEvolutionChain(String chainId) {
        log.debug("Cache MISS — fetching evolution chain: {}", chainId);
        return get("/evolution-chain/" + chainId, chainId);
    }

    // ─── Ability ─────────────────────────────────────────────────────────────

    @Cacheable(value = CacheConfig.CACHE_ABILITY, key = "#abilityName.toLowerCase()")
    public Map<String, Object> fetchAbility(String abilityName) {
        log.debug("Cache MISS — fetching ability: {}", abilityName);
        return get("/ability/" + abilityName.toLowerCase(), abilityName);
    }

    // ─── List ────────────────────────────────────────────────────────────────

    @Cacheable(value = CacheConfig.CACHE_LIST, key = "'list-' + #limit + '-' + #offset")
    public Map<String, Object> fetchPokemonList(int limit, int offset) {
        log.debug("Cache MISS — fetching list limit={} offset={}", limit, offset);
        return get("/pokemon?limit=" + limit + "&offset=" + offset, "list");
    }

    // ─── Type (not cached separately; type data is extracted from pokemon) ───

    public Map<String, Object> fetchType(String typeName) {
        return get("/type/" + typeName.toLowerCase(), typeName);
    }

    // ─── Internal HTTP helper ─────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private Map<String, Object> get(String path, String identifier) {
        try {
            return pokeApiWebClient.get()
                    .uri(path)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .timeout(webClientConfig.requestTimeout())
                    .onErrorResume(WebClientResponseException.class, ex -> {
                        if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                            return Mono.error(new Exceptions.PokemonNotFoundException(identifier));
                        }
                        return Mono.error(new Exceptions.PokeApiException(
                                ex.getMessage(), ex.getStatusCode().value()));
                    })
                    .block();
        } catch (Exceptions.PokemonNotFoundException | Exceptions.PokeApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to fetch from PokeAPI path={}: {}", path, e.getMessage());
            throw new Exceptions.PokeApiException("Request failed: " + e.getMessage(), 502);
        }
    }
}
