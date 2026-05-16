# Pokédex — Spring Boot + React

A full-stack Pokédex application built with **Spring Boot 3** (backend) and **React + Vite** (frontend), backed by [PokéAPI](https://pokeapi.co/).

---

## Screenshots

> Once running, visit `http://localhost:5173` to see the dark retro-futuristic UI.

---

## Architecture

```
┌──────────────────────────────────────────────────────────────┐
│  Browser  ─  React + Vite (port 5173)                        │
│           └─ /api/* proxied to Spring Boot                   │
└───────────────────────────────┬──────────────────────────────┘
                                │ HTTP (REST JSON)
┌───────────────────────────────▼──────────────────────────────┐
│  Spring Boot (port 8080)                                     │
│  ┌─────────────────┐   ┌───────────────────────────────────┐ │
│  │  REST Controllers│   │  Caffeine LRU Cache               │ │
│  │  /api/v1/pokemon │──▶│  - pokemon-detail  500 / 10 min  │ │
│  │  /api/v1/cache   │   │  - pokemon-species 500 / 10 min  │ │
│  └────────┬────────┘   │  - pokemon-list     50 / 30 min  │ │
│           │            │  - evolution-chain 300 / 30 min  │ │
│  ┌────────▼────────┐   │  - ability-detail  300 / 30 min  │ │
│  │  PokemonService  │   └───────────────────────────────────┘ │
│  └────────┬────────┘                                         │
│           │                                                  │
│  ┌────────▼────────┐                                         │
│  │  PokeApiClient   │──▶ https://pokeapi.co/api/v2           │
│  └─────────────────┘                                         │
└──────────────────────────────────────────────────────────────┘
```

### Caching Strategy

- **Caffeine** in-process LRU cache (no external infra needed)
- **Per-entity caches** with independently tuned TTL and max-size
- Cache **hit/miss metrics** exposed at `GET /api/v1/cache/stats`
- Cache **eviction** via `DELETE /api/v1/cache` (admin)
- `@Cacheable` on `PokeApiClient` methods — Spring intercepts before the HTTP call

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+     |
| Maven | 3.8+  |
| Node.js | 18+ |
| npm  | 9+      |

---

## Running Locally

### 1. Backend (Spring Boot)

```bash
cd backend
mvn spring-boot:run
```

The API starts on **http://localhost:8080**.

To build a runnable JAR:

```bash
mvn clean package
java -jar target/pokedex-api-1.0.0.jar
```

### 2. Frontend (React + Vite)

```bash
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173**. Vite proxies `/api/*` to `localhost:8080` automatically.

---

## REST API Reference

### Pokémon

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/pokemon` | Paginated list (`limit`, `offset` params) |
| `GET` | `/api/v1/pokemon/search?q=pika` | Name search (substring match) |
| `GET` | `/api/v1/pokemon/{nameOrId}` | Full detail by name or Pokédex number |

**Example — list:**
```
GET /api/v1/pokemon?limit=20&offset=0
```
```json
{
  "total": 1302,
  "limit": 20,
  "offset": 0,
  "results": [
    { "id": 1, "name": "bulbasaur", "spriteUrl": "...", "types": ["grass","poison"] },
    ...
  ]
}
```

**Example — detail:**
```
GET /api/v1/pokemon/pikachu
```
```json
{
  "id": 25, "name": "pikachu",
  "height": 4, "weight": 60,
  "artworkUrl": "...", "spriteShinyUrl": "...",
  "types": ["electric"],
  "stats": [{ "name": "hp", "baseStat": 35, "effort": 0 }, ...],
  "abilities": [{ "name": "static", "isHidden": false, "description": "..." }],
  "flavorTexts": ["When it is angered..."],
  "genus": "Mouse Pokémon",
  "captureRate": 190,
  "isLegendary": false,
  "evolutionChain": [
    { "id": 172, "name": "pichu", "spriteUrl": "...", "trigger": null },
    { "id": 25,  "name": "pikachu", "trigger": "level-up", "minLevel": 10 },
    { "id": 26,  "name": "raichu", "trigger": "use-item", "item": "thunder-stone" }
  ]
}
```

### Cache

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/cache/stats` | Per-cache hit/miss/eviction metrics |
| `DELETE` | `/api/v1/cache` | Evict all caches |

---

## Project Structure

```
pokedex/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/pokedex/
│       ├── PokedexApplication.java
│       ├── config/
│       │   ├── CacheConfig.java        ← Caffeine cache beans
│       │   ├── CorsConfig.java
│       │   └── WebClientConfig.java
│       ├── controller/
│       │   ├── PokemonController.java  ← REST endpoints
│       │   └── CacheController.java
│       ├── service/
│       │   ├── PokeApiClient.java      ← @Cacheable HTTP client
│       │   ├── PokemonService.java     ← Orchestration logic
│       │   ├── PokemonTransformer.java ← Raw → DTO mapping
│       │   └── CacheStatsService.java
│       ├── dto/
│       │   └── PokemonDTOs.java        ← All response shapes
│       └── exception/
│           └── Exceptions.java        ← Custom exceptions + global handler
│
└── frontend/
    ├── vite.config.js
    ├── index.html
    └── src/
        ├── main.jsx
        ├── App.jsx                     ← Root component
        ├── utils/
        │   ├── api.js                  ← Axios API client
        │   └── pokemon.js              ← Type colors, formatters
        ├── components/
        │   ├── SearchBar.jsx           ← Debounced search input
        │   ├── PokemonCard.jsx         ← Grid card
        │   ├── PokemonModal.jsx        ← Detail modal w/ tabs
        │   ├── StatBar.jsx             ← Animated stat bars
        │   ├── TypeBadge.jsx           ← Colored type pill
        │   ├── EvolutionChain.jsx      ← Evolution tree
        │   └── Pagination.jsx          ← Smart paginator
        └── styles/
            └── global.css
```

---

## Design Highlights

- **Dark retro-futuristic** aesthetic — Bebas Neue display font, subtle red grid overlay, glowing accents
- **Type-colored cards** — border and glow match the Pokémon's primary type
- **Shiny toggle** in detail modal
- **Debounced search** — 350ms delay, no backend spam
- **Skeleton loaders** with shimmer animation
- **Animated stat bars** with color scale (green → red by value)
- **Evolution chain navigator** — click any stage to load that Pokémon
- **Floating sprite animation** on hover and in modal

---

## Running Tests

```bash
cd backend
mvn test
```
