import { useEffect, useState, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { projectsApi } from '../api/projectsApi';
import { storiesApi } from '../api/storiesApi';
import Spinner from '../components/common/Spinner';
import Modal from '../components/common/Modal';
import ConfirmDialog from '../components/common/ConfirmDialog';
import { ProjectStatusBadge, StoryStatusBadge, PriorityBadge } from '../components/common/Badge';
import Avatar from '../components/common/Avatar';
import EmptyState from '../components/common/EmptyState';
import { formatDate, extractError } from '../utils/helpers';

const STATUS_OPTIONS = ['PLANNING','ACTIVE','COMPLETED','ON_HOLD'];

export default function ProjectDetails() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [project, setProject]       = useState(null);
  const [stories, setStories]       = useState([]);
  const [loading, setLoading]       = useState(true);
  const [activeTab, setTab]         = useState('overview');
  const [showEdit, setShowEdit]     = useState(false);
  const [showAddMember, setShowAdd] = useState(false);
  const [availUsers, setAvailUsers] = useState([]);
  const [selectedUser, setSelUser]  = useState('');
  const [form, setForm]             = useState({});
  const [saving, setSaving]         = useState(false);
  const [removingId, setRemovingId] = useState(null);

  const load = useCallback(() => {
    setLoading(true);
    Promise.all([
      projectsApi.getById(id),
      storiesApi.getAllByProject(id),
    ]).then(([pr, sr]) => {
      setProject(pr.data.data);
      setForm({
        name: pr.data.data.name, description: pr.data.data.description || '',
        status: pr.data.data.status, startDate: pr.data.data.startDate || '', deadline: pr.data.data.deadline || '',
      });
      setStories(sr.data.data || []);
    }).catch(() => toast.error('Failed to load project'))
      .finally(() => setLoading(false));
  }, [id]);

  useEffect(() => { load(); }, [load]);

  async function handleEdit(e) {
    e.preventDefault();
    setSaving(true);
    try {
      await projectsApi.update(id, { ...form, startDate: form.startDate || null, deadline: form.deadline || null });
      toast.success('Project updated');
      setShowEdit(false);
      load();
    } catch (err) { toast.error(extractError(err)); }
    finally { setSaving(false); }
  }

  async function openAddMember() {
    try {
      const r = await projectsApi.getUsersNotInProject(id);
      setAvailUsers(r.data.data || []);
      setSelUser('');
      setShowAdd(true);
    } catch { toast.error('Could not load users'); }
  }

  async function handleAddMember() {
    if (!selectedUser) return;
    setSaving(true);
    try {
      await projectsApi.addMember(id, { userId: Number(selectedUser) });
      toast.success('Member added');
      setShowAdd(false);
      load();
    } catch (err) { toast.error(extractError(err)); }
    finally { setSaving(false); }
  }

  async function handleRemoveMember(userId) {
    setRemovingId(userId);
    try {
      await projectsApi.removeMember(id, userId);
      toast.success('Member removed');
      load();
    } catch (err) { toast.error(extractError(err)); }
    finally { setRemovingId(null); }
  }

  if (loading) return <Spinner center />;
  if (!project) return <EmptyState icon="❌" title="Project not found" />;

  const totalTasks = stories.reduce((s, st) => s + (st.taskCount || 0), 0);
  const doneTasks  = stories.reduce((s, st) => s + (st.completedTaskCount || 0), 0);
  const pct        = totalTasks > 0 ? Math.round((doneTasks / totalTasks) * 100) : 0;

  return (
    <div>
      {/* Header */}
      <div className="page-header">
        <div>
          <div style={{ fontSize: 13, color: 'var(--gray-400)', marginBottom: 4, cursor: 'pointer' }} onClick={() => navigate('/projects')}>← Projects</div>
          <div className="page-header-title">{project.name}</div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginTop: 4 }}>
            <ProjectStatusBadge status={project.status} />
            {project.deadline && <span style={{ fontSize: 13, color: 'var(--gray-500)' }}>Deadline: {formatDate(project.deadline)}</span>}
          </div>
        </div>
        <div style={{ display: 'flex', gap: 10 }}>
          <button className="btn btn-secondary" onClick={() => navigate(`/projects/${id}/kanban`)}>📋 Kanban</button>
          <button className="btn btn-secondary" onClick={() => navigate(`/projects/${id}/stories`)}>📖 Stories</button>
          <button className="btn btn-primary" onClick={() => setShowEdit(true)}>Edit</button>
        </div>
      </div>

      {/* Tabs */}
      <div className="tabs">
        {['overview','stories','members'].map(t => (
          <button key={t} className={`tab-btn${activeTab===t?' active':''}`} onClick={() => setTab(t)}>
            {t.charAt(0).toUpperCase()+t.slice(1)}
          </button>
        ))}
      </div>

      {/* Overview */}
      {activeTab === 'overview' && (
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 18 }}>
          <div className="card card-body">
            <h3 style={{ fontSize: 14, fontWeight: 600, marginBottom: 12 }}>Details</h3>
            {project.description && <p style={{ fontSize: 14, color: 'var(--gray-600)', marginBottom: 14 }}>{project.description}</p>}
            <div style={{ display: 'flex', flexDirection: 'column', gap: 8, fontSize: 13 }}>
              <div><span style={{ color: 'var(--gray-500)', width: 100, display: 'inline-block' }}>Owner</span> <strong>{project.owner?.fullName || project.owner?.username}</strong></div>
              <div><span style={{ color: 'var(--gray-500)', width: 100, display: 'inline-block' }}>Start Date</span> <strong>{formatDate(project.startDate)}</strong></div>
              <div><span style={{ color: 'var(--gray-500)', width: 100, display: 'inline-block' }}>Deadline</span> <strong>{formatDate(project.deadline)}</strong></div>
              <div><span style={{ color: 'var(--gray-500)', width: 100, display: 'inline-block' }}>Created</span> <strong>{formatDate(project.createdAt)}</strong></div>
            </div>
          </div>
          <div className="card card-body">
            <h3 style={{ fontSize: 14, fontWeight: 600, marginBottom: 12 }}>Progress</h3>
            <div style={{ marginBottom: 10 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 13, marginBottom: 6 }}>
                <span style={{ color: 'var(--gray-500)' }}>Task completion</span>
                <strong style={{ color: 'var(--primary)' }}>{pct}%</strong>
              </div>
              <div className="progress"><div className="progress-bar" style={{ width: `${pct}%` }} /></div>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10, marginTop: 14 }}>
              {[['Stories',stories.length,'📖'],['Total Tasks',totalTasks,'✅'],['Done',doneTasks,'🎯'],['Remaining',totalTasks-doneTasks,'⏳']].map(([l,v,i]) => (
                <div key={l} style={{ background: 'var(--gray-50)', padding: '12px 14px', borderRadius: 8, border: '1px solid var(--gray-200)' }}>
                  <div style={{ fontSize: 20 }}>{i}</div>
                  <div style={{ fontSize: 22, fontWeight: 700, color: 'var(--gray-900)' }}>{v}</div>
                  <div style={{ fontSize: 12, color: 'var(--gray-500)' }}>{l}</div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* Stories tab */}
      {activeTab === 'stories' && (
        <div>
          <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: 14 }}>
            <button className="btn btn-primary" onClick={() => navigate(`/projects/${id}/stories`)}>Manage Stories →</button>
          </div>
          {stories.length === 0 ? <EmptyState icon="📖" title="No stories yet" description="Add user stories to start planning." /> : (
            <div className="card table-wrap">
              <table>
                <thead><tr><th>Title</th><th>Status</th><th>Priority</th><th>Tasks</th><th>Progress</th></tr></thead>
                <tbody>
                  {stories.map(s => {
                    const p = s.taskCount > 0 ? Math.round((s.completedTaskCount/s.taskCount)*100) : 0;
                    return (
                      <tr key={s.id} style={{ cursor: 'pointer' }} onClick={() => navigate(`/stories/${s.id}`)}>
                        <td style={{ fontWeight: 500 }}>{s.title}</td>
                        <td><StoryStatusBadge status={s.status} /></td>
                        <td><PriorityBadge priority={s.priority} /></td>
                        <td style={{ fontSize: 13 }}>{s.completedTaskCount}/{s.taskCount}</td>
                        <td style={{ width: 120 }}>
                          <div className="progress"><div className="progress-bar" style={{ width: `${p}%` }} /></div>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* Members tab */}
      {activeTab === 'members' && (
        <div>
          <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: 14 }}>
            <button className="btn btn-primary" onClick={openAddMember}>+ Add Member</button>
          </div>
          {project.members?.length === 0 ? <EmptyState icon="👥" title="No members" /> : (
            <div className="card table-wrap">
              <table>
                <thead><tr><th>Member</th><th>Email</th><th>Role</th><th>Joined</th><th></th></tr></thead>
                <tbody>
                  {project.members?.map(m => (
                    <tr key={m.id}>
                      <td><div style={{ display: 'flex', alignItems: 'center', gap: 10 }}><Avatar user={m} size="sm" /><span style={{ fontWeight: 500 }}>{m.fullName || m.username}</span></div></td>
                      <td style={{ fontSize: 13, color: 'var(--gray-500)' }}>{m.email}</td>
                      <td><span className="badge badge-purple">{m.projectRole}</span></td>
                      <td style={{ fontSize: 13, color: 'var(--gray-500)' }}>{formatDate(m.joinedAt)}</td>
                      <td><button className="btn btn-danger btn-sm" disabled={removingId===m.userId} onClick={() => handleRemoveMember(m.userId)}>{removingId===m.userId ? '…' : 'Remove'}</button></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* Edit Modal */}
      <Modal isOpen={showEdit} onClose={() => setShowEdit(false)} title="Edit Project">
        <form onSubmit={handleEdit}>
          <div className="modal-body">
            <div className="form-group"><label className="form-label">Name *</label>
              <input className="form-control" value={form.name} onChange={e => setForm({...form, name: e.target.value})} /></div>
            <div className="form-group"><label className="form-label">Description</label>
              <textarea className="form-control" rows={3} value={form.description} onChange={e => setForm({...form, description: e.target.value})} /></div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
              <div className="form-group"><label className="form-label">Status</label>
                <select className="form-control" value={form.status} onChange={e => setForm({...form, status: e.target.value})}>
                  {STATUS_OPTIONS.map(s => <option key={s} value={s}>{s}</option>)}
                </select></div>
              <div className="form-group"><label className="form-label">Start Date</label>
                <input type="date" className="form-control" value={form.startDate} onChange={e => setForm({...form, startDate: e.target.value})} /></div>
            </div>
            <div className="form-group"><label className="form-label">Deadline</label>
              <input type="date" className="form-control" value={form.deadline} onChange={e => setForm({...form, deadline: e.target.value})} /></div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn btn-secondary" onClick={() => setShowEdit(false)}>Cancel</button>
            <button type="submit" className="btn btn-primary" disabled={saving}>{saving ? 'Saving…' : 'Save Changes'}</button>
          </div>
        </form>
      </Modal>

      {/* Add Member Modal */}
      <Modal isOpen={showAddMember} onClose={() => setShowAdd(false)} title="Add Team Member">
        <div className="modal-body">
          <div className="form-group">
            <label className="form-label">Select a user to add</label>
            <select className="form-control" value={selectedUser} onChange={e => setSelUser(e.target.value)}>
              <option value="">— Choose user —</option>
              {availUsers.map(u => <option key={u.id} value={u.id}>{u.fullName || u.username} ({u.email})</option>)}
            </select>
          </div>
          {availUsers.length === 0 && <p style={{ fontSize: 13, color: 'var(--gray-400)' }}>All users are already project members.</p>}
        </div>
        <div className="modal-footer">
          <button className="btn btn-secondary" onClick={() => setShowAdd(false)}>Cancel</button>
          <button className="btn btn-primary" onClick={handleAddMember} disabled={!selectedUser || saving}>{saving ? 'Adding…' : 'Add Member'}</button>
        </div>
      </Modal>
    </div>
  );
}
