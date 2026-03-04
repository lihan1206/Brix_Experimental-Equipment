import axios from 'axios'

const api = axios.create({
    baseURL: '/api',
    headers: {
        'Content-Type': 'application/json'
    }
})

export const authApi = {
    login: (data) => api.post('/auth/login', data)
}

export const equipmentApi = {
    getAll: () => api.get('/equipment'),
    getById: (id) => api.get(`/equipment/${id}`),
    create: (data) => api.post('/equipment', data),
    update: (id, data) => api.put(`/equipment/${id}`, data),
    delete: (id) => api.delete(`/equipment/${id}`),
    search: (params) => api.get('/equipment/search', { params })
}

export const borrowApi = {
    getAll: () => api.get('/borrow'),
    borrow: (data) => api.post('/borrow', data),
    return: (id) => api.post(`/borrow/${id}/return`)
}

export const repairApi = {
    getAll: () => api.get('/repair'),
    getScrapRecords: () => api.get('/repair/scrap'),
    report: (data) => api.post('/repair', data),
    complete: (id) => api.post(`/repair/${id}/complete`),
    scrap: (id, data) => api.post(`/repair/scrap/${id}`, data)
}

export const consumableApi = {
    getPlans: () => api.get('/consumables/plans'),
    createPlan: (data) => api.post('/consumables/plans', data),
    approvePlan: (id) => api.post(`/consumables/plans/${id}/approve`),
    rejectPlan: (id) => api.post(`/consumables/plans/${id}/reject`),
    getUsage: () => api.get('/consumables/usage'),
    registerUsage: (data) => api.post('/consumables/usage', data),
    approveUsage: (id) => api.post(`/consumables/usage/${id}/approve`),
    rejectUsage: (id) => api.post(`/consumables/usage/${id}/reject`),
    getComparison: (params) => api.get('/consumables/statistics/comparison', { params }),
    getUnpurchased: (params) => api.get('/consumables/statistics/unpurchased', { params })
}

export const governanceApi = {
    getWarrantyAlerts: () => api.get('/governance/alerts/warranty'),
    getMaintenanceTasks: () => api.get('/governance/maintenance'),
    createMaintenanceTask: (data) => api.post('/governance/maintenance', data),
    completeMaintenanceTask: (id) => api.post(`/governance/maintenance/${id}/complete`),
    deleteMaintenanceTask: (id) => api.delete(`/governance/maintenance/${id}`)
}

export const statisticsApi = {
    getStatistics: (params) => api.get('/statistics', { params })
}

export default api
