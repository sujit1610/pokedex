export const TYPE_COLORS = {
  normal:   { bg: '#A8A878', text: '#fff', light: '#C6C6A7' },
  fire:     { bg: '#F08030', text: '#fff', light: '#F5AC78' },
  water:    { bg: '#6890F0', text: '#fff', light: '#9DB7F5' },
  electric: { bg: '#F8D030', text: '#333', light: '#FAE078' },
  grass:    { bg: '#78C850', text: '#fff', light: '#A7DB8D' },
  ice:      { bg: '#98D8D8', text: '#333', light: '#BCE6E6' },
  fighting: { bg: '#C03028', text: '#fff', light: '#D67873' },
  poison:   { bg: '#A040A0', text: '#fff', light: '#C183C1' },
  ground:   { bg: '#E0C068', text: '#333', light: '#EBD69D' },
  flying:   { bg: '#A890F0', text: '#fff', light: '#C6B7F5' },
  psychic:  { bg: '#F85888', text: '#fff', light: '#FA92B2' },
  bug:      { bg: '#A8B820', text: '#fff', light: '#C6D16E' },
  rock:     { bg: '#B8A038', text: '#fff', light: '#D1C17D' },
  ghost:    { bg: '#705898', text: '#fff', light: '#A292BC' },
  dragon:   { bg: '#7038F8', text: '#fff', light: '#A27DFA' },
  dark:     { bg: '#705848', text: '#fff', light: '#A29288' },
  steel:    { bg: '#B8B8D0', text: '#333', light: '#D1D1E0' },
  fairy:    { bg: '#EE99AC', text: '#333', light: '#F4BDC9' },
};

export const getTypeColor = (type) =>
  TYPE_COLORS[type?.toLowerCase()] || { bg: '#68A090', text: '#fff', light: '#9DC1B7' };

export const getStatColor = (value) => {
  if (value >= 120) return '#22c55e';
  if (value >= 90)  return '#84cc16';
  if (value >= 60)  return '#eab308';
  if (value >= 40)  return '#f97316';
  return '#ef4444';
};

export const formatStatName = (name) => {
  const map = {
    'hp': 'HP',
    'attack': 'ATK',
    'defense': 'DEF',
    'special-attack': 'Sp.ATK',
    'special-defense': 'Sp.DEF',
    'speed': 'SPD',
  };
  return map[name] || name;
};

export const formatHeight = (dm) => `${(dm / 10).toFixed(1)} m`;
export const formatWeight = (hg) => `${(hg / 10).toFixed(1)} kg`;

export const padId = (id) => String(id).padStart(4, '0');

export const capitalise = (s) =>
  s ? s.charAt(0).toUpperCase() + s.slice(1).replace(/-/g, ' ') : '';
