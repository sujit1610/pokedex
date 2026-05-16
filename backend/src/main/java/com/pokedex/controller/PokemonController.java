package com.pokedex.controller;

import com.pokedex.dto.PokemonDTOs.*;
import com.pokedex.service.PokemonService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Pokémon endpoints.
 *
 * API Design:
 *  GET /api/v1/pokemon              → paginated list
 *  GET /api/v1/pokemon/search       → name-based search
 *  GET /api/v1/pokemon/{nameOrId}   → full detail for one Pokémon
 */
@RestController
@RequestMapping("/api/v1/pokemon")
@RequiredArgsConstructor
@Validated
public class PokemonController {

    private final PokemonService pokemonService;

    /**
     * Paginated list of Pokémon summaries.
     *
     * @param limit  number of results per page (1–100, default 20)
     * @param offset starting index (default 0)
     */
    @GetMapping
    public ResponseEntity<PokemonListResponse> list(
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit,
            @RequestParam(defaultValue = "0")  @Min(0)           int offset) {
        return ResponseEntity.ok(pokemonService.getPokemonList(limit, offset));
    }

    /**
     * Search Pokémon by name (substring match, case-insensitive).
     *
     * @param q     search query string
     * @param limit max number of results (default 20)
     */
    @GetMapping("/search")
    public ResponseEntity<PokemonListResponse> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
        return ResponseEntity.ok(pokemonService.searchByName(q, limit));
    }

    /**
     * Full detail for a single Pokémon by name or national Pokédex number.
     *
     * @param nameOrId Pokémon name (e.g. "pikachu") or ID (e.g. "25")
     */
    @GetMapping("/{nameOrId}")
    public ResponseEntity<PokemonDetail> detail(@PathVariable String nameOrId) {
        return ResponseEntity.ok(pokemonService.getPokemonDetail(nameOrId));
    }
}
