package com.pokedex.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * All DTO (Data Transfer Object) classes for the Pokédex API.
 * Kept in one file for readability; split into sub-packages if the project grows.
 */
public class PokemonDTOs {

    // ─── Top-level search / list response ────────────────────────────────────

    @Data @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class PokemonSummary {
        private int id;
        private String name;
        private String url;
        private String spriteUrl;
        private List<String> types;
    }

    @Data @Builder
    public static class PokemonListResponse {
        private int total;
        private int limit;
        private int offset;
        private List<PokemonSummary> results;
    }

    // ─── Full detail response ────────────────────────────────────────────────

    @Data @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class PokemonDetail {
        private int id;
        private String name;
        private int height;          // in decimetres
        private int weight;          // in hectograms
        private int baseExperience;
        private String spriteUrl;
        private String spriteShinyUrl;
        private String artworkUrl;
        private List<String> types;
        private List<StatDTO> stats;
        private List<AbilitySummary> abilities;
        private List<MoveDTO> moves;
        private List<String> flavorTexts;
        private String genus;
        private String shape;
        private String color;
        private int captureRate;
        private int baseHappiness;
        private boolean isLegendary;
        private boolean isMythical;
        private List<EvolutionStage> evolutionChain;
        private List<TypeEffectiveness> typeEffectiveness;
    }

    @Data @Builder
    public static class StatDTO {
        private String name;
        private int baseStat;
        private int effort;
    }

    @Data @Builder
    public static class AbilitySummary {
        private String name;
        private boolean isHidden;
        private String description;
    }

    @Data @Builder
    public static class MoveDTO {
        private String name;
        private String learnMethod;
        private Integer levelLearned;
    }

    @Data @Builder
    public static class EvolutionStage {
        private int id;
        private String name;
        private String spriteUrl;
        private String trigger;
        private Integer minLevel;
        private String item;
    }

    @Data @Builder
    public static class TypeEffectiveness {
        private String type;
        private double multiplier;
    }

    // ─── Cache stats response ────────────────────────────────────────────────

    @Data @Builder
    public static class CacheStats {
        private String cacheName;
        private long hitCount;
        private long missCount;
        private long evictionCount;
        private long size;
        private double hitRate;
    }

    // ─── Error response ──────────────────────────────────────────────────────

    @Data @Builder
    public static class ApiError {
        private int status;
        private String error;
        private String message;
        private String path;
        private String timestamp;
    }
}
