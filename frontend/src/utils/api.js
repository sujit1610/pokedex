import axios from 'axios';

const api = axios.create({
  baseURL: '/api/v1',
  timeout: 15000,
});

export const pokemonApi = {
  list: (limit = 20, offset = 0) =>
    api.get('/pokemon', { params: { limit, offset } }).then(r => r.data),

  search: (q, limit = 20) =>
    api.get('/pokemon/search', { params: { q, limit } }).then(r => r.data),

  detail: (nameOrId) =>
    api.get(`/pokemon/${nameOrId}`).then(r => r.data),

  cacheStats: () =>
    api.get('/cache/stats').then(r => r.data),
};

export default api;
