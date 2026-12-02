import { useState } from 'react';
import toast from 'react-hot-toast';
import { authApi } from '../api/authApi';
import { useAuth } from '../context/AuthContext';
import Avatar from '../components/common/Avatar';
import { extractError } from '../utils/helpers';

export default function Profile() {
  const { user, updateUser } = useAuth();
  const [form, setForm]       = useState({
    fullName:        user?.fullName || '',
    bio:             user?.bio      || '',
    avatarUrl:       user?.avatarUrl|| '',
    currentPassword: '',
    newPassword:     '',
    confirmPassword: '',
  });
  const [errors, setErrors]   = useState({});
  const [saving, setSaving]   = useState(false);
  const [tab, setTab]         = useState('profile');

  function validateProfile() {
    const e = {};
    if (form.newPassword) {
      if (!form.currentPassword) e.currentPassword = 'Enter your current password to change it';
      if (form.newPassword.length < 6) e.newPassword = 'New password must be at least 6 characters';
      if (form.newPassword !== form.confirmPassword) e.confirmPassword = 'Passwords do not match';
    }
    setErrors(e);
    return Object.keys(e).length === 0;
  }

  async function handleSave(e) {
    e.preventDefault();
    if (!validateProfile()) return;
    setSaving(true);
    const payload = {
      fullName:        form.fullName  || null,
      bio:             form.bio       || null,
      avatarUrl:       form.avatarUrl || null,
      currentPassword: form.currentPassword || null,
      newPassword:     form.newPassword     || null,
    };
    try {
      const r = await authApi.updateMe(payload);
      updateUser(r.data.data);
      toast.success('Profile updated!');
      setForm(f => ({ ...f, currentPassword: '', newPassword: '', confirmPassword: '' }));
    } catch (err) { toast.error(extractError(err)); }
    finally { setSaving(false); }
  }

  return (
    <div style={{ maxWidth: 640 }}>
      <div className="page-header">
        <div className="page-header-title">Profile & Settings</div>
      </div>

      {/* Profile card */}
      <div className="card card-body" style={{ display: 'flex', alignItems: 'center', gap: 20, marginBottom: 24 }}>
        <Avatar user={user} size="lg" />
        <div>
          <div style={{ fontSize: 20, fontWeight: 700, color: 'var(--gray-900)' }}>{user?.fullName || user?.username}</div>
          <div style={{ fontSize: 14, color: 'var(--gray-500)' }}>{user?.email}</div>
          <span className={`badge ${user?.role === 'ADMIN' ? 'badge-purple' : 'badge-gray'}`} style={{ marginTop: 6 }}>{user?.role}</span>
        </div>
      </div>

      {/* Tabs */}
      <div className="tabs">
        <button className={`tab-btn${tab==='profile'?' active':''}`} onClick={() => setTab('profile')}>Profile</button>
        <button className={`tab-btn${tab==='password'?' active':''}`} onClick={() => setTab('password')}>Change Password</button>
      </div>

      <div className="card card-body">
        <form onSubmit={handleSave}>
          {tab === 'profile' && (
            <>
              <div className="form-group">
                <label className="form-label">Full Name</label>
                <input className="form-control" placeholder="Your full name"
                  value={form.fullName} onChange={e => setForm({ ...form, fullName: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Bio</label>
                <textarea className="form-control" rows={3} placeholder="Tell your team about yourself…"
                  value={form.bio} onChange={e => setForm({ ...form, bio: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Avatar URL</label>
                <input className="form-control" placeholder="https://…/avatar.png"
                  value={form.avatarUrl} onChange={e => setForm({ ...form, avatarUrl: e.target.value })} />
              </div>
            </>
          )}

          {tab === 'password' && (
            <>
              <div className="form-group">
                <label className="form-label">Current Password</label>
                <input type="password" className={`form-control${errors.currentPassword?' is-invalid':''}`}
                  value={form.currentPassword} onChange={e => setForm({ ...form, currentPassword: e.target.value })} />
                {errors.currentPassword && <span className="form-error">{errors.currentPassword}</span>}
              </div>
              <div className="form-group">
                <label className="form-label">New Password</label>
                <input type="password" className={`form-control${errors.newPassword?' is-invalid':''}`}
                  placeholder="At least 6 characters"
                  value={form.newPassword} onChange={e => setForm({ ...form, newPassword: e.target.value })} />
                {errors.newPassword && <span className="form-error">{errors.newPassword}</span>}
              </div>
              <div className="form-group">
                <label className="form-label">Confirm New Password</label>
                <input type="password" className={`form-control${errors.confirmPassword?' is-invalid':''}`}
                  value={form.confirmPassword} onChange={e => setForm({ ...form, confirmPassword: e.target.value })} />
                {errors.confirmPassword && <span className="form-error">{errors.confirmPassword}</span>}
              </div>
            </>
          )}

          <div style={{ marginTop: 8 }}>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Saving…' : 'Save Changes'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
