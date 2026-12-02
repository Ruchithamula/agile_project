import api from './axios';

export const tasksApi = {
  getByStory:    (storyId, params) => api.get(`/api/stories/${storyId}/tasks`, { params }),
  getAllByStory:  (storyId)         => api.get(`/api/stories/${storyId}/tasks/all`),
  getById:       (id)              => api.get(`/api/tasks/${id}`),
  create:        (storyId, data)   => api.post(`/api/stories/${storyId}/tasks`, data),
  update:        (id, data)        => api.put(`/api/tasks/${id}`, data),
  updateStatus:  (id, status)      => api.patch(`/api/tasks/${id}/status`, { status }),
  delete:        (id)              => api.delete(`/api/tasks/${id}`),
  getMyTasks:    (params)          => api.get('/api/tasks/my-tasks', { params }),
};
