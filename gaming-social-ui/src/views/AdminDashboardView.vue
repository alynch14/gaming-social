<template>
  <div class="admin-view">
    <!-- Header -->
    <div class="admin-header">
      <div class="admin-header-info">
        <h1 class="admin-title">⬡ Admin Dashboard</h1>
        <span class="badge badge-danger">ADMIN</span>
      </div>
    </div>

    <!-- Stats row -->
    <div class="stats-grid" v-if="stats">
      <div class="stat-card card" v-for="s in statCards" :key="s.key">
        <div class="stat-card-icon">{{ s.icon }}</div>
        <div class="stat-card-value" :class="s.color">{{ stats[s.key]?.toLocaleString() }}</div>
        <div class="stat-card-label">{{ s.label }}</div>
      </div>
    </div>
    <div v-else class="stats-grid">
      <div class="stat-card card skeleton" v-for="i in 8" :key="i" style="height:90px"></div>
    </div>

    <!-- Tabs -->
    <div class="admin-tabs">
      <button v-for="t in tabs" :key="t.key" class="tab-btn" :class="{ active: tab === t.key }" @click="tab = t.key">
        {{ t.label }}
        <span v-if="t.key === 'submissions' && stats?.pendingSubmissions > 0" class="tab-badge">
          {{ stats.pendingSubmissions }}
        </span>
      </button>
    </div>

    <!-- ── USERS TAB ───────────────────────────────────────── -->
    <div v-if="tab === 'users'" class="tab-content">
      <div class="toolbar">
        <input v-model="userQuery" class="input toolbar-search"
          placeholder="⌕ Search users..." @input="debounceUserSearch" />
        <span class="text-muted" style="font-size:0.82rem;white-space:nowrap">
          {{ usersPage?.totalElements?.toLocaleString() }} users total
        </span>
      </div>

      <LoadingSpinner v-if="usersLoading" size="page" />
      <div v-else class="admin-table-wrap">
        <table class="admin-table">
          <thead>
            <tr>
              <th>User</th>
              <th>Email</th>
              <th>Role</th>
              <th>Level / XP</th>
              <th>Joined</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="u in users" :key="u.id" :class="{ 'row-banned': u.isBanned }">
              <td>
                <RouterLink :to="`/profile/${u.id}`" class="user-cell">
                  <div class="avatar avatar-sm" style="overflow:hidden;flex-shrink:0">
                    <img v-if="u.avatarUrl" :src="u.avatarUrl" style="width:100%;height:100%;object-fit:cover" />
                    <span v-else>{{ u.username?.[0]?.toUpperCase() }}</span>
                  </div>
                  <div>
                    <div class="cell-name">{{ u.username }}</div>
                    <div class="cell-sub text-muted">{{ u.gamerTag }}</div>
                  </div>
                </RouterLink>
              </td>
              <td><span class="text-muted" style="font-size:0.82rem">{{ u.email }}</span></td>
              <td>
                <select class="role-select" :value="u.role" @change="e => changeRole(u, e.target.value)">
                  <option value="USER">USER</option>
                  <option value="MODERATOR">MODERATOR</option>
                  <option value="ADMIN">ADMIN</option>
                </select>
              </td>
              <td>
                <span class="badge badge-accent">LVL {{ u.level }}</span>
                <span class="font-mono text-muted" style="font-size:0.75rem;margin-left:6px">{{ u.xp?.toLocaleString() }}</span>
              </td>
              <td><span class="text-dim font-mono" style="font-size:0.75rem">{{ formatDate(u.createdAt) }}</span></td>
              <td>
                <span v-if="u.isBanned" class="badge badge-danger">Banned</span>
                <span v-else class="badge badge-success">Active</span>
              </td>
              <td>
                <div class="row-actions">
                  <button v-if="!u.isBanned" class="btn btn-danger btn-sm" @click="ban(u)">Ban</button>
                  <button v-else class="btn btn-ghost btn-sm" @click="unban(u)">Unban</button>
                  <button class="btn btn-ghost btn-sm text-danger"
                    @click="confirmDelete(u)" style="--btn-color:var(--danger)">Delete</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="pagination" v-if="usersPage?.totalPages > 1">
        <button class="btn btn-ghost btn-sm" :disabled="userPageNum === 0" @click="userPageNum--; fetchUsers()">← Prev</button>
        <span class="text-muted" style="font-size:0.82rem">
          Page {{ userPageNum + 1 }} of {{ usersPage.totalPages }}
        </span>
        <button class="btn btn-ghost btn-sm" :disabled="userPageNum + 1 >= usersPage.totalPages" @click="userPageNum++; fetchUsers()">Next →</button>
      </div>
    </div>

    <!-- ── SUBMISSIONS TAB ─────────────────────────────────── -->
    <div v-if="tab === 'submissions'" class="tab-content">
      <div class="toolbar">
        <div class="sub-filters">
          <button v-for="f in subFilters" :key="f.value" class="filter-btn"
            :class="{ active: subFilter === f.value }" @click="setSubFilter(f.value)">
            {{ f.label }}
          </button>
        </div>
      </div>

      <LoadingSpinner v-if="subsLoading" size="page" />
      <div v-else-if="submissions.length === 0" class="empty-state">
        <div class="icon">✓</div>
        <h3>No submissions to review</h3>
      </div>
      <div v-else class="submissions-list">
        <div v-for="s in submissions" :key="s.id" class="sub-review-card card">
          <div class="sub-review-cover">
            <img v-if="s.coverImageUrl" :src="s.coverImageUrl" :alt="s.title"
              class="sub-review-cover-img" @error="e => e.target.style.display='none'" />
            <span v-else class="sub-review-cover-ph">◈</span>
          </div>

          <div class="sub-review-info">
            <div class="sub-review-title">{{ s.title }}</div>
            <div class="sub-review-meta">
              <span class="badge badge-muted" v-if="s.genre">{{ s.genre }}</span>
              <span class="badge badge-muted" v-if="s.platform">{{ s.platform }}</span>
              <span class="badge badge-muted" v-if="s.releaseYear">{{ s.releaseYear }}</span>
            </div>
            <div v-if="s.developer" class="text-muted" style="font-size:0.8rem">
              {{ s.developer }}<span v-if="s.publisher"> · {{ s.publisher }}</span>
            </div>
            <p v-if="s.description" class="sub-review-desc text-muted">{{ truncate(s.description, 150) }}</p>
            <div class="sub-submitter">
              Submitted by
              <RouterLink :to="`/profile/${s.submittedBy.id}`" class="text-accent">{{ s.submittedBy.username }}</RouterLink>
              on {{ formatDate(s.createdAt) }}
            </div>
          </div>

          <div class="sub-review-actions" v-if="s.status === 'PENDING'">
            <div class="field" style="margin-bottom:10px">
              <label class="label">Review note (optional)</label>
              <textarea v-model="reviewNotes[s.id]" class="input" rows="2"
                placeholder="Reason for approval or rejection..."></textarea>
            </div>
            <div style="display:flex;gap:8px">
              <button class="btn btn-primary btn-sm" @click="approve(s)" :disabled="actionLoading[s.id]">
                ✓ Approve
              </button>
              <button class="btn btn-danger btn-sm" @click="reject(s)" :disabled="actionLoading[s.id]">
                ✕ Reject
              </button>
            </div>
          </div>
          <div class="sub-review-done" v-else>
            <span class="badge" :class="s.status === 'APPROVED' ? 'badge-success' : 'badge-danger'">
              {{ s.status === 'APPROVED' ? '✓ Approved' : '✕ Rejected' }}
            </span>
            <div v-if="s.reviewNote" class="review-note-text">{{ s.reviewNote }}</div>
          </div>
        </div>
      </div>

      <div class="pagination" v-if="subsPage?.totalPages > 1">
        <button class="btn btn-ghost btn-sm" :disabled="subPageNum === 0" @click="subPageNum--; fetchSubmissions()">← Prev</button>
        <span class="text-muted" style="font-size:0.82rem">Page {{ subPageNum+1 }} of {{ subsPage.totalPages }}</span>
        <button class="btn btn-ghost btn-sm" :disabled="subPageNum+1 >= subsPage.totalPages" @click="subPageNum++; fetchSubmissions()">Next →</button>
      </div>
    </div>

    <!-- ── GAME EDITOR TAB ─────────────────────────────────── -->
    <div v-if="tab === 'games'" class="tab-content">
      <div class="toolbar">
        <input v-model="gameQuery" class="input toolbar-search"
          placeholder="⌕ Search games to edit..." @input="debounceGameSearch" />
      </div>

      <LoadingSpinner v-if="gamesLoading" size="page" />
      <div v-else class="games-editor-grid">
        <div v-for="g in adminGames" :key="g.id" class="game-edit-card card">
          <div class="game-edit-cover">
            <img v-if="g.coverImageUrl" :src="g.coverImageUrl" :alt="g.title" class="game-edit-cover-img" loading="lazy" />
            <span v-else>◈</span>
          </div>
          <div class="game-edit-info">
            <div class="game-edit-title">{{ g.title }}</div>
            <div class="game-edit-meta">
              <span class="badge badge-muted" v-if="g.genre">{{ g.genre }}</span>
              <span class="badge badge-muted" v-if="g.releaseYear">{{ g.releaseYear }}</span>
            </div>
          </div>
          <button class="btn btn-ghost btn-sm" @click="openEdit(g)">✎ Edit</button>
        </div>
      </div>

      <div class="pagination" v-if="gamesPage?.totalPages > 1">
        <button class="btn btn-ghost btn-sm" :disabled="gamePageNum === 0" @click="gamePageNum--; fetchAdminGames()">← Prev</button>
        <span class="text-muted" style="font-size:0.82rem">Page {{ gamePageNum+1 }} of {{ gamesPage.totalPages }}</span>
        <button class="btn btn-ghost btn-sm" :disabled="gamePageNum+1 >= gamesPage.totalPages" @click="gamePageNum++; fetchAdminGames()">Next →</button>
      </div>
    </div>

    <!-- Game edit modal -->
    <Modal v-model="showGameEdit" :title="`✎ Edit: ${editingGame?.title}`" maxWidth="620px">
      <div v-if="editingGame" class="game-edit-form">
        <div class="field">
          <label class="label">Title</label>
          <input v-model="editForm.title" class="input" required />
        </div>
        <div class="form-row">
          <div class="field">
            <label class="label">Genre</label>
            <input v-model="editForm.genre" class="input" />
          </div>
          <div class="field">
            <label class="label">Release Year</label>
            <input v-model.number="editForm.releaseYear" class="input" type="number" min="1970" max="2030" />
          </div>
        </div>
        <div class="field">
          <label class="label">Platform(s)</label>
          <input v-model="editForm.platform" class="input" />
        </div>
        <div class="form-row">
          <div class="field">
            <label class="label">Developer</label>
            <input v-model="editForm.developer" class="input" />
          </div>
          <div class="field">
            <label class="label">Publisher</label>
            <input v-model="editForm.publisher" class="input" />
          </div>
        </div>
        <div class="field">
          <label class="label">Cover Image URL</label>
          <input v-model="editForm.coverImageUrl" class="input" />
          <div v-if="editForm.coverImageUrl" style="margin-top:8px">
            <img :src="editForm.coverImageUrl" :alt="editForm.title" style="height:80px;border-radius:4px;object-fit:cover" />
          </div>
        </div>
        <div class="field">
          <label class="label">Description</label>
          <textarea v-model="editForm.description" class="input" rows="4"></textarea>
        </div>
      </div>
      <template #footer>
        <button class="btn btn-danger btn-sm" @click="deleteGameConfirm(editingGame)" style="margin-right:auto">Delete Game</button>
        <button class="btn btn-ghost" @click="showGameEdit = false">Cancel</button>
        <button class="btn btn-primary" @click="saveGameEdit" :disabled="savingGame">
          {{ savingGame ? 'Saving...' : 'Save Changes' }}
        </button>
      </template>
    </Modal>

    <!-- Delete user confirm modal -->
    <Modal v-model="showDeleteUser" title="⚠ Delete User">
      <p>Are you sure you want to permanently delete <strong class="text-bright">{{ deletingUser?.username }}</strong>?
        This will remove all their posts, reviews, and data. This cannot be undone.</p>
      <template #footer>
        <button class="btn btn-ghost" @click="showDeleteUser = false">Cancel</button>
        <button class="btn btn-danger" @click="executeDeleteUser" :disabled="deletingUserLoading">
          {{ deletingUserLoading ? 'Deleting...' : 'Delete Permanently' }}
        </button>
      </template>
    </Modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { RouterLink } from 'vue-router'
