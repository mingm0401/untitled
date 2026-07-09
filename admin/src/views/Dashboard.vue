<template>
  <div class="dashboard">
    <div class="page-intro">
      <h2>数据总览</h2>
      <p>欢迎回来，{{ user?.nickname || user?.name }}。以下是系统运行数据概览。</p>
    </div>

    <!-- 数字卡片 -->
    <div class="stat-grid">
      <div class="stat-card blue">
        <div class="sc-left"><div class="sc-num">{{ d.userCount }}</div><div class="sc-label">用户总数</div></div>
        <div class="sc-icon">👥</div>
      </div>
      <div class="stat-card green">
        <div class="sc-left"><div class="sc-num">{{ d.clubCount }}</div><div class="sc-label">社团总数</div></div>
        <div class="sc-icon">🏛️</div>
      </div>
      <div class="stat-card purple">
        <div class="sc-left"><div class="sc-num">{{ d.venueCount }}</div><div class="sc-label">场地总数</div></div>
        <div class="sc-icon">📍</div>
      </div>
      <div class="stat-card orange">
        <div class="sc-left"><div class="sc-num">{{ d.activityCount }}</div><div class="sc-label">活动总数</div></div>
        <div class="sc-icon">📅</div>
      </div>
    </div>

    <!-- 待处理提示 -->
    <div class="alert-row" v-if="d.pendingMemberCount > 0 || d.pendingActivityCount > 0">
      <div class="alert-item" v-if="d.pendingMemberCount > 0">
        ⚠️ {{ d.pendingMemberCount }} 个成员申请待审核
      </div>
      <div class="alert-item" v-if="d.pendingActivityCount > 0">
        ⚠️ {{ d.pendingActivityCount }} 个活动申请待审核
      </div>
    </div>

    <!-- 图表 -->
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-head">
            <span class="ch-title">🍩 用户角色分布</span>
          </div>
          <div ref="roleChart" class="chart-body"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-head">
            <span class="ch-title">🥧 活动状态分布</span>
          </div>
          <div ref="actChart" class="chart-body"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="24">
        <div class="chart-card">
          <div class="chart-head">
            <span class="ch-title">📊 各社团成员数量</span>
          </div>
          <div ref="clubChart" class="chart-body" style="height:300px"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getDashboard, getUserRoleStats, getClubMemberStats, getActivityStatusStats } from '@/api/all'

const user = ref(JSON.parse(localStorage.getItem('adminUser') || 'null'))
const d = reactive({ userCount:0, clubCount:0, venueCount:0, activityCount:0, pendingMemberCount:0, pendingActivityCount:0, todayCheckinCount:0 })
const roleChart = ref(null), actChart = ref(null), clubChart = ref(null)

onMounted(async () => {
  try { Object.assign(d, (await getDashboard()).data) } catch (e) {}
  await nextTick()
  initRoleChart()
  initActivityChart()
  initClubChart()
})

async function initRoleChart() {
  if (!roleChart.value) return
  const c = echarts.init(roleChart.value)
  try {
    const res = await getUserRoleStats()
    c.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0, textStyle: { color: '#666', fontSize: 12 } },
      series: [{
        type: 'pie', radius: ['50%', '78%'], center: ['50%', '45%'],
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
        data: res.data,
        itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 3 }
      }]
    })
  } catch (e) {}
}

async function initActivityChart() {
  if (!actChart.value) return
  const c = echarts.init(actChart.value)
  try {
    const res = await getActivityStatusStats()
    const colors = { '待审核': '#E6A23C', '已通过': '#67C23A', '已拒绝': '#F56C6C' }
    c.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0, textStyle: { color: '#666', fontSize: 12 } },
      series: [{
        type: 'pie', radius: ['35%', '70%'], center: ['50%', '45%'],
        label: { formatter: '{b}\n{c}个', fontSize: 12 },
        data: res.data,
        itemStyle: p => ({ color: colors[p.name] || '#999', borderRadius: 4, borderColor: '#fff', borderWidth: 3 })
      }]
    })
  } catch (e) {}
}

