<template>
  <view class="page">
    <view class="header">
      <text class="header-title">建议管理</text>
      <text class="header-sub">查看并回复成员提出的建议</text>
    </view>

    <view v-if="!list.length" class="empty">
      <text class="empty-icon">💬</text>
      <text class="empty-text">暂无建议</text>
    </view>

    <view class="sg-card" v-for="s in list" :key="s.id">
      <view class="sg-top">
        <view class="sg-avatar">{{ (s.userName||'?').charAt(0) }}</view>
        <text class="sg-user">{{ s.userName }}</text>
      </view>
      <text class="sg-content">{{ s.content }}</text>

      <view v-if="s.reply" class="sg-reply">
        <text class="reply-label">📢 你的回复：</text>
        <text class="reply-text">{{ s.reply }}</text>
      </view>
      <view v-else class="sg-input-row">
        <input class="sg-inp" v-model="replyTexts[s.id]" placeholder="输入回复..." placeholder-style="color:#bbb;" />
        <button class="sg-btn" @click="reply(s.id)">回复</button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getSuggestions, replySuggestion, myClub } from '@/api/index'
const list = ref([]), replyTexts = reactive({})
onShow(async () => {
  const user = uni.getStorageSync('user')
  try {
    const r = await myClub(user.id)
    const sg = await getSuggestions(r.data.id)
    list.value = sg.data
  } catch (e) { list.value = [] }
})
async function reply(id) {
  if (!replyTexts[id]) { uni.showToast({ title: '请输入回复', icon: 'none' }); return }
  await replySuggestion(id, replyTexts[id])
  uni.showToast({ title: '已回复', icon: 'success' })
  const user = uni.getStorageSync('user')
  try {
    const r = await myClub(user.id)
    const sg = await getSuggestions(r.data.id)
    list.value = sg.data
  } catch (e) { list.value = [] }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f0f2f5; padding: 24rpx; }
.header { padding: 12rpx 0 24rpx; }
.header-title { font-size: 34rpx; font-weight: 800; color: #1a1a2e; display: block; }
.header-sub { font-size: 24rpx; color: #999; margin-top: 6rpx; display: block; }

.sg-card { background: #fff; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; box-shadow: 0 2rpx 16rpx rgba(0,0,0,0.04); }
.sg-top { display: flex; align-items: center; gap: 14rpx; margin-bottom: 14rpx; }
.sg-avatar { width: 56rpx; height: 56rpx; border-radius: 16rpx; background: linear-gradient(135deg, #F5A623, #F56C6C); color: #fff; font-size: 26rpx; font-weight: 700; display: flex; align-items: center; justify-content: center; }
.sg-user { font-size: 26rpx; font-weight: 700; color: #1a1a2e; }
.sg-content { font-size: 28rpx; color: #444; display: block; line-height: 1.6; }

.sg-reply { margin-top: 16rpx; padding: 18rpx; background: linear-gradient(135deg, #e8f8ef, #d4edda); border-radius: 14rpx; border-left: 4rpx solid #67C23A; }
.reply-label { font-size: 22rpx; color: #67C23A; font-weight: 600; display: block; }
.reply-text { font-size: 26rpx; color: #333; display: block; margin-top: 6rpx; }

.sg-input-row { display: flex; gap: 12rpx; margin-top: 16rpx; align-items: center; }
.sg-inp { flex: 1; border: 2rpx solid #e8e8e8; border-radius: 14rpx; padding: 16rpx 20rpx; font-size: 26rpx; height: 64rpx; background: #f9fafb; }
.sg-btn { background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; border-radius: 14rpx; height: 64rpx; line-height: 64rpx; font-size: 24rpx; font-weight: 600; padding: 0 24rpx; border: none; }

.empty { text-align: center; padding: 100rpx 0; }
.empty-icon { font-size: 72rpx; display: block; }
.empty-text { font-size: 28rpx; color: #999; display: block; margin-top: 16rpx; }
</style>