import * as adminApi from '@/api/admin'
import { getAllGames, searchGames } from '@/api/games'
import { useToastStore } from '@/stores/toast'
import { useDebounceFn } from '@vueuse/core'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'
import Modal from '@/components/ui/Modal.vue'

const toast = useToastStore()

const tab = ref('users')
const tabs = [
  { key: 'users',       label: '⬡ Users' },
  { key: 'submissions', label: '⊕ Game Submissions' },
  { key: 'games',       label: '◈ Game Editor' },
]

// ── Stats ──
const stats = ref(null)
const statCards = [
  { key: 'totalUsers',            label: 'Total Users',       icon: '⬡', color: 'text-bright' },
  { key: 'totalGames',            label: 'Games in Catalog',  icon: '◈', color: 'text-accent' },
  { key: 'totalPosts',            label: 'Total Posts',       icon: '◫', color: 'text-bright' },
  { key: 'totalReviews',          label: 'Reviews',           icon: '⭐', color: 'text-gold' },
  { key: 'pendingSubmissions',    label: 'Pending Subs',      icon: '⊕', color: 'text-gold' },
  { key: 'bannedUsers',           label: 'Banned Users',      icon: '✕', color: 'text-danger' },
  { key: 'adminUsers',            label: 'Admins',            icon: '◆', color: 'text-accent' },
  { key: 'totalMarketplaceListings', label: 'Listings',       icon: '⟐', color: 'text-bright' },
]

