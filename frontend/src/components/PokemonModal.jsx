import { useEffect, useState, useCallback } from 'react';
import { pokemonApi } from '../utils/api.js';
import TypeBadge from './TypeBadge.jsx';
import StatBar from './StatBar.jsx';
import EvolutionChain from './EvolutionChain.jsx';
import { padId, capitalise, formatHeight, formatWeight, getTypeColor } from '../utils/pokemon.js';

const Tab = ({ label, active, onClick }) => (
  <button
    style={{
      ...tabStyles.btn,
      color: active ? 'var(--text-primary)' : 'var(--text-muted)',
      borderBottom: active ? '2px solid var(--accent)' : '2px solid transparent',
    }}
    onClick={onClick}
  >
    {label}
  </button>
);

const InfoRow = ({ label, value }) => (
  <div style={detailStyles.infoRow}>
    <span style={detailStyles.infoLabel}>{label}</span>
    <span style={detailStyles.infoValue}>{value}</span>
  </div>
);

const PokemonModal = ({ nameOrId, onClose, onNavigate }) => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [tab, setTab] = useState('about');
  const [shiny, setShiny] = useState(false);

  const primaryType = data?.types?.[0];
  const color = getTypeColor(primaryType);

  const load = useCallback(async (id) => {
    setLoading(true);
    setError(null);
    setTab('about');
    setShiny(false);
    try {
      const detail = await pokemonApi.detail(id);
      setData(detail);
    } catch (e) {
      setError(e.response?.data?.message || 'Failed to load Pokémon');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(nameOrId); }, [nameOrId, load]);

  // Close on backdrop click or Escape
  useEffect(() => {
    const handleKey = (e) => { if (e.key === 'Escape') onClose(); };
    window.addEventListener('keydown', handleKey);
    return () => window.removeEventListener('keydown', handleKey);
  }, [onClose]);

  // Prevent scroll
  useEffect(() => {
    document.body.style.overflow = 'hidden';
    return () => { document.body.style.overflow = ''; };
  }, []);

  const spriteUrl = shiny ? data?.spriteShinyUrl : data?.artworkUrl;

  return (
    <div style={styles.backdrop} onClick={onClose} role="dialog" aria-modal="true">
      <div style={styles.modal} onClick={e => e.stopPropagation()}>

        {/* Close button */}
        <button style={styles.closeBtn} onClick={onClose} aria-label="Close">✕</button>

        {loading && (
          <div style={styles.loading}>
            <div style={styles.spinner} />
            <p style={{ color: 'var(--text-muted)', marginTop: '16px' }}>Loading...</p>
          </div>
        )}

        {error && (
          <div style={styles.error}>
            <p style={{ fontSize: '48px' }}>⚠️</p>
            <p style={{ color: 'var(--text-sec)', marginTop: '8px' }}>{error}</p>
          </div>
        )}

        {data && !loading && (
          <div style={styles.content}>
            {/* Hero section */}
            <div style={{ ...styles.hero, background: `${color.bg}18` }}>
              <div style={{ ...styles.heroBg, background: `radial-gradient(circle at 50% 60%, ${color.bg}33 0%, transparent 70%)` }} />

              <div style={styles.heroMeta}>
                <span style={styles.heroId}>#{padId(data.id)}</span>
                {data.genus && <span style={styles.genus}>{data.genus}</span>}
                {data.isLegendary && <span style={styles.badge}>Legendary</span>}
                {data.isMythical && <span style={styles.badge}>Mythical</span>}
              </div>

              <img
                src={spriteUrl || data.artworkUrl}
                alt={data.name}
                style={styles.heroImg}
                onError={(e) => { e.target.src = data.spriteUrl || ''; }}
              />

              <div style={styles.heroInfo}>
                <h2 style={styles.heroName}>{capitalise(data.name)}</h2>
                <div style={styles.heroTypes}>
                  {data.types?.map(t => <TypeBadge key={t} type={t} size="lg" />)}
                </div>
                <button
                  style={{ ...styles.shinyBtn, opacity: data.spriteShinyUrl ? 1 : 0.3 }}
                  onClick={() => setShiny(s => !s)}
                  disabled={!data.spriteShinyUrl}
                  title="Toggle shiny"
                >
                  ✨ {shiny ? 'Normal' : 'Shiny'}
                </button>
              </div>
            </div>

            {/* Tabs */}
            <div style={tabStyles.bar}>
              {['about', 'stats', 'moves', 'evolution'].map(t => (
                <Tab key={t} label={t.charAt(0).toUpperCase() + t.slice(1)}
                  active={tab === t} onClick={() => setTab(t)} />
              ))}
            </div>

            {/* Tab content */}
            <div style={styles.tabContent}>

              {tab === 'about' && (
                <div style={detailStyles.about}>
                  {data.flavorTexts?.[0] && (
                    <p style={detailStyles.flavor}>"{data.flavorTexts[0]}"</p>
                  )}
                  <div style={detailStyles.infoGrid}>
                    <InfoRow label="Height" value={formatHeight(data.height)} />
                    <InfoRow label="Weight" value={formatWeight(data.weight)} />
                    <InfoRow label="Base EXP" value={data.baseExperience || '—'} />
                    <InfoRow label="Capture Rate" value={data.captureRate || '—'} />
                    <InfoRow label="Base Happiness" value={data.baseHappiness || '—'} />
                    <InfoRow label="Shape" value={capitalise(data.shape) || '—'} />
                    <InfoRow label="Color" value={capitalise(data.color) || '—'} />
                  </div>
                  {data.abilities?.length > 0 && (
                    <div style={detailStyles.abilitySection}>
                      <h4 style={detailStyles.sectionTitle}>Abilities</h4>
                      {data.abilities.map(a => (
                        <div key={a.name} style={detailStyles.ability}>
                          <div style={detailStyles.abilityHeader}>
                            <span style={detailStyles.abilityName}>{capitalise(a.name)}</span>
                            {a.isHidden && <span style={detailStyles.hiddenBadge}>Hidden</span>}
                          </div>
                          {a.description && (
                            <p style={detailStyles.abilityDesc}>{a.description}</p>
                          )}
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}

              {tab === 'stats' && (
                <div>
                  {data.stats?.map(s => <StatBar key={s.name} stat={s} />)}
                  <div style={detailStyles.totalRow}>
                    <span style={{ color: 'var(--text-muted)', fontSize: '12px', fontWeight: '700', textTransform: 'uppercase', letterSpacing: '0.5px' }}>Total</span>
                    <span style={{ fontWeight: '800', fontSize: '18px', color: 'var(--text-primary)' }}>
                      {data.stats?.reduce((sum, s) => sum + s.baseStat, 0)}
                    </span>
                  </div>
                </div>
              )}

              {tab === 'moves' && (
                <div style={detailStyles.moves}>
                  <p style={{ color: 'var(--text-muted)', fontSize: '13px', marginBottom: '12px' }}>
                    Showing first 20 moves
                  </p>
                  <div style={detailStyles.moveGrid}>
                    {data.moves?.map(m => (
                      <div key={m.name} style={detailStyles.moveChip}>
                        <span>{capitalise(m.name)}</span>
                        {m.learnMethod && (
                          <span style={detailStyles.moveMethod}>
                            {m.learnMethod === 'level-up' ? `Lv.${m.levelLearned}` : capitalise(m.learnMethod)}
                          </span>
                        )}
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {tab === 'evolution' && (
                <EvolutionChain
                  chain={data.evolutionChain}
                  onSelect={(name) => { onNavigate(name); }}
                />
              )}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

// ─── Styles ──────────────────────────────────────────────────────────────────

const styles = {
  backdrop: {
    position: 'fixed', inset: 0,
    background: 'rgba(0,0,0,0.85)',
    backdropFilter: 'blur(6px)',
    display: 'flex', alignItems: 'center', justifyContent: 'center',
    zIndex: 100, padding: '16px',
    animation: 'fadeUp 0.2s ease',
  },
  modal: {
    background: 'var(--bg-card)',
    border: '1px solid var(--border)',
    borderRadius: '24px',
    width: '100%', maxWidth: '560px',
    maxHeight: '92vh',
    overflow: 'hidden',
    display: 'flex', flexDirection: 'column',
    position: 'relative',
    boxShadow: '0 24px 80px rgba(0,0,0,0.8)',
  },
  closeBtn: {
    position: 'absolute', top: '16px', right: '16px', zIndex: 10,
    background: 'rgba(0,0,0,0.5)', border: '1px solid var(--border)',
    borderRadius: '50%', width: '32px', height: '32px',
    display: 'flex', alignItems: 'center', justifyContent: 'center',
    color: 'var(--text-sec)', cursor: 'pointer', fontSize: '14px',
  },
  loading: {
    flex: 1, display: 'flex', flexDirection: 'column',
    alignItems: 'center', justifyContent: 'center', padding: '60px',
  },
  spinner: {
    width: '40px', height: '40px',
    border: '3px solid var(--border)',
    borderTopColor: 'var(--accent)',
    borderRadius: '50%',
    animation: 'spin 0.8s linear infinite',
  },
  error: {
    flex: 1, display: 'flex', flexDirection: 'column',
    alignItems: 'center', justifyContent: 'center', padding: '60px',
  },
  content: { display: 'flex', flexDirection: 'column', overflow: 'hidden', flex: 1 },
  hero: {
    position: 'relative',
    display: 'flex', flexDirection: 'column', alignItems: 'center',
    padding: '32px 24px 24px',
    overflow: 'hidden',
  },
  heroBg: {
    position: 'absolute', inset: 0, pointerEvents: 'none',
  },
  heroMeta: {
    width: '100%', display: 'flex', alignItems: 'center', gap: '8px',
    marginBottom: '8px', zIndex: 1,
  },
  heroId: {
    fontFamily: 'var(--font-display)', fontSize: '14px',
    letterSpacing: '2px', color: 'var(--text-muted)',
  },
  genus: {
    fontSize: '12px', color: 'var(--text-muted)',
    fontStyle: 'italic', marginLeft: 'auto',
  },
  badge: {
    fontSize: '10px', fontWeight: '700', letterSpacing: '0.5px',
    textTransform: 'uppercase', background: 'var(--accent)',
    color: '#fff', padding: '2px 8px', borderRadius: '50px',
  },
  heroImg: {
    width: '180px', height: '180px', objectFit: 'contain',
    filter: 'drop-shadow(0 8px 24px rgba(0,0,0,0.6))',
    zIndex: 1,
    animation: 'float 4s ease-in-out infinite',
  },
  heroInfo: { textAlign: 'center', zIndex: 1 },
  heroName: {
    fontFamily: 'var(--font-display)',
    fontSize: '42px', letterSpacing: '2px',
    lineHeight: 1.1, marginBottom: '10px',
  },
  heroTypes: { display: 'flex', gap: '8px', justifyContent: 'center', marginBottom: '12px' },
  shinyBtn: {
    background: 'var(--bg-elevated)', border: '1px solid var(--border)',
    borderRadius: '50px', padding: '4px 14px',
    color: 'var(--text-sec)', cursor: 'pointer',
    fontSize: '12px', fontWeight: '600',
    transition: 'all var(--transition)',
    fontFamily: 'var(--font-body)',
  },
  tabContent: {
    flex: 1, overflowY: 'auto',
    padding: '20px 24px 24px',
  },
};

const tabStyles = {
  bar: {
    display: 'flex', borderBottom: '1px solid var(--border)',
    padding: '0 24px',
    flexShrink: 0,
  },
  btn: {
    background: 'none', border: 'none',
    padding: '10px 14px', cursor: 'pointer',
    fontSize: '13px', fontWeight: '600',
    letterSpacing: '0.3px',
    transition: 'color var(--transition)',
    fontFamily: 'var(--font-body)',
  },
};

const detailStyles = {
  about: {},
  flavor: {
    fontStyle: 'italic', color: 'var(--text-sec)',
    fontSize: '14px', lineHeight: '1.7',
    borderLeft: '2px solid var(--accent)',
    paddingLeft: '14px', marginBottom: '20px',
  },
  infoGrid: {
    display: 'grid', gridTemplateColumns: '1fr 1fr',
    gap: '2px', marginBottom: '20px',
  },
  infoRow: {
    display: 'flex', justifyContent: 'space-between', alignItems: 'center',
    padding: '8px 0',
    borderBottom: '1px solid var(--bg-elevated)',
  },
  infoLabel: { fontSize: '12px', color: 'var(--text-muted)', fontWeight: '600', textTransform: 'uppercase', letterSpacing: '0.5px' },
  infoValue: { fontSize: '14px', fontWeight: '600', color: 'var(--text-primary)' },
  abilitySection: { marginTop: '4px' },
  sectionTitle: {
    fontFamily: 'var(--font-display)', fontSize: '18px',
    letterSpacing: '1px', color: 'var(--text-sec)',
    marginBottom: '10px', textTransform: 'uppercase',
  },
  ability: {
    background: 'var(--bg-elevated)', borderRadius: 'var(--radius)',
    padding: '12px 14px', marginBottom: '8px',
  },
  abilityHeader: { display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '4px' },
  abilityName: { fontWeight: '700', fontSize: '14px' },
  hiddenBadge: {
    fontSize: '10px', fontWeight: '700',
    background: 'var(--bg)', color: 'var(--text-muted)',
    padding: '2px 6px', borderRadius: '4px',
    letterSpacing: '0.3px', textTransform: 'uppercase',
  },
  abilityDesc: { fontSize: '13px', color: 'var(--text-sec)', lineHeight: '1.6' },
  totalRow: {
    display: 'flex', justifyContent: 'space-between', alignItems: 'center',
    marginTop: '16px', paddingTop: '12px', borderTop: '1px solid var(--border)',
  },
  moves: {},
  moveGrid: {
    display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(160px, 1fr))', gap: '8px',
  },
  moveChip: {
    background: 'var(--bg-elevated)', border: '1px solid var(--border)',
    borderRadius: 'var(--radius)', padding: '8px 12px',
    fontSize: '13px', fontWeight: '500',
    display: 'flex', justifyContent: 'space-between', alignItems: 'center',
  },
  moveMethod: {
    fontSize: '11px', color: 'var(--text-muted)',
    background: 'var(--bg)', padding: '2px 6px', borderRadius: '4px',
    fontWeight: '600', letterSpacing: '0.3px',
  },
};

export default PokemonModal;
