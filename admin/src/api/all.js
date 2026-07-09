import api from './index'

// 用户
export const login = (username, password) => api.post('/user/login', { username, password })
export const getUserList = () => api.get('/user/list')
export const deleteUser = (id) => api.delete(`/user/${id}`)
export const addUser = (data) => api.post('/user', data)
export const updateUser = (id, data) => api.put(`/user/${id}`, data)

// 社团
export const getClubList = () => api.get('/club/list')
export const addClub = (data) => api.post('/club', data)
export const updateClub = (id, data) => api.put(`/club/${id}`, data)
export const deleteClub = (id) => api.delete(`/club/${id}`)

// 社团成员
export const getMemberList = (clubId) => api.get('/club-member/list', { params: { clubId } })
export const auditMember = (id, status) => api.put(`/club-member/${id}/audit`, { status })

// 场地
export const getVenueList = () => api.get('/venue/list')
export const addVenue = (data) => api.post('/venue', data)
export const updateVenue = (id, data) => api.put(`/venue/${id}`, data)
export const deleteVenue = (id) => api.delete(`/venue/${id}`)

// 活动
export const getActivityList = (clubId) => api.get('/activity/list', { params: { clubId } })
export const auditActivity = (id, status) => api.put(`/activity/${id}/audit`, { status })
export const addActivity = (data) => api.post('/activity', data)
export const deleteActivity = (id) => api.delete(`/activity/${id}`)

// 建议
export const getSuggestionList = (clubId) => api.get('/suggestion/list', { params: { clubId } })
export const replySuggestion = (id, reply) => api.put(`/suggestion/${id}/reply`, { reply })

// 场地建议
export const getVenueSuggestionList = (venueId) => api.get('/venue-suggestion/list', { params: { venueId } })

// 社团负责人管理
export const getLeaderApplications = () => api.get('/leader-application/list')
export const auditLeaderApplication = (id, status) => api.put(`/leader-application/${id}/audit`, { status })
export const getNoLeaderClubs = () => api.get('/leader-application/no-leader-clubs')
export const setClubLeader = (clubId, userId) => api.put(`/club/${clubId}/set-leader`, { userId })
export const removeClubLeader = (clubId) => api.put(`/club/${clubId}/remove-leader`)

// 数据统计
export const getDashboard = () => api.get('/statistics/dashboard')
export const getUserRoleStats = () => api.get('/statistics/user-role')
export const getClubMemberStats = () => api.get('/statistics/club-member-count')
export const getActivityStatusStats = () => api.get('/statistics/activity-status')
