const Pagination = ({ offset, limit, total, onPage }) => {
  const page = Math.floor(offset / limit) + 1;
  const totalPages = Math.ceil(total / limit);
  if (totalPages <= 1) return null;

  const pages = [];
  const start = Math.max(1, page - 2);
  const end = Math.min(totalPages, page + 2);
  for (let i = start; i <= end; i++) pages.push(i);

  const btn = (label, action, disabled) => (
    <button
      key={label}
      onClick={action}
      disabled={disabled}
      style={{
        ...styles.btn,
        opacity: disabled ? 0.35 : 1,
        cursor: disabled ? 'not-allowed' : 'pointer',
      }}
    >
      {label}
    </button>
  );

  return (
    <div style={styles.wrapper}>
      {btn('←', () => onPage(offset - limit), offset === 0)}
      {start > 1 && btn('1', () => onPage(0), false)}
      {start > 2 && <span style={styles.ellipsis}>…</span>}
      {pages.map(p => (
        <button
          key={p}
          onClick={() => onPage((p - 1) * limit)}
          style={{
            ...styles.btn,
            background: p === page ? 'var(--accent)' : 'var(--bg-elevated)',
            color: p === page ? '#fff' : 'var(--text-sec)',
            borderColor: p === page ? 'var(--accent)' : 'var(--border)',
          }}
        >
          {p}
        </button>
      ))}
      {end < totalPages - 1 && <span style={styles.ellipsis}>…</span>}
      {end < totalPages && btn(String(totalPages), () => onPage((totalPages - 1) * limit), false)}
      {btn('→', () => onPage(offset + limit), offset + limit >= total)}
    </div>
  );
};

const styles = {
  wrapper: { display: 'flex', justifyContent: 'center', alignItems: 'center', gap: '6px', marginTop: '40px', flexWrap: 'wrap' },
  btn: {
    background: 'var(--bg-elevated)',
    border: '1px solid var(--border)',
    borderRadius: '8px',
    color: 'var(--text-sec)',
    padding: '8px 14px',
    fontSize: '14px',
    fontWeight: '600',
    cursor: 'pointer',
    transition: 'all var(--transition)',
    fontFamily: 'var(--font-body)',
    minWidth: '40px',
  },
  ellipsis: { color: 'var(--text-muted)', padding: '0 4px' },
};

export default Pagination;
