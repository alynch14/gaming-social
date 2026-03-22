<template>
  <div class="leaderboard-view">
    <div class="leaderboard-header">
      <h2 class="leaderboard-title">▲ Global Leaderboard</h2>
      <p class="text-muted">Top players ranked by total XP earned</p>
    </div>

    <LoadingSpinner v-if="loading" size="page" label="Loading rankings..." />

    <div v-else class="leaderboard-table">
      <div class="lb-thead">
        <span class="lb-col-rank">Rank</span>
        <span class="lb-col-player">Player</span>
        <span class="lb-col-stat">Level</span>
        <span class="lb-col-stat">XP</span>
        <span class="lb-col-stat">Achievements</span>
        <span class="lb-col-stat">Completed</span>
      </div>

      <TransitionGroup name="slide-up" tag="div">
        <div
          v-for="entry in entries"
          :key="entry.user.id"
          class="lb-row"
          :class="{
            gold:   entry.rank === 1,
            silver: entry.rank === 2,
            bronze: entry.rank === 3,
            'my-row': entry.user.id === myId
          }"
        >
          <div class="lb-col-rank">
            <span class="rank-badge">
              {{ entry.rank === 1 ? '◆' : entry.rank === 2 ? '◇' : entry.rank === 3 ? '▲' : `#${entry.rank}` }}
            </span>
          </div>

          <RouterLink :to="`/profile/${entry.user.id}`" class="lb-col-player lb-player">
            <div class="avatar avatar-sm" style="overflow:hidden">
              <img v-if="entry.user.avatarUrl" :src="entry.user.avatarUrl" style="width:100%;height:100%;object-fit:cover" />
              <span v-else>{{ entry.user.username?.[0]?.toUpperCase() }}</span>
            </div>
            <div>
              <div class="lb-name">{{ entry.user.username }}</div>
              <div class="lb-tag text-muted">{{ entry.user.gamerTag }}</div>
            </div>
          </RouterLink>

          <div class="lb-col-stat">
            <span class="badge badge-accent">LVL {{ entry.level }}</span>
          </div>

          <div class="lb-col-stat">
            <span class="lb-xp font-mono">{{ entry.xp?.toLocaleString() }}</span>
          </div>

          <div class="lb-col-stat">
            <span class="lb-num text-gold">◆ {{ entry.achievementCount }}</span>
          </div>

          <div class="lb-col-stat">
            <span class="lb-num text-success">✓ {{ entry.gamesCompleted }}</span>
          </div>
        </div>
      </TransitionGroup>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { getTopByXp } from '@/api/leaderboard'
import { useAuthStore } from '@/stores/auth'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'

const auth    = useAuthStore()
const myId    = auth.userId
const entries = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const { data } = await getTopByXp(100)
    entries.value = data.data
  } finally { loading.value = false }
})
</script>

<style scoped>
.leaderboard-view { display: flex; flex-direction: column; gap: 24px; }

.leaderboard-header { padding: 4px 0; }
.leaderboard-title {
  font-family: var(--font-display);
  font-size: 1.8rem;
  font-weight: 700;
  color: var(--text-bright);
  margin-bottom: 4px;
}

.leaderboard-table {
  background: var(--bg-surface);
  border: 1px solid var(--border-dim);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.lb-thead {
  display: grid;
  grid-template-columns: 70px 1fr 100px 140px 140px 120px;
  padding: 10px 20px;
  border-bottom: 1px solid var(--border-dim);
  background: var(--bg-raised);
  font-family: var(--font-display);
  font-size: 0.68rem;
  font-weight: 700;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  color: var(--text-dim);
}

.lb-row {
  display: grid;
  grid-template-columns: 70px 1fr 100px 140px 140px 120px;
  align-items: center;
  padding: 12px 20px;
  border-bottom: 1px solid var(--border-dim);
  transition: background var(--transition);
}
.lb-row:last-child { border-bottom: none; }
.lb-row:hover { background: var(--bg-hover); }

.lb-row.gold   { background: rgba(255,184,0,0.05); border-left: 3px solid var(--gold); }
.lb-row.silver { background: rgba(176,190,197,0.04); border-left: 3px solid #b0bec5; }
.lb-row.bronze { background: rgba(161,136,127,0.04); border-left: 3px solid #a1887f; }
.lb-row.my-row { background: var(--accent-dim); }

.lb-col-rank { display: flex; align-items: center; justify-content: center; }
.rank-badge {
  font-family: var(--font-display);
  font-weight: 700;
  font-size: 0.9rem;
  color: var(--text-muted);
}
.gold   .rank-badge { color: var(--gold); font-size: 1.1rem; text-shadow: 0 0 10px rgba(255,184,0,0.5); }
.silver .rank-badge { color: #b0bec5; font-size: 1rem; }
.bronze .rank-badge { color: #a1887f; font-size: 1rem; }

.lb-player {
  display: flex; align-items: center; gap: 10px;
  text-decoration: none;
}
.lb-name { font-family: var(--font-display); font-weight: 700; font-size: 0.92rem; color: var(--text-bright); }
.lb-name:hover { color: var(--accent); }
.lb-tag { font-size: 0.73rem; }

.lb-col-stat { font-size: 0.87rem; }
.lb-xp { font-size: 0.88rem; color: var(--text-bright); }
.lb-num { font-family: var(--font-mono); font-size: 0.85rem; font-weight: 600; }

@media (max-width: 768px) {
  .lb-thead, .lb-row { grid-template-columns: 50px 1fr 80px 100px; }
  .lb-col-stat:nth-child(5), .lb-col-stat:nth-child(6) { display: none; }
  .lb-thead span:nth-child(5), .lb-thead span:nth-child(6) { display: none; }
}
</style>