// ── Users ──
const users       = ref([])
const usersLoading= ref(false)
const usersPage   = ref(null)
const userPageNum = ref(0)
const userQuery   = ref('')
const showDeleteUser   = ref(false)
const deletingUser     = ref(null)
const deletingUserLoading = ref(false)

// ── Submissions ──
const submissions = ref([])
const subsLoading = ref(false)
const subsPage    = ref(null)
const subPageNum  = ref(0)
const subFilter   = ref('PENDING')
const reviewNotes = ref({})
const actionLoading = ref({})
const subFilters = [
  { value: 'PENDING',  label: '⏳ Pending' },
  { value: 'ALL',      label: 'All' },
]

// ── Games editor ──
const adminGames  = ref([])
const gamesLoading= ref(false)
const gamesPage   = ref(null)
const gamePageNum = ref(0)
const gameQuery   = ref('')
const showGameEdit= ref(false)
const editingGame = ref(null)
const editForm    = reactive({})
const savingGame  = ref(false)

onMounted(async () => {
  const { data } = await adminApi.getStats()
  stats.value = data.data
  await fetchUsers()
})

watch(tab, (t) => {
  if (t === 'submissions' && submissions.value.length === 0) fetchSubmissions()
  if (t === 'games' && adminGames.value.length === 0) fetchAdminGames()
})

