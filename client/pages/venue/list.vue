<template>
  <view class="page">
    <view class="venue-card" v-for="v in list" :key="v.id" @click="go(v)">
      <view class="vc-left">
        <view class="vc-avatar">🏟️</view>
      </view>
      <view class="vc-info">
        <text class="vc-name">{{ v.name }}</text>
        <text class="vc-loc">📍 {{ v.location }}</text>
        <text class="vc-capacity">👥 可容纳 {{ v.capacity }} 人</text>
      </view>
      <text class="vc-arrow">›</text>
    </view>
    <view v-if="!list.length" class="empty">暂无场地</view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getVenueList } from '@/api/index'
const list = ref([])
onShow(async () => { const r = await getVenueList(); list.value = r.data })
function go(v) { uni.navigateTo({ url: `/pages/venue/detail?id=${v.id}` }) }
</script>

<style scoped>
.page { min-height: 100vh; background: #f0f2f5; padding: 24rpx; }
.venue-card { background: #fff; border-radius: 20rpx; padding: 28rpx; margin-bottom: 16rpx; display: flex; align-items: center; gap: 20rpx; box-shadow: 0 2rpx 16rpx rgba(0,0,0,0.04); }
.vc-avatar { width: 80rpx; height: 80rpx; border-radius: 20rpx; background: linear-gradient(135deg, #fff3e0, #ffe0b2); display: flex; align-items: center; justify-content: center; font-size: 40rpx; }
.vc-info { flex: 1; }
.vc-name { font-size: 30rpx; font-weight: 700; color: #1a1a2e; display: block; }
.vc-loc { font-size: 24rpx; color: #888; margin-top: 6rpx; display: block; }
.vc-capacity { font-size: 22rpx; color: #aaa; margin-top: 4rpx; display: block; }
.vc-arrow { font-size: 36rpx; color: #ccc; }
.empty { text-align: center; padding: 120rpx 0; color: #999; font-size: 28rpx; }
</style>
