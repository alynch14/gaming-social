<template>
  <div class="library-view">
    <!-- Stats row -->
    <div class="stats-row card" v-if="stats">
      <div class="stat-block" v-for="s in statItems" :key="s.key">
        <div class="stat-value" :class="s.color">{{ stats[s.key] }}</div>
        <div class="stat-label">{{ s.label }}</div>
      </div>
    </div>

    <!-- Filter pills -->
    <div class="library-toolbar">
      <div class="status-filters">
        <button
          v-for="f in filters" :key="f.value"
          class="filter-btn"
          :class="{ active: activeFilter === f.value }"
          @click="setFilter(f.value)"
        >{{ f.label }}</button>
      </div>
    </div>

    <LoadingSpinner v-if="loading" size="page" label="Loading library..." />

    <div v-else-if="entries.length === 0" class="empty-state">
      <div class="icon">☰</div>
      <h3>Your library is empty</h3>
      <p>Browse the game catalog and add games to your collection</p>
      <RouterLink to="/games" class="btn btn-primary" style="margin-top:16px">Browse Games</RouterLink>
    </div>

    <div v-else class="library-grid">
      <div v-for="entry in entries" :key="entry.id" class="library-entry card">
        <!-- Cover art -->
        <RouterLink :to="`/games/${entry.game.id}`" class="entry-cover-link">
          <div class="entry-cover">
            <img
              v-if="entry.game.coverImageUrl"
              :src="entry.game.coverImageUrl"
              :alt="entry.game.title"
              class="entry-cover-img"
              loading="lazy"
              @error="e => e.target.parentElement.classList.add('img-error')"
            />
            <span v-else class="entry-cover-icon">◈</span>
          </div>
        </RouterLink>

        <div class="entry-info">
          <RouterLink :to="`/games/${entry.game.id}`" class="entry-title">{{ entry.game.title }}</RouterLink>
          <div class="entry-meta">
            <span class="badge" :class="statusBadge(entry.status)">{{ statusLabel(entry.status) }}</span>
            <span v-if="entry.game.platform" class="badge badge-muted">{{ entry.game.platform.split(',')[0].trim() }}</span>
          </div>
          <div class="entry-details">
            <span v-if="entry.hoursPlayed != null" class="entry-hours font-mono">⏱ {{ entry.hoursPlayed }}h</span>
            <span v-if="entry.userRating" class="entry-rating text-gold font-mono">★ {{ entry.userRating }}/10</span>
          </div>
          <p v-if="entry.notes" class="entry-notes text-muted">{{ entry.notes }}</p>
        </div>

        <div class="entry-actions">
          <button class="icon-btn" @click="openEdit(entry)" title="Edit">✎</button>
          <button class="icon-btn danger" @click="removeEntry(entry)" title="Remove">✕</button>
        </div>
      </div>
    </div>

    <div v-if="hasMore && entries.length > 0" style="text-align:center;padding:16px 0">
      <button class="btn btn-ghost" @click="loadMore" :disabled="loadingMore">
        {{ loadingMore ? 'Loading...' : 'Load more' }}
      </button>
    </div>

    <!-- Edit modal -->
    <Modal v-model="showEdit" title="✎ Edit Game Entry">
      <div class="field">
        <label class="label">Status</label>
        <select v-model="editForm.status" class="input">
          <option v-for="f in filters.slice(1)" :key="f.value" :value="f.value">{{ f.label }}</option>
        </select>
      </div>
      <div class="field">
        <label class="label">Hours Played</label>
        <input v-model.number="editForm.hoursPlayed" class="input" type="number" min="0" />
      </div>
      <div class="field">
        <label class="label">Your Rating (1–10)</label>
        <input v-model.number="editForm.userRating" class="input" type="number" min="1" max="10" />
      </div>
      <div class="field">
        <label class="label">Notes</label>
        <textarea v-model="editForm.notes" class="input" rows="3" placeholder="Personal notes..."></textarea>
      </div>
      <template #footer>
        <button class="btn btn-ghost" @click="showEdit = false">Cancel</button>
        <button class="btn btn-primary" @click="saveEdit" :disabled="saving">{{ saving ? 'Saving...' : 'Save' }}</button>
      </template>
    </Modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { getLibrary, getStats, updateGame, removeGame } from '@/api/library'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'
import Modal from '@/components/ui/Modal.vue'

const auth    = useAuthStore()
const toast   = useToastStore()

const entries      = ref([])
const stats        = ref(null)
const loading      = ref(true)
const loadingMore  = ref(false)
const hasMore      = ref(false)
const page         = ref(0)
const activeFilter = ref('')
const showEdit     = ref(false)
const editEntry    = ref(null)
const editForm     = ref({})
const saving       = ref(false)

const statItems = [
  { key: 'totalGames', label: 'Total',     color: 'text-bright' },
  { key: 'playing',    label: 'Playing',   color: 'text-accent' },
  { key: 'completed',  label: 'Completed', color: 'text-success' },
  { key: 'backlog',    label: 'Backlog',   color: 'text-muted' },
  { key: 'wishlist',   label: 'Wishlist',  color: 'text-gold' },
  { key: 'dropped',    label: 'Dropped',   color: 'text-danger' },
]
const filters = [
  { value: '',           label: 'All' },
  { value: 'PLAYING',    label: 'Playing' },
  { value: 'COMPLETED',  label: 'Completed' },
  { value: 'BACKLOG',    label: 'Backlog' },
  { value: 'WISHLIST',   label: 'Wishlist' },
  { value: 'ON_HOLD',    label: 'On Hold' },
  { value: 'DROPPED',    label: 'Dropped' },
]

