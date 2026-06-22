import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('@/components/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue')
      },
      {
        path: 'students',
        name: 'Students',
        component: () => import('@/views/student/StudentListView.vue')
      },
      {
        path: 'students/add',
        name: 'StudentAdd',
        component: () => import('@/views/student/StudentFormView.vue')
      },
      {
        path: 'students/edit/:id',
        name: 'StudentEdit',
        component: () => import('@/views/student/StudentFormView.vue')
      },
      {
        path: 'teachers',
        name: 'Teachers',
        component: () => import('@/views/teacher/TeacherListView.vue')
      },
      {
        path: 'teachers/add',
        name: 'TeacherAdd',
        component: () => import('@/views/teacher/TeacherFormView.vue')
      },
      {
        path: 'teachers/edit/:id',
        name: 'TeacherEdit',
        component: () => import('@/views/teacher/TeacherFormView.vue')
      },
      {
        path: 'courses',
        name: 'Courses',
        component: () => import('@/views/course/CourseListView.vue')
      },
      {
        path: 'courses/add',
        name: 'CourseAdd',
        component: () => import('@/views/course/CourseFormView.vue')
      },
      {
        path: 'courses/edit/:id',
        name: 'CourseEdit',
        component: () => import('@/views/course/CourseFormView.vue')
      },
      {
        path: 'departments',
        name: 'Departments',
        component: () => import('@/views/department/DepartmentView.vue')
      },
      {
        path: 'majors',
        name: 'Majors',
        component: () => import('@/views/major/MajorView.vue')
      },
      {
        path: 'clazzes',
        name: 'Clazzes',
        component: () => import('@/views/clazz/ClazzView.vue')
      },
      {
        path: 'grades',
        name: 'Grades',
        component: () => import('@/views/grade/GradeListView.vue')
      },
      {
        path: 'teacher/grades',
        name: 'TeacherGrades',
        component: () => import('@/views/teacher/TeacherGradeView.vue')
      },
      {
        path: 'my-grades',
        name: 'MyGrades',
        component: () => import('@/views/student/StudentGradeView.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (!to.meta.public && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/')
  } else {
    next()
  }
})

export default router
