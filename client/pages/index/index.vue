<template>
  <view class="page">
    <!-- 普通用户 -->
    <view v-if="role==='user'">
      <view class="hero">
        <text class="hero-icon">🏛️</text>
        <text class="hero-title">发现社团</text>
        <text class="hero-sub">找到你感兴趣的社团，立即加入</text>
      </view>
      <view class="section">
        <view class="club-card" v-for="c in clubs" :key="c.id" @click="goClub(c)">
          <view class="card-header">
            <view class="club-avatar">{{ c.name.charAt(0) }}</view>
            <view class="card-title-area">
              <text class="cname">{{ c.name }}</text>
              <text class="cleader">👤 {{ c.leaderName }}</text>
            </view>
            <text class="arrow">›</text>
          </view>
          <text class="cdesc">{{ c.description }}</text>
        </view>
      </view>
      <view v-if="!clubs.length" class="empty">暂无社团，敬请期待</view>
      <view v-if="myClubId" class="my-bar" @click="goMyClub">
        <text class="my-bar-icon">✅</text>
        <text class="my-bar-text">已加入社团，点击查看详情</text>
        <text class="my-bar-arrow">→</text>
      </view>
    </view>

    <!-- 社团负责人 -->
    <view v-if="role==='club_leader'">
      <view class="hero leader-hero">
        <text class="hero-icon">👑</text>
        <text class="hero-title">负责人面板</text>
        <text class="hero-sub">管理你的社团，让一切井然有序</text>
      </view>
      <view class="grid">
        <view class="gitem" @click="go('/pages/leader/activity-apply')">
          <view class="gi-icon gi-blue">📝</view>
          <text class="gi-text">活动申请</text>
          <text class="gi-sub">发布新活动</text>
        </view>
        <view class="gitem" @click="go('/pages/leader/members')">
          <view class="gi-icon gi-green">👥</view>
          <text class="gi-text">成员管理</text>
          <text class="gi-sub">审核管理成员</text>
        </view>
        <view class="gitem" @click="go('/pages/leader/suggestions')">
          <view class="gi-icon gi-orange">💬</view>
          <text class="gi-text">建议管理</text>
          <text class="gi-sub">回复成员建议</text>
        </view>
        <view class="gitem" @click="goLeaderAct">
          <view class="gi-icon gi-purple">📅</view>
          <text class="gi-text">社团活动</text>
          <text class="gi-sub">查看活动列表</text>
        </view>
      </view>
    </view>

    <!-- 未登录 -->
    <view v-if="!role" class="welcome" @click="go('/pages/login/login')">
      <view class="welcome-card">
        <text class="welcome-icon">🎓</text>
        <text class="welcome-title">校园社团管理平台</text>
        <text class="welcome-sub">点击登录，开启社团之旅</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getClubList, myClub } from '@/api/index'

const role = ref('')
const clubs = ref([])
const myClubId = ref(null)

onShow(() => {
  role.value = uni.getStorageSync('role') || ''
  const user = uni.getStorageSync('user')
  if (role.value === 'user') {
    getClubList().then(r => { clubs.value = r.data })
    if (user) {
      myClub(user.id).then(r => { myClubId.value = r.data?.id }).catch(() => {})
    }
  }
})

function goClub(c) { uni.navigateTo({ url: `/pages/club/detail?id=${c.id}` }) }
function goMyClub() { uni.navigateTo({ url: '/pages/club/my' }) }
function go(url) { uni.navigateTo({ url }) }
async function goLeaderAct() {
  const u = uni.getStorageSync('user')
  if (!u) { uni.showToast({ title: '请先登录', icon: 'none' }); return }
  try {
    const r = await myClub(u.id)
    uni.navigateTo({ url: `/pages/activity/list?clubId=${r.data.id}` })
  } catch (e) {
    uni.showToast({ title: '未找到社团', icon: 'none' })
  }
}
</script>

