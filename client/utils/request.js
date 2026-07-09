// 后端 API 基地址
const BASE_URL = 'http://127.0.0.1:8080/api'

/**
 * 封装 uni.request，自动带 token
 */
function request(options) {
    return new Promise((resolve, reject) => {
        uni.showLoading({ title: '加载中...', mask: true })

        const token = uni.getStorageSync('token')
        const header = {
            'Content-Type': 'application/json',
            ...options.header
        }
        if (token) header['Authorization'] = `Bearer ${token}`

        uni.request({
            url: BASE_URL + options.url,
            method: options.method || 'GET',
            data: options.data || {},
            header,
            timeout: 10000,
            success: (res) => {
                uni.hideLoading()
                // 401 未登录
                if (res.statusCode === 401) {
                    uni.removeStorageSync('token')
                    uni.removeStorageSync('user')
                    uni.removeStorageSync('role')
                    uni.showToast({ title: '请先登录', icon: 'none' })
                    uni.reLaunch({ url: '/pages/login/login' })
                    return
                }
                const data = res.data
                if (data.code === 200) {
                    resolve(data)
                } else {
                    uni.showToast({ title: data.msg || '请求失败', icon: 'none' })
                    reject(data)
                }
            },
            fail: (err) => {
                uni.hideLoading()
                uni.showToast({ title: '网络错误，请稍后重试', icon: 'none' })
                reject(err)
            }
        })
    })
}

export default request
