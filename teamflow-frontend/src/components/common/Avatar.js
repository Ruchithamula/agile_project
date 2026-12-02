import { getInitials } from '../../utils/helpers';

const COLORS = ['#6366f1','#8b5cf6','#ec4899','#f59e0b','#10b981','#3b82f6','#ef4444','#14b8a6'];

function colorFor(name) {
  if (!name) return COLORS[0];
  let n = 0;
  for (let i = 0; i < name.length; i++) n += name.charCodeAt(i);
  return COLORS[n % COLORS.length];
}

export default function Avatar({ user, size = '' }) {
  const name = user?.fullName || user?.username || '';
  const cls  = `avatar${size ? ` avatar-${size}` : ''}`;
  return (
    <div className={cls} style={{ background: colorFor(name) }} title={name}>
      {getInitials(name)}
    </div>
  );
}
