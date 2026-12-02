import { useEffect, useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { notificationsApi } from '../../api/notificationsApi';
import Avatar from '../common/Avatar';

const TITLES = {
  '/dashboard':     'Dashboard',
  '/projects':      'Projects',
  '/my-tasks':      'My Tasks',
  '/notifications': 'Notifications',
  '/team':          'Team Members',
  '/profile':       'Profile & Settings',
};

export default function Topbar() {
  const { user } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const [unread, setUnread] = useState(0);

  const title = Object.entries(TITLES).find(([k]) => location.pathname.startsWith(k))?.[1] || 'TeamFlow';

  useEffect(() => {
    notificationsApi.getUnreadCount()
      .then(r => setUnread(r.data?.data || 0))
      .catch(() => {});
    const timer = setInterval(() => {
      notificationsApi.getUnreadCount()
        .then(r => setUnread(r.data?.data || 0))
        .catch(() => {});
    }, 60000);
    return () => clearInterval(timer);
  }, []);

  return (
    <header className="topbar">
      <div className="topbar-left">
        <span className="topbar-title">{title}</span>
      </div>
      <div className="topbar-right">
        <button className="notif-btn" onClick={() => navigate('/notifications')} title="Notifications">
          🔔
          {unread > 0 && <span className="notif-dot" />}
        </button>
        <button
          onClick={() => navigate('/profile')}
          style={{ background: 'none', border: 'none', cursor: 'pointer', padding: 0 }}
          title="Profile"
        >
          <Avatar user={user} size="sm" />
        </button>
      </div>
    </header>
  );
}