// ── User management ──
async function fetchUsers() {
  usersLoading.value = true
  try {
    const fn = userQuery.value.trim() ? adminApi.searchUsers : adminApi.getAllUsers
    const args = userQuery.value.trim()
      ? [userQuery.value, { page: userPageNum.value, size: 20 }]
      : [{ page: userPageNum.value, size: 20 }]
    const { data } = await fn(...args)
    users.value = data.data.content
    usersPage.value = data.data
  } finally { usersLoading.value = false }
}

const debounceUserSearch = useDebounceFn(() => { userPageNum.value = 0; fetchUsers() }, 350)

async function changeRole(user, role) {
  try {
    const { data } = await adminApi.updateUserRole(user.id, role)
    const idx = users.value.findIndex(u => u.id === user.id)
    if (idx !== -1) users.value[idx] = data.data
    toast.success(`${user.username}'s role updated to ${role}`)
    await refreshStats()
  } catch (e) { toast.error(e.response?.data?.message || 'Failed to update role') }
}

async function ban(user) {
  if (!confirm(`Ban ${user.username}?`)) return
  const { data } = await adminApi.banUser(user.id)
  const idx = users.value.findIndex(u => u.id === user.id)
  if (idx !== -1) users.value[idx] = data.data
  toast.success(`${user.username} has been banned`)
  await refreshStats()
}

