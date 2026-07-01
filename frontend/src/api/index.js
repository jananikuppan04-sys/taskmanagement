import api from './client';

export const authApi = {
  register: (data) => api.post('/api/auth/register', data),
  login: (data) => api.post('/api/auth/login', data),
  me: () => api.get('/api/me'),
};

export const taskApi = {
  list: () => api.get('/api/tasks'),
  get: (id) => api.get(`/api/tasks/${id}`),
  create: (data) => api.post('/api/tasks', data),
  update: (id, data) => api.put(`/api/tasks/${id}`, data),
  delete: (id) => api.delete(`/api/tasks/${id}`),
  assign: (id, userId) => api.put(`/api/tasks/${id}/assign/${userId}`),
  changeStatus: (id, data) => api.put(`/api/tasks/${id}/status`, data),
  close: (id) => api.put(`/api/tasks/${id}/close`),
  reopen: (id) => api.put(`/api/tasks/${id}/reopen`),
  history: (id) => api.get(`/api/tasks/${id}/history`),
};

export const commentApi = {
  list: (taskId) => api.get(`/api/tasks/${taskId}/comments`),
  add: (taskId, data) => api.post(`/api/tasks/${taskId}/comments`, data),
  edit: (taskId, commentId, data) => api.put(`/api/tasks/${taskId}/comments/${commentId}`, data),
  delete: (taskId, commentId) => api.delete(`/api/tasks/${taskId}/comments/${commentId}`),
};

export const attachmentApi = {
  list: (taskId) => api.get(`/api/tasks/${taskId}/attachments`),
  upload: (taskId, formData) =>
    api.post(`/api/tasks/${taskId}/attachments`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }),
  download: (attachmentId) =>
    api.get(`/api/attachments/${attachmentId}/download`, { responseType: 'blob' }),
  delete: (attachmentId) => api.delete(`/api/attachments/${attachmentId}`),
};

export const notificationApi = {
  list: () => api.get('/api/notifications'),
  markRead: (id) => api.put(`/api/notifications/${id}/read`),
  markAllRead: () => api.put('/api/notifications/read-all'),
};

export const adminApi = {
  users: () => api.get('/api/admin/users'),
  taskSummary: () => api.get('/api/admin/reports/task-summary'),
  userPerformance: () => api.get('/api/admin/reports/user-performance'),
};
