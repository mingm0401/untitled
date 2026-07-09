<template>
  <view class="page">
    <view class="header">
      <text class="header-title">📝 活动申请</text>
      <text class="header-sub">为你的社团申请新的活动</text>
    </view>

    <view class="form-card">
      <view class="form-group">
        <text class="form-label">活动名称</text>
        <input class="form-inp" v-model="f.name" placeholder="例如：2026迎新晚会" placeholder-style="color:#bbb;" />
      </view>
      <view class="form-group">
        <text class="form-label">活动简介</text>
        <textarea class="form-ta" v-model="f.description" placeholder="简要描述活动内容..." placeholder-style="color:#bbb;" />
      </view>
      <view class="form-group">
        <text class="form-label">开始时间</text>
        <input class="form-inp" v-model="f.startTime" placeholder="2026-07-10 14:00" placeholder-style="color:#bbb;" />
      </view>
      <view class="form-group">
        <text class="form-label">结束时间</text>
        <input class="form-inp" v-model="f.endTime" placeholder="2026-07-10 17:00" placeholder-style="color:#bbb;" />
      </view>
      <view class="form-group">
        <text class="form-label">场地 ID</text>
        <input class="form-inp" v-model.number="f.venueId" placeholder="请填写场地ID" type="number" placeholder-style="color:#bbb;" />
      </view>

      <button class="submit-btn" :loading="l" @click="submit">📤 提交申请</button>
    </view>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { myClub, applyActivity } from '@/api/index'

const f = reactive({ name:'', description:'', startTime:'', endTime:'', venueId:null, clubId:null })
const l = ref(false)

const user = uni.getStorageSync('user')
myClub(user.id).then(r => {
  f.clubId = r.data.id
}).catch(() => {})

async function submit() {
  if (!f.name || !f.startTime || !f.endTime || !f.venueId || !f.clubId) {
    uni.showToast({ title: '请填写完整', icon: 'none' }); return
  }
  l.value = true
  try {
    await applyActivity({ ...f, createBy: uni.getStorageSync('user').id, startTime: f.startTime+':00', endTime: f.endTime+':00' })
    uni.showToast({ title: '已提交', icon: 'success' })
  } catch (e) {} finally { l.value = false }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f0f2f5; padding: 24rpx; }
.header { padding: 12rpx 0 24rpx; }
.header-title { font-size: 34rpx; font-weight: 800; color: #1a1a2e; display: block; }
.header-sub { font-size: 24rpx; color: #999; margin-top: 6rpx; display: block; }

.form-card { background: #fff; border-radius: 24rpx; padding: 32rpx; box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.05); }
.form-group { margin-bottom: 24rpx; }
.form-label { font-size: 26rpx; font-weight: 700; color: #444; display: block; margin-bottom: 12rpx; }
.form-inp { border: 2rpx solid #e8e8e8; border-radius: 14rpx; padding: 20rpx 24rpx; font-size: 28rpx; width: 100%; box-sizing: border-box; background: #f9fafb; height: 84rpx; }
.form-ta { border: 2rpx solid #e8e8e8; border-radius: 14rpx; padding: 20rpx 24rpx; width: 100%; min-height: 160rpx; font-size: 28rpx; box-sizing: border-box; background: #f9fafb; }
.submit-btn { margin-top: 16rpx; background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; border-radius: 50rpx; height: 92rpx; line-height: 92rpx; font-size: 30rpx; font-weight: 700; border: none; box-shadow: 0 6rpx 24rpx rgba(74,108,247,0.3); }
</style>