async function unban(user) {
  const { data } = await adminApi.unbanUser(user.id)
  const idx = users.value.findIndex(u => u.id === user.id)
  if (idx !== -1) users.value[idx] = data.data
  toast.success(`${user.username} has been unbanned`)
  await refreshStats()
}

function confirmDelete(user) { deletingUser.value = user; showDeleteUser.value = true }

async function executeDeleteUser() {
  deletingUserLoading.value = true
  try {
    await adminApi.deleteUser(deletingUser.value.id)
    users.value = users.value.filter(u => u.id !== deletingUser.value.id)
    toast.success('User deleted')
    showDeleteUser.value = false
    await refreshStats()
  } catch (e) { toast.error('Failed to delete user') }
  finally { deletingUserLoading.value = false }
}

// ── Submissions ──
async function fetchSubmissions() {
  subsLoading.value = true
  try {
    const fn = subFilter.value === 'ALL' ? adminApi.getAllSubmissions : adminApi.getPendingSubmissions
    const { data } = await fn({ page: subPageNum.value, size: 20 })
    submissions.value = data.data.content
    subsPage.value = data.data
  } finally { subsLoading.value = false }
}

function setSubFilter(val) { subFilter.value = val; subPageNum.value = 0; fetchSubmissions() }

async function approve(s) {
  actionLoading.value[s.id] = true
  try {
    const { data } = await adminApi.approveSubmission(s.id, reviewNotes.value[s.id])
    const idx = submissions.value.findIndex(x => x.id === s.id)
    if (idx !== -1) submissions.value[idx] = data.data
    toast.success(`"${s.title}" approved and added to catalog!`)
    await refreshStats()
  } catch (e) { toast.error(e.response?.data?.message || 'Failed to approve') }
  finally { actionLoading.value[s.id] = false }
}

async function reject(s) {
  actionLoading.value[s.id] = true
  try {
    const { data } = await adminApi.rejectSubmission(s.id, reviewNotes.value[s.id])
    const idx = submissions.value.findIndex(x => x.id === s.id)
    if (idx !== -1) submissions.value[idx] = data.data
    toast.info(`"${s.title}" rejected`)
    await refreshStats()
  } catch (e) { toast.error('Failed to reject') }
  finally { actionLoading.value[s.id] = false }
}

// ── Game editor ──
async function fetchAdminGames() {
  gamesLoading.value = true
  try {
    const { data } = gameQuery.value.trim()
      ? await searchGames(gameQuery.value, { page: gamePageNum.value, size: 24 })
      : await getAllGames({ page: gamePageNum.value, size: 24 })
    adminGames.value = data.data.content
    gamesPage.value  = data.data
  } finally { gamesLoading.value = false }
}

const debounceGameSearch = useDebounceFn(() => { gamePageNum.value = 0; fetchAdminGames() }, 350)

