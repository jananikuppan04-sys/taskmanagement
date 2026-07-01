import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Sidebar from '../components/Sidebar';
import { adminApi, notificationApi, taskApi } from '../api';
import { isAdmin, getEmail } from '../api/auth';

export default function Dashboard() {
  const [summary, setSummary] = useState(null);
  const [notifications, setNotifications] = useState([]);
  const [taskCount, setTaskCount] = useState(0);

  useEffect(() => {
    taskApi.list().then(r => setTaskCount(r.data.length)).catch(() => {});
    notificationApi.list().then(r => setNotifications(r.data.slice(0, 5))).catch(() => {});
    if (isAdmin()) {
      adminApi.taskSummary().then(r => setSummary(r.data)).catch(() => {});
    }
  }, []);

  const unreadCount = notifications.filter(n => !n.isRead).length;

  return (
    <div className="app-layout">
      <Sidebar />
      <div className="main-content">
        <div className="page-header">
          <h1 className="page-title">Dashboard</h1>
          <Link to="/tasks/new" className="btn btn-primary">+ New Task</Link>
        </div>

        {/* Summary Cards */}
        <div className="card-grid">
          {isAdmin() && summary ? (
            <>
              <div className="stat-card"><div className="stat-value">{summary.totalTasks}</div><div className="stat-label">Total Tasks</div></div>
              <div className="stat-card"><div className="stat-value">{summary.openTasks}</div><div className="stat-label">Open</div></div>
              <div className="stat-card"><div className="stat-value">{summary.inProgressTasks}</div><div className="stat-label">In Progress</div></div>
              <div className="stat-card"><div className="stat-value">{summary.completedTasks}</div><div className="stat-label">Completed</div></div>
              <div className="stat-card"><div className="stat-value">{summary.closedTasks}</div><div className="stat-label">Closed</div></div>
              <div className="stat-card"><div className="stat-value" style={{ color: summary.overdueTasks > 0 ? 'var(--danger)' : undefined }}>{summary.overdueTasks}</div><div className="stat-label">Overdue</div></div>
            </>
          ) : (
            <div className="stat-card"><div className="stat-value">{taskCount}</div><div className="stat-label">My Tasks</div></div>
          )}
          <div className="stat-card">
            <div className="stat-value" style={{ color: unreadCount > 0 ? 'var(--warning)' : undefined }}>{unreadCount}</div>
            <div className="stat-label">Unread Notifications</div>
          </div>
        </div>

        {/* Recent Notifications */}
        <div className="card" style={{ marginBottom: 24 }}>
          <div className="page-header" style={{ marginBottom: 12 }}>
            <h2 style={{ fontSize: 16, fontWeight: 600 }}>Recent Notifications</h2>
            <Link to="/notifications" style={{ fontSize: 12, color: 'var(--primary)' }}>View all</Link>
          </div>
          {notifications.length === 0 ? (
            <p style={{ color: 'var(--text-muted)', fontSize: 13 }}>No notifications yet.</p>
          ) : (
            notifications.map(n => (
              <div key={n.id} className={`notif-item ${!n.isRead ? 'unread' : ''}`}>
                {!n.isRead && <div className="notif-dot" />}
                <div>
                  <div className="notif-message">{n.message}</div>
                  <div className="notif-time">{new Date(n.createdAt).toLocaleString()}</div>
                </div>
              </div>
            ))
          )}
        </div>

        {/* Quick Links */}
        <div className="card">
          <h2 style={{ fontSize: 16, fontWeight: 600, marginBottom: 12 }}>Quick Links</h2>
          <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap' }}>
            <Link to="/tasks" className="btn btn-ghost">View My Tasks</Link>
            <Link to="/tasks/new" className="btn btn-primary">Create Task</Link>
            {isAdmin() && <Link to="/admin" className="btn btn-ghost">Admin Panel</Link>}
          </div>
        </div>
      </div>
    </div>
  );
}
