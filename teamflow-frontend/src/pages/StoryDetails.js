import { useEffect, useState, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { storiesApi } from '../api/storiesApi';
import { tasksApi } from '../api/tasksApi';
import { projectsApi } from '../api/projectsApi';
import Spinner from '../components/common/Spinner';
import EmptyState from '../components/common/EmptyState';
import Modal from '../components/common/Modal';
import ConfirmDialog from '../components/common/ConfirmDialog';
import { TaskStatusBadge, PriorityBadge, StoryStatusBadge } from '../components/common/Badge';
import Avatar from '../components/common/Avatar';
import { formatDate, isOverdue, extractError } from '../utils/helpers';

const TASK_STATUSES = ['TODO','IN_PROGRESS','REVIEW','COMPLETED'];
const PRIORITIES    = ['LOW','MEDIUM','HIGH','CRITICAL'];
const EMPTY_TASK    = { title: '', description: '', priority: 'MEDIUM', status: 'TODO', dueDate: '', assignedUserId: '' };

export default function StoryDetails() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [story, setStory]           = useState(null);
  const [tasks, setTasks]           = useState([]);
  const [members, setMembers]       = useState([]);
  const [loading, setLoading]       = useState(true);
  const [showTaskModal, setShowTask]= useState(false);
  const [editTask, setEditTask]     = useState(null);
  const [delTask, setDelTask]       = useState(null);
  const [form, setForm]             = useState(EMPTY_TASK);
  const [formErrors, setFormErrors] = useState({});
  const [saving, setSaving]         = useState(false);
  const [deleting, setDeleting]     = useState(false);

  const load = useCallback(() => {
    setLoading(true);
    storiesApi.getById(id).then(r => {
      const s = r.data.data;
      setStory(s);
      return Promise.all([
        tasksApi.getAllByStory(id),
        projectsApi.getMembers(s.projectId),
      ]);
    }).then(([tr, mr]) => {
      setTasks(tr.data.data || []);
      setMembers(mr.data.data || []);
    }).catch(() => toast.error('Failed to load story'))
      .finally(() => setLoading(false));
  }, [id]);

  useEffect(() => { load(); }, [load]);

  function openCreate() { setForm(EMPTY_TASK); setEditTask(null); setShowTask(true); }
  function openEdit(t)  { setForm({ title: t.title, description: t.description||'', priority: t.priority, status: t.status, dueDate: t.dueDate||'', assignedUserId: t.assignedUser?.id||'' }); setEditTask(t); setShowTask(true); }

  function validateTask() {
    const e = {};
    if (!form.title.trim() || form.title.length < 2) e.title = 'Title must be at least 2 characters';
    setFormErrors(e);
    return Object.keys(e).length === 0;
  }

  async function handleSaveTask(e) {
    e.preventDefault();
    if (!validateTask()) return;
    setSaving(true);
    const payload = { ...form, assignedUserId: form.assignedUserId ? Number(form.assignedUserId) : null, dueDate: form.dueDate || null };
    try {
      if (editTask) {
        await tasksApi.update(editTask.id, payload);
        toast.success('Task updated');
      } else {
        await tasksApi.create(id, payload);
        toast.success('Task created');
      }
      setShowTask(false);
      setEditTask(null);
      setForm(EMPTY_TASK);
      load();
    } catch (err) { toast.error(extractError(err)); }
    finally { setSaving(false); }
  }

  async function handleDeleteTask() {
    setDeleting(true);
    try {
      await tasksApi.delete(delTask.id);
      toast.success('Task deleted');
      setDelTask(null);
      load();
    } catch (err) { toast.error(extractError(err)); }
    finally { setDeleting(false); }
  }

  if (loading) return <Spinner center />;
  if (!story)  return <EmptyState icon="❌" title="Story not found" />;

  const pct = story.taskCount > 0 ? Math.round((story.completedTaskCount / story.taskCount) * 100) : 0;

  return (
    <div>
      <div className="page-header">
        <div>
          <div style={{ fontSize: 13, color: 'var(--gray-400)', marginBottom: 4, cursor: 'pointer' }}
            onClick={() => navigate(`/projects/${story.projectId}/stories`)}>← {story.projectName}</div>
          <div className="page-header-title">{story.title}</div>
          <div style={{ display: 'flex', gap: 10, marginTop: 4 }}>
            <StoryStatusBadge status={story.status} />
            <PriorityBadge priority={story.priority} />
          </div>
        </div>
        <button className="btn btn-primary" onClick={openCreate}>+ Add Task</button>
      </div>

      {/* Story info + progress */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr auto', gap: 18, marginBottom: 24 }}>
        <div className="card card-body">
          {story.description && <p style={{ fontSize: 14, color: 'var(--gray-600)', marginBottom: 12 }}>{story.description}</p>}
          <div style={{ display: 'flex', gap: 24, fontSize: 13, color: 'var(--gray-500)' }}>
            <span>Created {formatDate(story.createdAt)}</span>
            <span>Updated {formatDate(story.updatedAt)}</span>
          </div>
        </div>
        <div className="card card-body" style={{ minWidth: 200, display: 'flex', flexDirection: 'column', gap: 10 }}>
          <div style={{ fontSize: 13, fontWeight: 600, color: 'var(--gray-700)' }}>Progress</div>
          <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 13 }}>
            <span>{story.completedTaskCount}/{story.taskCount} done</span>
            <strong style={{ color: 'var(--primary)' }}>{pct}%</strong>
          </div>
          <div className="progress"><div className="progress-bar" style={{ width: `${pct}%` }} /></div>
        </div>
      </div>

      {/* Tasks */}
      {tasks.length === 0 ? (
        <EmptyState icon="✅" title="No tasks yet" description="Break this story into tasks."
          action={<button className="btn btn-primary" onClick={openCreate}>+ Add Task</button>} />
      ) : (
        <div className="card table-wrap">
          <table>
            <thead><tr><th>Task</th><th>Status</th><th>Priority</th><th>Assigned</th><th>Due</th><th></th></tr></thead>
            <tbody>
              {tasks.map(t => (
                <tr key={t.id}>
                  <td>
                    <div style={{ fontWeight: 500 }}>{t.title}</div>
                    {t.description && <div style={{ fontSize: 12, color: 'var(--gray-400)', marginTop: 2 }}>{t.description.slice(0,60)}{t.description.length>60?'…':''}</div>}
                  </td>
                  <td><TaskStatusBadge status={t.status} /></td>
                  <td><PriorityBadge priority={t.priority} /></td>
                  <td>
                    {t.assignedUser ? (
                      <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                        <Avatar user={t.assignedUser} size="sm" />
                        <span style={{ fontSize: 13 }}>{t.assignedUser.fullName || t.assignedUser.username}</span>
                      </div>
                    ) : <span style={{ color: 'var(--gray-300)', fontSize: 13 }}>Unassigned</span>}
                  </td>
                  <td>
                    {t.dueDate ? (
                      <span className={`due-date${isOverdue(t.dueDate, t.status)?' overdue':''}`}>
                        {isOverdue(t.dueDate, t.status) ? '⚠️ ' : ''}{formatDate(t.dueDate)}
                      </span>
                    ) : <span style={{ color: 'var(--gray-300)', fontSize: 13 }}>—</span>}
                  </td>
                  <td>
                    <div style={{ display: 'flex', gap: 6 }}>
                      <button className="btn btn-secondary btn-sm" onClick={() => openEdit(t)}>Edit</button>
                      <button className="btn btn-danger btn-sm" onClick={() => setDelTask(t)}>Del</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Task Create/Edit Modal */}
      <Modal isOpen={showTaskModal} onClose={() => { setShowTask(false); setEditTask(null); setFormErrors({}); }} title={editTask ? 'Edit Task' : 'New Task'}>
        <form onSubmit={handleSaveTask}>
          <div className="modal-body">
            <div className="form-group"><label className="form-label">Title *</label>
              <input className={`form-control${formErrors.title?' is-invalid':''}`} placeholder="Task title"
                value={form.title} onChange={e => setForm({...form, title: e.target.value})} autoFocus />
              {formErrors.title && <span className="form-error">{formErrors.title}</span>}
            </div>
            <div className="form-group"><label className="form-label">Description</label>
              <textarea className="form-control" rows={2} value={form.description} onChange={e => setForm({...form, description: e.target.value})} /></div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
              <div className="form-group"><label className="form-label">Priority</label>
                <select className="form-control" value={form.priority} onChange={e => setForm({...form, priority: e.target.value})}>
                  {PRIORITIES.map(p => <option key={p} value={p}>{p}</option>)}
                </select></div>
              <div className="form-group"><label className="form-label">Status</label>
                <select className="form-control" value={form.status} onChange={e => setForm({...form, status: e.target.value})}>
                  {TASK_STATUSES.map(s => <option key={s} value={s}>{s}</option>)}
                </select></div>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
              <div className="form-group"><label className="form-label">Due Date</label>
                <input type="date" className="form-control" value={form.dueDate} onChange={e => setForm({...form, dueDate: e.target.value})} /></div>
              <div className="form-group"><label className="form-label">Assign To</label>
                <select className="form-control" value={form.assignedUserId} onChange={e => setForm({...form, assignedUserId: e.target.value})}>
                  <option value="">— Unassigned —</option>
                  {members.map(m => <option key={m.userId} value={m.userId}>{m.fullName || m.username}</option>)}
                </select></div>
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn btn-secondary" onClick={() => { setShowTask(false); setEditTask(null); }}>Cancel</button>
            <button type="submit" className="btn btn-primary" disabled={saving}>{saving ? 'Saving…' : editTask ? 'Save Changes' : 'Create Task'}</button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog isOpen={!!delTask} onClose={() => setDelTask(null)} onConfirm={handleDeleteTask}
        loading={deleting} title="Delete Task" message={`Delete task "${delTask?.title}"?`} />
    </div>
  );
}
