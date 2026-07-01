import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import Sidebar from '../components/Sidebar';
import { adminApi, taskApi } from '../api';
import { getEmail, isAdmin } from '../api/auth';

export default function TaskForm() {
  const { id } = useParams();
  const isEdit = !!id;
  const navigate = useNavigate();

  const [form, setForm] = useState({
    title: '',
    description: '',
    priority: 'MEDIUM',
    dueDate: '',
  });
  const [users, setUsers] = useState([]);
  const [assigneeId, setAssigneeId] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [task, setTask] = useState(null);

  useEffect(() => {
    if (isAdmin()) {
      adminApi.users().then(r => setUsers(r.data)).catch(() => {});
    }
    if (isEdit) {
      taskApi.get(id).then(r => {
        const t = r.data;
        setTask(t);
        setForm({
          title: t.title || '',
          description: t.description || '',
          priority: t.priority || 'MEDIUM',
          dueDate: t.dueDate ? t.dueDate.slice(0, 16) : '',
        });
        setAssigneeId(t.assignedTo?.id || '');
      }).catch(() => navigate('/tasks'));
    }
  }, [id]);

  const canAssign = isAdmin() || (task && task.createdBy?.email === getEmail());

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const payload = {
        ...form,
        dueDate: form.dueDate || null,
      };
      let savedId;
      if (isEdit) {
        const r = await taskApi.update(id, payload);
        savedId = r.data.id;
        if (canAssign && assigneeId) {
          await taskApi.assign(savedId, assigneeId);
        }
      } else {
        const r = await taskApi.create(payload);
        savedId = r.data.id;
        if (canAssign && assigneeId) {
          await taskApi.assign(savedId, assigneeId);
        }
      }
      navigate(`/tasks/${savedId}`);
    } catch (err) {
      setError(err.response?.data?.error || 'Save failed.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="app-layout">
      <Sidebar />
      <div className="main-content">
        <div className="page-header">
          <h1 className="page-title">{isEdit ? 'Edit Task' : 'Create Task'}</h1>
        </div>
        <div className="card" style={{ maxWidth: 600 }}>
          {error && <div className="alert alert-error">{error}</div>}
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label className="form-label">Title *</label>
              <input
                className="form-input"
                required
                value={form.title}
                onChange={e => setForm({ ...form, title: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label className="form-label">Description</label>
              <textarea
                className="form-textarea"
                value={form.description}
                onChange={e => setForm({ ...form, description: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label className="form-label">Priority</label>
              <select
                className="form-select"
                value={form.priority}
                onChange={e => setForm({ ...form, priority: e.target.value })}
              >
                <option value="LOW">Low</option>
                <option value="MEDIUM">Medium</option>
                <option value="HIGH">High</option>
                <option value="URGENT">Urgent</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Due Date</label>
              <input
                className="form-input"
                type="datetime-local"
                value={form.dueDate}
                onChange={e => setForm({ ...form, dueDate: e.target.value })}
              />
            </div>
            {canAssign && users.length > 0 && (
              <div className="form-group">
                <label className="form-label">Assign To</label>
                <select
                  className="form-select"
                  value={assigneeId}
                  onChange={e => setAssigneeId(e.target.value)}
                >
                  <option value="">— Unassigned —</option>
                  {users.map(u => (
                    <option key={u.id} value={u.id}>{u.name} ({u.email})</option>
                  ))}
                </select>
              </div>
            )}
            <div style={{ display: 'flex', gap: 12 }}>
              <button className="btn btn-primary" disabled={loading}>
                {loading ? 'Saving…' : isEdit ? 'Save Changes' : 'Create Task'}
              </button>
              <button type="button" className="btn btn-ghost" onClick={() => navigate(-1)}>
                Cancel
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
}
