import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Chart as ChartJS, ArcElement, Tooltip, Legend, CategoryScale, LinearScale, BarElement } from 'chart.js';
import { Doughnut, Bar } from 'react-chartjs-2';
import { dashboardApi } from '../api/dashboardApi';
import { useAuth } from '../context/AuthContext';
import Spinner from '../components/common/Spinner';
import { TaskStatusBadge, PriorityBadge } from '../components/common/Badge';
import { formatDate, isOverdue } from '../utils/helpers';

ChartJS.register(ArcElement, Tooltip, Legend, CategoryScale, LinearScale, BarElement);

function StatCard({ icon, label, value, iconBg, color }) {
  return (
    <div className="stat-card">
      <div className="stat-card-icon" style={{ background: iconBg }}>
        <span style={{ fontSize: 22 }}>{icon}</span>
      </div>
      <div className="stat-card-value" style={{ color: color || 'var(--gray-900)' }}>{value}</div>
      <div className="stat-card-label">{label}</div>
    </div>
  );
}

export default function Dashboard() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [data, setData]       = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    dashboardApi.get()
      .then(r => setData(r.data.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <Spinner center />;
  if (!data)   return <p style={{ color: 'var(--gray-500)' }}>Could not load dashboard data.</p>;

  const doughnutData = {
    labels: ['Completed', 'In Progress', 'Review', 'To Do'],
    datasets: [{
      data: [data.completedTasks, data.inProgressTasks, data.reviewTasks,
             data.totalTasks - data.completedTasks - data.inProgressTasks - data.reviewTasks],
      backgroundColor: ['#22c55e','#6366f1','#f59e0b','#e5e7eb'],
      borderWidth: 0,
    }],
  };

  const barData = {
    labels: (data.projectSummaries || []).map(p => p.projectName.length > 14 ? p.projectName.slice(0,14)+'…' : p.projectName),
    datasets: [
      { label: 'Completed', data: (data.projectSummaries || []).map(p => p.completedTasks), backgroundColor: '#22c55e', borderRadius: 4 },
      { label: 'Total',     data: (data.projectSummaries || []).map(p => p.totalTasks),     backgroundColor: '#e5e7eb', borderRadius: 4 },
    ],
  };

  return (
    <div>
      {/* Welcome */}
      <div className="page-header">
        <div>
          <div className="page-header-title">👋 Welcome, {user?.fullName || user?.username}!</div>
          <div className="page-header-sub">Here's what's happening across your projects today.</div>
        </div>
      </div>

      {/* Stat cards */}
      <div className="stat-grid">
        <StatCard icon="📁" label="Total Projects"   value={data.totalProjects}   iconBg="#eef2ff" />
        <StatCard icon="🚀" label="Active Projects"  value={data.activeProjects}  iconBg="#dcfce7" color="var(--success)" />
        <StatCard icon="📋" label="Total Stories"    value={data.totalStories}    iconBg="#dbeafe" />
        <StatCard icon="✅" label="Total Tasks"      value={data.totalTasks}      iconBg="#f3f4f6" />
        <StatCard icon="🎯" label="Completed Tasks"  value={data.completedTasks}  iconBg="#dcfce7" color="var(--success)" />
        <StatCard icon="⏳" label="Pending Tasks"    value={data.pendingTasks}    iconBg="#fef3c7" color="var(--warning)" />
        <StatCard icon="🔥" label="Overdue Tasks"    value={data.overdueTasks}    iconBg="#fee2e2" color="var(--danger)" />
        <StatCard icon="📈" label="Completion %"     value={`${data.taskCompletionPercent}%`} iconBg="#eef2ff" color="var(--primary)" />
      </div>

      {/* Charts + My Tasks */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1.4fr', gap: 18, marginBottom: 24 }}>

        {/* Doughnut */}
        <div className="card card-body" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 12 }}>
          <span style={{ fontWeight: 600, fontSize: 14, color: 'var(--gray-700)', alignSelf: 'flex-start' }}>Task Status</span>
          <div style={{ width: 180, height: 180 }}>
            <Doughnut data={doughnutData} options={{ plugins: { legend: { position: 'bottom', labels: { font: { size: 11 } } } }, cutout: '65%' }} />
          </div>
          <div style={{ textAlign: 'center' }}>
            <div style={{ fontSize: 28, fontWeight: 700, color: 'var(--primary)' }}>{data.taskCompletionPercent}%</div>
            <div style={{ fontSize: 12, color: 'var(--gray-500)' }}>Overall completion</div>
          </div>
        </div>

        {/* Bar */}
        <div className="card card-body" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          <span style={{ fontWeight: 600, fontSize: 14, color: 'var(--gray-700)' }}>Project Progress</span>
          {data.projectSummaries?.length > 0 ? (
            <Bar data={barData} options={{
              responsive: true, plugins: { legend: { position: 'bottom', labels: { font: { size: 11 } } } },
              scales: { x: { stacked: false }, y: { beginAtZero: true } },
            }} />
          ) : <p style={{ color: 'var(--gray-400)', fontSize: 13 }}>No project data yet.</p>}
        </div>

        {/* My Tasks */}
        <div className="card">
          <div className="card-header">
            <span className="card-title">My Pending Tasks</span>
            <button className="btn btn-ghost btn-sm" onClick={() => navigate('/my-tasks')}>View all →</button>
          </div>
          <div className="card-body" style={{ padding: '12px 22px' }}>
            {data.myPendingTasks?.length === 0
              ? <p style={{ color: 'var(--gray-400)', fontSize: 13 }}>No pending tasks 🎉</p>
              : data.myPendingTasks.map(task => (
                <div key={task.id} style={{ display: 'flex', alignItems: 'center', gap: 10, padding: '8px 0', borderBottom: '1px solid var(--gray-100)' }}>
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <div style={{ fontSize: 13, fontWeight: 500, color: 'var(--gray-800)', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{task.title}</div>
                    <div style={{ fontSize: 11, color: isOverdue(task.dueDate, task.status) ? 'var(--danger)' : 'var(--gray-400)', marginTop: 2 }}>
                      {task.dueDate ? `Due ${formatDate(task.dueDate)}` : 'No due date'}
                    </div>
                  </div>
                  <TaskStatusBadge status={task.status} />
                </div>
              ))}
          </div>
        </div>
      </div>

      {/* Project Summaries */}
      {data.projectSummaries?.length > 0 && (
        <div className="card">
          <div className="card-header">
            <span className="card-title">Project Overview</span>
            <button className="btn btn-ghost btn-sm" onClick={() => navigate('/projects')}>All projects →</button>
          </div>
          <div className="card-body" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill,minmax(240px,1fr))', gap: 16 }}>
            {data.projectSummaries.map(p => (
              <div key={p.projectId}
                style={{ padding: '14px 16px', background: 'var(--gray-50)', borderRadius: 10, border: '1px solid var(--gray-200)', cursor: 'pointer' }}
                onClick={() => navigate(`/projects/${p.projectId}`)}>
                <div style={{ fontWeight: 600, fontSize: 14, marginBottom: 8, color: 'var(--gray-800)' }}>{p.projectName}</div>
                <div className="progress" style={{ marginBottom: 6 }}>
                  <div className="progress-bar" style={{ width: `${p.completionPercent}%` }} />
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 12, color: 'var(--gray-500)' }}>
                  <span>{p.completedTasks}/{p.totalTasks} tasks</span>
                  <span style={{ fontWeight: 600, color: 'var(--primary)' }}>{p.completionPercent}%</span>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
