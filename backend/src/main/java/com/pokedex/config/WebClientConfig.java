package com.pokedex.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Configuration
public class WebClientConfig {

    @Value("${pokeapi.base-url}")
    private String pokeApiBaseUrl;

    @Value("${pokeapi.timeout-seconds}")
    private int timeoutSeconds;

    @Bean
    public WebClient pokeApiWebClient() {
        // Increase buffer size for large Pokémon list payloads
        ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(config -> config.defaultCodecs().maxInMemorySize(5 * 1024 * 1024))
                .build();

        return WebClient.builder()
                .baseUrl(pokeApiBaseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .exchangeStrategies(strategies)
                .build();
    }

    public Duration requestTimeout() {
        return Duration.ofSeconds(timeoutSeconds);
    }
}
