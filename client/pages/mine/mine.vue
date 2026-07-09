<template>
  <view class="page">
    <!-- 已登录 -->
    <view v-if="user">
      <view class="profile-card">
        <view class="profile-bg"></view>
        <view class="profile-content">
          <image class="avatar" src="/static/default-avatar.png" mode="aspectFill" />
          <view class="profile-info">
            <text class="nickname">{{ user.nickname || user.name || user.username }}</text>
            <view class="role-badge">{{ roleMap[user.role] || '普通用户' }}</view>
          </view>
        </view>
        <view class="profile-stats">
          <view class="stat-item">
            <text class="stat-num">{{ user.role === 'club_leader' ? '👑' : '👤' }}</text>
            <text class="stat-label">身份</text>
          </view>
          <view class="stat-divider"></view>
          <view class="stat-item">
            <text class="stat-num">📱</text>
            <text class="stat-label">{{ user.phone || '未绑定' }}</text>
          </view>
        </view>
      </view>

      <view class="menu-section">
        <text class="section-title">常用功能</text>
        <view class="menu">
          <view class="menu-card" @click="goClub" v-if="user?.role==='user'">
            <view class="menu-icon-box blue">
              <text class="menu-icon">🏛️</text>
            </view>
            <view class="menu-info">
              <text class="menu-title">我的社团</text>
              <text class="menu-desc">查看已加入的社团</text>
            </view>
            <text class="menu-arrow">›</text>
          </view>
          <view class="menu-card" @click="goApplyLeader" v-if="user?.role==='user'">
            <view class="menu-icon-box orange-box">
              <text class="menu-icon">👑</text>
            </view>
            <view class="menu-info">
              <text class="menu-title">申请成为社团负责人</text>
              <text class="menu-desc">向无负责人的社团提交申请</text>
            </view>
            <text class="menu-arrow">›</text>
          </view>
          <view class="menu-card" @click="goAct">
            <view class="menu-icon-box green">
              <text class="menu-icon">📅</text>
            </view>
            <view class="menu-info">
              <text class="menu-title">我的社团活动</text>
              <text class="menu-desc">查看社团近期活动</text>
            </view>
            <text class="menu-arrow">›</text>
          </view>
          <view class="menu-card" @click="editInfo">
            <view class="menu-icon-box purple">
              <text class="menu-icon">✏️</text>
            </view>
            <view class="menu-info">
              <text class="menu-title">修改个人信息</text>
              <text class="menu-desc">编辑昵称、手机号等</text>
            </view>
            <text class="menu-arrow">›</text>
          </view>
        </view>
      </view>

      <view class="menu-section">
        <text class="section-title">其他</text>
        <view class="menu">
          <view class="menu-card logout" @click="logout">
            <view class="menu-icon-box red">
              <text class="menu-icon">🚪</text>
            </view>
            <view class="menu-info">
              <text class="menu-title logout-text">退出登录</text>
              <text class="menu-desc">切换账号或退出</text>
            </view>
            <text class="menu-arrow">›</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 未登录 -->
    <view v-if="!user" class="not-login">
      <view class="nl-card" @click="goLogin">
        <text class="nl-icon">🎓</text>
        <text class="nl-title">点击登录</text>
        <text class="nl-sub">登录后使用完整功能</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { myClub } from '@/api/index'
const user = ref(null)
const roleMap = { user:'普通用户', club_leader:'社团负责人', venue_admin:'场地管理员', club_admin:'社团管理员', user_admin:'用户管理员', super_admin:'超级管理员' }

onShow(() => { user.value = uni.getStorageSync('user') })

