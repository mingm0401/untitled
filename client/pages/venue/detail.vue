<template>
  <view class="page">
    <!-- 场地信息 -->
    <view class="venue-hero">
      <view class="vh-icon">🏟️</view>
      <text class="vh-name">{{ v.name }}</text>
      <view class="vh-tags">
        <text class="tag">📍 {{ v.location }}</text>
        <text class="tag">👥 {{ v.capacity }}人</text>
      </view>
      <text class="vh-desc">{{ v.description }}</text>
    </view>

    <!-- 操作按钮 -->
    <view class="action-row">
      <button class="act-btn primary" @click="checkin">
        <text class="act-icon">📍</text>
        <text>打卡签到</text>
      </button>
      <button class="act-btn success" @click="showSg=!showSg">
        <text class="act-icon">💬</text>
        <text>提建议</text>
      </button>
    </view>

    <!-- 建议表单 -->
    <view class="sg-panel" v-if="showSg">
      <text class="sg-label">场地建议</text>
      <textarea class="sg-ta" v-model="sg" placeholder="对场地有什么建议？" placeholder-style="color:#bbb;" />
      <button class="sg-submit" @click="submitSg">提交建议</button>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getVenueDetail, venueCheckin, venueSuggest } from '@/api/index'

const v = ref({}), showSg = ref(false), sg = ref('')
onLoad(async (opt) => { const r = await getVenueDetail(opt.id); v.value = r.data })

async function checkin() {
  const user = uni.getStorageSync('user')
  if (!user) { uni.showToast({ title: '请先登录', icon: 'none' }); return }
  await venueCheckin(user.id, v.value.id)
  uni.showToast({ title: '打卡成功！', icon: 'success' })
}

async function submitSg() {
  if (!sg.value) { uni.showToast({ title: '请输入建议', icon: 'none' }); return }
  const user = uni.getStorageSync('user')
  await venueSuggest({ userId: user.id, venueId: v.value.id, content: sg.value })
  uni.showToast({ title: '已提交', icon: 'success' }); sg.value = ''; showSg.value = false
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f0f2f5; padding: 24rpx; }

.venue-hero { background: #fff; border-radius: 24rpx; padding: 40rpx 32rpx; text-align: center; box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.05); margin-bottom: 24rpx; }
.vh-icon { font-size: 72rpx; display: block; }
.vh-name { font-size: 36rpx; font-weight: 800; color: #1a1a2e; display: block; margin-top: 16rpx; }
.vh-tags { display: flex; justify-content: center; gap: 16rpx; margin-top: 16rpx; }
.tag { font-size: 24rpx; color: #666; background: #f5f7fa; padding: 8rpx 20rpx; border-radius: 20rpx; }
.vh-desc { font-size: 28rpx; color: #666; display: block; margin-top: 20rpx; line-height: 1.6; }

.action-row { display: flex; gap: 20rpx; margin-bottom: 24rpx; }
.act-btn { flex: 1; height: 88rpx; line-height: 88rpx; border-radius: 20rpx; font-size: 28rpx; font-weight: 600; border: none; display: flex; align-items: center; justify-content: center; gap: 8rpx; }
.act-btn.primary { background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; box-shadow: 0 4rpx 16rpx rgba(74,108,247,0.25); }
.act-btn.success { background: linear-gradient(135deg, #67C23A, #5DAF30); color: #fff; box-shadow: 0 4rpx 16rpx rgba(103,194,58,0.25); }
.act-icon { font-size: 32rpx; }

.sg-panel { background: #fff; border-radius: 24rpx; padding: 30rpx; box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.05); }
.sg-label { font-size: 28rpx; font-weight: 700; color: #1a1a2e; display: block; margin-bottom: 16rpx; }
.sg-ta { border: 2rpx solid #e8e8e8; border-radius: 16rpx; padding: 20rpx; width: 100%; min-height: 160rpx; font-size: 26rpx; box-sizing: border-box; background: #f9fafb; }
.sg-submit { margin-top: 20rpx; background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; border-radius: 45rpx; height: 78rpx; line-height: 78rpx; font-size: 28rpx; font-weight: 600; border: none; }
</style>
