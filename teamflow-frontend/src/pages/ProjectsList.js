import { useEffect, useState, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { projectsApi } from '../api/projectsApi';
import Spinner from '../components/common/Spinner';
import EmptyState from '../components/common/EmptyState';
import Modal from '../components/common/Modal';
import ConfirmDialog from '../components/common/ConfirmDialog';
import { ProjectStatusBadge } from '../components/common/Badge';
import Pagination from '../components/common/Pagination';
import { formatDate, extractError } from '../utils/helpers';

const STATUS_OPTIONS = ['', 'PLANNING', 'ACTIVE', 'COMPLETED', 'ON_HOLD'];

const EMPTY_FORM = { name: '', description: '', status: 'PLANNING', startDate: '', deadline: '' };

export default function ProjectsList() {
  const navigate = useNavigate();
  const [projects, setProjects]     = useState([]);
  const [loading, setLoading]       = useState(true);
  const [page, setPage]             = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [statusFilter, setStatus]   = useState('');
  const [search, setSearch]         = useState('');
  const [showCreate, setShowCreate] = useState(false);
  const [delTarget, setDelTarget]   = useState(null);
  const [form, setForm]             = useState(EMPTY_FORM);
  const [formErrors, setFormErrors] = useState({});
  const [saving, setSaving]         = useState(false);
  const [deleting, setDeleting]     = useState(false);

  const load = useCallback(() => {
    setLoading(true);
    projectsApi.getAll({ page, size: 10, status: statusFilter || undefined })
      .then(r => {
        setProjects(r.data.data.content);
        setTotalPages(r.data.data.totalPages);
      })
      .catch(() => toast.error('Failed to load projects'))
      .finally(() => setLoading(false));
  }, [page, statusFilter]);

  useEffect(() => { load(); }, [load]);

  function validateForm() {
    const e = {};
    if (!form.name.trim() || form.name.length < 2) e.name = 'Name must be at least 2 characters';
    setFormErrors(e);
    return Object.keys(e).length === 0;
  }

  async function handleCreate(e) {
    e.preventDefault();
    if (!validateForm()) return;
    setSaving(true);
    try {
      await projectsApi.create({ ...form, startDate: form.startDate || null, deadline: form.deadline || null });
      toast.success('Project created!');
      setShowCreate(false);
      setForm(EMPTY_FORM);
      load();
    } catch (err) { toast.error(extractError(err)); }
    finally { setSaving(false); }
  }

  async function handleDelete() {
    setDeleting(true);
    try {
      await projectsApi.delete(delTarget.id);
      toast.success('Project deleted');
      setDelTarget(null);
      load();
    } catch (err) { toast.error(extractError(err)); }
    finally { setDeleting(false); }
  }

  const filtered = search
    ? projects.filter(p => p.name.toLowerCase().includes(search.toLowerCase()))
    : projects;

  return (
    <div>
      <div className="page-header">
        <div>
          <div className="page-header-title">Projects</div>
          <div className="page-header-sub">All projects you have access to</div>
        </div>
        <button className="btn btn-primary" onClick={() => setShowCreate(true)}>+ New Project</button>
      </div>

      {/* Filters */}
      <div className="filter-bar">
        <input className="search-input" placeholder="🔍  Search projects…" value={search} onChange={e => setSearch(e.target.value)} />
        <select className="filter-select" value={statusFilter} onChange={e => { setStatus(e.target.value); setPage(0); }}>
          {STATUS_OPTIONS.map(s => <option key={s} value={s}>{s || 'All Statuses'}</option>)}
        </select>
      </div>

      {loading ? <Spinner center /> : filtered.length === 0 ? (
        <EmptyState icon="📁" title="No projects yet" description="Create your first project to get started."
          action={<button className="btn btn-primary" onClick={() => setShowCreate(true)}>+ Create Project</button>} />
      ) : (
        <>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill,minmax(300px,1fr))', gap: 18 }}>
            {filtered.map(p => (
              <div key={p.id} className="card" style={{ cursor: 'pointer', transition: 'transform .15s, box-shadow .15s' }}
                onMouseOver={e => e.currentTarget.style.transform = 'translateY(-2px)'}
                onMouseOut={e => e.currentTarget.style.transform = ''}
                onClick={() => navigate(`/projects/${p.id}`)}>
                <div className="card-body">
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 10 }}>
                    <h3 style={{ fontSize: 15, fontWeight: 700, color: 'var(--gray-900)', flex: 1 }}>{p.name}</h3>
                    <ProjectStatusBadge status={p.status} />
                  </div>
                  {p.description && <p style={{ fontSize: 13, color: 'var(--gray-500)', marginBottom: 12, display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>{p.description}</p>}
                  <div style={{ display: 'flex', gap: 16, fontSize: 12, color: 'var(--gray-400)', marginBottom: 12 }}>
                    {p.startDate && <span>📅 {formatDate(p.startDate)}</span>}
                    {p.deadline  && <span>🏁 {formatDate(p.deadline)}</span>}
                  </div>
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                    <div style={{ fontSize: 12, color: 'var(--gray-500)' }}>
                      {p.storyCount ?? 0} stories · {p.members?.length ?? 0} members
                    </div>
                    <button className="btn btn-danger btn-sm" onClick={e => { e.stopPropagation(); setDelTarget(p); }}>Delete</button>
                  </div>
                </div>
              </div>
            ))}
          </div>
          <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
        </>
      )}

      {/* Create Modal */}
      <Modal isOpen={showCreate} onClose={() => { setShowCreate(false); setFormErrors({}); setForm(EMPTY_FORM); }} title="Create New Project">
        <form onSubmit={handleCreate}>
          <div className="modal-body">
            <div className="form-group">
              <label className="form-label">Project Name *</label>
              <input className={`form-control${formErrors.name ? ' is-invalid' : ''}`} placeholder="e.g. Website Redesign"
                value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} autoFocus />
              {formErrors.name && <span className="form-error">{formErrors.name}</span>}
            </div>
            <div className="form-group">
              <label className="form-label">Description</label>
              <textarea className="form-control" rows={3} placeholder="What is this project about?"
                value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} />
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
              <div className="form-group">
                <label className="form-label">Status</label>
                <select className="form-control" value={form.status} onChange={e => setForm({ ...form, status: e.target.value })}>
                  {STATUS_OPTIONS.filter(Boolean).map(s => <option key={s} value={s}>{s}</option>)}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Start Date</label>
                <input type="date" className="form-control" value={form.startDate} onChange={e => setForm({ ...form, startDate: e.target.value })} />
              </div>
            </div>
            <div className="form-group">
              <label className="form-label">Deadline</label>
              <input type="date" className="form-control" value={form.deadline} onChange={e => setForm({ ...form, deadline: e.target.value })} />
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn btn-secondary" onClick={() => setShowCreate(false)}>Cancel</button>
            <button type="submit" className="btn btn-primary" disabled={saving}>{saving ? 'Creating…' : 'Create Project'}</button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog isOpen={!!delTarget} onClose={() => setDelTarget(null)} onConfirm={handleDelete}
        loading={deleting} title="Delete Project"
        message={`Are you sure you want to delete "${delTarget?.name}"? This will permanently remove all stories and tasks.`} />
    </div>
  );
}
