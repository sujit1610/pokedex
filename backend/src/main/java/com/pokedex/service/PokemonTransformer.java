package com.pokedex.service;

import com.pokedex.dto.PokemonDTOs.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Transforms raw PokeAPI response maps into typed DTOs.
 *
 * The PokeAPI returns deeply nested JSON. This class isolates all of that
 * structural knowledge so the rest of the codebase works with plain Java objects.
 */
@Slf4j
@Component
public class PokemonTransformer {

    private static final String OFFICIAL_ARTWORK =
            "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/%d.png";

    // ─── Summary (for list endpoint) ─────────────────────────────────────────

    public PokemonSummary toSummary(Map<String, Object> raw) {
        int id = extractId(raw);
        return PokemonSummary.builder()
                .id(id)
                .name(str(raw, "name"))
                .spriteUrl(OFFICIAL_ARTWORK.formatted(id))
                .types(extractTypeNames(raw))
                .build();
    }

    // ─── Full detail ─────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    public PokemonDetail toDetail(
            Map<String, Object> pokemon,
            Map<String, Object> species,
            List<EvolutionStage> evolutionChain,
            Map<String, AbilitySummary> abilityDescriptions) {

        int id = extractId(pokemon);

        Map<String, Object> sprites = map(pokemon, "sprites");
        Map<String, Object> other  = sprites != null ? map(sprites, "other") : null;
        Map<String, Object> artwork = other != null ? map(other, "official-artwork") : null;

        String artworkUrl = artwork != null
                ? str(artwork, "front_default")
                : OFFICIAL_ARTWORK.formatted(id);
        if (artworkUrl == null) artworkUrl = OFFICIAL_ARTWORK.formatted(id);

        return PokemonDetail.builder()
                .id(id)
                .name(str(pokemon, "name"))
                .height(intVal(pokemon, "height"))
                .weight(intVal(pokemon, "weight"))
                .baseExperience(intVal(pokemon, "base_experience"))
                .spriteUrl(str(sprites, "front_default"))
                .spriteShinyUrl(str(sprites, "front_shiny"))
                .artworkUrl(artworkUrl)
                .types(extractTypeNames(pokemon))
                .stats(extractStats(pokemon))
                .abilities(extractAbilities(pokemon, abilityDescriptions))
                .moves(extractMoves(pokemon))
                .flavorTexts(species != null ? extractFlavorTexts(species) : List.of())
                .genus(species != null ? extractGenus(species) : null)
                .shape(species != null ? nestedName(species, "shape") : null)
                .color(species != null ? nestedName(species, "color") : null)
                .captureRate(species != null ? intVal(species, "capture_rate") : 0)
                .baseHappiness(species != null ? intVal(species, "base_happiness") : 0)
                .isLegendary(species != null && Boolean.TRUE.equals(species.get("is_legendary")))
                .isMythical(species != null && Boolean.TRUE.equals(species.get("is_mythical")))
                .evolutionChain(evolutionChain)
                .build();
    }

    // ─── Extraction helpers ───────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    public List<String> extractTypeNames(Map<String, Object> pokemon) {
        List<Map<String, Object>> types = (List<Map<String, Object>>) pokemon.getOrDefault("types", List.of());
        return types.stream()
                .map(t -> nestedName(t, "type"))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    private List<StatDTO> extractStats(Map<String, Object> pokemon) {
        List<Map<String, Object>> stats = (List<Map<String, Object>>) pokemon.getOrDefault("stats", List.of());
        return stats.stream().map(s -> StatDTO.builder()
                        .name(nestedName(s, "stat"))
                        .baseStat(intVal(s, "base_stat"))
                        .effort(intVal(s, "effort"))
                        .build())
                .collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    private List<AbilitySummary> extractAbilities(
            Map<String, Object> pokemon,
            Map<String, AbilitySummary> descriptions) {
        List<Map<String, Object>> abilities = (List<Map<String, Object>>) pokemon.getOrDefault("abilities", List.of());
        return abilities.stream().map(a -> {
            String name = nestedName(a, "ability");
            boolean hidden = Boolean.TRUE.equals(a.get("is_hidden"));
            AbilitySummary described = descriptions.get(name);
            return AbilitySummary.builder()
                    .name(name)
                    .isHidden(hidden)
                    .description(described != null ? described.getDescription() : null)
                    .build();
        }).collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    private List<MoveDTO> extractMoves(Map<String, Object> pokemon) {
        List<Map<String, Object>> moves = (List<Map<String, Object>>) pokemon.getOrDefault("moves", List.of());
        return moves.stream().map(m -> {
            String moveName = nestedName(m, "move");
            List<Map<String, Object>> vgd = (List<Map<String, Object>>) m.getOrDefault("version_group_details", List.of());
            if (vgd.isEmpty()) return MoveDTO.builder().name(moveName).build();
            Map<String, Object> first = vgd.get(0);
            String method = nestedName(first, "move_learn_method");
            int level = intVal(first, "level_learned_at");
            return MoveDTO.builder()
                    .name(moveName)
                    .learnMethod(method)
                    .levelLearned(level > 0 ? level : null)
                    .build();
        }).limit(20).collect(Collectors.toList()); // cap at 20 moves for response size
    }

    @SuppressWarnings("unchecked")
    public List<String> extractFlavorTexts(Map<String, Object> species) {
        List<Map<String, Object>> entries = (List<Map<String, Object>>) species.getOrDefault("flavor_text_entries", List.of());
        Set<String> seen = new LinkedHashSet<>();
        entries.stream()
                .filter(e -> "en".equals(nestedName(e, "language")))
                .map(e -> str(e, "flavor_text"))
                .filter(Objects::nonNull)
                .map(t -> t.replaceAll("[\\n\\f\\r]", " ").trim())
                .forEach(seen::add);
        return new ArrayList<>(seen).subList(0, Math.min(seen.size(), 5));
    }

    @SuppressWarnings("unchecked")
    private String extractGenus(Map<String, Object> species) {
        List<Map<String, Object>> genera = (List<Map<String, Object>>) species.getOrDefault("genera", List.of());
        return genera.stream()
                .filter(g -> "en".equals(nestedName(g, "language")))
                .map(g -> str(g, "genus"))
                .findFirst().orElse(null);
    }

    // ─── Evolution chain flattening ───────────────────────────────────────────

    @SuppressWarnings("unchecked")
    public List<EvolutionStage> flattenEvolutionChain(Map<String, Object> chainData) {
        List<EvolutionStage> stages = new ArrayList<>();
        Map<String, Object> chain = map(chainData, "chain");
        if (chain != null) traverseChain(chain, stages);
        return stages;
    }

    @SuppressWarnings("unchecked")
    private void traverseChain(Map<String, Object> node, List<EvolutionStage> stages) {
        Map<String, Object> species = map(node, "species");
        if (species == null) return;

        String url = str(species, "url");
        int id = extractIdFromUrl(url);
        String name = str(species, "name");

        List<Map<String, Object>> details = (List<Map<String, Object>>) node.getOrDefault("evolution_details", List.of());
        String trigger = null;
        Integer minLevel = null;
        String item = null;
        if (!details.isEmpty()) {
            Map<String, Object> d = details.get(0);
            trigger = nestedName(d, "trigger");
            Object lvl = d.get("min_level");
            if (lvl != null) minLevel = ((Number) lvl).intValue();
            Map<String, Object> itemMap = map(d, "item");
            if (itemMap != null) item = str(itemMap, "name");
        }

        stages.add(EvolutionStage.builder()
                .id(id)
                .name(name)
                .spriteUrl(OFFICIAL_ARTWORK.formatted(id))
                .trigger(trigger)
                .minLevel(minLevel)
                .item(item)
                .build());

        List<Map<String, Object>> evolvesTo = (List<Map<String, Object>>) node.getOrDefault("evolves_to", List.of());
        for (Map<String, Object> next : evolvesTo) {
            traverseChain(next, stages);
        }
    }

    // ─── Ability description extraction ───────────────────────────────────────

    @SuppressWarnings("unchecked")
    public AbilitySummary extractAbilityDescription(Map<String, Object> abilityData) {
        List<Map<String, Object>> entries = (List<Map<String, Object>>) abilityData.getOrDefault("flavor_text_entries", List.of());
        String desc = entries.stream()
                .filter(e -> "en".equals(nestedName(e, "language")))
                .map(e -> str(e, "flavor_text"))
                .filter(Objects::nonNull)
                .map(t -> t.replaceAll("[\\n\\f\\r]", " ").trim())
                .findFirst().orElse(null);
        return AbilitySummary.builder()
                .name(str(abilityData, "name"))
                .description(desc)
                .build();
    }

    // ─── Low-level map helpers ────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private Map<String, Object> map(Map<String, Object> m, String key) {
        Object v = m.get(key);
        return v instanceof Map ? (Map<String, Object>) v : null;
    }

    private String str(Map<String, Object> m, String key) {
        if (m == null) return null;
        Object v = m.get(key);
        return v != null ? v.toString() : null;
    }

    private int intVal(Map<String, Object> m, String key) {
        if (m == null) return 0;
        Object v = m.get(key);
        if (v instanceof Number n) return n.intValue();
        return 0;
    }

    private String nestedName(Map<String, Object> parent, String childKey) {
        Map<String, Object> child = map(parent, childKey);
        return child != null ? str(child, "name") : null;
    }

    private int extractId(Map<String, Object> pokemon) {
        return intVal(pokemon, "id");
    }

    private int extractIdFromUrl(String url) {
        if (url == null || url.isEmpty()) return 0;
        String trimmed = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        String[] parts = trimmed.split("/");
        try {
            return Integer.parseInt(parts[parts.length - 1]);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
