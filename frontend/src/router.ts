import { createRouter, createWebHistory } from 'vue-router';
import LoginView from './views/LoginView.vue';
import DashboardView from './views/DashboardView.vue';
import ResourceView from './views/ResourceView.vue';
import ScheduleView from './views/ScheduleView.vue';
import SemesterView from './views/SemesterView.vue';
import PreferenceView from './views/PreferenceView.vue';
import NotificationView from './views/NotificationView.vue';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/dashboard' },
    { path: '/login', component: LoginView },
    { path: '/dashboard', component: DashboardView },
    { path: '/resources', component: ResourceView },
    { path: '/timetable', component: ScheduleView },
    { path: '/semesters', component: SemesterView },
    { path: '/preferences', component: PreferenceView },
    { path: '/notifications', component: NotificationView }
  ]
});

router.beforeEach((to) => {
  if (to.path === '/login') {
    return true;
  }
  const token = localStorage.getItem('token');
  if (!token || token.trim().length < 16) {
    localStorage.removeItem('token');
    return '/login';
  }
  return true;
});

export default router;
