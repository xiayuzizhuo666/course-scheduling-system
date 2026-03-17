<template>
  <div class="login-page">
    <div class="noise-overlay"></div>
    
    <div class="bg-decoration">
      <div class="orb orb-1"></div>
      <div class="orb orb-2"></div>
      <div class="orb orb-3"></div>
      <div class="grid-lines"></div>
    </div>
    
    <div class="login-container">
      <div class="brand-section">
        <div class="logo-wrapper animate-float">
          <Icon icon="solar:calendar-bold-duotone" class="logo-icon" />
        </div>
        <h1 class="brand-title">
          <span class="gradient-text">智慧排课</span>
        </h1>
        <p class="brand-subtitle">让每一节课都恰到好处</p>
      </div>
      
      <div class="login-card glass-card">
        <div class="card-header">
          <h2>欢迎回来</h2>
          <p>输入账号，开启高效排课之旅</p>
        </div>
        
        <form class="login-form" @submit.prevent="onLogin">
          <div class="input-group">
            <label>
              <Icon icon="solar:user-rounded-bold-duotone" />
              用户名
            </label>
            <div class="input-wrapper">
              <input 
                v-model="username" 
                type="text" 
                placeholder="输入用户名"
                autocomplete="username"
              />
            </div>
          </div>
          
          <div class="input-group">
            <label>
              <Icon icon="solar:lock-password-bold-duotone" />
              密码
            </label>
            <div class="input-wrapper">
              <input 
                v-model="password" 
                :type="showPassword ? 'text' : 'password'" 
                placeholder="输入密码"
                autocomplete="current-password"
              />
              <button type="button" class="toggle-password" @click="showPassword = !showPassword">
                <Icon :icon="showPassword ? 'solar:eye-closed-bold-duotone' : 'solar:eye-bold-duotone'" />
              </button>
            </div>
          </div>
          
          <button type="submit" class="submit-btn" :disabled="loading">
            <span v-if="!loading">立即登录</span>
            <span v-else class="loading-spinner"></span>
          </button>
        </form>
        
        <div class="demo-hint">
          <Icon icon="solar:info-circle-bold-duotone" />
          <span>演示账号：<strong>admin</strong> / <strong>123456</strong></span>
        </div>
      </div>
      
      <div class="features">
        <div class="feature-item">
          <Icon icon="solar:magic-stick-3-bold-duotone" />
          <span>智能排课</span>
        </div>
        <div class="feature-item">
          <Icon icon="solar:shield-check-bold-duotone" />
          <span>冲突检测</span>
        </div>
        <div class="feature-item">
          <Icon icon="solar:document-text-bold-duotone" />
          <span>一键导出</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Icon } from '@iconify/vue';
import { login, me } from '../api/scheduling';
import { useAppStore } from '../store/useAppStore';

const store = useAppStore();
const router = useRouter();
const username = ref('admin');
const password = ref('123456');
const showPassword = ref(false);
const loading = ref(false);

const onLogin = async () => {
  if (!username.value || !password.value) {
    ElMessage.warning('请填写用户名和密码');
    return;
  }
  
  loading.value = true;
  try {
    const res = await login(username.value, password.value);
    if (res.code !== 200) {
      ElMessage.error(res.message);
      return;
    }
    store.setToken(res.data.token);
    try {
      const meRes = await me();
      if (meRes.code === 200) {
        store.setRoles(meRes.data.roles);
      }
    } catch {
      // ignore
    }
    ElMessage.success('登录成功');
    router.push('/dashboard');
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '登录失败');
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-primary);
  position: relative;
  overflow: hidden;
}

.bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.4;
}

.orb-1 {
  width: 500px;
  height: 500px;
  background: var(--color-accent-primary);
  top: -200px;
  right: -100px;
  animation: float 8s ease-in-out infinite;
}

.orb-2 {
  width: 400px;
  height: 400px;
  background: var(--color-accent-secondary);
  bottom: -150px;
  left: -100px;
  animation: float 10s ease-in-out infinite reverse;
}

