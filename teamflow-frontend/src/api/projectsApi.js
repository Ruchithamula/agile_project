import api from './axios';

export const projectsApi = {
  getAll:        (params)         => api.get('/api/projects', { params }),
  getById:       (id)             => api.get(`/api/projects/${id}`),
  create:        (data)           => api.post('/api/projects', data),
  update:        (id, data)       => api.put(`/api/projects/${id}`, data),
  delete:        (id)             => api.delete(`/api/projects/${id}`),

  getMembers:    (id)             => api.get(`/api/projects/${id}/members`),
  addMember:     (id, data)       => api.post(`/api/projects/${id}/members`, data),
  removeMember:  (id, userId)     => api.delete(`/api/projects/${id}/members/${userId}`),

  getUsersNotInProject: (id)      => api.get(`/api/users/not-in-project/${id}`),
};
