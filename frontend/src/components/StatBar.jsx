import { formatStatName, getStatColor } from '../utils/pokemon.js';

const MAX_STAT = 255;

const StatBar = ({ stat }) => {
  const pct = Math.min((stat.baseStat / MAX_STAT) * 100, 100);
  const color = getStatColor(stat.baseStat);

  return (
    <div style={styles.row}>
      <span style={styles.label}>{formatStatName(stat.name)}</span>
      <span style={{ ...styles.value, color }}>{stat.baseStat}</span>
      <div style={styles.track}>
        <div
          style={{
            ...styles.fill,
            width: `${pct}%`,
            background: color,
            boxShadow: `0 0 8px ${color}66`,
          }}
        />
      </div>
    </div>
  );
};

const styles = {
  row: {
    display: 'grid',
    gridTemplateColumns: '56px 36px 1fr',
    alignItems: 'center',
    gap: '10px',
    marginBottom: '10px',
  },
  label: {
    fontSize: '11px',
    fontWeight: '700',
    color: 'var(--text-muted)',
    letterSpacing: '0.5px',
    textAlign: 'right',
    textTransform: 'uppercase',
  },
  value: {
    fontSize: '14px',
    fontWeight: '700',
    textAlign: 'center',
    fontVariantNumeric: 'tabular-nums',
  },
  track: {
    height: '8px',
    background: 'var(--bg)',
    borderRadius: '4px',
    overflow: 'hidden',
  },
  fill: {
    height: '100%',
    borderRadius: '4px',
    transition: 'width 0.8s cubic-bezier(0.34, 1.56, 0.64, 1)',
  },
};

export default StatBar;
