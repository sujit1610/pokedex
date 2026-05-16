import { useState, useEffect, useCallback } from 'react';
import { pokemonApi } from './utils/api.js';
import SearchBar from './components/SearchBar.jsx';
import PokemonCard from './components/PokemonCard.jsx';
import PokemonModal from './components/PokemonModal.jsx';
import Pagination from './components/Pagination.jsx';
import './styles/global.css';

const LIMIT = 24;

const SkeletonCard = () => (
  <div style={skeletonStyles.card}>
    <div style={skeletonStyles.circle} />
    <div style={{ ...skeletonStyles.line, width: '60%', height: '20px', marginBottom: '10px' }} />
    <div style={{ ...skeletonStyles.line, width: '80%', height: '14px' }} />
  </div>
);

const skeletonStyles = {
  card: {
    background: 'var(--bg-card)',
    border: '1px solid var(--border)',
    borderRadius: 'var(--radius-lg)',
    padding: '20px 16px',
    display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '10px',
  },
  circle: {
    width: '100px', height: '100px', borderRadius: '50%',
    background: 'linear-gradient(90deg, var(--bg-elevated) 25%, var(--border) 50%, var(--bg-elevated) 75%)',
    backgroundSize: '400px 100%',
    animation: 'shimmer 1.4s infinite',
  },
  line: {
    borderRadius: '6px',
    background: 'linear-gradient(90deg, var(--bg-elevated) 25%, var(--border) 50%, var(--bg-elevated) 75%)',
    backgroundSize: '400px 100%',
    animation: 'shimmer 1.4s infinite',
  },
};

export default function App() {
  const [list, setList]       = useState([]);
  const [total, setTotal]     = useState(0);
  const [offset, setOffset]   = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError]     = useState(null);
  const [query, setQuery]     = useState('');
  const [selected, setSelected] = useState(null); // nameOrId for modal

  // Load list or search results
  const loadData = useCallback(async (q, off) => {
    setLoading(true);
    setError(null);
    try {
      const data = q
        ? await pokemonApi.search(q, 48)
        : await pokemonApi.list(LIMIT, off);
      setList(data.results);
      setTotal(data.total);
    } catch (e) {
      setError(e.response?.data?.message || 'Failed to load Pokémon. Is the backend running?');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { loadData(query, offset); }, [query, offset, loadData]);

  const handleSearch = useCallback((q) => {
    setQuery(q);
    setOffset(0);
  }, []);

  const handlePage = (newOffset) => setOffset(newOffset);

  return (
    <div style={appStyles.root}>
      {/* Header */}
      <header style={appStyles.header}>
        <div style={appStyles.logo}>
          <span style={appStyles.logoIcon}>⬟</span>
          <span style={appStyles.logoText}>POKÉDEX</span>
        </div>
        <p style={appStyles.tagline}>
          {total > 0 ? `${total.toLocaleString()} Pokémon in the database` : 'Explore the world of Pokémon'}
        </p>
      </header>

      {/* Search */}
      <div style={appStyles.searchWrapper}>
        <SearchBar onSearch={handleSearch} loading={loading && !!query} />
      </div>

      {/* Error */}
      {error && (
        <div style={appStyles.error}>
          <span style={{ fontSize: '24px' }}>⚠️</span>
          <span>{error}</span>
        </div>
      )}

      {/* Grid */}
      {!error && (
        <main style={appStyles.main}>
          {loading && !list.length ? (
            <div style={appStyles.grid}>
              {Array.from({ length: LIMIT }).map((_, i) => <SkeletonCard key={i} />)}
            </div>
          ) : (
            <>
              {query && (
                <p style={appStyles.resultCount}>
                  {list.length} result{list.length !== 1 ? 's' : ''} for "{query}"
                </p>
              )}
              {list.length === 0 && !loading ? (
                <div style={appStyles.empty}>
                  <p style={{ fontSize: '48px' }}>🔍</p>
                  <p style={{ color: 'var(--text-sec)', marginTop: '12px' }}>
                    No Pokémon found matching "{query}"
                  </p>
                </div>
              ) : (
                <div style={appStyles.grid}>
                  {list.map((p, i) => (
                    <div key={p.id || p.name} style={{ animation: `fadeUp 0.4s ease ${i * 30}ms both` }}>
                      <PokemonCard pokemon={p} onClick={() => setSelected(p.name)} />
                    </div>
                  ))}
                </div>
              )}
              {!query && <Pagination offset={offset} limit={LIMIT} total={total} onPage={handlePage} />}
            </>
          )}
        </main>
      )}

      {/* Modal */}
      {selected && (
        <PokemonModal
          nameOrId={selected}
          onClose={() => setSelected(null)}
          onNavigate={(name) => setSelected(name)}
        />
      )}

      {/* Footer */}
      <footer style={appStyles.footer}>
        <p>Data from <a href="https://pokeapi.co" target="_blank" rel="noreferrer" style={appStyles.link}>PokéAPI</a> · Pokémon © Nintendo / Game Freak</p>
      </footer>
    </div>
  );
}

const appStyles = {
  root: {
    minHeight: '100vh',
    display: 'flex', flexDirection: 'column',
  },
  header: {
    textAlign: 'center',
    padding: '56px 24px 32px',
    borderBottom: '1px solid var(--border)',
    background: 'linear-gradient(180deg, rgba(255,68,68,0.05) 0%, transparent 100%)',
  },
  logo: {
    display: 'flex', alignItems: 'center', justifyContent: 'center',
    gap: '14px', marginBottom: '8px',
  },
  logoIcon: {
    fontSize: '32px', color: 'var(--accent)',
    filter: 'drop-shadow(0 0 12px rgba(255,68,68,0.6))',
  },
  logoText: {
    fontFamily: 'var(--font-display)',
    fontSize: '56px',
    letterSpacing: '8px',
    background: 'linear-gradient(135deg, #fff 0%, #ff4444 100%)',
    WebkitBackgroundClip: 'text',
    WebkitTextFillColor: 'transparent',
    lineHeight: 1,
  },
  tagline: {
    color: 'var(--text-muted)',
    fontSize: '14px',
    letterSpacing: '2px',
    textTransform: 'uppercase',
    fontWeight: '600',
  },
  searchWrapper: { padding: '40px 24px 0', maxWidth: '720px', margin: '0 auto', width: '100%' },
  main: { flex: 1, padding: '24px', maxWidth: '1280px', margin: '0 auto', width: '100%' },
  grid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fill, minmax(180px, 1fr))',
    gap: '16px',
  },
  error: {
    display: 'flex', alignItems: 'center', gap: '12px',
    background: 'rgba(255,68,68,0.1)', border: '1px solid rgba(255,68,68,0.3)',
    borderRadius: 'var(--radius)', padding: '16px 24px',
    margin: '16px 24px', color: 'var(--text-primary)',
  },
  empty: {
    textAlign: 'center', padding: '80px 24px',
  },
  resultCount: {
    color: 'var(--text-muted)', fontSize: '14px',
    marginBottom: '16px', fontStyle: 'italic',
  },
  footer: {
    textAlign: 'center', padding: '24px',
    color: 'var(--text-muted)', fontSize: '13px',
    borderTop: '1px solid var(--border)',
    marginTop: '40px',
  },
  link: { color: 'var(--accent)', textDecoration: 'none' },
};
