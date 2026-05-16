import { useState, useCallback, useRef, useEffect } from 'react';

const SearchBar = ({ onSearch, loading }) => {
  const [value, setValue] = useState('');
  const debounceRef = useRef(null);

  const handleChange = useCallback((e) => {
    const v = e.target.value;
    setValue(v);
    clearTimeout(debounceRef.current);
    if (v.trim().length === 0) {
      onSearch('');
      return;
    }
    debounceRef.current = setTimeout(() => {
      onSearch(v.trim());
    }, 350);
  }, [onSearch]);

  const handleClear = () => {
    setValue('');
    onSearch('');
  };

  useEffect(() => () => clearTimeout(debounceRef.current), []);

  return (
    <div style={styles.wrapper}>
      <div style={styles.container}>
        <svg style={styles.icon} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
          <circle cx="11" cy="11" r="8" />
          <path d="m21 21-4.35-4.35" />
        </svg>
        <input
          style={styles.input}
          type="text"
          placeholder="Search Pokémon by name..."
          value={value}
          onChange={handleChange}
          spellCheck={false}
          autoComplete="off"
        />
        {loading && <div style={styles.spinner} />}
        {!loading && value && (
          <button style={styles.clearBtn} onClick={handleClear} aria-label="Clear search">
            ✕
          </button>
        )}
      </div>
      <p style={styles.hint}>Search by name (e.g. "charizard", "bul") or browse below</p>
    </div>
  );
};

const styles = {
  wrapper: { textAlign: 'center', marginBottom: '32px' },
  container: {
    position: 'relative',
    display: 'inline-flex',
    alignItems: 'center',
    width: '100%',
    maxWidth: '560px',
    background: 'var(--bg-elevated)',
    border: '1px solid var(--border)',
    borderRadius: '50px',
    overflow: 'hidden',
    transition: 'border-color var(--transition), box-shadow var(--transition)',
    boxShadow: '0 2px 20px rgba(0,0,0,0.4)',
  },
  icon: {
    position: 'absolute', left: '18px',
    width: '18px', height: '18px',
    color: 'var(--text-muted)', flexShrink: 0,
  },
  input: {
    flex: 1,
    padding: '14px 48px 14px 50px',
    background: 'transparent',
    border: 'none',
    outline: 'none',
    color: 'var(--text-primary)',
    fontFamily: 'var(--font-body)',
    fontSize: '16px',
    letterSpacing: '0.3px',
  },
  clearBtn: {
    position: 'absolute', right: '16px',
    background: 'none', border: 'none',
    color: 'var(--text-muted)', cursor: 'pointer',
    fontSize: '14px', padding: '4px 6px',
    borderRadius: '50%',
    transition: 'color var(--transition)',
  },
  spinner: {
    position: 'absolute', right: '16px',
    width: '18px', height: '18px',
    border: '2px solid var(--border)',
    borderTopColor: 'var(--accent)',
    borderRadius: '50%',
    animation: 'spin 0.8s linear infinite',
  },
  hint: {
    marginTop: '10px',
    color: 'var(--text-muted)',
    fontSize: '13px',
  },
};

export default SearchBar;
