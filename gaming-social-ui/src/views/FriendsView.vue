<template>
  <div class="friends-view">
    <div class="friends-tabs">
      <button v-for="t in tabs" :key="t.key" class="tab-btn" :class="{ active: activeTab === t.key }" @click="activeTab = t.key">
        {{ t.label }}
        <span v-if="t.key === 'pending' && pendingCount > 0" class="tab-badge">{{ pendingCount }}</span>
      </button>
    </div>

    <!-- Friends list -->
    <div v-if="activeTab === 'friends'">
      <LoadingSpinner v-if="loading" size="page" />
      <div v-else-if="friends.length === 0" class="empty-state">
        <div class="icon">⬡</div>
        <h3>No friends yet</h3>
        <p>Search for players to send friend requests</p>
        <RouterLink to="/search" class="btn btn-primary" style="margin-top:16px">Find Players</RouterLink>
      </div>
      <div v-else class="user-grid">
        <UserCard v-for="f in friends" :key="f.id" :user="f">
          <button class="btn btn-ghost btn-sm" @click="remove(f)">Remove</button>
        </UserCard>
      </div>
    </div>

    <!-- Pending requests -->
    <div v-if="activeTab === 'pending'">
      <LoadingSpinner v-if="loading" size="page" />
      <div v-else-if="pending.length === 0" class="empty-state">
        <div class="icon">◉</div>
        <h3>No pending requests</h3>
      </div>
      <div v-else class="request-list">
        <div v-for="req in pending" :key="req.id" class="request-card card">
          <RouterLink :to="`/profile/${req.requester.id}`" class="request-user">
            <div class="avatar avatar-md" style="overflow:hidden">
              <img v-if="req.requester.avatarUrl" :src="req.requester.avatarUrl" style="width:100%;height:100%;object-fit:cover" />
              <span v-else>{{ req.requester.username?.[0]?.toUpperCase() }}</span>
            </div>
            <div>
              <div class="request-name">{{ req.requester.username }}</div>
              <div class="request-tag text-muted">{{ req.requester.gamerTag }}</div>
            </div>
          </RouterLink>
          <div class="request-actions">
            <button class="btn btn-primary btn-sm" @click="accept(req)">Accept</button>
            <button class="btn btn-ghost btn-sm" @click="decline(req)">Decline</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { getFriends, getPending, acceptRequest, declineRequest, removeFriend } from '@/api/friends'
import { useToastStore } from '@/stores/toast'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'

const toast      = useToastStore()
const activeTab  = ref('friends')
const tabs = [
  { key: 'friends', label: '⬡ Friends' },
  { key: 'pending', label: '◉ Pending' },
]
const friends   = ref([])
const pending   = ref([])
const loading   = ref(true)

const pendingCount = computed(() => pending.value.length)

onMounted(async () => {
  loading.value = true
  const [fr, pr] = await Promise.all([getFriends(), getPending()])
  friends.value = fr.data.data
  pending.value = pr.data.data
  loading.value = false
})

async function accept(req) {
  await acceptRequest(req.id)
  pending.value = pending.value.filter(r => r.id !== req.id)
  toast.success(`Now friends with ${req.requester.username}!`)
  const { data } = await getFriends()
  friends.value = data.data
}

async function decline(req) {
  await declineRequest(req.id)
  pending.value = pending.value.filter(r => r.id !== req.id)
  toast.info('Request declined')
}

async function remove(friend) {
  if (!confirm(`Remove ${friend.username} from friends?`)) return
  await removeFriend(friend.id)
  friends.value = friends.value.filter(f => f.id !== friend.id)
  toast.success('Friend removed')
}

// Inline UserCard for simplicity
const UserCard = {
  props: ['user'],
  template: `
    <div class="user-card card">
      <div class="avatar avatar-md" style="overflow:hidden">
        <img v-if="user.avatarUrl" :src="user.avatarUrl" style="width:100%;height:100%;object-fit:cover" />
        <span v-else>{{ user.username?.[0]?.toUpperCase() }}</span>
      </div>
      <div class="user-card-info">
        <div class="user-card-name">{{ user.username }}</div>
        <div class="user-card-level text-muted">LVL {{ user.level }} · {{ user.gamerTag }}</div>
      </div>
      <slot />
    </div>
  `
}
</script>

<style scoped>
.friends-view { display: flex; flex-direction: column; gap: 20px; }

.friends-tabs { display: flex; gap: 4px; border-bottom: 1px solid var(--border-dim); }
.tab-btn {
  background: none; border: none;
  font-family: var(--font-display); font-size: 0.82rem; font-weight: 700;
  letter-spacing: 0.08em; text-transform: uppercase;
  color: var(--text-muted); padding: 10px 16px; cursor: pointer;
  border-bottom: 2px solid transparent; transition: all var(--transition);
  display: flex; align-items: center; gap: 8px;
}
.tab-btn:hover { color: var(--text-bright); }
.tab-btn.active { color: var(--accent); border-bottom-color: var(--accent); }
.tab-badge {
  background: var(--danger); color: white;
  font-size: 0.65rem; padding: 1px 5px; border-radius: 10px;
  font-family: var(--font-mono);
}

.user-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 12px;
}

:deep(.user-card) {
  display: flex; align-items: center; gap: 12px; padding: 14px 16px;
}
:deep(.user-card-name) {
  font-family: var(--font-display); font-weight: 700;
  color: var(--text-bright); font-size: 0.95rem;
}
:deep(.user-card-level) { font-size: 0.78rem; }
:deep(.user-card-info) { flex: 1; }

.request-list { display: flex; flex-direction: column; gap: 10px; }
.request-card { display: flex; align-items: center; justify-content: space-between; padding: 14px 18px; }
.request-user { display: flex; align-items: center; gap: 12px; text-decoration: none; }
.request-name { font-family: var(--font-display); font-weight: 700; color: var(--text-bright); }
.request-tag { font-size: 0.8rem; }
.request-actions { display: flex; gap: 8px; }
</style>
