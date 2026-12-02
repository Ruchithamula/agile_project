import { useEffect, useState, useCallback } from 'react';
import toast from 'react-hot-toast';
import { notificationsApi } from '../api/notificationsApi';
import Spinner from '../components/common/Spinner';
import EmptyState from '../components/common/EmptyState';
import Pagination from '../components/common/Pagination';
import { timeAgo, extractError } from '../utils/helpers';

const TYPE_ICON = {
  TASK_DUE_SOON:       '⏰',
  TASK_OVERDUE:        '🔥',
  TASK_ASSIGNED:       '📌',
  PROJECT_ADDED:       '📁',
  STORY_UPDATED:       '📖',
  TASK_STATUS_CHANGED: '🔄',
};

export default function Notifications() {
  const [items, setItems]           = useState([]);
  const [loading, setLoading]       = useState(true);
  const [page, setPage]             = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [marking, setMarking]       = useState(false);

  const load = useCallback(() => {
    setLoading(true);
    notificationsApi.getAll({ page, size: 20 })
      .then(r => { setItems(r.data.data.content || []); setTotalPages(r.data.data.totalPages); })
      .catch(() => toast.error('Failed to load notifications'))
      .finally(() => setLoading(false));
  }, [page]);

  useEffect(() => { load(); }, [load]);

  async function markRead(id) {
    try {
      await notificationsApi.markRead(id);
      setItems(prev => prev.map(n => n.id === id ? { ...n, read: true } : n));
    } catch {}
  }

  async function markAllRead() {
    setMarking(true);
    try {
      await notificationsApi.markAllRead();
      setItems(prev => prev.map(n => ({ ...n, read: true })));
      toast.success('All notifications marked as read');
    } catch (err) { toast.error(extractError(err)); }
    finally { setMarking(false); }
  }

  const unreadCount = items.filter(n => !n.read).length;

  return (
    <div>
      <div className="page-header">
        <div>
          <div className="page-header-title">Notifications</div>
          <div className="page-header-sub">{unreadCount > 0 ? `${unreadCount} unread` : 'All caught up!'}</div>
        </div>
        {unreadCount > 0 && (
          <button className="btn btn-secondary" onClick={markAllRead} disabled={marking}>
            {marking ? 'Marking…' : '✓ Mark all as read'}
          </button>
        )}
      </div>

      {loading ? <Spinner center /> : items.length === 0 ? (
        <EmptyState icon="🔔" title="No notifications" description="You're all caught up. Notifications about tasks and projects will appear here." />
      ) : (
        <>
          <div className="card">
            {items.map((n, i) => (
              <div
                key={n.id}
                onClick={() => !n.read && markRead(n.id)}
                style={{
                  display: 'flex', alignItems: 'flex-start', gap: 14, padding: '14px 20px',
                  borderBottom: i < items.length - 1 ? '1px solid var(--gray-100)' : 'none',
                  background: n.read ? '#fff' : 'var(--primary-bg)',
                  cursor: n.read ? 'default' : 'pointer',
                  transition: 'background .15s',
                }}
              >
                <span style={{ fontSize: 22, flexShrink: 0, marginTop: 2 }}>{TYPE_ICON[n.type] || '🔔'}</span>
                <div style={{ flex: 1, minWidth: 0 }}>
                  <div style={{ fontSize: 14, color: 'var(--gray-800)', fontWeight: n.read ? 400 : 600 }}>{n.message}</div>
                  <div style={{ display: 'flex', gap: 12, marginTop: 4, fontSize: 12, color: 'var(--gray-400)' }}>
                    <span>{n.type?.replace(/_/g, ' ')}</span>
                    <span>·</span>
                    <span>{timeAgo(n.createdAt)}</span>
                    {n.taskTitle && <><span>·</span><span>Task: {n.taskTitle}</span></>}
                  </div>
                </div>
                {!n.read && (
                  <div style={{ width: 10, height: 10, borderRadius: '50%', background: 'var(--primary)', flexShrink: 0, marginTop: 6 }} />
                )}
              </div>
            ))}
          </div>
          <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
        </>
      )}
    </div>
  );
}
