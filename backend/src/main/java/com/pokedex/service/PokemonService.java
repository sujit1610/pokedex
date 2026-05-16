package com.pokedex.service;

import com.pokedex.dto.PokemonDTOs.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Orchestrates PokeAPI calls and data transformation.
 *
 * This is the primary service layer — controllers call this, not PokeApiClient directly.
 * Business logic (e.g., fetching evolution chains, enriching ability descriptions) lives here.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PokemonService {

    private final PokeApiClient client;
    private final PokemonTransformer transformer;

    // ─── Search / detail ─────────────────────────────────────────────────────

    public PokemonDetail getPokemonDetail(String nameOrId) {
        // 1. Fetch base Pokémon data
        Map<String, Object> pokemon = client.fetchPokemon(nameOrId);

        // 2. Fetch species for flavor text, evolution chain URL, etc.
        Map<String, Object> species = fetchSpeciesSafely(nameOrId);

        // 3. Fetch evolution chain
        List<EvolutionStage> evolutionChain = fetchEvolutionChain(species);

        // 4. Enrich abilities with descriptions
        Map<String, AbilitySummary> abilityMap = fetchAbilityDescriptions(pokemon);

        return transformer.toDetail(pokemon, species, evolutionChain, abilityMap);
    }

    // ─── List / search ───────────────────────────────────────────────────────

    public PokemonListResponse getPokemonList(int limit, int offset) {
        validatePagination(limit, offset);

        Map<String, Object> raw = client.fetchPokemonList(limit, offset);
        int total = raw.get("count") instanceof Number n ? n.intValue() : 0;

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> results = (List<Map<String, Object>>) raw.getOrDefault("results", List.of());

        // Enrich summaries with IDs extracted from the resource URL
        List<PokemonSummary> summaries = results.stream()
                .map(this::enrichSummaryFromUrl)
                .collect(Collectors.toList());

        return PokemonListResponse.builder()
                .total(total)
                .limit(limit)
                .offset(offset)
                .results(summaries)
                .build();
    }

    /**
     * Searches Pokémon by name prefix from the master list.
     * PokeAPI doesn't support server-side search, so we fetch the full list and filter.
     */
    public PokemonListResponse searchByName(String query, int limit) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search query must not be blank");
        }
        String q = query.toLowerCase().trim();

        // Fetch up to 1302 (all current Pokémon) for name filtering
        Map<String, Object> raw = client.fetchPokemonList(1302, 0);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> all = (List<Map<String, Object>>) raw.getOrDefault("results", List.of());

        List<PokemonSummary> matched = all.stream()
                .filter(r -> r.get("name") != null && r.get("name").toString().contains(q))
                .limit(limit)
                .map(this::enrichSummaryFromUrl)
                .collect(Collectors.toList());

        return PokemonListResponse.builder()
                .total(matched.size())
                .limit(limit)
                .offset(0)
                .results(matched)
                .build();
    }

    // ─── Internal helpers ─────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchSpeciesSafely(String nameOrId) {
        try {
            return client.fetchSpecies(nameOrId);
        } catch (Exception e) {
            log.warn("Could not fetch species for {}: {}", nameOrId, e.getMessage());
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private List<EvolutionStage> fetchEvolutionChain(Map<String, Object> species) {
        if (species == null) return List.of();
        try {
            Object chainRef = species.get("evolution_chain");
            if (!(chainRef instanceof Map)) return List.of();
            String url = ((Map<String, Object>) chainRef).get("url").toString();
            String chainId = extractIdFromUrl(url);
            Map<String, Object> chainData = client.fetchEvolutionChain(chainId);
            return transformer.flattenEvolutionChain(chainData);
        } catch (Exception e) {
            log.warn("Could not fetch evolution chain: {}", e.getMessage());
            return List.of();
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, AbilitySummary> fetchAbilityDescriptions(Map<String, Object> pokemon) {
        List<Map<String, Object>> abilities = (List<Map<String, Object>>) pokemon.getOrDefault("abilities", List.of());
        Map<String, AbilitySummary> result = new HashMap<>();
        for (Map<String, Object> a : abilities) {
            Object abilityObj = a.get("ability");
            if (!(abilityObj instanceof Map)) continue;
            String name = ((Map<String, Object>) abilityObj).get("name").toString();
            try {
                Map<String, Object> abilityData = client.fetchAbility(name);
                result.put(name, transformer.extractAbilityDescription(abilityData));
            } catch (Exception e) {
                log.warn("Could not fetch ability {}: {}", name, e.getMessage());
            }
        }
        return result;
    }

    private PokemonSummary enrichSummaryFromUrl(Map<String, Object> rawEntry) {
        String name = rawEntry.get("name") != null ? rawEntry.get("name").toString() : "";
        String url  = rawEntry.get("url")  != null ? rawEntry.get("url").toString()  : "";
        int id = extractIdFromUrlInt(url);
        return PokemonSummary.builder()
                .id(id)
                .name(name)
                .url(url)
                .spriteUrl("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/%d.png".formatted(id))
                .build();
    }

    private String extractIdFromUrl(String url) {
        String trimmed = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        String[] parts = trimmed.split("/");
        return parts[parts.length - 1];
    }

    private int extractIdFromUrlInt(String url) {
        try { return Integer.parseInt(extractIdFromUrl(url)); }
        catch (NumberFormatException e) { return 0; }
    }

    private void validatePagination(int limit, int offset) {
        if (limit < 1 || limit > 100) throw new IllegalArgumentException("limit must be between 1 and 100");
        if (offset < 0) throw new IllegalArgumentException("offset must be >= 0");
    }
}
