package com.pokedex.exception;

import com.pokedex.dto.PokemonDTOs;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

public class Exceptions {

    // ─── Exception types ─────────────────────────────────────────────────────

    public static class PokemonNotFoundException extends RuntimeException {
        public PokemonNotFoundException(String nameOrId) {
            super("Pokémon not found: " + nameOrId);
        }
    }

    public static class PokeApiException extends RuntimeException {
        private final int statusCode;

        public PokeApiException(String message, int statusCode) {
            super(message);
            this.statusCode = statusCode;
        }

        public int getStatusCode() { return statusCode; }
    }

    // ─── Global handler ──────────────────────────────────────────────────────

    @RestControllerAdvice
    public static class GlobalExceptionHandler {

        @ExceptionHandler(PokemonNotFoundException.class)
        public ResponseEntity<PokemonDTOs.ApiError> handleNotFound(
                PokemonNotFoundException ex, HttpServletRequest req) {
            return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), req.getRequestURI());
        }

        @ExceptionHandler(PokeApiException.class)
        public ResponseEntity<PokemonDTOs.ApiError> handlePokeApi(
                PokeApiException ex, HttpServletRequest req) {
            HttpStatus status = ex.getStatusCode() == 404
                    ? HttpStatus.NOT_FOUND
                    : HttpStatus.BAD_GATEWAY;
            return buildError(status, "Upstream PokeAPI error: " + ex.getMessage(), req.getRequestURI());
        }

        @ExceptionHandler(MissingServletRequestParameterException.class)
        public ResponseEntity<PokemonDTOs.ApiError> handleMissingParam(
                MissingServletRequestParameterException ex, HttpServletRequest req) {
            return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), req.getRequestURI());
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<PokemonDTOs.ApiError> handleIllegalArg(
                IllegalArgumentException ex, HttpServletRequest req) {
            return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), req.getRequestURI());
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<PokemonDTOs.ApiError> handleGeneral(
                Exception ex, HttpServletRequest req) {
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    "An unexpected error occurred", req.getRequestURI());
        }

        private ResponseEntity<PokemonDTOs.ApiError> buildError(
                HttpStatus status, String message, String path) {
            PokemonDTOs.ApiError error = PokemonDTOs.ApiError.builder()
                    .status(status.value())
                    .error(status.getReasonPhrase())
                    .message(message)
                    .path(path)
                    .timestamp(Instant.now().toString())
                    .build();
            return ResponseEntity.status(status).body(error);
        }
    }
}