.orb-3 {
  width: 300px;
  height: 300px;
  background: var(--color-accent-tertiary);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: pulse-glow 6s ease-in-out infinite;
}

.grid-lines {
  position: absolute;
  inset: 0;
  background-image: 
    linear-gradient(rgba(255, 107, 53, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 107, 53, 0.03) 1px, transparent 1px);
  background-size: 60px 60px;
}

.login-container {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 32px;
  padding: 40px;
}

.brand-section {
  text-align: center;
}

.logo-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  background: var(--gradient-accent);
  border-radius: var(--radius-xl);
  margin-bottom: 20px;
  box-shadow: 0 20px 60px rgba(255, 107, 53, 0.3);
}

.logo-icon {
  font-size: 40px;
  color: var(--color-bg-primary);
}

.brand-title {
  font-family: var(--font-display);
  font-size: 42px;
  font-weight: 700;
  margin: 0 0 8px;
  letter-spacing: -1px;
}

.brand-subtitle {
  font-family: var(--font-body);
  font-size: 16px;
  color: var(--color-text-secondary);
  margin: 0;
}

.login-card {
  width: 400px;
  padding: 32px;
  position: relative;
}

.login-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--gradient-accent);
  border-radius: var(--radius-lg) var(--radius-lg) 0 0;
}

.card-header {
  text-align: center;
  margin-bottom: 28px;
}

.card-header h2 {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 8px;
  color: var(--color-text-primary);
}

.card-header p {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.input-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.input-group label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-secondary);
}

.input-group label .iconify {
  font-size: 16px;
  color: var(--color-accent-primary);
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-wrapper input {
  width: 100%;
  padding: 14px 16px;
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-primary);
  font-family: var(--font-body);
  font-size: 15px;
  transition: all var(--transition-base);
}

.input-wrapper input::placeholder {
  color: var(--color-text-muted);
}

.input-wrapper input:hover {
  border-color: var(--color-text-muted);
}

.input-wrapper input:focus {
  outline: none;
  border-color: var(--color-accent-primary);
  box-shadow: 0 0 0 3px rgba(255, 107, 53, 0.1);
}

.toggle-password {
  position: absolute;
  right: 12px;
  background: none;
  border: none;
  padding: 4px;
  cursor: pointer;
  color: var(--color-text-muted);
  transition: color var(--transition-fast);
}

.toggle-password:hover {
  color: var(--color-text-primary);
}

.toggle-password .iconify {
  font-size: 20px;
}

.submit-btn {
  width: 100%;
  padding: 16px;
  margin-top: 8px;
  background: var(--gradient-accent);
  border: none;
  border-radius: var(--radius-md);
  color: var(--color-bg-primary);
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-base);
  position: relative;
  overflow: hidden;
}

.submit-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.3), transparent);
  transition: left var(--transition-base);
}

.submit-btn:hover:not(:disabled)::before {
  left: 100%;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(255, 107, 53, 0.4);
}

.submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.loading-spinner {
  display: inline-block;
  width: 20px;
  height: 20px;
  border: 2px solid transparent;
  border-top-color: var(--color-bg-primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.demo-hint {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 20px;
  padding: 12px 16px;
  background: rgba(255, 107, 53, 0.1);
  border: 1px solid rgba(255, 107, 53, 0.2);
  border-radius: var(--radius-md);
  font-size: 13px;
  color: var(--color-text-secondary);
}

.demo-hint .iconify {
  font-size: 18px;
  color: var(--color-accent-primary);
}

.demo-hint strong {
  color: var(--color-accent-primary);
  font-weight: 600;
}

.features {
  display: flex;
  gap: 24px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  font-size: 13px;
  color: var(--color-text-secondary);
  transition: all var(--transition-base);
}

.feature-item:hover {
  border-color: var(--color-accent-primary);
  color: var(--color-text-primary);
  transform: translateY(-2px);
}

.feature-item .iconify {
  font-size: 18px;
  color: var(--color-accent-primary);
}
</style>
