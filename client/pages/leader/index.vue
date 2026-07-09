<template>
  <view class="page">
    <view class="hero">
      <text class="hero-icon">👑</text>
      <text class="hero-title">社团负责人面板</text>
      <text class="hero-sub">管理你的社团，一切尽在掌控</text>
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
      <view class="gitem" @click="goAct">
        <view class="gi-icon gi-purple">📅</view>
        <text class="gi-text">社团活动</text>
        <text class="gi-sub">查看活动列表</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { myClub } from '@/api/index'

function go(url) { uni.navigateTo({ url }) }
async function goAct() {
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
.page { min-height: 100vh; background: #f0f2f5; }
.hero { padding: 60rpx 40rpx 50rpx; text-align: center; background: linear-gradient(160deg, #F5A623, #F56C6C, #E0106C); color: #fff; }
.hero-icon { font-size: 64rpx; display: block; }
.hero-title { font-size: 40rpx; font-weight: 800; display: block; margin-top: 12rpx; letter-spacing: 2rpx; }
.hero-sub { font-size: 24rpx; opacity: 0.8; display: block; margin-top: 8rpx; }
.grid { display: flex; flex-wrap: wrap; padding: 24rpx; gap: 20rpx; }
.gitem { width: calc(50% - 10rpx); padding: 36rpx 20rpx; background: #fff; border-radius: 20rpx; text-align: center; box-shadow: 0 2rpx 16rpx rgba(0,0,0,0.05); }
.gi-icon { width: 80rpx; height: 80rpx; border-radius: 24rpx; display: flex; align-items: center; justify-content: center; font-size: 40rpx; margin: 0 auto 16rpx; }
.gi-blue { background: #ecf5ff; }
.gi-green { background: #e8f8ef; }
.gi-orange { background: #fef5e7; }
.gi-purple { background: #f3e8ff; }
.gi-text { font-size: 28rpx; font-weight: 700; color: #1a1a2e; display: block; }
.gi-sub { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
</style>
