import { NavLink, useNavigate } from 'react-router-dom';
import { clearAuth, getEmail, getName, getRole } from '../api/auth';

export default function Sidebar() {
  const navigate = useNavigate();
  const role = getRole();

  function handleLogout() {
    clearAuth();
    navigate('/login');
  }

  return (
    <div className="sidebar">
      <div className="sidebar-brand">📋 TaskManager</div>
      <nav className="sidebar-nav">
        <NavLink to="/dashboard">🏠 Dashboard</NavLink>
        <NavLink to="/tasks">📝 My Tasks</NavLink>
        <NavLink to="/notifications">🔔 Notifications</NavLink>
        {role === 'ADMIN' && <NavLink to="/admin">⚙️ Admin</NavLink>}
      </nav>
      <div className="sidebar-footer">
        <div className="sidebar-user">
          <strong>{getName()}</strong>
          {getEmail()}
          <div style={{ marginTop: 2, fontSize: 11, color: role === 'ADMIN' ? 'var(--primary)' : 'var(--text-light)' }}>
            {role}
          </div>
        </div>
        <button className="btn btn-ghost btn-sm" style={{ width: '100%' }} onClick={handleLogout}>
          Logout
        </button>
      </div>
    </div>
  );
}
