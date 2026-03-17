import http from './http';

export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
  traceId: string;
}

export interface Teacher {
  id: number;
  name: string;
  department: string;
  title: string;
}

export interface Room {
  id: number;
  code: string;
  campus: string;
  capacity: number;
  multimedia: boolean;
}

export interface ClassGroup {
  id: number;
  name: string;
  major: string;
  grade: number;
}

export interface Course {
  id: number;
  name: string;
  weeklyHours: number;
  studentCount: number;
  requireMultimedia: boolean;
  teacherId: number;
  classGroupId: number;
}

export interface Assignment {
  assignmentId: number;
  courseId: number;
  courseName: string;
  teacherId: number;
  classGroupId: number;
  roomId: number;
  roomCode: string;
  dayOfWeek: number;
  period: number;
}

export interface TimetablePayload {
  semesterId: string;
  updatedAt: string;
  assignments: Assignment[];
  conflicts: Array<{ type: string; reason: string; leftCourseId: number; rightCourseId: number }>;
  summary: {
    assignmentCount: number;
    conflictCount: number;
  };
}

export const login = async (username: string, password: string) => {
  const res = await http.post<ApiResponse<{ token: string; userId: string; roles: string[] }>>('/api/v1/auth/login', {
    username,
    password
  });
  return res.data;
};

export const me = async () => {
  const res = await http.get<ApiResponse<{ userId: string; roles: string[] }>>('/api/v1/auth/me');
  return res.data;
};

export const logout = async () => {
  const res = await http.post<ApiResponse<{ status: string }>>('/api/v1/auth/logout');
  return res.data;
};

export const fetchDashboard = async () => {
  const res = await http.get<ApiResponse<Record<string, number>>>('/api/v1/dashboard/overview');
  return res.data;
};

export const fetchOverview = async () => {
  const res = await http.get<ApiResponse<Record<string, unknown>>>('/api/v1/resources/overview');
  return res.data;
};

export const listTeachers = async () => {
  const res = await http.get<ApiResponse<Teacher[]>>('/api/v1/resources/teachers');
  return res.data;
};

export const createTeacher = async (payload: Omit<Teacher, 'id'>) => {
  const res = await http.post<ApiResponse<Teacher>>('/api/v1/resources/teachers', payload);
  return res.data;
};

export const updateTeacher = async (id: number, payload: Omit<Teacher, 'id'>) => {
  const res = await http.put<ApiResponse<Teacher>>(`/api/v1/resources/teachers/${id}`, payload);
  return res.data;
};

export const deleteTeacher = async (id: number) => {
  const res = await http.delete<ApiResponse<{ deleted: boolean }>>(`/api/v1/resources/teachers/${id}`);
  return res.data;
};

export const listRooms = async () => {
  const res = await http.get<ApiResponse<Room[]>>('/api/v1/resources/rooms');
  return res.data;
};

export const createRoom = async (payload: Omit<Room, 'id'>) => {
  const res = await http.post<ApiResponse<Room>>('/api/v1/resources/rooms', payload);
  return res.data;
};

export const updateRoom = async (id: number, payload: Omit<Room, 'id'>) => {
  const res = await http.put<ApiResponse<Room>>(`/api/v1/resources/rooms/${id}`, payload);
  return res.data;
};

export const deleteRoom = async (id: number) => {
  const res = await http.delete<ApiResponse<{ deleted: boolean }>>(`/api/v1/resources/rooms/${id}`);
  return res.data;
};

export const listClassGroups = async () => {
  const res = await http.get<ApiResponse<ClassGroup[]>>('/api/v1/resources/class-groups');
  return res.data;
};

export const createClassGroup = async (payload: Omit<ClassGroup, 'id'>) => {
  const res = await http.post<ApiResponse<ClassGroup>>('/api/v1/resources/class-groups', payload);
  return res.data;
};

