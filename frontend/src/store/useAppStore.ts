import { defineStore } from 'pinia';
import type { Assignment, ClassGroup, Course, Notification, Room, Semester, Teacher, TeacherPreference } from '../api/scheduling';

interface TimetableState {
  semesterId: string;
  updatedAt: string;
  assignments: Assignment[];
  conflicts: Array<{ type: string; reason: string }>;
  summary: {
    assignmentCount: number;
    conflictCount: number;
  };
}

export const useAppStore = defineStore('app', {
  state: () => ({
    token: localStorage.getItem('token') ?? '',
    roles: [] as string[],
    dashboard: {
      teacherCount: 0,
      roomCount: 0,
      classGroupCount: 0,
      courseCount: 0
    },
    teachers: [] as Teacher[],
    rooms: [] as Room[],
    classGroups: [] as ClassGroup[],
    courses: [] as Course[],
    timetable: null as TimetableState | null,
    semesters: [] as Semester[],
    currentSemester: null as Semester | null,
    preferences: [] as TeacherPreference[],
    notifications: [] as Notification[],
    unreadCount: 0
  }),
  actions: {
    setToken(token: string) {
      this.token = token;
      localStorage.setItem('token', token);
    },
    clearToken() {
      this.token = '';
      localStorage.removeItem('token');
    },
    setRoles(roles: string[]) {
      this.roles = roles;
    },
    setDashboard(payload: { teacherCount: number; roomCount: number; classGroupCount: number; courseCount: number }) {
      this.dashboard = payload;
    },
    setTeachers(items: Teacher[]) {
      this.teachers = items;
    },
    setRooms(items: Room[]) {
      this.rooms = items;
    },
    setClassGroups(items: ClassGroup[]) {
      this.classGroups = items;
    },
    setCourses(items: Course[]) {
      this.courses = items;
    },
    setTimetable(payload: TimetableState | null) {
      this.timetable = payload;
    },
    setSemesters(items: Semester[]) {
      this.semesters = items;
    },
    setCurrentSemester(semester: Semester | null) {
      this.currentSemester = semester;
    },
    setPreferences(items: TeacherPreference[]) {
      this.preferences = items;
    },
    setNotifications(items: Notification[]) {
      this.notifications = items;
    },
    setUnreadCount(count: number) {
      this.unreadCount = count;
    }
  }
});
