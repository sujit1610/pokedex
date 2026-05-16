import { useState } from 'react';
import TypeBadge from './TypeBadge.jsx';
import { padId, capitalise, getTypeColor } from '../utils/pokemon.js';

const PokemonCard = ({ pokemon, onClick }) => {
  const [imgError, setImgError] = useState(false);
  const [hovered, setHovered] = useState(false);
  const primaryType = pokemon.types?.[0];
  const color = getTypeColor(primaryType);

  return (
    <div
      style={{
        ...styles.card,
        borderColor: hovered ? color.bg : 'var(--border)',
        boxShadow: hovered
          ? `0 8px 40px rgba(0,0,0,0.7), 0 0 0 1px ${color.bg}44`
          : 'var(--shadow-card)',
        transform: hovered ? 'translateY(-4px) scale(1.01)' : 'translateY(0) scale(1)',
      }}
      onClick={() => onClick(pokemon)}
      onMouseEnter={() => setHovered(true)}
      onMouseLeave={() => setHovered(false)}
      role="button"
      tabIndex={0}
      onKeyDown={e => e.key === 'Enter' && onClick(pokemon)}
      aria-label={`View details for ${capitalise(pokemon.name)}`}
    >
      {/* Type colour accent bar */}
      <div style={{ ...styles.accentBar, background: color.bg }} />

      {/* Pokémon ID */}
      <span style={styles.id}>#{padId(pokemon.id)}</span>

      {/* Artwork */}
      <div style={styles.imgWrapper}>
        {!imgError ? (
          <img
            src={pokemon.spriteUrl}
            alt={pokemon.name}
            style={{
              ...styles.img,
              animation: hovered ? 'float 2s ease-in-out infinite' : 'none',
            }}
            onError={() => setImgError(true)}
            loading="lazy"
          />
        ) : (
          <div style={styles.imgFallback}>?</div>
        )}
      </div>

      {/* Name */}
      <h3 style={styles.name}>{capitalise(pokemon.name)}</h3>

      {/* Types */}
      <div style={styles.types}>
        {pokemon.types?.map(t => <TypeBadge key={t} type={t} />)}
      </div>
    </div>
  );
};

const styles = {
  card: {
    position: 'relative',
    background: 'var(--bg-card)',
    border: '1px solid var(--border)',
    borderRadius: 'var(--radius-lg)',
    padding: '20px 16px 18px',
    cursor: 'pointer',
    transition: 'all 0.25s cubic-bezier(0.34, 1.56, 0.64, 1)',
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    overflow: 'hidden',
    userSelect: 'none',
  },
  accentBar: {
    position: 'absolute',
    top: 0, left: 0, right: 0,
    height: '3px',
    borderRadius: 'var(--radius-lg) var(--radius-lg) 0 0',
    transition: 'background 0.2s',
  },
  id: {
    alignSelf: 'flex-start',
    fontSize: '11px',
    fontWeight: '700',
    color: 'var(--text-muted)',
    letterSpacing: '1px',
    marginBottom: '4px',
  },
  imgWrapper: {
    width: '110px', height: '110px',
    display: 'flex', alignItems: 'center', justifyContent: 'center',
    marginBottom: '12px',
  },
  img: {
    width: '100%', height: '100%',
    objectFit: 'contain',
    imageRendering: 'auto',
    filter: 'drop-shadow(0 4px 12px rgba(0,0,0,0.5))',
  },
  imgFallback: {
    width: '80px', height: '80px',
    background: 'var(--bg-elevated)',
    borderRadius: '50%',
    display: 'flex', alignItems: 'center', justifyContent: 'center',
    fontSize: '32px', color: 'var(--text-muted)',
  },
  name: {
    fontFamily: 'var(--font-display)',
    fontSize: '22px',
    letterSpacing: '1px',
    marginBottom: '8px',
    textAlign: 'center',
    color: 'var(--text-primary)',
  },
  types: {
    display: 'flex', gap: '6px', flexWrap: 'wrap', justifyContent: 'center',
  },
};

export default PokemonCard;