onMounted(async () => {
  await Promise.all([fetchEntries(true), fetchStats()])
})

async function fetchStats() {
  try { const { data } = await getStats(auth.userId); stats.value = data.data } catch {}
}

async function fetchEntries(reset = true) {
  if (reset) { page.value = 0; entries.value = []; loading.value = true }
  else loadingMore.value = true
  try {
    const params = { page: page.value, size: 20 }
    if (activeFilter.value) params.status = activeFilter.value
    const { data } = await getLibrary(auth.userId, params)
    entries.value.push(...data.data.content)
    hasMore.value = !data.data.last
    page.value++
  } finally { loading.value = false; loadingMore.value = false }
}

async function loadMore() { await fetchEntries(false) }

function setFilter(val) { activeFilter.value = val; fetchEntries(true) }

function openEdit(entry) {
  editEntry.value = entry
  editForm.value = {
    status: entry.status,
    hoursPlayed: entry.hoursPlayed ?? 0,
    userRating: entry.userRating || null,
    notes: entry.notes || '',
    // gameId still sent so backend validation passes (not @NotNull anymore, but safe to send)
    gameId: entry.game.id,
  }
  showEdit.value = true
}

async function saveEdit() {
  saving.value = true
  try {
    const { data } = await updateGame(editEntry.value.id, editForm.value)
    const idx = entries.value.findIndex(e => e.id === editEntry.value.id)
    if (idx !== -1) entries.value[idx] = data.data
    showEdit.value = false
    toast.success('Entry updated!')
    await fetchStats()
  } catch { toast.error('Failed to update') }
  finally { saving.value = false }
}

async function removeEntry(entry) {
  if (!confirm(`Remove ${entry.game.title} from library?`)) return
  try {
    await removeGame(entry.id)
    entries.value = entries.value.filter(e => e.id !== entry.id)
    toast.success('Removed from library')
    await fetchStats()
  } catch { toast.error('Failed to remove') }
}

const statusBadge = s => ({
  PLAYING: 'badge-accent', COMPLETED: 'badge-success', BACKLOG: 'badge-muted',
  WISHLIST: 'badge-gold', ON_HOLD: 'badge-muted', DROPPED: 'badge-danger',
}[s] || 'badge-muted')

const statusLabel = s => ({
  PLAYING: 'Playing', COMPLETED: 'Completed', BACKLOG: 'Backlog',
  WISHLIST: 'Wishlist', ON_HOLD: 'On Hold', DROPPED: 'Dropped',
}[s] || s)
</script>

<style scoped>
.library-view { display: flex; flex-direction: column; gap: 20px; }

.stats-row { display: flex; justify-content: space-around; padding: 20px; gap: 16px; flex-wrap: wrap; }

.library-toolbar { display: flex; align-items: center; }
.status-filters { display: flex; gap: 6px; flex-wrap: wrap; }
.filter-btn {
  background: var(--bg-surface); border: 1px solid var(--border-dim);
  color: var(--text-muted); font-family: var(--font-display);
  font-size: 0.78rem; font-weight: 700; letter-spacing: 0.06em;
  text-transform: uppercase; padding: 6px 14px; border-radius: 20px;
  cursor: pointer; transition: all var(--transition);
}
.filter-btn:hover  { border-color: var(--border-subtle); color: var(--text-bright); }
.filter-btn.active { background: var(--accent-dim); border-color: var(--accent); color: var(--accent); }

.library-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 12px;
}

.library-entry {
  display: flex; gap: 14px; align-items: flex-start;
  padding: 14px 16px; position: relative;
}

.entry-cover-link { flex-shrink: 0; display: block; }
.entry-cover {
  width: 60px; height: 80px;
  border-radius: var(--radius-sm);
  overflow: hidden;
  background: var(--bg-raised);
  border: 1px solid var(--border-dim);
  display: flex; align-items: center; justify-content: center;
  transition: border-color var(--transition);
}
.entry-cover:hover { border-color: var(--accent); }
.entry-cover-img { width: 100%; height: 100%; object-fit: cover; display: block; }
.entry-cover-icon { font-size: 1.4rem; color: var(--border-subtle); }

.entry-info { flex: 1; min-width: 0; }
.entry-title {
  font-family: var(--font-display); font-weight: 700; color: var(--text-bright);
  font-size: 0.92rem; text-decoration: none; display: block; margin-bottom: 6px;
}
.entry-title:hover { color: var(--accent); }
.entry-meta { display: flex; gap: 5px; margin-bottom: 6px; flex-wrap: wrap; }
.entry-details { display: flex; gap: 12px; margin-bottom: 4px; }
.entry-hours, .entry-rating { font-size: 0.78rem; }
.entry-notes { font-size: 0.8rem; line-height: 1.5; margin-top: 4px; }

.entry-actions { display: flex; gap: 4px; flex-shrink: 0; }
.icon-btn {
  background: none; border: none; font-size: 0.85rem; cursor: pointer;
  color: var(--text-dim); padding: 5px 8px; border-radius: var(--radius-sm);
  transition: all var(--transition);
}
.icon-btn:hover       { background: var(--bg-hover); color: var(--text-bright); }
.icon-btn.danger:hover { color: var(--danger); }
</style>
