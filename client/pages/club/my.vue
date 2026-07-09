<template>
  <view class="page">
    <!-- 已加入社团 -->
    <view v-if="club">
      <!-- 社团信息 -->
      <view class="club-card">
        <view class="cc-header">
          <view class="cc-avatar">{{ club.name.charAt(0) }}</view>
          <view class="cc-info">
            <text class="cc-name">{{ club.name }}</text>
            <text class="cc-leader">👤 负责人：{{ club.leaderName }}</text>
          </view>
        </view>
        <text class="cc-desc">{{ club.description }}</text>
      </view>

      <!-- 社团活动入口 -->
      <view class="action-card" @click="goAct">
        <view class="ac-left">
          <view class="ac-icon-box">
            <text class="ac-icon">📅</text>
          </view>
          <view class="ac-info">
            <text class="ac-title">查看社团活动</text>
            <text class="ac-sub">查看本社团所有活动安排</text>
          </view>
        </view>
        <text class="ac-arrow">›</text>
      </view>

      <!-- 提建议 -->
      <view class="sg-card">
        <text class="sg-title">💬 给社团提建议</text>
        <textarea class="sg-ta" v-model="sgContent" placeholder="写下你的想法或建议..." placeholder-style="color:#bbb;" />
        <button class="sg-btn" @click="submitSg">提交建议</button>
      </view>
    </view>

    <!-- 未加入社团 -->
    <view v-else class="empty-state">
      <text class="empty-icon">🏛️</text>
      <text class="empty-title">暂未加入社团</text>
      <text class="empty-desc">去首页发现社团，申请加入吧</text>
      <button class="empty-btn" @click="goIndex">去发现社团</button>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { myClub, addSuggestion } from '@/api/index'

const club = ref(null), sgContent = ref('')

onShow(async () => {
  const user = uni.getStorageSync('user')
  if (!user) return
  try { const r = await myClub(user.id); club.value = r.data } catch (e) { club.value = null }
})

function goAct() { uni.navigateTo({ url: `/pages/activity/list?clubId=${club.value.id}` }) }

async function submitSg() {
  if (!sgContent.value) { uni.showToast({ title: '请输入建议', icon: 'none' }); return }
  const user = uni.getStorageSync('user')
  await addSuggestion({ userId: user.id, clubId: club.value.id, content: sgContent.value })
  uni.showToast({ title: '已提交', icon: 'success' }); sgContent.value = ''
}

function goIndex() { uni.switchTab({ url: '/pages/index/index' }) }
</script>

<style scoped>
.page { min-height: 100vh; background: #f0f2f5; padding: 24rpx; }

/* 社团卡片 */
.club-card { background: #fff; border-radius: 24rpx; padding: 32rpx; box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.05); margin-bottom: 20rpx; }
.cc-header { display: flex; align-items: center; gap: 20rpx; }
.cc-avatar { width: 88rpx; height: 88rpx; border-radius: 24rpx; background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; font-size: 42rpx; font-weight: 800; display: flex; align-items: center; justify-content: center; }
.cc-info { flex: 1; }
.cc-name { font-size: 34rpx; font-weight: 800; color: #1a1a2e; display: block; }
.cc-leader { font-size: 24rpx; color: #999; margin-top: 6rpx; display: block; }
.cc-desc { font-size: 26rpx; color: #666; margin-top: 20rpx; display: block; line-height: 1.6; }

/* 活动入口 */
.action-card { background: linear-gradient(135deg, #ecf5ff, #e6f0ff); border-radius: 20rpx; padding: 28rpx; display: flex; align-items: center; justify-content: space-between; margin-bottom: 20rpx; border: 2rpx solid rgba(74,108,247,0.1); }
.ac-left { display: flex; align-items: center; gap: 16rpx; }
.ac-icon-box { width: 72rpx; height: 72rpx; border-radius: 20rpx; background: #5B8DEF; display: flex; align-items: center; justify-content: center; }
.ac-icon { font-size: 36rpx; }
.ac-title { font-size: 28rpx; font-weight: 700; color: #1a1a2e; display: block; }
.ac-sub { font-size: 22rpx; color: #888; margin-top: 4rpx; display: block; }
.ac-arrow { font-size: 40rpx; color: #5B8DEF; }

/* 建议卡片 */
.sg-card { background: #fff; border-radius: 24rpx; padding: 30rpx; box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.05); }
.sg-title { font-size: 30rpx; font-weight: 700; color: #1a1a2e; display: block; margin-bottom: 20rpx; }
.sg-ta { border: 2rpx solid #e8e8e8; border-radius: 16rpx; padding: 20rpx; width: 100%; min-height: 160rpx; font-size: 26rpx; box-sizing: border-box; background: #f9fafb; }
.sg-btn { margin-top: 20rpx; background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; border-radius: 45rpx; height: 78rpx; line-height: 78rpx; font-size: 28rpx; font-weight: 600; border: none; }

/* 空状态 */
.empty-state { text-align: center; padding: 120rpx 40rpx; }
.empty-icon { font-size: 100rpx; display: block; }
.empty-title { font-size: 34rpx; font-weight: 700; color: #1a1a2e; display: block; margin-top: 24rpx; }
.empty-desc { font-size: 26rpx; color: #999; display: block; margin-top: 12rpx; }
.empty-btn { margin-top: 40rpx; background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; border-radius: 50rpx; height: 88rpx; line-height: 88rpx; font-size: 30rpx; font-weight: 600; border: none; width: 320rpx; }
</style>
