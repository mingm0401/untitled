import request from '@/utils/request'

// 用户
export const login = (username, password, role) => request({ url: '/user/login', method: 'POST', data: { username, password, role } })
export const register = (data) => request({ url: '/user/register', method: 'POST', data })
export const getUser = (id) => request({ url: `/user/${id}` })
export const updateUser = (id, data) => request({ url: `/user/${id}`, method: 'PUT', data })
export const wxLogin = (openid) => request({ url: '/user/wx-login', method: 'POST', data: { openid } })
export const wxBind = (username, password, openid) => request({ url: '/user/wx-bind', method: 'POST', data: { username, password, openid } })
export const wxRegister = (openid, nickname) => request({ url: '/user/wx-register', method: 'POST', data: { openid, nickname } })
export const myClub = (userId) => request({ url: `/user/${userId}/club` })

// 社团
export const getClubList = () => request({ url: '/club/list' })
export const getClubDetail = (id) => request({ url: `/club/${id}` })
export const applyClub = (userId, clubId) => request({ url: '/club-member/apply', method: 'POST', data: { userId, clubId } })

// 场地
export const getVenueList = () => request({ url: '/venue/list' })
export const getVenueDetail = (id) => request({ url: `/venue/${id}` })
export const venueCheckin = (userId, venueId) => request({ url: '/checkin', method: 'POST', data: { userId, venueId } })
export const venueSuggest = (data) => request({ url: '/venue-suggestion', method: 'POST', data })

// 活动
export const getActivityList = (clubId) => request({ url: '/activity/list', data: clubId ? { clubId } : {} })
export const applyActivity = (data) => request({ url: '/activity', method: 'POST', data })

// 社团负责人
export const getMemberList = (clubId) => request({ url: '/club-member/list', data: clubId ? { clubId } : {} })
export const auditMember = (id, status) => request({ url: `/club-member/${id}/audit`, method: 'PUT', data: { status } })
export const removeMember = (id) => request({ url: `/club-member/${id}`, method: 'DELETE' })
export const getSuggestions = (clubId) => request({ url: '/suggestion/list', data: clubId ? { clubId } : {} })
export const replySuggestion = (id, reply) => request({ url: `/suggestion/${id}/reply`, method: 'PUT', data: { reply } })
export const addSuggestion = (data) => request({ url: '/suggestion', method: 'POST', data })

// 社团负责人申请
export const getNoLeaderClubs = () => request({ url: '/leader-application/no-leader-clubs' })
export const applyLeader = (userId, clubId) => request({ url: '/leader-application/apply', method: 'POST', data: { userId, clubId } })
