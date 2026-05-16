import { capitalise } from '../utils/pokemon.js';

const Arrow = ({ trigger, minLevel, item }) => {
  let label = '';
  if (minLevel) label = `Lv. ${minLevel}`;
  else if (item) label = capitalise(item);
  else if (trigger === 'trade') label = 'Trade';
  else label = 'Evolve';

  return (
    <div style={styles.arrowWrapper}>
      <span style={styles.arrowLabel}>{label}</span>
      <div style={styles.arrow}>→</div>
    </div>
  );
};

const EvolutionChain = ({ chain, onSelect }) => {
  if (!chain || chain.length <= 1) return null;

  return (
    <div>
      <h4 style={styles.title}>Evolution Chain</h4>
      <div style={styles.chain}>
        {chain.map((stage, i) => (
          <div key={stage.id} style={styles.stageRow}>
            {i > 0 && (
              <Arrow
                trigger={stage.trigger}
                minLevel={stage.minLevel}
                item={stage.item}
              />
            )}
            <button style={styles.stageBtn} onClick={() => onSelect(stage.name)}>
              <img
                src={stage.spriteUrl}
                alt={stage.name}
                style={styles.img}
                loading="lazy"
              />
              <span style={styles.stageName}>{capitalise(stage.name)}</span>
            </button>
          </div>
        ))}
      </div>
    </div>
  );
};

const styles = {
  title: {
    fontFamily: 'var(--font-display)',
    fontSize: '20px',
    letterSpacing: '1px',
    color: 'var(--text-sec)',
    marginBottom: '16px',
    textTransform: 'uppercase',
  },
  chain: {
    display: 'flex',
    alignItems: 'center',
    gap: '8px',
    flexWrap: 'wrap',
  },
  stageRow: {
    display: 'flex',
    alignItems: 'center',
    gap: '8px',
  },
  stageBtn: {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    gap: '6px',
    background: 'var(--bg-elevated)',
    border: '1px solid var(--border)',
    borderRadius: 'var(--radius)',
    padding: '12px',
    cursor: 'pointer',
    color: 'var(--text-primary)',
    transition: 'all var(--transition)',
    fontFamily: 'var(--font-body)',
  },
  img: { width: '72px', height: '72px', objectFit: 'contain' },
  stageName: { fontSize: '12px', fontWeight: '600' },
  arrowWrapper: {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    gap: '2px',
  },
  arrowLabel: {
    fontSize: '10px',
    color: 'var(--text-muted)',
    letterSpacing: '0.5px',
    fontWeight: '600',
    textTransform: 'uppercase',
    whiteSpace: 'nowrap',
  },
  arrow: {
    fontSize: '22px',
    color: 'var(--accent)',
  },
};

export default EvolutionChain;