function openEdit(game) {
  editingGame.value = game
  Object.assign(editForm, {
    title: game.title, genre: game.genre || '', platform: game.platform || '',
    developer: game.developer || '', publisher: game.publisher || '',
    releaseYear: game.releaseYear, coverImageUrl: game.coverImageUrl || '',
    description: game.description || '',
  })
  showGameEdit.value = true
}

async function saveGameEdit() {
  savingGame.value = true
  try {
    const { data } = await adminApi.updateGame(editingGame.value.id, { ...editForm })
    const idx = adminGames.value.findIndex(g => g.id === editingGame.value.id)
    if (idx !== -1) adminGames.value[idx] = data.data
    toast.success('Game updated!')
    showGameEdit.value = false
    await refreshStats()
  } catch (e) { toast.error(e.response?.data?.message || 'Update failed') }
  finally { savingGame.value = false }
}

async function deleteGameConfirm(game) {
  if (!confirm(`Permanently delete "${game.title}" from the catalog?`)) return
  try {
    await adminApi.deleteGame(game.id)
    adminGames.value = adminGames.value.filter(g => g.id !== game.id)
    showGameEdit.value = false
    toast.success(`"${game.title}" deleted`)
    await refreshStats()
  } catch (e) { toast.error('Failed to delete game') }
}

async function refreshStats() {
  const { data } = await adminApi.getStats()
  stats.value = data.data
}

const truncate = (s, n) => s?.length > n ? s.slice(0, n) + '...' : s
const formatDate = d => d ? new Date(d).toLocaleDateString() : ''
</script>

<style scoped>
.admin-view { display: flex; flex-direction: column; gap: 24px; }

.admin-header { display: flex; align-items: center; justify-content: space-between; }
.admin-header-info { display: flex; align-items: center; gap: 14px; }
.admin-title { font-size: 1.6rem; }

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 12px;
}
.stat-card { padding: 16px; text-align: center; }
.stat-card-icon { font-size: 1.4rem; margin-bottom: 6px; opacity: 0.7; }
.stat-card-value { font-family: var(--font-display); font-size: 1.8rem; font-weight: 700; line-height: 1; margin-bottom: 4px; }
.stat-card-label { font-family: var(--font-display); font-size: 0.68rem; font-weight: 700; letter-spacing: 0.1em; text-transform: uppercase; color: var(--text-dim); }

.admin-tabs {
  display: flex; gap: 4px; border-bottom: 1px solid var(--border-dim);
}
.tab-btn {
  background: none; border: none; font-family: var(--font-display);
  font-size: 0.82rem; font-weight: 700; letter-spacing: 0.08em; text-transform: uppercase;
  color: var(--text-muted); padding: 10px 18px; cursor: pointer;
  border-bottom: 2px solid transparent; transition: all var(--transition);
  display: flex; align-items: center; gap: 8px;
}
.tab-btn:hover { color: var(--text-bright); }
.tab-btn.active { color: var(--accent); border-bottom-color: var(--accent); }
.tab-badge {
  background: var(--gold); color: var(--bg-void);
  font-size: 0.65rem; padding: 1px 5px; border-radius: 10px;
}

.tab-content { display: flex; flex-direction: column; gap: 16px; }
.toolbar { display: flex; align-items: center; gap: 14px; flex-wrap: wrap; }
.toolbar-search { max-width: 360px; flex: 1; }

/* Users table */
.admin-table-wrap { overflow-x: auto; border-radius: var(--radius); border: 1px solid var(--border-dim); }
.admin-table {
  width: 100%; border-collapse: collapse;
  font-size: 0.85rem; background: var(--bg-surface);
}
.admin-table thead tr {
  background: var(--bg-raised); border-bottom: 1px solid var(--border-subtle);
}
.admin-table th {
  padding: 10px 14px; text-align: left;
  font-family: var(--font-display); font-size: 0.68rem;
  font-weight: 700; letter-spacing: 0.1em; text-transform: uppercase;
  color: var(--text-dim); white-space: nowrap;
}
.admin-table td {
  padding: 10px 14px; border-bottom: 1px solid var(--border-dim);
  vertical-align: middle;
}
.admin-table tbody tr:last-child td { border-bottom: none; }
.admin-table tbody tr:hover { background: var(--bg-hover); }
.admin-table tbody tr.row-banned { background: rgba(255,61,90,0.04); }

