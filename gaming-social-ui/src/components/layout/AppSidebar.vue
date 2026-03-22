<template>
  <aside class="sidebar">
    <!-- Logo -->
    <div class="logo">
      <span class="logo-icon">⬡</span>
      <span class="logo-text">Guild<span class="text-accent">Net</span></span>
    </div>

    <!-- User mini-profile -->
    <div class="user-chip" v-if="user" @click="goProfile">
      <div class="avatar avatar-sm user-avatar">
        <img v-if="user.avatarUrl" :src="user.avatarUrl" :alt="user.username" />
        <span v-else>{{ user.username?.[0]?.toUpperCase() }}</span>
      </div>
      <div class="user-chip-info">
        <div class="user-chip-name">{{ user.username }}</div>
        <div class="user-chip-level">
          <span class="text-accent">LVL {{ user.level }}</span>
          <span class="user-chip-xp">{{ user.xp?.toLocaleString() }} XP</span>
        </div>
      </div>
    </div>

    <nav class="nav">
      <div class="nav-section-label">MAIN</div>
      <RouterLink v-for="link in mainLinks" :key="link.to" :to="link.to" class="nav-link">
        <span class="nav-icon">{{ link.icon }}</span>
        <span class="nav-label">{{ link.label }}</span>
      </RouterLink>

      <div class="nav-section-label">GAMING</div>
      <RouterLink v-for="link in gamingLinks" :key="link.to" :to="link.to" class="nav-link">
        <span class="nav-icon">{{ link.icon }}</span>
        <span class="nav-label">{{ link.label }}</span>
      </RouterLink>

      <div class="nav-section-label">SOCIAL</div>
      <RouterLink v-for="link in socialLinks" :key="link.to" :to="link.to" class="nav-link">
        <span class="nav-icon">{{ link.icon }}</span>
        <span class="nav-label">{{ link.label }}</span>
        <span v-if="link.key === 'notifications' && unreadCount > 0" class="nav-badge notif-badge">
          {{ unreadCount > 99 ? '99+' : unreadCount }}
        </span>
      </RouterLink>

      <!-- Admin section — only visible to admins -->
      <template v-if="isAdmin">
        <div class="nav-section-label admin-label">ADMIN</div>
        <RouterLink to="/admin" class="nav-link nav-link-admin">
          <span class="nav-icon">◆</span>
          <span class="nav-label">Dashboard</span>
          <span v-if="pendingBadge > 0" class="nav-badge">{{ pendingBadge }}</span>
        </RouterLink>
      </template>
    </nav>

    <!-- Tutorial restart -->
    <div class="sidebar-tutorial">
      <button class="tutorial-restart-btn" @click="tutorial.restartTutorial()">
        <span>?</span> Restart Tutorial
      </button>
    </div>

    <div class="sidebar-footer">
      <button class="btn btn-ghost btn-sm w-full logout-btn" @click="handleLogout">
        <span>⎋</span> Logout
      </button>
    </div>
  </aside>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useNotificationStore } from '@/stores/notifications'
import { useTutorialStore } from '@/stores/tutorial'
import { getStats } from '@/api/admin'

const auth        = useAuthStore()
const notifStore  = useNotificationStore()
const tutorial    = useTutorialStore()
const router      = useRouter()

const user         = computed(() => auth.currentUser)
const isAdmin      = computed(() => auth.isAdmin)
const unreadCount  = computed(() => notifStore.unreadCount)
const pendingBadge = ref(0)

onMounted(async () => {
  if (isAdmin.value) {
    try {
      const { data } = await getStats()
      pendingBadge.value = data.data.pendingSubmissions || 0
    } catch {}
  }
})

const mainLinks = [
  { to: '/',       icon: '⊞', label: 'Feed' },
  { to: '/search', icon: '⌕', label: 'Search' },
]
const gamingLinks = [
  { to: '/games',          icon: '◈', label: 'Game Catalog' },
  { to: '/games/submit',   icon: '⊕', label: 'Submit a Game' },
  { to: '/library',        icon: '☰', label: 'My Library' },
  { to: '/achievements',   icon: '◆', label: 'Achievements' },
  { to: '/leaderboard',    icon: '▲', label: 'Leaderboard' },
  { to: '/marketplace',    icon: '⟐', label: 'Marketplace' },
]
const socialLinks = [
  { to: '/friends',        icon: '⬡', label: 'Friends' },
  { to: '/messages',       icon: '◫', label: 'Messages' },
  { to: '/notifications',  icon: '◉', label: 'Notifications', key: 'notifications' },
]

