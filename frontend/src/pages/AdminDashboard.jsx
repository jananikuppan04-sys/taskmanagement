import { useEffect, useState } from 'react';
import Sidebar from '../components/Sidebar';
import { adminApi } from '../api';

export default function AdminDashboard() {
  const [users, setUsers] = useState([]);
  const [summary, setSummary] = useState(null);
  const [performance, setPerformance] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      adminApi.users(),
      adminApi.taskSummary(),
      adminApi.userPerformance(),
    ]).then(([u, s, p]) => {
      setUsers(u.data);
      setSummary(s.data);
      setPerformance(p.data);
    }).catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="app-layout"><Sidebar /><div className="main-content loading">Loading…</div></div>;

  return (
    <div className="app-layout">
      <Sidebar />
      <div className="main-content">
        <div className="page-header">
          <h1 className="page-title">Admin Dashboard</h1>
        </div>

        {/* Task Summary */}
        {summary && (
          <div style={{ marginBottom: 24 }}>
            <h2 style={{ fontSize: 16, fontWeight: 600, marginBottom: 12 }}>Task Summary</h2>
            <div className="card-grid">
              <div className="stat-card"><div className="stat-value">{summary.totalTasks}</div><div className="stat-label">Total</div></div>
              <div className="stat-card"><div className="stat-value">{summary.openTasks}</div><div className="stat-label">Open</div></div>
              <div className="stat-card"><div className="stat-value">{summary.inProgressTasks}</div><div className="stat-label">In Progress</div></div>
              <div className="stat-card"><div className="stat-value">{summary.completedTasks}</div><div className="stat-label">Completed</div></div>
              <div className="stat-card"><div className="stat-value">{summary.closedTasks}</div><div className="stat-label">Closed</div></div>
              <div className="stat-card">
                <div className="stat-value" style={{ color: summary.overdueTasks > 0 ? 'var(--danger)' : undefined }}>
                  {summary.overdueTasks}
                </div>
                <div className="stat-label">Overdue</div>
              </div>
            </div>
          </div>
        )}

        {/* Users Table */}
        <div className="card" style={{ marginBottom: 24 }}>
          <h2 style={{ fontSize: 16, fontWeight: 600, marginBottom: 12 }}>All Users ({users.length})</h2>
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Name</th><th>Email</th><th>Role</th></tr>
              </thead>
              <tbody>
                {users.map(u => (
                  <tr key={u.id}>
                    <td>{u.name}</td>
                    <td>{u.email}</td>
                    <td>
                      <span className={`badge ${u.role === 'ADMIN' ? 'badge-high' : 'badge-open'}`}>{u.role}</span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        {/* User Performance */}
        <div className="card">
          <h2 style={{ fontSize: 16, fontWeight: 600, marginBottom: 12 }}>User Performance</h2>
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Name</th><th>Email</th><th>Assigned</th><th>Completed</th><th>Open</th></tr>
              </thead>
              <tbody>
                {performance.map(p => (
                  <tr key={p.userId}>
                    <td>{p.name}</td>
                    <td>{p.email}</td>
                    <td>{p.assignedTaskCount}</td>
                    <td style={{ color: 'var(--success)' }}>{p.completedTaskCount}</td>
                    <td>{p.openTaskCount}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}
