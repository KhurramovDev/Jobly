import api from './api'

export const authService = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
}

export const jobService = {
  search: (params) => api.get('/jobs', { params }),
  getById: (id) => api.get(`/jobs/${id}`),
  create: (data) => api.post('/jobs', data),
  update: (id, data) => api.put(`/jobs/${id}`, data),
  delete: (id) => api.delete(`/jobs/${id}`),
  getMyJobs: () => api.get('/jobs/my-jobs'),
}

export const resumeService = {
  save: (data) => api.post('/resumes', data),
  getMe: () => api.get('/resumes/me'),
}

export const applicationService = {
  apply: (jobId) => api.post(`/applications/job/${jobId}`),
  getMyApplications: () => api.get('/applications/my-applications'),
  getJobApplicants: (jobId) => api.get(`/applications/job/${jobId}/applicants`),
  getEmployerApplications: () => api.get('/applications/employer'),
  updateStatus: (id, status) => api.put(`/applications/${id}/status`, { status }),
}

export const adminService = {
  getDashboardStats: () => api.get('/admin/dashboard-stats'),
  getAllJobs: () => api.get('/admin/jobs'),
  deleteJob: (id) => api.delete(`/admin/jobs/${id}`),
  getAllApplications: () => api.get('/admin/applications'),
}
