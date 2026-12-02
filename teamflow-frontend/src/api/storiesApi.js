import api from './axios';

export const storiesApi = {
  getByProject:  (projectId, params) => api.get(`/api/projects/${projectId}/stories`, { params }),
  getAllByProject:(projectId)         => api.get(`/api/projects/${projectId}/stories/all`),
  getById:       (id)                => api.get(`/api/stories/${id}`),
  create:        (projectId, data)   => api.post(`/api/projects/${projectId}/stories`, data),
  update:        (id, data)          => api.put(`/api/stories/${id}`, data),
  delete:        (id)                => api.delete(`/api/stories/${id}`),
};
