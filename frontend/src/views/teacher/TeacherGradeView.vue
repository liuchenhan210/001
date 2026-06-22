<template>
  <div class="teacher-grade">
    <el-card shadow="hover">
      <template #header>
        <span>成绩录入</span>
      </template>

      <div class="top-bar">
        <el-form :inline="true" :model="queryForm" size="large">
          <el-form-item label="选择课程">
              <el-select v-model="queryForm.scheduleId" placeholder="请选择课程" style="width:300px;" @change="handleScheduleChange">
              <el-option v-for="s in mySchedules" :key="s.id" :label="`${s.course?.name || s.courseName} - ${s.clazz?.name || s.className}`" :value="s.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="学期">
            <el-select v-model="queryForm.semester" placeholder="选择学期" style="width:120px;">
              <el-option label="第一学期" value="第一学期" />
              <el-option label="第二学期" value="第二学期" />
            </el-select>
          </el-form-item>
        </el-form>
      </div>

      <el-alert v-if="selectedSchedule" :title="`${selectedSchedule.course?.name || selectedSchedule.courseName} - ${selectedSchedule.clazz?.name || selectedSchedule.className} (${selectedSchedule.semester || ''})`" type="info" show-icon style="margin-bottom:16px;" />

      <el-table :data="students" stripe v-loading="loading" empty-text="暂无学生数据">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="studentNo" label="学号" width="130" />
        <el-table-column prop="studentName" label="姓名" width="120" />
        <el-table-column label="成绩" width="120">
          <template #default="{ row, $index }">
            <el-input-number
              v-model="row.score"
              :min="0"
              :max="100"
              :step="0.5"
              :precision="1"
              controls-position="right"
              size="small"
              style="width:120px;"
              @change="val => handleScoreChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="等级" width="80">
          <template #default="{ row }">
            <el-tag :type="scoreType(row.score)" size="small">{{ row.gradeLevel || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="绩点" width="80">
          <template #default="{ row }">
            <span>{{ row.gradePoint ?? '-' }}</span>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="students.length > 0" class="action-bar">
        <el-button type="primary" :loading="saving" size="large" @click="handleSaveAll">
          <el-icon><Upload /></el-icon>保存成绩
        </el-button>
        <el-button size="large" @click="fetchStudents">刷新</el-button>
        <span class="save-hint">已录入 {{ scoredCount }} / {{ students.length }} 人</span>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyCourses } from '@/api/grade'
import { getCourseGrades, saveGrades } from '@/api/grade'
import { getGradeLevel, calculateGradePoint } from '@/utils'

const loading = ref(false)
const saving = ref(false)
const mySchedules = ref([])
const students = ref([])
const selectedSchedule = ref(null)

const queryForm = reactive({
  scheduleId: null,
  semester: '第一学期'
})

const scoredCount = computed(() => students.value.filter(s => s.score !== null && s.score !== undefined && s.score !== '').length)

function scoreType(score) {
  if (score === null || score === undefined || score === '') return 'info'
  if (score >= 90) return 'success'
  if (score >= 80) return 'primary'
  if (score >= 70) return 'warning'
  return 'danger'
}

function handleScoreChange(row, val) {
  row.score = val
  row.gradeLevel = getGradeLevel(val)
  row.gradePoint = calculateGradePoint(val)
}

async function fetchSchedules() {
  try {
    const res = await getMyCourses()
    const data = res.data || res
    mySchedules.value = Array.isArray(data) ? data : []
  } catch (err) {
    mySchedules.value = []
  }
}

async function handleScheduleChange() {
  selectedSchedule.value = mySchedules.value.find(s => s.id === queryForm.scheduleId) || null
  if (queryForm.scheduleId) {
    await fetchStudents()
  }
}

async function fetchStudents() {
  if (!queryForm.scheduleId) return
  loading.value = true
  try {
    const res = await getCourseGrades(queryForm.scheduleId)
    const data = res.data || res
    const list = Array.isArray(data) ? data : []
    students.value = list.map(s => ({
      id: s.studentId || s.id,
      studentId: s.studentId || s.id,
      studentNo: s.studentNo || s.no || '',
      studentName: s.studentName || s.name || '',
      score: s.score ?? null,
      gradeLevel: s.gradeLevel || getGradeLevel(s.score),
      gradePoint: s.gradePoint ?? (s.score !== null && s.score !== undefined ? calculateGradePoint(s.score) : null)
    }))
  } catch (err) {
    students.value = []
  } finally {
    loading.value = false
  }
}

async function handleSaveAll() {
  if (!queryForm.scheduleId) {
    ElMessage.warning('请先选择课程')
    return
  }
  saving.value = true
  try {
    const payload = {
      scheduleId: queryForm.scheduleId,
      semester: queryForm.semester,
      grades: students.value.map(s => ({
        studentId: s.studentId || s.id,
        score: s.score
      }))
    }
    await saveGrades(payload)
    ElMessage.success('成绩保存成功')
  } catch (err) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  fetchSchedules()
})
</script>

<style scoped>
.teacher-grade {
  max-width: 1200px;
  margin: 0 auto;
}

.top-bar {
  margin-bottom: 20px;
  padding: 20px 24px;
  background: linear-gradient(135deg, #f8f9ff, #f0f2ff);
  border-radius: 12px;
  border: 1px solid rgba(79,110,247,0.08);
}

.action-bar {
  margin-top: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f2f5;
}

.save-hint {
  font-size: 13px;
  color: #909399;
  background: #f4f6fa;
  padding: 4px 12px;
  border-radius: 6px;
}
</style>