async function initClubChart() {
  if (!clubChart.value) return
  const c = echarts.init(clubChart.value)
  try {
    const res = await getClubMemberStats()
    c.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: 40, right: 20, top: 20, bottom: 30 },
      xAxis: { type: 'category', data: res.data.map(d => d.name), axisLabel: { fontSize: 12 }, axisLine: { lineStyle: { color: '#ddd' } } },
      yAxis: { type: 'value', name: '人', splitLine: { lineStyle: { type: 'dashed', color: '#eee' } } },
      series: [{
        type: 'bar', data: res.data.map(d => d.value),
        barWidth: 40, barMaxWidth: 50,
        itemStyle: {
          borderRadius: [8, 8, 0, 0],
          color: p => {
            const cs = [new echarts.graphic.LinearGradient(0,0,0,1,[
              { offset:0, color:'#409EFF' }, { offset:1, color:'#a0cfff' }
            ]), new echarts.graphic.LinearGradient(0,0,0,1,[
              { offset:0, color:'#67C23A' }, { offset:1, color:'#b3e19d' }
            ]), new echarts.graphic.LinearGradient(0,0,0,1,[
              { offset:0, color:'#E6A23C' }, { offset:1, color:'#f3d19e' }
            ]), new echarts.graphic.LinearGradient(0,0,0,1,[
              { offset:0, color:'#F56C6C' }, { offset:1, color:'#fab6b6' }
            ]), new echarts.graphic.LinearGradient(0,0,0,1,[
              { offset:0, color:'#a855f7' }, { offset:1, color:'#d4bfff' }
            ])]
            return cs[p.dataIndex % cs.length]
          }
        }
      }]
    })
  } catch (e) {}
}
</script>

<style scoped>
.dashboard { max-width: 1400px; }
.page-intro { margin-bottom: 24px; }
.page-intro h2 { font-size: 22px; font-weight: 700; color: #1a1a2e; margin: 0 0 6px; }
.page-intro p { font-size: 13px; color: #999; margin: 0; }

/* ===== 数字卡片 ===== */
.stat-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.stat-card {
  background: rgba(255,255,255,0.8);
  backdrop-filter: blur(8px);
  border-radius: 16px; padding: 24px;
  display: flex; justify-content: space-between; align-items: center;
  box-shadow: 0 2px 16px rgba(0,0,0,0.06);
  transition: transform 0.2s, box-shadow 0.2s;
  position: relative; overflow: hidden;
}
.stat-card::after {
  content: ''; position: absolute; top: 0; left: 0; width: 4px; height: 100%;
}
.stat-card.blue::after { background: #409EFF; }
.stat-card.green::after { background: #67C23A; }
.stat-card.purple::after { background: #a855f7; }
.stat-card.orange::after { background: #E6A23C; }
.stat-card:hover { transform: translateY(-3px); box-shadow: 0 8px 24px rgba(0,0,0,0.08); }
.sc-num { font-size: 32px; font-weight: 700; color: #1a1a2e; }
.sc-label { font-size: 13px; color: #999; margin-top: 4px; }
.sc-icon { font-size: 36px; opacity: 0.7; }

/* ===== 待处理提醒 ===== */
.alert-row { display: flex; gap: 12px; margin-top: 16px; }
.alert-item {
  flex: 1; padding: 14px 20px; border-radius: 12px;
  font-size: 13px; font-weight: 500;
  background: #fef3e6; color: #b06f1a;
}

/* ===== 图表卡片 ===== */
.chart-card {
  background: rgba(255,255,255,0.8);
  backdrop-filter: blur(8px);
  border-radius: 16px;
  box-shadow: 0 2px 16px rgba(0,0,0,0.06);
  overflow: hidden;
}
.chart-head {
  padding: 16px 20px; border-bottom: 1px solid #f0f0f0;
}
.ch-title { font-size: 15px; font-weight: 600; color: #333; }
.chart-body { height: 340px; }
</style>
