<template>
  <div class="dashboard">
    <div class="welcome-section">
      <h2>欢迎回来，{{ authStore.userName }}</h2>
      <p>{{ welcomeText }}</p>
    </div>

    <template v-if="authStore.isAdmin">
      <el-row :gutter="20" class="stat-row">
        <el-col :xs="12" :sm="6" v-for="stat in adminStats" :key="stat.label">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" :style="{ background: stat.bg }">
                <el-icon :size="28" color="#fff"><component :is="stat.icon" /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-value">{{ stat.value }}</span>
                <span class="stat-label">{{ stat.label }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :xs="24" :md="12">
          <el-card shadow="hover">
            <template #header><span>成绩分布</span></template>
            <div ref="pieChartRef" style="height:300px;"></div>
            <el-empty v-if="!dashboardData.gradeDistribution || dashboardData.gradeDistribution.length === 0" description="暂无数据" />
          </el-card>
        </el-col>
        <el-col :xs="24" :md="12">
          <el-card shadow="hover">
            <template #header><span>最近成绩记录</span></template>
            <el-table :data="dashboardData.recentGrades || []" size="small" stripe v-if="dashboardData.recentGrades?.length">
              <el-table-column prop="studentName" label="学生" />
              <el-table-column prop="courseName" label="课程" />
              <el-table-column prop="score" label="成绩" width="80">
                <template #default="{ row }">
                  <el-tag :type="scoreType(row.score)" size="small">{{ row.score }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无成绩记录" />
          </el-card>
        </el-col>
      </el-row>
    </template>

    <template v-if="authStore.isTeacher">
      <el-row :gutter="20" class="stat-row">
        <el-col :xs="8" :sm="6" v-for="stat in teacherStats" :key="stat.label">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" :style="{ background: stat.bg }">
                <el-icon :size="28" color="#fff"><component :is="stat.icon" /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-value">{{ stat.value }}</span>
                <span class="stat-label">{{ stat.label }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-card shadow="hover">
        <template #header><span>我的课程</span></template>
        <el-table :data="dashboardData.myCourses || []" stripe v-if="dashboardData.myCourses?.length">
          <el-table-column prop="courseName" label="课程名称" />
          <el-table-column prop="className" label="班级" />
          <el-table-column prop="studentCount" label="学生人数" />
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="goToGradeEntry(row)">录入成绩</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="暂无课程安排" />
      </el-card>
    </template>

    <template v-if="authStore.isStudent">
      <el-row :gutter="20" class="stat-row">
        <el-col :xs="8" :sm="6" v-for="stat in studentStats" :key="stat.label">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" :style="{ background: stat.bg }">
                <el-icon :size="28" color="#fff"><component :is="stat.icon" /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-value">{{ stat.value }}</span>
                <span class="stat-label">{{ stat.label }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :xs="24" :md="12">
          <el-card shadow="hover">
            <template #header><span>成绩图表</span></template>
            <GradeChart :grades="dashboardData.grades || []" v-if="dashboardData.grades?.length" />
            <el-empty v-else description="暂无成绩数据" />
          </el-card>
        </el-col>
        <el-col :xs="24" :md="12">
          <el-card shadow="hover">
            <template #header><span>成绩详情</span></template>
            <el-table :data="dashboardData.grades || []" size="small" stripe v-if="dashboardData.grades?.length">
              <el-table-column prop="courseName" label="课程" />
              <el-table-column prop="score" label="成绩" width="80">
                <template #default="{ row }">
                  <el-tag :type="scoreType(row.score)" size="small">{{ row.score }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="gradeLevel" label="等级" width="70" />
              <el-table-column prop="gradePoint" label="绩点" width="70" />
            </el-table>
            <el-empty v-else description="暂无成绩数据" />
          </el-card>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store'
import { getDashboard } from '@/api/dashboard'
import * as echarts from 'echarts'
import GradeChart from '@/components/GradeChart.vue'

const router = useRouter()
const authStore = useAuthStore()

const pieChartRef = ref(null)
let pieChartInstance = null

const dashboardData = reactive({
  totalStudents: 0,
  totalTeachers: 0,
  totalCourses: 0,
  avgScore: 0,
  gradeDistribution: [],
  recentGrades: [],
  myCourses: [],
  grades: [],
  courseCount: 0,
  totalCredits: 0
})

const welcomeText = computed(() => {
  const now = new Date()
  const hour = now.getHours()
  let timeText = '下午'
  if (hour < 6) timeText = '凌晨'
  else if (hour < 9) timeText = '早上'
  else if (hour < 12) timeText = '上午'
  else if (hour < 14) timeText = '中午'
  else if (hour < 18) timeText = '下午'
  else timeText = '晚上'
  return `${timeText}好，今天是${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日`
})

const adminStats = computed(() => [
  { label: '学生总数', value: dashboardData.totalStudents, icon: 'User', bg: 'linear-gradient(135deg, #4f6ef7, #7b61ff)' },
  { label: '教师总数', value: dashboardData.totalTeachers, icon: 'Avatar', bg: 'linear-gradient(135deg, #48bb78, #38a169)' },
  { label: '课程总数', value: dashboardData.totalCourses, icon: 'Reading', bg: 'linear-gradient(135deg, #ecc94b, #d69e2e)' },
  { label: '平均成绩', value: dashboardData.avgScore || '-', icon: 'DataLine', bg: 'linear-gradient(135deg, #fc8181, #f56565)' }
])

const teacherStats = computed(() => [
  { label: '我的课程', value: dashboardData.myCourses?.length || 0, icon: 'Reading', bg: 'linear-gradient(135deg, #4f6ef7, #7b61ff)' },
  { label: '学生总数', value: dashboardData.totalStudents || 0, icon: 'User', bg: 'linear-gradient(135deg, #48bb78, #38a169)' },
  { label: '平均成绩', value: dashboardData.avgScore || '-', icon: 'DataLine', bg: 'linear-gradient(135deg, #ecc94b, #d69e2e)' }
])

const studentStats = computed(() => [
  { label: '课程数', value: dashboardData.courseCount || 0, icon: 'Reading', bg: 'linear-gradient(135deg, #4f6ef7, #7b61ff)' },
  { label: '平均成绩', value: dashboardData.avgScore || '-', icon: 'DataLine', bg: 'linear-gradient(135deg, #48bb78, #38a169)' },
  { label: '总学分', value: dashboardData.totalCredits || 0, icon: 'Coin', bg: 'linear-gradient(135deg, #ecc94b, #d69e2e)' }
])

function scoreType(score) {
  if (score >= 90) return 'success'
  if (score >= 80) return 'primary'
  if (score >= 70) return 'warning'
  if (score >= 60) return 'danger'
  return 'danger'
}

function initPieChart() {
  if (!pieChartRef.value) return
  if (pieChartInstance) pieChartInstance.dispose()
  pieChartInstance = echarts.init(pieChartRef.value)
  updatePieChart()
}

function updatePieChart() {
  if (!pieChartInstance || !dashboardData.gradeDistribution?.length) return
  const colors = ['#67c23a', '#409eff', '#e6a23c', '#f56c6c', '#909399']
  const option = {
    tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['50%', '50%'],
      data: dashboardData.gradeDistribution.map((item, idx) => ({
        name: item.name,
        value: item.count,
        itemStyle: { color: colors[idx % colors.length] }
      })),
      label: { formatter: '{b}\n{d}%' },
      emphasis: {
        itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.5)' }
      }
    }]
  }
  pieChartInstance.setOption(option)
}

function goToGradeEntry(course) {
  router.push('/teacher/grades')
}

async function fetchDashboard() {
  try {
    const res = await getDashboard()
    Object.assign(dashboardData, res.data || res)
    if (authStore.isAdmin) {
      setTimeout(initPieChart, 100)
    }
    if (authStore.isStudent && dashboardData.grades?.length) {
      // convert to number if string
    }
  } catch (err) {
    // ignore
  }
}

onMounted(() => {
  fetchDashboard()
})

onBeforeUnmount(() => {
  if (pieChartInstance) pieChartInstance.dispose()
})
</script>

<style scoped>
.dashboard {
  max-width: 1200px;
  margin: 0 auto;
}

.welcome-section {
  margin-bottom: 28px;
  padding: 28px 32px;
  background: linear-gradient(135deg, #1a1a2e, #302b63);
  border-radius: 16px;
  color: #fff;
  position: relative;
  overflow: hidden;
}

.welcome-section::after {
  content: '';
  position: absolute;
  top: -60%;
  right: -20%;
  width: 400px;
  height: 400px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(79,110,247,0.2), transparent);
  pointer-events: none;
}

.welcome-section h2 {
  font-size: 22px;
  font-weight: 700;
  position: relative;
  z-index: 1;
}

.welcome-section p {
  font-size: 14px;
  color: rgba(255,255,255,0.6);
  margin-top: 6px;
  position: relative;
  z-index: 1;
}

.stat-row {
  margin-bottom: 24px;
}

.stat-card {
  margin-bottom: 16px;
  transition: transform 0.2s, box-shadow 0.2s;
  cursor: default;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(79,110,247,0.12) !important;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 4px 0;
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 30px;
  font-weight: 700;
  color: #1a1a2e;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}
</style>
