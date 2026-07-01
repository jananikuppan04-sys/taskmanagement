import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import Sidebar from '../components/Sidebar';
import { StatusBadge, PriorityBadge } from '../components/Badges';
import { attachmentApi, commentApi, taskApi } from '../api';
import { getEmail, isAdmin } from '../api/auth';

export default function TaskDetails() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [task, setTask] = useState(null);
  const [history, setHistory] = useState([]);
  const [comments, setComments] = useState([]);
  const [attachments, setAttachments] = useState([]);
  const [newComment, setNewComment] = useState('');
  const [editingComment, setEditingComment] = useState(null);
  const [editContent, setEditContent] = useState('');
  const [file, setFile] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  const email = getEmail();
  const admin = isAdmin();

  async function loadAll() {
    try {
      const [t, h, c, a] = await Promise.all([
        taskApi.get(id),
        taskApi.history(id),
        commentApi.list(id),
        attachmentApi.list(id),
      ]);
      setTask(t.data);
      setHistory(h.data);
      setComments(c.data);
      setAttachments(a.data);
    } catch {
      navigate('/tasks');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { loadAll(); }, [id]);

  if (loading) return <div className="app-layout"><Sidebar /><div className="main-content loading">Loading…</div></div>;
  if (!task) return null;

  const isCreator = task.createdBy?.email === email;
  const isAssignee = task.assignedTo?.email === email;
  const canManage = admin || isCreator;

  async function handleStatusChange(status) {
    try { await taskApi.changeStatus(id, { status }); await loadAll(); }
    catch (e) { setError(e.response?.data?.error || 'Status change failed.'); }
  }
  async function handleClose() {
    try { await taskApi.close(id); await loadAll(); }
    catch (e) { setError(e.response?.data?.error || 'Close failed.'); }
  }
  async function handleReopen() {
    try { await taskApi.reopen(id); await loadAll(); }
    catch (e) { setError(e.response?.data?.error || 'Reopen failed.'); }
  }
  async function handleDelete() {
    if (!confirm('Delete this task?')) return;
    try { await taskApi.delete(id); navigate('/tasks'); }
    catch (e) { setError(e.response?.data?.error || 'Delete failed.'); }
  }
  async function handleAddComment(e) {
    e.preventDefault();
    if (!newComment.trim()) return;
    try { await commentApi.add(id, { content: newComment }); setNewComment(''); await loadAll(); }
    catch (e) { setError(e.response?.data?.error || 'Comment failed.'); }
  }
  async function handleEditComment(commentId) {
    try { await commentApi.edit(id, commentId, { content: editContent }); setEditingComment(null); await loadAll(); }
    catch (e) { setError(e.response?.data?.error || 'Edit failed.'); }
  }
  async function handleDeleteComment(commentId) {
    if (!confirm('Delete comment?')) return;
    try { await commentApi.delete(id, commentId); await loadAll(); }
    catch (e) { setError(e.response?.data?.error || 'Delete failed.'); }
  }
  async function handleUpload(e) {
    e.preventDefault();
    if (!file) return;
    const fd = new FormData();
    fd.append('file', file);
    try { await attachmentApi.upload(id, fd); setFile(null); await loadAll(); }
    catch (e) { setError(e.response?.data?.error || 'Upload failed.'); }
  }
  async function handleDownload(att) {
    try {
      const res = await attachmentApi.download(att.id);
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const a = document.createElement('a');
      a.href = url; a.download = att.originalFileName; a.click();
      window.URL.revokeObjectURL(url);
    } catch { setError('Download failed.'); }
  }
  async function handleDeleteAttachment(attId) {
    if (!confirm('Delete attachment?')) return;
    try { await attachmentApi.delete(attId); await loadAll(); }
    catch (e) { setError(e.response?.data?.error || 'Delete failed.'); }
  }

  return (
    <div className="app-layout">
      <Sidebar />
      <div className="main-content">
        <div className="page-header">
          <div>
            <h1 className="page-title">{task.title}</h1>
            <div style={{ display: 'flex', gap: 8, marginTop: 6 }}>
              <StatusBadge status={task.status} />
              <PriorityBadge priority={task.priority} />
            </div>
          </div>
          <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
            {canManage && <Link to={`/tasks/${id}/edit`} className="btn btn-ghost btn-sm">Edit</Link>}
            {canManage && task.status !== 'CLOSED' && <button className="btn btn-ghost btn-sm" onClick={handleClose}>Close</button>}
            {canManage && task.status === 'CLOSED' && <button className="btn btn-ghost btn-sm" onClick={handleReopen}>Reopen</button>}
            {canManage && <button className="btn btn-danger btn-sm" onClick={handleDelete}>Delete</button>}
          </div>
        </div>

        {error && <div className="alert alert-error">{error}</div>}

        <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: 20 }}>
          <div>
            {/* Details */}
            <div className="card" style={{ marginBottom: 20 }}>
              <h2 style={{ fontSize: 15, fontWeight: 600, marginBottom: 12 }}>Details</h2>
              {task.description && <p style={{ marginBottom: 12, color: 'var(--text-muted)' }}>{task.description}</p>}
              <div className="detail-grid">
                <div className="detail-field"><label>Created By</label><span>{task.createdBy?.name} ({task.createdBy?.email})</span></div>
                <div className="detail-field"><label>Assigned To</label><span>{task.assignedTo ? `${task.assignedTo.name} (${task.assignedTo.email})` : '—'}</span></div>
                <div className="detail-field"><label>Due Date</label><span>{task.dueDate ? new Date(task.dueDate).toLocaleString() : '—'}</span></div>
                <div className="detail-field"><label>Created</label><span>{new Date(task.createdAt).toLocaleString()}</span></div>
                <div className="detail-field"><label>Updated</label><span>{new Date(task.updatedAt).toLocaleString()}</span></div>
                {task.closedAt && <div className="detail-field"><label>Closed</label><span>{new Date(task.closedAt).toLocaleString()}</span></div>}
              </div>

              {/* Status actions for assignee */}
              {isAssignee && task.status !== 'CLOSED' && (
                <div style={{ marginTop: 12, display: 'flex', gap: 8 }}>
                  <button className="btn btn-ghost btn-sm" onClick={() => handleStatusChange('IN_PROGRESS')}>→ In Progress</button>
                  <button className="btn btn-ghost btn-sm" onClick={() => handleStatusChange('COMPLETED')}>✓ Completed</button>
                </div>
              )}
            </div>

            {/* Comments */}
            <div className="card" style={{ marginBottom: 20 }}>
              <h2 style={{ fontSize: 15, fontWeight: 600, marginBottom: 12 }}>Comments ({comments.length})</h2>
              <div className="comment-list">
                {comments.map(c => (
                  <div key={c.id} className="comment-item">
                    <div className="comment-meta">
                      <strong>{c.author?.name}</strong>
                      <span>{new Date(c.createdAt).toLocaleString()}</span>
                      {c.updatedAt !== c.createdAt && <span>(edited)</span>}
                    </div>
                    {editingComment === c.id ? (
                      <div>
                        <textarea className="form-textarea" value={editContent} onChange={e => setEditContent(e.target.value)} style={{ marginBottom: 8 }} />
                        <div style={{ display: 'flex', gap: 8 }}>
                          <button className="btn btn-primary btn-sm" onClick={() => handleEditComment(c.id)}>Save</button>
                          <button className="btn btn-ghost btn-sm" onClick={() => setEditingComment(null)}>Cancel</button>
                        </div>
                      </div>
                    ) : (
                      <p>{c.content}</p>
                    )}
                    {(admin || c.author?.email === email) && editingComment !== c.id && (
                      <div className="comment-actions">
                        {c.author?.email === email && (
                          <button className="btn btn-ghost btn-sm" onClick={() => { setEditingComment(c.id); setEditContent(c.content); }}>Edit</button>
                        )}
                        <button className="btn btn-danger btn-sm" onClick={() => handleDeleteComment(c.id)}>Delete</button>
                      </div>
                    )}
                  </div>
                ))}
              </div>
              <form onSubmit={handleAddComment} style={{ display: 'flex', gap: 8 }}>
                <textarea
                  className="form-textarea"
                  placeholder="Add a comment…"
                  value={newComment}
                  onChange={e => setNewComment(e.target.value)}
                  style={{ flex: 1, minHeight: 60 }}
                />
                <button type="submit" className="btn btn-primary btn-sm" style={{ alignSelf: 'flex-end' }}>Post</button>
              </form>
            </div>

            {/* Attachments */}
            <div className="card">
              <h2 style={{ fontSize: 15, fontWeight: 600, marginBottom: 12 }}>Attachments ({attachments.length})</h2>
              {attachments.map(att => (
                <div key={att.id} className="attachment-item">
                  <div className="attachment-name">{att.originalFileName}</div>
                  <div className="attachment-meta">{att.fileType} · {(att.fileSize / 1024).toFixed(1)} KB</div>
                  <button className="btn btn-ghost btn-sm" onClick={() => handleDownload(att)}>⬇ Download</button>
                  {(admin || isCreator || att.uploadedBy?.email === email) && (
                    <button className="btn btn-danger btn-sm" onClick={() => handleDeleteAttachment(att.id)}>Delete</button>
                  )}
                </div>
              ))}
              <form onSubmit={handleUpload} style={{ marginTop: 12, display: 'flex', gap: 8, alignItems: 'center' }}>
                <input type="file" onChange={e => setFile(e.target.files[0])} style={{ flex: 1 }} />
                <button type="submit" className="btn btn-primary btn-sm" disabled={!file}>Upload</button>
              </form>
            </div>
          </div>

          {/* Task History */}
          <div className="card">
            <h2 style={{ fontSize: 15, fontWeight: 600, marginBottom: 12 }}>History</h2>
            <div className="history-list">
              {history.map(h => (
                <div key={h.id} className="history-item">
                  <div className="history-action">{h.action}</div>
                  <div className="history-detail">{h.details}</div>
                  <div className="history-time">{new Date(h.createdAt).toLocaleDateString()}</div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
