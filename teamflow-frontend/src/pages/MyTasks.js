import { useEffect, useState, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { tasksApi } from '../api/tasksApi';
import Spinner from '../components/common/Spinner';
import EmptyState from '../components/common/EmptyState';
import { TaskStatusBadge, PriorityBadge } from '../components/common/Badge';
import Pagination from '../components/common/Pagination';
import { formatDate, isOverdue, extractError } from '../utils/helpers';

const STATUSES = ['', 'TODO', 'IN_PROGRESS', 'REVIEW', 'COMPLETED'];

export default function MyTasks() {
  const navigate = useNavigate();
  const [tasks, setTasks]           = useState([]);
  const [loading, setLoading]       = useState(true);
  const [page, setPage]             = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [statusF, setStatusF]       = useState('');
  const [updating, setUpdating]     = useState(null);

  const load = useCallback(() => {
    setLoading(true);
    tasksApi.getMyTasks({ page, size: 20, status: statusF || undefined })
      .then(r => { setTasks(r.data.data.content); setTotalPages(r.data.data.totalPages); })
      .catch(() => toast.error('Failed to load tasks'))
      .finally(() => setLoading(false));
  }, [page, statusF]);

  useEffect(() => { load(); }, [load]);

  async function quickStatus(taskId, newStatus) {
    setUpdating(taskId);
    try {
      await tasksApi.updateStatus(taskId, newStatus);
      toast.success('Status updated');
      load();
    } catch (err) { toast.error(extractError(err)); }
    finally { setUpdating(null); }
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <div className="page-header-title">My Tasks</div>
          <div className="page-header-sub">Tasks assigned to you across all projects</div>
        </div>
      </div>

      <div className="filter-bar">
        <select className="filter-select" value={statusF} onChange={e => { setStatusF(e.target.value); setPage(0); }}>
          {STATUSES.map(s => <option key={s} value={s}>{s || 'All Statuses'}</option>)}
        </select>
      </div>

      {loading ? <Spinner center /> : tasks.length === 0 ? (
        <EmptyState icon="✅" title="No tasks" description="You have no tasks assigned to you yet." />
      ) : (
        <>
          <div className="card table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Task</th><th>Project</th><th>Story</th>
                  <th>Status</th><th>Priority</th><th>Due</th><th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {tasks.map(t => (
                  <tr key={t.id}>
                    <td>
                      <div style={{ fontWeight: 500, cursor: 'pointer', color: 'var(--primary)' }}
                        onClick={() => navigate(`/stories/${t.storyId}`)}>{t.title}</div>
                    </td>
                    <td style={{ fontSize: 13, color: 'var(--gray-500)' }}>{t.projectName}</td>
                    <td style={{ fontSize: 13, color: 'var(--gray-500)' }}>{t.storyTitle}</td>
                    <td><TaskStatusBadge status={t.status} /></td>
                    <td><PriorityBadge priority={t.priority} /></td>
                    <td>
                      {t.dueDate ? (
                        <span className={`due-date${isOverdue(t.dueDate, t.status) ? ' overdue' : ''}`}>
                          {isOverdue(t.dueDate, t.status) ? '⚠️ ' : ''}{formatDate(t.dueDate)}
                        </span>
                      ) : <span style={{ color: 'var(--gray-300)' }}>—</span>}
                    </td>
                    <td>
                      {t.status !== 'COMPLETED' && (
                        <select
                          className="filter-select"
                          value={t.status}
                          disabled={updating === t.id}
                          onChange={e => quickStatus(t.id, e.target.value)}
                          style={{ fontSize: 12, padding: '4px 8px' }}
                        >
                          {['TODO','IN_PROGRESS','REVIEW','COMPLETED'].map(s =>
                            <option key={s} value={s}>{s.replace('_',' ')}</option>
                          )}
                        </select>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
        </>
      )}
    </div>
  );
}
