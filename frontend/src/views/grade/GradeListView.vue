<template>
  <div class="grade-list">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>成绩总览</span>
        </div>
      </template>

      <div class="search-bar">
        <el-form :inline="true" :model="searchForm" size="small">
          <el-form-item label="院系">
            <el-select v-model="searchForm.departmentId" placeholder="选择院系" clearable style="width:150px;" @change="handleDepartmentChange">
              <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="专业">
            <el-select v-model="searchForm.majorId" placeholder="选择专业" clearable style="width:150px;" @change="handleMajorChange">
              <el-option v-for="m in majors" :key="m.id" :label="m.name" :value="m.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="班级">
            <el-select v-model="searchForm.clazzId" placeholder="选择班级" clearable style="width:150px;">
              <el-option v-for="c in clazzes" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="课程">
            <el-select v-model="searchForm.courseId" placeholder="选择课程" clearable style="width:150px;">
              <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="grades" stripe v-loading="loading" empty-text="暂无成绩数据">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="studentName" label="学生姓名" width="110" />
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="clazzName" label="班级" width="130" />
        <el-table-column prop="courseName" label="课程" min-width="150" />
        <el-table-column prop="score" label="成绩" width="80">
          <template #default="{ row }">
            <el-tag :type="scoreType(row.score)" size="small">{{ row.score }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="gradeLevel" label="等级" width="70" />
        <el-table-column prop="gradePoint" label="绩点" width="70" />
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog v-model="editDialogVisible" title="修改成绩" width="400px" :close-on-click-modal="false">
        <el-form v-if="editForm" label-width="80px">
          <el-form-item label="学生">
            <span>{{ editForm.studentName }}</span>
          </el-form-item>
          <el-form-item label="课程">
            <span>{{ editForm.courseName }}</span>
          </el-form-item>
          <el-form-item label="成绩">
            <el-input-number v-model="editForm.score" :min="0" :max="100" :step="0.5" :precision="1" style="width:100%;" />
          </el-form-item>
          <el-form-item label="等级">
            <el-tag :type="scoreType(editForm.score)" size="small">{{ editForm.gradeLevel }}</el-tag>
          </el-form-item>
          <el-form-item label="绩点">
            <span>{{ editForm.gradePoint }}</span>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="handleSaveEdit">保存</el-button>
        </template>
      </el-dialog>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchGrades"
          @current-change="fetchGrades"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getDepartments } from '@/api/department'
import { getMajorsByDepartment } from '@/api/major'
import { getClazzesByMajor } from '@/api/clazz'
import { getCourses } from '@/api/course'
import { getAllGrades, saveGrade } from '@/api/grade'
import { getGradeLevel, calculateGradePoint } from '@/utils'

const loading = ref(false)
const grades = ref([])
const departments = ref([])
const majors = ref([])
const clazzes = ref([])
const courses = ref([])

const searchForm = reactive({
  departmentId: null,
  majorId: null,
  clazzId: null,
  courseId: null
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

const editDialogVisible = ref(false)
const saving = ref(false)
const editForm = ref(null)

function openEdit(row) {
  editForm.value = { ...row }
  editDialogVisible.value = true
}

watch(() => editForm.value?.score, (val) => {
  if (editForm.value && val !== undefined) {
    editForm.value.gradeLevel = getGradeLevel(val)
    editForm.value.gradePoint = calculateGradePoint(val)
  }
})

async function handleSaveEdit() {
  if (!editForm.value) return
  saving.value = true
  try {
    await saveGrade({
      studentId: editForm.value.studentId,
      courseScheduleId: editForm.value.courseScheduleId,
      score: editForm.value.score
    })
    ElMessage.success('成绩修改成功')
    editDialogVisible.value = false
    fetchGrades()
  } catch (err) {
    ElMessage.error('修改失败')
  } finally {
    saving.value = false
  }
}

function scoreType(score) {
  if (score >= 90) return 'success'
  if (score >= 80) return 'primary'
  if (score >= 70) return 'warning'
  if (score >= 60) return 'danger'
  return 'danger'
}

async function fetchInitData() {
  try {
    const [deptRes, courseRes] = await Promise.all([
      getDepartments(),
      getCourses({ page: 1, pageSize: 999 })
    ])
    departments.value = (deptRes.data || deptRes) || []
    const courseData = courseRes.data || courseRes
    courses.value = Array.isArray(courseData) ? courseData : (courseData.records || [])
  } catch (err) {
    departments.value = []
    courses.value = []
  }
}

async function handleDepartmentChange() {
  searchForm.majorId = null
  searchForm.clazzId = null
  majors.value = []
  clazzes.value = []
  if (searchForm.departmentId) {
    try {
      const res = await getMajorsByDepartment(searchForm.departmentId)
      majors.value = res.data || res || []
    } catch (err) {
      majors.value = []
    }
  }
}

async function handleMajorChange() {
  searchForm.clazzId = null
  clazzes.value = []
  if (searchForm.majorId) {
    try {
      const res = await getClazzesByMajor(searchForm.majorId)
      clazzes.value = res.data || res || []
    } catch (err) {
      clazzes.value = []
    }
  }
}

async function fetchGrades() {
  loading.value = true
  try {
    const params = {}
    if (searchForm.departmentId) params.departmentId = searchForm.departmentId
    if (searchForm.majorId) params.majorId = searchForm.majorId
    if (searchForm.clazzId) params.clazzId = searchForm.clazzId
    if (searchForm.courseId) params.courseId = searchForm.courseId
    const res = await getAllGrades(params)
    const data = res.data || res
    const list = Array.isArray(data) ? data : []
    grades.value = list
    pagination.total = list.length
  } catch (err) {
    grades.value = []
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.current = 1
  fetchGrades()
}

function handleReset() {
  searchForm.departmentId = null
  searchForm.majorId = null
  searchForm.clazzId = null
  searchForm.courseId = null
  majors.value = []
  clazzes.value = []
  pagination.current = 1
  fetchGrades()
}

onMounted(() => {
  fetchInitData()
  fetchGrades()
})
</script>

<style scoped>
.grade-list {
  max-width: 1400px;
  margin: 0 auto;
}

.search-bar {
  margin-bottom: 20px;
  padding: 20px 24px;
  background: linear-gradient(135deg, #f8f9ff, #f0f2ff);
  border-radius: 12px;
  border: 1px solid rgba(79,110,247,0.08);
}

.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
