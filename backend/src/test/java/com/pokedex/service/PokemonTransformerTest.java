package com.pokedex.service;

import com.pokedex.dto.PokemonDTOs.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.*;

class PokemonTransformerTest {

    private PokemonTransformer transformer;

    @BeforeEach
    void setUp() { transformer = new PokemonTransformer(); }

    @Test
    void toSummary_extractsFieldsCorrectly() {
        Map<String, Object> raw = samplePokemon();
        PokemonSummary summary = transformer.toSummary(raw);

        assertThat(summary.getId()).isEqualTo(25);
        assertThat(summary.getName()).isEqualTo("pikachu");
        assertThat(summary.getSpriteUrl()).contains("25.png");
        assertThat(summary.getTypes()).containsExactly("electric");
    }

    @Test
    void extractTypeNames_handlesEmptyTypes() {
        Map<String, Object> raw = new HashMap<>();
        raw.put("types", List.of());
        assertThat(transformer.extractTypeNames(raw)).isEmpty();
    }

    @Test
    void extractFlavorTexts_deduplicatesAndFiltersEnglish() {
        Map<String, Object> species = buildSpecies(
                "Pika pika.", "en",
                "Pika pika.",  "en",   // duplicate
                "Japanese text.", "ja"  // non-english
        );
        List<String> texts = transformer.extractFlavorTexts(species);
        assertThat(texts).hasSize(1);
        assertThat(texts.get(0)).contains("Pika pika");
    }

    @Test
    void flattenEvolutionChain_producesLinearChain() {
        Map<String, Object> chainData = buildLinearChain(
                "pichu", 1,
                "pikachu", 25,
                "raichu", 26
        );
        List<EvolutionStage> stages = transformer.flattenEvolutionChain(chainData);
        assertThat(stages).hasSize(3);
        assertThat(stages.get(0).getName()).isEqualTo("pichu");
        assertThat(stages.get(1).getName()).isEqualTo("pikachu");
        assertThat(stages.get(2).getName()).isEqualTo("raichu");
    }

    @Test
    void extractAbilityDescription_picksEnglishEntry() {
        Map<String, Object> ability = new HashMap<>();
        ability.put("name", "static");
        ability.put("flavor_text_entries", List.of(
                makeTextEntry("Statik!", "de"),
                makeTextEntry("May cause paralysis.", "en")
        ));
        AbilitySummary summary = transformer.extractAbilityDescription(ability);
        assertThat(summary.getDescription()).isEqualTo("May cause paralysis.");
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private Map<String, Object> samplePokemon() {
        Map<String, Object> raw = new HashMap<>();
        raw.put("id", 25);
        raw.put("name", "pikachu");
        raw.put("height", 4);
        raw.put("weight", 60);
        raw.put("base_experience", 112);
        raw.put("sprites", Map.of("front_default", "https://example.com/25.png",
                                  "front_shiny", "https://example.com/25s.png"));
        raw.put("types", List.of(Map.of("type", Map.of("name", "electric"))));
        raw.put("stats", List.of());
        raw.put("abilities", List.of());
        raw.put("moves", List.of());
        return raw;
    }

    private Map<String, Object> buildSpecies(String... textAndLang) {
        List<Map<String, Object>> entries = new ArrayList<>();
        for (int i = 0; i < textAndLang.length - 1; i += 2) {
            entries.add(makeTextEntry(textAndLang[i], textAndLang[i + 1]));
        }
        Map<String, Object> species = new HashMap<>();
        species.put("flavor_text_entries", entries);
        return species;
    }

    private Map<String, Object> makeTextEntry(String text, String lang) {
        return Map.of("flavor_text", text, "language", Map.of("name", lang));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> buildLinearChain(Object... nameIdPairs) {
        // Build: pichu -> pikachu -> raichu
        Map<String, Object> raichu = chainNode((String) nameIdPairs[4], (int) nameIdPairs[5], List.of());
        Map<String, Object> pikachu = chainNode((String) nameIdPairs[2], (int) nameIdPairs[3], List.of(raichu));
        Map<String, Object> pichu = chainNode((String) nameIdPairs[0], (int) nameIdPairs[1], List.of(pikachu));
        return Map.of("chain", pichu);
    }

    private Map<String, Object> chainNode(String name, int id, List<Map<String, Object>> evolvesTo) {
        Map<String, Object> node = new HashMap<>();
        node.put("species", Map.of("name", name, "url", "https://pokeapi.co/api/v2/pokemon-species/" + id + "/"));
        node.put("evolution_details", List.of());
        node.put("evolves_to", evolvesTo);
        return node;
    }
}