export const updateClassGroup = async (id: number, payload: Omit<ClassGroup, 'id'>) => {
  const res = await http.put<ApiResponse<ClassGroup>>(`/api/v1/resources/class-groups/${id}`, payload);
  return res.data;
};

export const deleteClassGroup = async (id: number) => {
  const res = await http.delete<ApiResponse<{ deleted: boolean }>>(`/api/v1/resources/class-groups/${id}`);
  return res.data;
};

export const listCourses = async () => {
  const res = await http.get<ApiResponse<Course[]>>('/api/v1/resources/courses');
  return res.data;
};

export const createCourse = async (payload: Omit<Course, 'id'>) => {
  const res = await http.post<ApiResponse<Course>>('/api/v1/resources/courses', payload);
  return res.data;
};

export const updateCourse = async (id: number, payload: Omit<Course, 'id'>) => {
  const res = await http.put<ApiResponse<Course>>(`/api/v1/resources/courses/${id}`, payload);
  return res.data;
};

export const deleteCourse = async (id: number) => {
  const res = await http.delete<ApiResponse<{ deleted: boolean }>>(`/api/v1/resources/courses/${id}`);
  return res.data;
};

export const generateTimetable = async (semesterId: string) => {
  const res = await http.post<ApiResponse<TimetablePayload>>('/api/v1/timetable/generate', { semesterId });
  return res.data;
};

export const getTimetable = async (semesterId: string) => {
  const res = await http.get<ApiResponse<TimetablePayload>>(`/api/v1/timetable/${semesterId}`);
  return res.data;
};

export const validateTimetable = async (semesterId: string) => {
  const res = await http.post<ApiResponse<{ conflictCount: number; conflicts: unknown[] }>>(`/api/v1/timetable/${semesterId}/validate`);
  return res.data;
};

export const updateAssignment = async (semesterId: string, assignmentId: number, roomId: number, dayOfWeek: number, period: number) => {
  const res = await http.put<ApiResponse<TimetablePayload>>(`/api/v1/timetable/${semesterId}/assignments/${assignmentId}`, {
    roomId,
    dayOfWeek,
    period
  });
  return res.data;
};

export const clearTimetable = async (semesterId: string) => {
  const res = await http.delete<ApiResponse<{ deleted: boolean; semesterId: string }>>(`/api/v1/timetable/${semesterId}`);
  return res.data;
};

export interface Semester {
  id: number;
  semesterId: string;
  name: string;
  startDate: string;
  endDate: string;
  teachingWeeks: number | null;
  isActive: boolean;
  isCurrent: boolean;
}

export interface TeacherPreference {
  id: number;
  teacherId: number;
  semesterId: string;
  preferenceType: 'UNAVAILABLE' | 'PREFERRED' | 'PREFERRED_ROOM';
  dayOfWeek: number | null;
  startPeriod: number | null;
  endPeriod: number | null;
  roomId: number | null;
  weight: number;
  priority: number;
  isActive: boolean;
}

export interface Notification {
  id: number;
  userId: number;
  type: string;
  title: string;
  content: string;
  channel: string;
  referenceType: string | null;
  referenceId: number | null;
  isRead: boolean;
  readAt: string | null;
  createdAt: string;
}

export interface ExportPreview {
  dimension: string;
  entityName: string;
  assignmentCount: number;
  dateRange: string;
}

export const listSemesters = async () => {
  const res = await http.get<ApiResponse<Semester[]>>('/api/v1/semesters');
  return res.data;
};

export const getSemester = async (semesterId: string) => {
  const res = await http.get<ApiResponse<Semester>>(`/api/v1/semesters/${semesterId}`);
  return res.data;
};

export const getCurrentSemester = async () => {
  const res = await http.get<ApiResponse<Semester>>('/api/v1/semesters/current');
  return res.data;
};

export const createSemester = async (payload: Omit<Semester, 'id' | 'isCurrent'>) => {
  const res = await http.post<ApiResponse<Semester>>('/api/v1/semesters', payload);
  return res.data;
};

