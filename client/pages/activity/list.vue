<template>
  <view class="page">
    <view class="activity-card" v-for="a in list" :key="a.id">
      <view class="ac-top">
        <text class="ac-name">{{ a.name }}</text>
        <text class="ac-status" :class="statusClass[a.status]">{{ statusText[a.status] }}</text>
      </view>
      <text class="ac-desc">{{ a.description }}</text>
      <view class="ac-meta">
        <view class="meta-row">
          <text class="meta-item">🏛️ {{ a.clubName }}</text>
          <text class="meta-item">📍 {{ a.venueName }}</text>
        </view>
        <view class="meta-row time-row">
          <text class="meta-item">🕐 {{ a.startTime }}</text>
          <text class="meta-sep">~</text>
          <text class="meta-item">{{ a.endTime }}</text>
        </view>
      </view>
    </view>
    <view v-if="list.length===0" class="empty">
      <text class="empty-icon">📅</text>
      <text class="empty-text">暂无活动</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getActivityList } from '@/api/index'
const list = ref([])
const statusText = ['待审核', '已通过', '已拒绝']
const statusClass = ['pending', 'ok', 'reject']
onLoad((opt) => {
  getActivityList(opt.clubId || null).then(r => { list.value = r.data })
})
</script>

<style scoped>
.page { min-height: 100vh; background: #f0f2f5; padding: 24rpx; }

.activity-card { background: #fff; border-radius: 20rpx; padding: 28rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 16rpx rgba(0,0,0,0.04); position: relative; }
.ac-top { display: flex; align-items: flex-start; justify-content: space-between; gap: 16rpx; }
.ac-name { font-size: 32rpx; font-weight: 700; color: #1a1a2e; flex: 1; }
.ac-status { font-size: 22rpx; padding: 6rpx 16rpx; border-radius: 20rpx; font-weight: 600; white-space: nowrap; }
.ac-status.pending { background: #fef5e7; color: #E6A23C; }
.ac-status.ok { background: #e8f8ef; color: #67C23A; }
.ac-status.reject { background: #fff0f0; color: #F56C6C; }
.ac-desc { font-size: 26rpx; color: #666; display: block; margin: 14rpx 0; line-height: 1.5; }
.ac-meta { background: #f9fafb; border-radius: 14rpx; padding: 18rpx 20rpx; }
.meta-row { display: flex; gap: 24rpx; font-size: 22rpx; color: #888; }
.time-row { margin-top: 8rpx; }
.meta-item { font-size: 22rpx; color: #888; }
.meta-sep { color: #ccc; }

.empty { text-align: center; padding: 120rpx 0; }
.empty-icon { font-size: 80rpx; display: block; }
.empty-text { font-size: 28rpx; color: #999; display: block; margin-top: 16rpx; }
</style>
