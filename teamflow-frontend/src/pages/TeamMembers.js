import { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { usersApi } from '../api/usersApi';
import { useAuth } from '../context/AuthContext';
import Spinner from '../components/common/Spinner';
import EmptyState from '../components/common/EmptyState';
import Avatar from '../components/common/Avatar';
import { formatDate, extractError } from '../utils/helpers';

export default function TeamMembers() {
  const { isAdmin } = useAuth();
  const [users, setUsers]     = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch]   = useState('');
  const [updating, setUpdating] = useState(null);

  function load() {
    setLoading(true);
    usersApi.getAll()
      .then(r => setUsers(r.data.data || []))
      .catch(() => toast.error('Failed to load team members'))
      .finally(() => setLoading(false));
  }

  useEffect(() => { load(); }, []);

  async function handleRoleChange(userId, role) {
    setUpdating(userId);
    try {
      await usersApi.updateRole(userId, role);
      toast.success('Role updated');
      load();
    } catch (err) { toast.error(extractError(err)); }
    finally { setUpdating(null); }
  }

  const filtered = search
    ? users.filter(u => (u.fullName||'').toLowerCase().includes(search.toLowerCase()) || u.username.toLowerCase().includes(search.toLowerCase()) || u.email.toLowerCase().includes(search.toLowerCase()))
    : users;

  return (
    <div>
      <div className="page-header">
        <div>
          <div className="page-header-title">Team Members</div>
          <div className="page-header-sub">{users.length} member{users.length !== 1 ? 's' : ''} in the workspace</div>
        </div>
      </div>

      <div className="filter-bar">
        <input className="search-input" placeholder="🔍  Search by name, username or email…" value={search} onChange={e => setSearch(e.target.value)} />
      </div>

      {loading ? <Spinner center /> : filtered.length === 0 ? (
        <EmptyState icon="👥" title="No members found" />
      ) : (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill,minmax(280px,1fr))', gap: 16 }}>
          {filtered.map(u => (
            <div key={u.id} className="card card-body" style={{ display: 'flex', gap: 14, alignItems: 'flex-start' }}>
              <Avatar user={u} size="lg" />
              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{ fontWeight: 700, fontSize: 15, color: 'var(--gray-900)' }}>{u.fullName || u.username}</div>
                <div style={{ fontSize: 12, color: 'var(--gray-400)', marginBottom: 2 }}>@{u.username}</div>
                <div style={{ fontSize: 13, color: 'var(--gray-500)', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{u.email}</div>
                {u.bio && <div style={{ fontSize: 12, color: 'var(--gray-400)', marginTop: 6 }}>{u.bio}</div>}
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginTop: 10 }}>
                  {isAdmin ? (
                    <select
                      className="filter-select"
                      value={u.role}
                      disabled={updating === u.id}
                      onChange={e => handleRoleChange(u.id, e.target.value)}
                      style={{ fontSize: 12 }}
                    >
                      <option value="MEMBER">MEMBER</option>
                      <option value="ADMIN">ADMIN</option>
                    </select>
                  ) : (
                    <span className={`badge ${u.role === 'ADMIN' ? 'badge-purple' : 'badge-gray'}`}>{u.role}</span>
                  )}
                  <span style={{ fontSize: 11, color: 'var(--gray-400)' }}>Joined {formatDate(u.createdAt)}</span>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
