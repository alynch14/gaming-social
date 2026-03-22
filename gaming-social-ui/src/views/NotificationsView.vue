<template>
  <div class="notifications-view">
    <div class="notif-header">
      <div class="section-header" style="margin-bottom:0">
        <h2 style="font-size:1.1rem">◉ Notifications</h2>
        <button v-if="store.unreadCount > 0" class="btn btn-ghost btn-sm" @click="markAll">
          Mark all read
        </button>
      </div>
    </div>

    <LoadingSpinner v-if="loading" size="page" />

    <div v-else-if="notifications.length === 0" class="empty-state">
      <div class="icon">◉</div>
      <h3>All caught up!</h3>
      <p>No notifications yet</p>
    </div>

    <div v-else class="notif-list">
      <TransitionGroup name="slide-up">
        <div
          v-for="n in notifications"
          :key="n.id"
          class="notif-item"
          :class="{ unread: !n.isRead }"
          @click="markRead(n)"
        >
          <div class="notif-icon-wrap">
            <span class="notif-type-icon">{{ typeIcon(n.type) }}</span>
            <div v-if="!n.isRead" class="notif-dot"></div>
          </div>
          <div class="notif-content-wrap">
            <div v-if="n.sender" class="notif-sender">
              <div class="avatar avatar-sm" style="overflow:hidden">
                <img v-if="n.sender.avatarUrl" :src="n.sender.avatarUrl" style="width:100%;height:100%;object-fit:cover" />
                <span v-else>{{ n.sender.username?.[0]?.toUpperCase() }}</span>
              </div>
            </div>
            <div class="notif-body">
              <p class="notif-text">{{ n.content }}</p>
              <span class="notif-time text-dim">{{ timeAgo(n.createdAt) }}</span>
            </div>
          </div>
        </div>
      </TransitionGroup>

      <div v-if="hasMore" style="text-align:center;padding:16px 0">
        <button class="btn btn-ghost btn-sm" @click="loadMore">Load more</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useNotificationStore } from '@/stores/notifications'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'

const store         = useNotificationStore()
const notifications = ref([])
const loading       = ref(true)
const hasMore       = ref(false)
const page          = ref(0)

onMounted(async () => {
  await load()
})

async function load() {
  loading.value = true
  const data = await store.fetchNotifications({ page: 0, size: 20 })
  notifications.value = store.notifications
  hasMore.value = !data.last
  page.value = 1
  loading.value = false
}

async function loadMore() {
  const data = await store.fetchNotifications({ page: page.value, size: 20 })
  notifications.value.push(...data.content)
  hasMore.value = !data.last
  page.value++
}

async function markRead(n) {
  if (n.isRead) return
  await store.markRead(n.id)
  n.isRead = true
}

async function markAll() {
  await store.markAllRead()
  notifications.value.forEach(n => n.isRead = true)
}

const typeIcon = t => ({
  FRIEND_REQUEST: '⬡', FRIEND_ACCEPTED: '⬡', POST_LIKE: '♥',
  COMMENT_LIKE: '♥', COMMENT_ON_POST: '◫', NEW_FOLLOWER: '◉',
  DIRECT_MESSAGE: '✉', ACHIEVEMENT_UNLOCKED: '◆',
  MARKETPLACE_SOLD: '⟐', MARKETPLACE_PURCHASED: '⟐', REVIEW_HELPFUL_VOTE: '✓'
}[t] || '◉')

function timeAgo(dateStr) {
  if (!dateStr) return ''
  const diff = Date.now() - new Date(dateStr).getTime()
  const m = Math.floor(diff / 60000)
  if (m < 1) return 'just now'
  if (m < 60) return `${m}m ago`
  const h = Math.floor(m / 60)
  if (h < 24) return `${h}h ago`
  return `${Math.floor(h/24)}d ago`
}
</script>

<style scoped>
.notifications-view { display: flex; flex-direction: column; gap: 20px; max-width: 700px; }

.notif-header {
  background: var(--bg-surface);
  border: 1px solid var(--border-dim);
  border-radius: var(--radius);
  padding: 16px 20px;
}

.notif-list {
  background: var(--bg-surface);
  border: 1px solid var(--border-dim);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.notif-item {
  display: flex;
  gap: 14px;
  align-items: flex-start;
  padding: 14px 20px;
  border-bottom: 1px solid var(--border-dim);
  cursor: pointer;
  transition: background var(--transition);
}
.notif-item:last-child { border-bottom: none; }
.notif-item:hover { background: var(--bg-hover); }
.notif-item.unread { background: rgba(0,212,255,0.03); }

.notif-icon-wrap {
  position: relative;
  width: 36px; height: 36px;
  background: var(--bg-raised);
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
  font-size: 1rem;
}
.notif-dot {
  position: absolute;
  top: -2px; right: -2px;
  width: 10px; height: 10px;
  background: var(--accent);
  border-radius: 50%;
  border: 2px solid var(--bg-surface);
}

.notif-content-wrap {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  flex: 1;
  min-width: 0;
}
.notif-body { flex: 1; }
.notif-text { font-size: 0.88rem; color: var(--text-bright); line-height: 1.5; margin-bottom: 3px; }
.notif-time { font-size: 0.72rem; font-family: var(--font-mono); }
</style>
