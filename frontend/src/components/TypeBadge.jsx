import { getTypeColor, capitalise } from '../utils/pokemon.js';

const TypeBadge = ({ type, size = 'sm' }) => {
  const color = getTypeColor(type);
  const padding = size === 'lg' ? '6px 16px' : '3px 10px';
  const fontSize = size === 'lg' ? '13px' : '11px';

  return (
    <span style={{
      display: 'inline-block',
      padding,
      borderRadius: '50px',
      background: color.bg,
      color: color.text,
      fontSize,
      fontWeight: '600',
      letterSpacing: '0.5px',
      textTransform: 'uppercase',
      userSelect: 'none',
    }}>
      {capitalise(type)}
    </span>
  );
};

export default TypeBadge;