.user-cell { display: flex; align-items: center; gap: 10px; text-decoration: none; }
.cell-name { font-family: var(--font-display); font-weight: 700; color: var(--text-bright); }
.cell-sub  { font-size: 0.73rem; }

.role-select {
  background: var(--bg-raised); border: 1px solid var(--border-subtle);
  color: var(--text-primary); border-radius: var(--radius-sm);
  font-family: var(--font-display); font-size: 0.75rem; font-weight: 700;
  letter-spacing: 0.06em; padding: 4px 8px; cursor: pointer;
  transition: all var(--transition);
}
.role-select:hover { border-color: var(--accent); }

.row-actions { display: flex; gap: 5px; }

/* Submissions */
.sub-filters { display: flex; gap: 6px; }
.filter-btn {
  background: var(--bg-surface); border: 1px solid var(--border-dim);
  color: var(--text-muted); font-family: var(--font-display); font-size: 0.78rem;
  font-weight: 700; letter-spacing: 0.06em; text-transform: uppercase;
  padding: 6px 14px; border-radius: 20px; cursor: pointer; transition: all var(--transition);
}
.filter-btn:hover  { border-color: var(--border-subtle); color: var(--text-bright); }
.filter-btn.active { background: var(--accent-dim); border-color: var(--accent); color: var(--accent); }

.submissions-list { display: flex; flex-direction: column; gap: 12px; }
.sub-review-card { display: flex; gap: 16px; align-items: flex-start; padding: 16px 18px; }
.sub-review-cover {
  width: 70px; height: 94px; border-radius: var(--radius-sm); overflow: hidden;
  background: var(--bg-raised); flex-shrink: 0; border: 1px solid var(--border-dim);
  display: flex; align-items: center; justify-content: center;
}
.sub-review-cover-img { width: 100%; height: 100%; object-fit: cover; display: block; }
.sub-review-cover-ph { font-size: 1.6rem; color: var(--border-subtle); }
.sub-review-info { flex: 1; min-width: 0; }
.sub-review-title { font-family: var(--font-display); font-weight: 700; font-size: 1.05rem; color: var(--text-bright); margin-bottom: 6px; }
.sub-review-meta { display: flex; gap: 5px; margin-bottom: 5px; flex-wrap: wrap; }
.sub-review-desc { font-size: 0.82rem; line-height: 1.5; margin-top: 6px; }
.sub-submitter { font-size: 0.78rem; color: var(--text-dim); margin-top: 8px; font-family: var(--font-mono); }
.sub-review-actions { flex-shrink: 0; min-width: 220px; }
.sub-review-done { flex-shrink: 0; text-align: center; }
.review-note-text { font-size: 0.78rem; color: var(--text-muted); margin-top: 6px; max-width: 180px; }

/* Game editor */
.games-editor-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 12px; }
.game-edit-card { display: flex; align-items: center; gap: 12px; padding: 12px 14px; }
.game-edit-cover {
  width: 44px; height: 60px; border-radius: 4px; overflow: hidden;
  background: var(--bg-raised); flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
  font-size: 1.2rem; color: var(--border-subtle);
}
.game-edit-cover-img { width: 100%; height: 100%; object-fit: cover; }
.game-edit-info { flex: 1; min-width: 0; }
.game-edit-title { font-family: var(--font-display); font-weight: 700; font-size: 0.88rem; color: var(--text-bright); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.game-edit-meta { display: flex; gap: 4px; margin-top: 3px; flex-wrap: wrap; }

.game-edit-form { display: flex; flex-direction: column; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; }

.pagination { display: flex; align-items: center; justify-content: center; gap: 16px; padding: 8px 0; }
</style>