const goProfile = () => router.push(`/profile/${user.value?.id}`)
const handleLogout = () => { auth.logout(); router.push('/login') }
</script>

<style scoped>
.sidebar {
  width: var(--nav-width);
  height: 100vh;
  position: fixed;
  left: 0; top: 0;
  background: var(--bg-deep);
  border-right: 1px solid var(--border-dim);
  display: flex;
  flex-direction: column;
  padding: 20px 0;
  z-index: 100;
  overflow-y: auto;
}

.logo {
  display: flex; align-items: center; gap: 10px;
  padding: 0 20px 20px;
  font-family: var(--font-display); font-size: 1.5rem; font-weight: 700;
  color: var(--text-bright);
  border-bottom: 1px solid var(--border-dim); margin-bottom: 16px; letter-spacing: 0.04em;
}
.logo-icon { color: var(--accent); font-size: 1.8rem; line-height: 1; text-shadow: 0 0 20px var(--accent-glow); }

.user-chip {
  display: flex; align-items: center; gap: 10px;
  margin: 0 12px 20px; padding: 10px;
  background: var(--bg-surface); border: 1px solid var(--border-dim);
  border-radius: var(--radius); cursor: pointer; transition: all var(--transition);
}
.user-chip:hover { border-color: var(--accent); background: var(--accent-dim); }
.user-avatar { overflow: hidden; border-color: var(--accent-dim); }
.user-avatar img { width: 100%; height: 100%; object-fit: cover; }
.user-chip-name { font-family: var(--font-display); font-weight: 700; font-size: 0.9rem; color: var(--text-bright); line-height: 1; margin-bottom: 3px; }
.user-chip-level { display: flex; align-items: center; gap: 6px; font-size: 0.72rem; }
.user-chip-xp { color: var(--text-dim); font-family: var(--font-mono); }

.nav { flex: 1; padding: 0 8px; display: flex; flex-direction: column; gap: 2px; }
.nav-section-label {
  font-family: var(--font-display); font-size: 0.65rem; font-weight: 700;
  letter-spacing: 0.14em; color: var(--text-dim); padding: 12px 12px 4px;
}
.admin-label { color: var(--danger); }

.nav-link {
  display: flex; align-items: center; gap: 10px;
  padding: 9px 12px; border-radius: var(--radius-sm);
  color: var(--text-muted); font-family: var(--font-display);
  font-size: 0.9rem; font-weight: 600; letter-spacing: 0.04em;
  text-decoration: none; transition: all var(--transition);
}
.nav-link:hover { background: var(--bg-hover); color: var(--text-bright); }
.nav-link.router-link-active {
  background: var(--accent-dim); color: var(--accent);
  border-left: 2px solid var(--accent); padding-left: 10px;
}
.nav-link-admin.router-link-active {
  background: rgba(255,61,90,0.08); color: var(--danger);
  border-left-color: var(--danger);
}
.nav-icon { font-size: 1rem; width: 18px; text-align: center; }
.nav-label { flex: 1; }
.nav-badge {
  background: var(--accent); color: var(--bg-void);
  font-size: 0.65rem; font-weight: 700; padding: 1px 6px;
  border-radius: 10px; font-family: var(--font-mono);
}
.notif-badge { background: var(--danger); }

.sidebar-tutorial {
  padding: 8px 12px 4px;
  border-top: 1px solid var(--border-dim);
}
.tutorial-restart-btn {
  width: 100%; background: none; border: none;
  color: var(--text-dim); font-family: var(--font-display);
  font-size: 0.75rem; font-weight: 600; letter-spacing: 0.06em;
  padding: 7px 12px; cursor: pointer; border-radius: var(--radius-sm);
  transition: all var(--transition); text-align: left; display: flex; align-items: center; gap: 6px;
}
.tutorial-restart-btn:hover { background: var(--bg-hover); color: var(--accent); }

.sidebar-footer { padding: 8px 12px 0; }
.logout-btn { justify-content: center; color: var(--text-muted); }
.logout-btn:hover { color: var(--danger); border-color: var(--danger); }
</style>
