import api from './axios';

export const usersApi = {
  getAll:        ()         => api.get('/api/users'),
  getById:       (id)       => api.get(`/api/users/${id}`),
  updateRole:    (id, role) => api.patch(`/api/users/${id}/role`, null, { params: { role } }),
};