export const updateSemester = async (semesterId: string, payload: Partial<Omit<Semester, 'id' | 'semesterId'>>) => {
  const res = await http.put<ApiResponse<Semester>>(`/api/v1/semesters/${semesterId}`, payload);
  return res.data;
};

export const setCurrentSemester = async (semesterId: string) => {
  const res = await http.post<ApiResponse<void>>(`/api/v1/semesters/${semesterId}/set-current`);
  return res.data;
};

export const deleteSemester = async (semesterId: string) => {
  const res = await http.delete<ApiResponse<void>>(`/api/v1/semesters/${semesterId}`);
  return res.data;
};

export const listTeacherPreferences = async (teacherId: number, semesterId?: string) => {
  const params = semesterId ? `?semesterId=${semesterId}` : '';
  const res = await http.get<ApiResponse<TeacherPreference[]>>(`/api/v1/teacher-preferences/teacher/${teacherId}${params}`);
  return res.data;
};

export const listSemesterPreferences = async (semesterId: string) => {
  const res = await http.get<ApiResponse<TeacherPreference[]>>(`/api/v1/teacher-preferences/semester/${semesterId}`);
  return res.data;
};

export const createTeacherPreference = async (payload: Omit<TeacherPreference, 'id'>) => {
  const res = await http.post<ApiResponse<TeacherPreference>>('/api/v1/teacher-preferences', payload);
  return res.data;
};

export const updateTeacherPreference = async (id: number, payload: Partial<Omit<TeacherPreference, 'id'>>) => {
  const res = await http.put<ApiResponse<TeacherPreference>>(`/api/v1/teacher-preferences/${id}`, payload);
  return res.data;
};

export const deleteTeacherPreference = async (id: number) => {
  const res = await http.delete<ApiResponse<void>>(`/api/v1/teacher-preferences/${id}`);
  return res.data;
};

export const getPreferencePreview = async (teacherId: number, semesterId?: string) => {
  const params = semesterId ? `?semesterId=${semesterId}` : '';
  const res = await http.get<ApiResponse<{ unavailable: Array<{ day: number; period: number }>; preferred: Array<{ day: number; period: number }> }>>(`/api/v1/teacher-preferences/preview/${teacherId}${params}`);
  return res.data;
};

export const listNotifications = async () => {
  const res = await http.get<ApiResponse<Notification[]>>('/api/v1/notifications');
  return res.data;
};

export const listUnreadNotifications = async () => {
  const res = await http.get<ApiResponse<Notification[]>>('/api/v1/notifications/unread');
  return res.data;
};

export const getUnreadCount = async () => {
  const res = await http.get<ApiResponse<{ count: number }>>('/api/v1/notifications/unread-count');
  return res.data;
};

export const markNotificationRead = async (id: number) => {
  const res = await http.post<ApiResponse<void>>(`/api/v1/notifications/${id}/read`);
  return res.data;
};

export const markAllNotificationsRead = async () => {
  const res = await http.post<ApiResponse<void>>('/api/v1/notifications/read-all');
  return res.data;
};

export const exportExcel = async (semesterId: string, dimension: string, entityIds?: number[]) => {
  const res = await http.post<BlobPart>('/api/v1/export/excel', { semesterId, dimension, entityIds }, { responseType: 'blob' });
  return res.data;
};

export const exportPdf = async (semesterId: string, dimension: string, entityIds?: number[]) => {
  const res = await http.post<BlobPart>('/api/v1/export/pdf', { semesterId, dimension, entityIds }, { responseType: 'blob' });
  return res.data;
};

export const getExportPreview = async (semesterId: string, dimension: string, entityIds?: number[]) => {
  const res = await http.post<ApiResponse<ExportPreview>>('/api/v1/export/preview', { semesterId, dimension, entityIds });
  return res.data;
};
