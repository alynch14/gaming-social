<template>
  <div class="auth-page">
    <div class="auth-bg">
      <div class="auth-grid"></div>
      <div class="auth-glow"></div>
    </div>

    <div class="auth-card">
      <div class="auth-logo">
        <span class="auth-logo-icon">⬡</span>
        <span class="auth-logo-text">Guild<span class="text-accent">Net</span></span>
      </div>

      <h1 class="auth-title">Welcome Back</h1>
      <p class="auth-sub">Sign in to your account</p>

      <form @submit.prevent="handleLogin" class="auth-form">
        <div class="field">
          <label class="label">Username</label>
          <input v-model="form.username" class="input" placeholder="Enter username" required autocomplete="username" />
        </div>
        <div class="field">
          <label class="label">Password</label>
          <input v-model="form.password" type="password" class="input" placeholder="••••••••" required autocomplete="current-password" />
        </div>

        <div v-if="error" class="auth-error">{{ error }}</div>

        <button type="submit" class="btn btn-primary btn-lg w-full" :disabled="loading">
          <span v-if="loading" class="btn-spinner"></span>
          {{ loading ? 'Authenticating...' : 'Sign In' }}
        </button>
      </form>

      <p class="auth-footer">
        New to GuildNet?
        <RouterLink to="/register" class="text-accent">Create account →</RouterLink>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth   = useAuthStore()

const form    = reactive({ username: '', password: '' })
const loading = ref(false)
const error   = ref('')

async function handleLogin() {
  error.value = ''
  loading.value = true
  try {
    await auth.login(form)
    router.push('/')
  } catch (e) {
    error.value = e.response?.data?.message || 'Invalid credentials'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: var(--bg-void);
}

.auth-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}
.auth-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(0,212,255,0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0,212,255,0.04) 1px, transparent 1px);
  background-size: 48px 48px;
}
.auth-glow {
  position: absolute;
  top: -200px; left: 50%;
  transform: translateX(-50%);
  width: 600px; height: 600px;
  background: radial-gradient(ellipse at center, rgba(0,212,255,0.08) 0%, transparent 70%);
}

.auth-card {
  position: relative;
  background: var(--bg-surface);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-lg);
  padding: 48px 40px;
  width: 100%;
  max-width: 420px;
  box-shadow: 0 40px 80px rgba(0,0,0,0.6);
}

.auth-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-family: var(--font-display);
  font-size: 2rem;
  font-weight: 700;
  color: var(--text-bright);
  margin-bottom: 32px;
  letter-spacing: 0.04em;
}
.auth-logo-icon {
  color: var(--accent);
  text-shadow: 0 0 24px var(--accent-glow);
}

.auth-title {
  font-size: 1.8rem;
  text-align: center;
  margin-bottom: 4px;
}
.auth-sub {
  text-align: center;
  color: var(--text-muted);
  font-size: 0.9rem;
  margin-bottom: 32px;
}

.auth-form { display: flex; flex-direction: column; gap: 0; }

.auth-error {
  background: rgba(255,61,90,0.1);
  border: 1px solid rgba(255,61,90,0.25);
  border-radius: var(--radius-sm);
  color: var(--danger);
  padding: 10px 14px;
  font-size: 0.87rem;
  margin-bottom: 16px;
}

.auth-footer {
  text-align: center;
  color: var(--text-muted);
  font-size: 0.88rem;
  margin-top: 24px;
}

.btn-spinner {
  display: inline-block;
  width: 14px; height: 14px;
  border: 2px solid rgba(0,0,0,0.3);
  border-top-color: var(--bg-void);
  border-radius: 50%;
  animation: spin 600ms linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
</style>
