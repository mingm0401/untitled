<template>
  <view class="page">
    <view class="header">
      <text class="h-title">申请成为社团负责人</text>
      <text class="h-sub">选择没有负责人的社团提交申请</text>
    </view>

    <!-- 已是负责人 -->
    <view v-if="isLeader" class="tip warn">
      <text class="tip-icon">⚠️</text>
      <text>您已经是社团负责人，不能重复申请</text>
    </view>

    <!-- 社团列表 -->
    <view v-if="!isLeader">
      <view class="club-card" v-for="c in clubs" :key="c.id" @click="apply(c)">
        <view class="cc-left">
          <view class="cc-avatar">{{ c.name.charAt(0) }}</view>
        </view>
        <view class="cc-info">
          <text class="cc-name">{{ c.name }}</text>
          <text class="cc-desc">{{ c.description }}</text>
        </view>
        <text class="cc-arrow">›</text>
      </view>
      <view v-if="!loading && clubs.length===0" class="empty">
        <text class="empty-icon">🏛️</text>
        <text class="empty-text">暂无可申请的社团</text>
        <text class="empty-sub">所有社团都已有负责人</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getNoLeaderClubs, applyLeader } from '@/api/index'

const clubs = ref([]), loading = ref(false), isLeader = ref(false)

onShow(async () => {
  const user = uni.getStorageSync('user')
  if (user?.role === 'club_leader') {
    isLeader.value = true
    return
  }
  loading.value = true
  try { clubs.value = (await getNoLeaderClubs()).data } catch (e) {} finally { loading.value = false }
})

async function apply(c) {
  uni.showModal({
    title: '申请负责人',
    content: `确定申请成为「${c.name}」的社团负责人吗？`,
    success: async (res) => {
      if (res.confirm) {
        const user = uni.getStorageSync('user')
        try {
          await applyLeader(user.id, c.id)
          uni.showToast({ title: '申请已提交，等待审核', icon: 'success' })
        } catch (e) {}
      }
    }
  })
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f0f2f5; padding-bottom: 40rpx; }
.header { padding: 40rpx 30rpx; background: linear-gradient(160deg, #F5A623, #F56C6C); color: #fff; }
.h-title { font-size: 36rpx; font-weight: 800; display: block; }
.h-sub { font-size: 24rpx; opacity: 0.8; display: block; margin-top: 6rpx; }

.tip { margin: 30rpx; padding: 28rpx; border-radius: 16rpx; display: flex; align-items: center; gap: 12rpx; font-size: 26rpx; }
.tip.warn { background: #fef5e7; color: #b06f1a; border: 2rpx solid rgba(230,162,60,0.2); }
.tip-icon { font-size: 32rpx; }

.club-card { background: #fff; margin: 16rpx 24rpx; border-radius: 20rpx; padding: 24rpx; display: flex; align-items: center; gap: 16rpx; box-shadow: 0 2rpx 16rpx rgba(0,0,0,0.04); }
.cc-avatar { width: 72rpx; height: 72rpx; border-radius: 18rpx; background: linear-gradient(135deg, #F5A623, #F56C6C); color: #fff; font-size: 34rpx; font-weight: 700; display: flex; align-items: center; justify-content: center; }
.cc-info { flex: 1; }
.cc-name { font-size: 28rpx; font-weight: 700; color: #1a1a2e; display: block; }
.cc-desc { font-size: 24rpx; color: #999; display: block; margin-top: 4rpx; }
.cc-arrow { font-size: 36rpx; color: #ccc; }

.empty { text-align: center; padding: 100rpx 0; }
.empty-icon { font-size: 80rpx; display: block; }
.empty-text { font-size: 28rpx; color: #999; display: block; margin-top: 16rpx; }
.empty-sub { font-size: 24rpx; color: #bbb; display: block; margin-top: 8rpx; }
</style>
