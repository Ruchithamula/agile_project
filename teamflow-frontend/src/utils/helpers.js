// ── Badge colour helpers ───────────────────────────────────────────────────

export const priorityBadge = (priority) => {
  const map = { LOW: 'badge-blue', MEDIUM: 'badge-yellow', HIGH: 'badge-orange', CRITICAL: 'badge-red' };
  return map[priority] || 'badge-gray';
};

export const taskStatusBadge = (status) => {
  const map = { TODO: 'badge-gray', IN_PROGRESS: 'badge-blue', REVIEW: 'badge-yellow', COMPLETED: 'badge-green' };
  return map[status] || 'badge-gray';
};

export const storyStatusBadge = (status) => {
  const map = { BACKLOG: 'badge-gray', TODO: 'badge-blue', IN_PROGRESS: 'badge-yellow', DONE: 'badge-green' };
  return map[status] || 'badge-gray';
};

export const projectStatusBadge = (status) => {
  const map = { PLANNING: 'badge-blue', ACTIVE: 'badge-green', COMPLETED: 'badge-purple', ON_HOLD: 'badge-yellow' };
  return map[status] || 'badge-gray';
};

// ── Date helpers ──────────────────────────────────────────────────────────

export const formatDate = (dateStr) => {
  if (!dateStr) return '—';
  return new Date(dateStr).toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' });
};

export const formatDateTime = (dateStr) => {
  if (!dateStr) return '—';
  return new Date(dateStr).toLocaleString('en-US', {
    year: 'numeric', month: 'short', day: 'numeric',
    hour: '2-digit', minute: '2-digit',
  });
};

export const isOverdue = (dueDateStr, status) => {
  if (!dueDateStr || status === 'COMPLETED') return false;
  return new Date(dueDateStr) < new Date(new Date().toDateString());
};

export const timeAgo = (dateStr) => {
  if (!dateStr) return '';
  const diff = Date.now() - new Date(dateStr).getTime();
  const mins  = Math.floor(diff / 60000);
  const hours = Math.floor(diff / 3600000);
  const days  = Math.floor(diff / 86400000);
  if (mins < 1)   return 'just now';
  if (mins < 60)  return `${mins}m ago`;
  if (hours < 24) return `${hours}h ago`;
  return `${days}d ago`;
};

// ── Avatar initials ───────────────────────────────────────────────────────

export const getInitials = (name) => {
  if (!name) return '?';
  const parts = name.trim().split(' ');
  if (parts.length === 1) return parts[0][0].toUpperCase();
  return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
};

// ── API error extraction ──────────────────────────────────────────────────

export const extractError = (err) => {
  return err?.response?.data?.message
    || err?.response?.data?.error
    || err?.message
    || 'An unexpected error occurred';
};

// ── Label formatters ──────────────────────────────────────────────────────

export const formatStatus = (s) => s?.replace(/_/g, ' ') || '';
export const formatPriority = (p) => p?.charAt(0) + p?.slice(1).toLowerCase() || '';
