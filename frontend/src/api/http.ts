import axios, { AxiosError, AxiosResponse, InternalAxiosRequestConfig } from 'axios';

interface ApiErrorResponse {
  code: number;
  message: string;
  data: unknown;
  traceId: string;
}

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE ?? '/',
  timeout: 15000
});

http.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = token;
  }
  return config;
});

http.interceptors.response.use(
  (response: AxiosResponse<ApiErrorResponse>) => {
    const { data } = response;
    if (data.code === 401) {
      localStorage.removeItem('token');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
      return Promise.reject(new Error(data.message || '未登录或登录已失效'));
    }
    if (data.code === 403) {
      return Promise.reject(new Error(data.message || '无操作权限'));
    }
    if (data.code >= 400 && data.code < 500) {
      return Promise.reject(new Error(data.message || '请求参数错误'));
    }
    if (data.code >= 500) {
      return Promise.reject(new Error(data.message || '系统异常，请稍后重试'));
    }
    return response;
  },
  (error: AxiosError<ApiErrorResponse>) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    const message = error.response?.data?.message || error.message || '网络请求失败';
    return Promise.reject(new Error(message));
  }
);

export default http;
