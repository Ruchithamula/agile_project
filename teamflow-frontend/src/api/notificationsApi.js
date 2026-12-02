import api from './axios';

export const notificationsApi = {
  getAll:       (params) => api.get('/api/notifications', { params }),
  getUnreadCount: ()     => api.get('/api/notifications/unread-count'),
  markRead:     (id)     => api.patch(`/api/notifications/${id}/read`),
  markAllRead:  ()       => api.patch('/api/notifications/read-all'),
};
