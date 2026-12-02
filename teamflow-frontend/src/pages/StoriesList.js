import { useEffect, useState, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { storiesApi } from '../api/storiesApi';
import { projectsApi } from '../api/projectsApi';
import Spinner from '../components/common/Spinner';
import EmptyState from '../components/common/EmptyState';
import Modal from '../components/common/Modal';
import ConfirmDialog from '../components/common/ConfirmDialog';
import { StoryStatusBadge, PriorityBadge } from '../components/common/Badge';
import Pagination from '../components/common/Pagination';
import { formatDate, extractError } from '../utils/helpers';

const STATUSES   = ['','BACKLOG','TODO','IN_PROGRESS','DONE'];
const PRIORITIES = ['','LOW','MEDIUM','HIGH','CRITICAL'];
const EMPTY_FORM = { title: '', description: '', priority: 'MEDIUM', status: 'BACKLOG' };

export default function StoriesList() {
  const { projectId } = useParams();
  const navigate      = useNavigate();
  const [project, setProject]       = useState(null);
  const [stories, setStories]       = useState([]);
  const [loading, setLoading]       = useState(true);
  const [page, setPage]             = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [statusF, setStatusF]       = useState('');
  const [priorityF, setPriorityF]   = useState('');
  const [showCreate, setShowCreate] = useState(false);
  const [editTarget, setEditTarget] = useState(null);
  const [delTarget, setDelTarget]   = useState(null);
  const [form, setForm]             = useState(EMPTY_FORM);
  const [formErrors, setFormErrors] = useState({});
  const [saving, setSaving]         = useState(false);
  const [deleting, setDeleting]     = useState(false);

  const load = useCallback(() => {
    setLoading(true);
    Promise.all([
      projectsApi.getById(projectId),
      storiesApi.getByProject(projectId, { page, size: 20, status: statusF || undefined, priority: priorityF || undefined }),
    ]).then(([pr, sr]) => {
      setProject(pr.data.data);
      setStories(sr.data.data.content);
      setTotalPages(sr.data.data.totalPages);
    }).catch(() => toast.error('Failed to load stories'))
      .finally(() => setLoading(false));
  }, [projectId, page, statusF, priorityF]);

  useEffect(() => { load(); }, [load]);

  function openEdit(s) {
    setForm({ title: s.title, description: s.description || '', priority: s.priority, status: s.status });
    setEditTarget(s);
  }

  function validateForm() {
    const e = {};
    if (!form.title.trim() || form.title.length < 2) e.title = 'Title must be at least 2 characters';
    setFormErrors(e);
    return Object.keys(e).length === 0;
  }

  async function handleSave(e) {
    e.preventDefault();
    if (!validateForm()) return;
    setSaving(true);
    try {
      if (editTarget) {
        await storiesApi.update(editTarget.id, form);
        toast.success('Story updated');
        setEditTarget(null);
      } else {
        await storiesApi.create(projectId, form);
        toast.success('Story created');
        setShowCreate(false);
      }
      setForm(EMPTY_FORM);
      load();
    } catch (err) { toast.error(extractError(err)); }
    finally { setSaving(false); }
  }

  async function handleDelete() {
    setDeleting(true);
    try {
      await storiesApi.delete(delTarget.id);
      toast.success('Story deleted');
      setDelTarget(null);
      load();
    } catch (err) { toast.error(extractError(err)); }
    finally { setDeleting(false); }
  }

  if (loading) return <Spinner center />;

  return (
    <div>
      <div className="page-header">
        <div>
          <div style={{ fontSize: 13, color: 'var(--gray-400)', marginBottom: 4, cursor: 'pointer' }} onClick={() => navigate(`/projects/${projectId}`)}>← {project?.name || 'Project'}</div>
          <div className="page-header-title">User Stories</div>
        </div>
        <button className="btn btn-primary" onClick={() => { setForm(EMPTY_FORM); setShowCreate(true); }}>+ New Story</button>
      </div>

      <div className="filter-bar">
        <select className="filter-select" value={statusF} onChange={e => { setStatusF(e.target.value); setPage(0); }}>
          {STATUSES.map(s => <option key={s} value={s}>{s || 'All Statuses'}</option>)}
        </select>
        <select className="filter-select" value={priorityF} onChange={e => { setPriorityF(e.target.value); setPage(0); }}>
          {PRIORITIES.map(p => <option key={p} value={p}>{p || 'All Priorities'}</option>)}
        </select>
      </div>

      {stories.length === 0 ? (
        <EmptyState icon="📖" title="No stories yet" description="Create the first user story for this project."
          action={<button className="btn btn-primary" onClick={() => setShowCreate(true)}>+ Create Story</button>} />
      ) : (
        <>
          <div className="card table-wrap">
            <table>
              <thead><tr><th>Title</th><th>Status</th><th>Priority</th><th>Tasks</th><th>Updated</th><th></th></tr></thead>
              <tbody>
                {stories.map(s => (
                  <tr key={s.id}>
                    <td><span style={{ fontWeight: 500, color: 'var(--primary)', cursor: 'pointer' }} onClick={() => navigate(`/stories/${s.id}`)}>{s.title}</span></td>
                    <td><StoryStatusBadge status={s.status} /></td>
                    <td><PriorityBadge priority={s.priority} /></td>
                    <td style={{ fontSize: 13 }}>{s.completedTaskCount ?? 0}/{s.taskCount ?? 0}</td>
                    <td style={{ fontSize: 13, color: 'var(--gray-500)' }}>{formatDate(s.updatedAt)}</td>
                    <td>
                      <div style={{ display: 'flex', gap: 6 }}>
                        <button className="btn btn-secondary btn-sm" onClick={() => openEdit(s)}>Edit</button>
                        <button className="btn btn-danger btn-sm" onClick={() => setDelTarget(s)}>Delete</button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
        </>
      )}

      {/* Create / Edit Modal */}
      <Modal isOpen={showCreate || !!editTarget} onClose={() => { setShowCreate(false); setEditTarget(null); setFormErrors({}); }} title={editTarget ? 'Edit Story' : 'New User Story'}>
        <form onSubmit={handleSave}>
          <div className="modal-body">
            <div className="form-group"><label className="form-label">Title *</label>
              <input className={`form-control${formErrors.title?' is-invalid':''}`} placeholder="As a user, I want to…"
                value={form.title} onChange={e => setForm({...form, title: e.target.value})} autoFocus />
              {formErrors.title && <span className="form-error">{formErrors.title}</span>}
            </div>
            <div className="form-group"><label className="form-label">Description</label>
              <textarea className="form-control" rows={3} value={form.description} onChange={e => setForm({...form, description: e.target.value})} /></div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
              <div className="form-group"><label className="form-label">Priority</label>
                <select className="form-control" value={form.priority} onChange={e => setForm({...form, priority: e.target.value})}>
                  {PRIORITIES.filter(Boolean).map(p => <option key={p} value={p}>{p}</option>)}
                </select></div>
              <div className="form-group"><label className="form-label">Status</label>
                <select className="form-control" value={form.status} onChange={e => setForm({...form, status: e.target.value})}>
                  {STATUSES.filter(Boolean).map(s => <option key={s} value={s}>{s}</option>)}
                </select></div>
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn btn-secondary" onClick={() => { setShowCreate(false); setEditTarget(null); }}>Cancel</button>
            <button type="submit" className="btn btn-primary" disabled={saving}>{saving ? 'Saving…' : editTarget ? 'Save Changes' : 'Create Story'}</button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog isOpen={!!delTarget} onClose={() => setDelTarget(null)} onConfirm={handleDelete}
        loading={deleting} title="Delete Story" message={`Delete "${delTarget?.title}" and all its tasks?`} />
    </div>
  );
}
