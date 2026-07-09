<script>
export default {
    onLaunch: function() {
        console.log('App Launch')
        // 检查登录状态
        const user = uni.getStorageSync('user')
        if (!user) {
            // 未登录，跳转到登录页
            // uni.reLaunch({ url: '/pages/login/login' })
        }
    },
    onShow: function() {
        console.log('App Show')
    },
    onHide: function() {
        console.log('App Hide')
    }
}
</script>

<style>
/* 全局样式 */
page {
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC',
        'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
    font-size: 14px;
    color: #333;
}
</style>