function goClub() { uni.navigateTo({ url: '/pages/club/my' }) }
function goApplyLeader() { uni.navigateTo({ url: '/pages/leader/apply-leader' }) }
async function goAct() {
  const u = uni.getStorageSync('user')
  if (!u) { uni.showToast({ title: '请先登录', icon: 'none' }); return }
  try {
    const r = await myClub(u.id)
    uni.navigateTo({ url: `/pages/activity/list?clubId=${r.data.id}` })
  } catch (e) {
    uni.showToast({ title: '未加入社团，请先加入', icon: 'none' })
  }
}
function editInfo() { uni.navigateTo({ url: '/pages/mine/edit' }) }
function goLogin() { uni.navigateTo({ url: '/pages/login/login' }) }
function logout() {
  uni.showModal({
    title: '退出登录',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        uni.removeStorageSync('token'); uni.removeStorageSync('user'); uni.removeStorageSync('role')
        user.value = null
        uni.showToast({ title: '已退出' })
        uni.switchTab({ url: '/pages/index/index' })
      }
    }
  })
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f0f2f5; padding-bottom: 40rpx; }

/* Profile Card */
.profile-card { margin: 0; background: #fff; overflow: hidden; }
.profile-bg { height: 120rpx; background: linear-gradient(160deg, #5B8DEF, #4A6CF7, #6C5CE7); }
.profile-content { display: flex; align-items: center; padding: 0 30rpx 30rpx; margin-top: -40rpx; position: relative; z-index: 2; }
.avatar { width: 130rpx; height: 130rpx; border-radius: 50%; border: 5rpx solid #fff; box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.12); background: #e8e8e8; }
.profile-info { margin-left: 24rpx; padding-top: 30rpx; }
.nickname { font-size: 36rpx; font-weight: 800; color: #1a1a2e; display: block; }
.role-badge { display: inline-block; margin-top: 8rpx; padding: 6rpx 20rpx; background: linear-gradient(135deg, #ecf5ff, #e6f0ff); color: #4A6CF7; font-size: 22rpx; border-radius: 20rpx; font-weight: 600; }
.profile-stats { display: flex; align-items: center; padding: 0 30rpx 30rpx; border-bottom: 1rpx solid #f0f0f0; }
.stat-item { flex: 1; text-align: center; }
.stat-num { font-size: 32rpx; display: block; }
.stat-label { font-size: 22rpx; color: #999; margin-top: 4rpx; display: block; }
.stat-divider { width: 1rpx; height: 50rpx; background: #f0f0f0; }

/* Menu */
.menu-section { padding: 24rpx 24rpx 0; }
.section-title { font-size: 24rpx; color: #999; font-weight: 600; margin-bottom: 16rpx; display: block; padding-left: 8rpx; }
.menu { display: flex; flex-direction: column; gap: 12rpx; }
.menu-card { background: #fff; border-radius: 20rpx; padding: 28rpx; display: flex; align-items: center; gap: 16rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04); }
.menu-icon-box { width: 72rpx; height: 72rpx; border-radius: 20rpx; display: flex; align-items: center; justify-content: center; }
.menu-icon-box.blue { background: #ecf5ff; }
.menu-icon-box.green { background: #e8f8ef; }
.menu-icon-box.purple { background: #f3e8ff; }
.menu-icon-box.orange-box { background: #fef5e7; }
.menu-icon-box.red { background: #fff0f0; }
.menu-icon { font-size: 36rpx; }
.menu-info { flex: 1; }
.menu-title { font-size: 28rpx; font-weight: 700; color: #1a1a2e; display: block; }
.menu-title.logout-text { color: #e74c3c; }
.menu-desc { font-size: 22rpx; color: #999; margin-top: 4rpx; display: block; }
.menu-arrow { font-size: 36rpx; color: #ccc; }

/* Not login */
.not-login { display: flex; align-items: center; justify-content: center; min-height: 100vh; padding: 40rpx; background: linear-gradient(160deg, #5B8DEF, #4A6CF7, #6C5CE7); }
.nl-card { text-align: center; background: rgba(255,255,255,0.15); backdrop-filter: blur(20rpx); border-radius: 30rpx; padding: 60rpx 40rpx; border: 1rpx solid rgba(255,255,255,0.2); width: 100%; }
.nl-icon { font-size: 100rpx; display: block; }
.nl-title { font-size: 36rpx; font-weight: 800; color: #fff; display: block; margin-top: 20rpx; }
.nl-sub { font-size: 26rpx; color: rgba(255,255,255,0.7); display: block; margin-top: 12rpx; }
</style>
