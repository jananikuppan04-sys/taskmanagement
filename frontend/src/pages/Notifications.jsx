import { useEffect, useState } from 'react';
import Sidebar from '../components/Sidebar';
import { notificationApi } from '../api';

export default function Notifications() {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);

  async function load() {
    try {
      const r = await notificationApi.list();
      setNotifications(r.data);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, []);

  async function markOne(id) {
    await notificationApi.markRead(id);
    setNotifications(notifications.map(n => n.id === id ? { ...n, isRead: true } : n));
  }

  async function markAll() {
    await notificationApi.markAllRead();
    setNotifications(notifications.map(n => ({ ...n, isRead: true })));
  }

  const unreadCount = notifications.filter(n => !n.isRead).length;

  return (
    <div className="app-layout">
      <Sidebar />
      <div className="main-content">
        <div className="page-header">
          <h1 className="page-title">Notifications {unreadCount > 0 && <span style={{ fontSize: 14, color: 'var(--primary)', marginLeft: 8 }}>({unreadCount} unread)</span>}</h1>
          {unreadCount > 0 && (
            <button className="btn btn-ghost" onClick={markAll}>Mark all as read</button>
          )}
        </div>

        <div className="card" style={{ padding: 0 }}>
          {loading ? (
            <div className="loading">Loading…</div>
          ) : notifications.length === 0 ? (
            <div style={{ padding: 24, textAlign: 'center', color: 'var(--text-muted)' }}>No notifications yet.</div>
          ) : (
            notifications.map(n => (
              <div key={n.id} className={`notif-item ${!n.isRead ? 'unread' : ''}`}>
                {!n.isRead && <div className="notif-dot" />}
                <div style={{ flex: 1 }}>
                  <div className="notif-message">{n.message}</div>
                  <div className="notif-time">{new Date(n.createdAt).toLocaleString()}</div>
                </div>
                {!n.isRead && (
                  <button className="btn btn-ghost btn-sm" onClick={() => markOne(n.id)}>Mark read</button>
                )}
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
}
