import request from './request'

export function getAllGrades(params) {
  return request.get('/grades', { params })
}

export function getStudentGrades(studentId) {
  return request.get(`/grades/student/${studentId}`)
}

export function getCourseGrades(scheduleId) {
  return request.get(`/grades/course-schedule/${scheduleId}`)
}

export function saveGrade(data) {
  return request.post('/grades', data)
}

export function saveGrades(data) {
  return request.post('/grades/batch', data)
}

export function getMyGrades() {
  return request.get('/grades/my-grades')
}

export function getMyCourses() {
  return request.get('/grades/my-courses')
}
