export default function Pagination({ page, totalPages, onPageChange }) {
  if (totalPages <= 1) return null;
  return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 8, marginTop: 20 }}>
      <button className="btn btn-secondary btn-sm" onClick={() => onPageChange(page - 1)} disabled={page === 0}>‹ Prev</button>
      <span style={{ fontSize: 13, color: 'var(--gray-500)' }}>Page {page + 1} of {totalPages}</span>
      <button className="btn btn-secondary btn-sm" onClick={() => onPageChange(page + 1)} disabled={page >= totalPages - 1}>Next ›</button>
    </div>
  );
}