<style scoped>
.page { padding-bottom: 40rpx; background: #f0f2f5; min-height: 100vh; }

/* Hero */
.hero { padding: 60rpx 40rpx 50rpx; text-align: center; background: linear-gradient(160deg, #5B8DEF, #4A6CF7, #6C5CE7); color: #fff; }
.hero.leader-hero { background: linear-gradient(160deg, #F5A623, #F56C6C, #E0106C); }
.hero-icon { font-size: 64rpx; display: block; }
.hero-title { font-size: 40rpx; font-weight: 800; display: block; margin-top: 12rpx; }
.hero-sub { font-size: 24rpx; opacity: 0.8; display: block; margin-top: 8rpx; }

/* 社团列表 */
.section { padding: 24rpx; }
.club-card { background: #fff; border-radius: 20rpx; padding: 28rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 16rpx rgba(0,0,0,0.05); }
.card-header { display: flex; align-items: center; gap: 16rpx; }
.club-avatar { width: 72rpx; height: 72rpx; border-radius: 18rpx; background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; font-size: 36rpx; font-weight: 700; display: flex; align-items: center; justify-content: center; }
.card-title-area { flex: 1; }
.cname { font-size: 30rpx; font-weight: 700; color: #1a1a2e; display: block; }
.cleader { font-size: 22rpx; color: #999; margin-top: 4rpx; display: block; }
.arrow { font-size: 40rpx; color: #ccc; font-weight: 300; }
.cdesc { font-size: 26rpx; color: #666; margin-top: 16rpx; display: block; line-height: 1.5; }

/* 我的社团条 */
.my-bar { margin: 0 24rpx; padding: 28rpx; background: linear-gradient(135deg, #ecf5ff, #e6f0ff); border-radius: 20rpx; display: flex; align-items: center; gap: 12rpx; border: 2rpx solid rgba(74,108,247,0.15); }
.my-bar-icon { font-size: 32rpx; }
.my-bar-text { flex: 1; font-size: 28rpx; color: #4A6CF7; font-weight: 600; }
.my-bar-arrow { font-size: 28rpx; color: #4A6CF7; }

/* 负责人网格 */
.grid { display: flex; flex-wrap: wrap; padding: 24rpx; gap: 20rpx; }
.gitem { width: calc(50% - 10rpx); padding: 36rpx 20rpx; background: #fff; border-radius: 20rpx; text-align: center; box-shadow: 0 2rpx 16rpx rgba(0,0,0,0.05); }
.gi-icon { width: 80rpx; height: 80rpx; border-radius: 24rpx; display: flex; align-items: center; justify-content: center; font-size: 40rpx; margin: 0 auto 16rpx; }
.gi-blue { background: #ecf5ff; }
.gi-green { background: #e8f8ef; }
.gi-orange { background: #fef5e7; }
.gi-purple { background: #f3e8ff; }
.gi-text { font-size: 28rpx; font-weight: 700; color: #1a1a2e; display: block; }
.gi-sub { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }

/* 未登录 */
.welcome { display: flex; align-items: center; justify-content: center; min-height: 100vh; background: linear-gradient(160deg, #5B8DEF, #4A6CF7, #6C5CE7); padding: 40rpx; }
.welcome-card { text-align: center; background: rgba(255,255,255,0.15); backdrop-filter: blur(20rpx); border-radius: 30rpx; padding: 60rpx 40rpx; border: 1rpx solid rgba(255,255,255,0.2); }
.welcome-icon { font-size: 100rpx; display: block; }
.welcome-title { font-size: 36rpx; font-weight: 800; color: #fff; display: block; margin-top: 20rpx; }
.welcome-sub { font-size: 26rpx; color: rgba(255,255,255,0.7); display: block; margin-top: 12rpx; }

.empty { text-align: center; padding: 80rpx 0; color: #999; font-size: 28rpx; }
</style>
