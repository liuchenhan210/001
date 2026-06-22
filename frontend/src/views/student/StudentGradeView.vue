<template>
  <div class="student-grade">
    <el-card shadow="hover" class="summary-card">
      <template #header>
        <span>成绩概览</span>
      </template>
      <el-row :gutter="20">
        <el-col :xs="8" :sm="6">
          <div class="summary-item">
            <span class="summary-value">{{ summary.totalCourses }}</span>
            <span class="summary-label">课程数</span>
          </div>
        </el-col>
        <el-col :xs="8" :sm="6">
          <div class="summary-item">
            <span class="summary-value">{{ summary.totalCredits }}</span>
            <span class="summary-label">总学分</span>
          </div>
        </el-col>
        <el-col :xs="8" :sm="6">
          <div class="summary-item">
            <span class="summary-value">{{ summary.avgScore || '-' }}</span>
            <span class="summary-label">平均分</span>
          </div>
        </el-col>
        <el-col :xs="8" :sm="6">
          <div class="summary-item">
            <span class="summary-value">{{ summary.gpa || '-' }}</span>
            <span class="summary-label">绩点</span>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-row :gutter="20">
      <el-col :xs="24" :md="12">
        <el-card shadow="hover">
          <template #header><span>成绩分布图</span></template>
          <GradeChart :grades="grades" title="各科成绩" v-if="grades.length" />
          <el-empty v-else description="暂无成绩数据" />
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header-flex">
              <span>成绩明细</span>
            </div>
          </template>
          <el-table :data="grades" stripe size="small" v-if="grades.length" empty-text="暂无成绩">
            <el-table-column prop="courseName" label="课程" min-width="130" />
            <el-table-column prop="credits" label="学分" width="60" />
            <el-table-column prop="score" label="成绩" width="70">
              <template #default="{ row }">
                <el-tag :type="scoreType(row.score)" size="small">{{ row.score }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="gradeLevel" label="等级" width="65" />
            <el-table-column prop="gradePoint" label="绩点" width="65" />
          </el-table>
          <el-empty v-else description="暂无成绩数据" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useAuthStore } from '@/store'
import { getMyGrades } from '@/api/grade'
import { calculateGradePoint, getGradeLevel } from '@/utils'
import GradeChart from '@/components/GradeChart.vue'

const authStore = useAuthStore()
const grades = ref([])

const summary = reactive({
  totalCourses: 0,
  totalCredits: 0,
  avgScore: 0,
  gpa: 0
})

function scoreType(score) {
  if (score >= 90) return 'success'
  if (score >= 80) return 'primary'
  if (score >= 70) return 'warning'
  if (score >= 60) return 'danger'
  return 'danger'
}

async function fetchGrades() {
  try {
    const res = await getMyGrades()
    const data = res.data || res
    const list = Array.isArray(data) ? data : []
    grades.value = list.map(g => ({
      ...g,
      gradeLevel: g.gradeLevel || getGradeLevel(g.score),
      gradePoint: g.gradePoint ?? (g.score !== null && g.score !== undefined ? calculateGradePoint(g.score) : 0)
    }))

    if (grades.value.length > 0) {
      summary.totalCourses = grades.value.length
      summary.totalCredits = grades.value.reduce((sum, g) => sum + (g.credits || 0), 0)
      const scored = grades.value.filter(g => g.score !== null && g.score !== undefined)
      summary.avgScore = scored.length > 0
        ? (scored.reduce((sum, g) => sum + Number(g.score), 0) / scored.length).toFixed(1)
        : 0

      const totalPoints = scored.reduce((sum, g) => sum + (g.gradePoint || 0) * (g.credits || 0), 0)
      const totalCredits = scored.reduce((sum, g) => sum + (g.credits || 0), 0)
      summary.gpa = totalCredits > 0 ? (totalPoints / totalCredits).toFixed(2) : 0
    }
  } catch (err) {
    grades.value = []
  }
}

onMounted(() => {
  fetchGrades()
})
</script>

<style scoped>
.summary-card {
  margin-bottom: 20px;
}

.summary-item {
  text-align: center;
  padding: 16px 0;
}

.summary-value {
  display: block;
  font-size: 28px;
  font-weight: 700;
  color: #409eff;
}

.summary-label {
  display: block;
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.card-header-flex {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
