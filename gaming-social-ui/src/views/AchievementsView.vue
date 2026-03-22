<template>
  <div class="achievements-view">
    <div class="ach-stats card" v-if="userAchievements.length > 0">
      <div class="stat-block">
        <div class="stat-value text-gold">{{ userAchievements.length }}</div>
        <div class="stat-label">Earned</div>
      </div>
      <div class="stat-block">
        <div class="stat-value text-muted">{{ all.length - userAchievements.length }}</div>
        <div class="stat-label">Locked</div>
      </div>
      <div class="stat-block">
        <div class="stat-value glow-text">{{ totalXp.toLocaleString() }}</div>
        <div class="stat-label">XP from Achievements</div>
      </div>
      <div class="ach-progress-wrap">
        <div class="ach-progress-label">
          <span class="text-muted" style="font-size:0.78rem;font-family:var(--font-display);letter-spacing:.06em;text-transform:uppercase">Progress</span>
          <span class="text-accent font-mono" style="font-size:0.78rem">{{ Math.round((userAchievements.length / Math.max(all.length, 1)) * 100) }}%</span>
        </div>
        <div class="xp-bar-track">
          <div class="xp-bar-fill" :style="{ width: (userAchievements.length / Math.max(all.length, 1) * 100) + '%' }"></div>
        </div>
      </div>
    </div>

    <LoadingSpinner v-if="loading" size="page" label="Loading achievements..." />

    <div v-else>
      <div v-for="cat in categories" :key="cat" class="ach-category">
        <div class="section-header">
          <div class="section-title">◆ <span>{{ cat || 'General' }}</span></div>
          <span class="text-muted" style="font-size:0.78rem">
            {{ byCategory(cat).filter(a => a.unlocked).length }} / {{ byCategory(cat).length }}
          </span>
        </div>
        <div class="ach-grid">
          <div
            v-for="a in byCategory(cat)"
            :key="a.id"
            class="ach-card"
            :class="{ unlocked: a.unlocked, locked: !a.unlocked }"
          >
            <div class="ach-icon-wrap" :style="{ background: a.unlocked ? (a.badgeColor || 'var(--accent-dim)') : 'var(--bg-raised)' }">
              <span class="ach-icon">{{ a.isSecret && !a.unlocked ? '?' : (a.iconUrl || '◆') }}</span>
            </div>
            <div class="ach-details">
              <div class="ach-name">{{ a.isSecret && !a.unlocked ? '???' : a.name }}</div>
              <div class="ach-desc">{{ a.isSecret && !a.unlocked ? 'Secret achievement' : a.description }}</div>
              <div class="ach-meta">
                <span class="badge badge-gold" style="font-size:0.65rem">+{{ a.xpReward }} XP</span>
                <span v-if="a.unlocked && a.unlockedAt" class="ach-date text-dim">
                  Unlocked {{ formatDate(a.unlockedAt) }}
                </span>
              </div>
            </div>
            <div v-if="a.unlocked" class="ach-checkmark">✓</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getAll, getUserAchievements } from '@/api/achievements'
import { useAuthStore } from '@/stores/auth'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'

const auth = useAuthStore()
const all               = ref([])
const userAchievements  = ref([])
const loading           = ref(true)

const totalXp   = computed(() => userAchievements.value.reduce((s, a) => s + (a.xpReward || 0), 0))
const categories= computed(() => [...new Set(all.value.map(a => a.category))].filter(Boolean).concat(['']))

function byCategory(cat) {
  return all.value.filter(a => (a.category || '') === cat)
}

onMounted(async () => {
  const [allRes, myRes] = await Promise.all([
    getAll(),
    getUserAchievements(auth.userId)
  ])
  userAchievements.value = myRes.data.data
  const unlockedIds = new Set(userAchievements.value.map(a => a.id))
  all.value = allRes.data.data.map(a => ({
    ...a,
    unlocked: unlockedIds.has(a.id),
    unlockedAt: userAchievements.value.find(u => u.id === a.id)?.unlockedAt
  }))
  loading.value = false
})

const formatDate = d => d ? new Date(d).toLocaleDateString() : ''
</script>

<style scoped>
.achievements-view { display: flex; flex-direction: column; gap: 24px; }

.ach-stats {
  display: flex; align-items: center; gap: 32px;
  padding: 20px 24px; flex-wrap: wrap;
}
.ach-progress-wrap { flex: 1; min-width: 200px; }
.ach-progress-label { display: flex; justify-content: space-between; margin-bottom: 6px; }

.ach-category { margin-bottom: 8px; }
.ach-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 10px;
}
.ach-card {
  display: flex; align-items: center; gap: 14px;
  background: var(--bg-surface);
  border: 1px solid var(--border-dim);
  border-radius: var(--radius);
  padding: 14px 16px;
  transition: all var(--transition);
  position: relative;
}
.ach-card.unlocked { border-color: var(--gold); background: rgba(255,184,0,0.04); }
.ach-card.locked { opacity: 0.55; }
.ach-card:hover { border-color: var(--border-subtle); }
.ach-card.unlocked:hover { border-color: var(--gold); box-shadow: 0 4px 20px rgba(255,184,0,0.1); }

.ach-icon-wrap {
  width: 48px; height: 48px;
  border-radius: var(--radius-sm);
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
  font-size: 1.4rem;
}
.ach-details { flex: 1; min-width: 0; }
.ach-name { font-family: var(--font-display); font-weight: 700; color: var(--text-bright); font-size: 0.9rem; margin-bottom: 2px; }
.ach-desc { font-size: 0.78rem; color: var(--text-muted); margin-bottom: 6px; line-height: 1.4; }
.ach-meta { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.ach-date { font-size: 0.7rem; font-family: var(--font-mono); }

.ach-checkmark {
  position: absolute; top: 10px; right: 12px;
  font-size: 0.8rem; font-weight: 700;
  color: var(--gold);
  font-family: var(--font-mono);
}
</style>
