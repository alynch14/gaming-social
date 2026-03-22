<template>
  <div class="messages-view">
    <!-- Conversations sidebar -->
    <div class="conversations-pane">
      <div class="conversations-header">
        <span class="section-title"><span>Messages</span></span>
      </div>
      <LoadingSpinner v-if="loadingConvos" size="sm" />
      <div v-else-if="conversations.length === 0" class="convo-empty text-muted">No conversations yet</div>
      <div v-else class="convo-list">
        <RouterLink
          v-for="u in conversations"
          :key="u.id"
          :to="`/messages/${u.id}`"
          class="convo-item"
          :class="{ active: activeUserId === u.id }"
        >
          <div class="avatar avatar-sm" style="overflow:hidden;flex-shrink:0">
            <img v-if="u.avatarUrl" :src="u.avatarUrl" style="width:100%;height:100%;object-fit:cover" />
            <span v-else>{{ u.username?.[0]?.toUpperCase() }}</span>
          </div>
          <div class="convo-info">
            <div class="convo-name">{{ u.username }}</div>
            <div class="convo-tag text-muted">{{ u.gamerTag }}</div>
          </div>
        </RouterLink>
      </div>
    </div>

    <!-- Message thread -->
    <div class="message-thread">
      <div v-if="!activeUserId" class="thread-empty">
        <div class="icon">◫</div>
        <p>Select a conversation or search for a player</p>
      </div>
      <template v-else>
        <div class="thread-header">
          <RouterLink :to="`/profile/${activeUserId}`" class="thread-user">
            <div class="avatar avatar-sm" style="overflow:hidden">
              <img v-if="activeUser?.avatarUrl" :src="activeUser.avatarUrl" style="width:100%;height:100%;object-fit:cover" />
              <span v-else>{{ activeUser?.username?.[0]?.toUpperCase() }}</span>
            </div>
            <span class="thread-username">{{ activeUser?.username }}</span>
          </RouterLink>
        </div>

        <div class="thread-messages" ref="messagesEl">
          <LoadingSpinner v-if="loadingMessages" size="page" />
          <div v-else-if="messages.length === 0" class="thread-empty-msg text-muted">
            No messages yet. Say hi!
          </div>
          <TransitionGroup v-else name="slide-up" tag="div" class="message-list">
            <div
              v-for="msg in messages"
              :key="msg.id"
              class="message"
              :class="{ mine: msg.sender.id === myId }"
            >
              <div class="msg-bubble">
                <p class="msg-text">{{ msg.content }}</p>
                <div class="msg-time">{{ timeAgo(msg.createdAt) }}</div>
              </div>
            </div>
          </TransitionGroup>
        </div>

        <div class="thread-input">
          <input
            v-model="newMessage"
            class="input"
            placeholder="Type a message..."
            @keydown.enter="sendMessage"
            :disabled="sending"
          />
          <button class="btn btn-primary" @click="sendMessage" :disabled="!newMessage.trim() || sending">
            {{ sending ? '...' : 'Send' }}
          </button>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { useRoute, RouterLink } from 'vue-router'
import { getConversations, getConversation, sendMessage as apiSend } from '@/api/messages'
import { getUser } from '@/api/users'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'

const route = useRoute()
const auth  = useAuthStore()
const toast = useToastStore()

const myId           = auth.userId
const conversations  = ref([])
const messages       = ref([])
const newMessage     = ref('')
const sending        = ref(false)
const loadingConvos  = ref(true)
const loadingMessages= ref(false)
const messagesEl     = ref(null)
const activeUser     = ref(null)

const activeUserId = computed(() => route.params.id ? Number(route.params.id) : null)

onMounted(async () => {
  const { data } = await getConversations()
  conversations.value = data.data
  loadingConvos.value = false
  if (activeUserId.value) await loadThread()
})

watch(activeUserId, async (id) => {
  if (id) await loadThread()
})

async function loadThread() {
  loadingMessages.value = true
  messages.value = []
  try {
    const [msgRes, userRes] = await Promise.all([
      getConversation(activeUserId.value),
      getUser(activeUserId.value)
    ])
    messages.value  = msgRes.data.data
    activeUser.value= userRes.data.data
    await nextTick()
    scrollToBottom()
  } finally { loadingMessages.value = false }
}

async function sendMessage() {
  if (!newMessage.value.trim() || sending.value) return
  sending.value = true
  try {
    const { data } = await apiSend(activeUserId.value, { content: newMessage.value })
    messages.value.push(data.data)
    newMessage.value = ''
    await nextTick()
    scrollToBottom()
    // Add to convos if not there
    if (!conversations.value.find(u => u.id === activeUser.value?.id)) {
      conversations.value.unshift(activeUser.value)
    }
  } catch { toast.error('Failed to send message') }
  finally { sending.value = false }
}

const scrollToBottom = () => {
  if (messagesEl.value) messagesEl.value.scrollTop = messagesEl.value.scrollHeight
}

function timeAgo(dateStr) {
  if (!dateStr) return ''
  const diff = Date.now() - new Date(dateStr).getTime()
  const m = Math.floor(diff / 60000)
  if (m < 1) return 'just now'
  if (m < 60) return `${m}m ago`
  const h = Math.floor(m / 60)
  if (h < 24) return `${h}h ago`
  return new Date(dateStr).toLocaleDateString()
}
</script>

<style scoped>
.messages-view {
  display: grid;
  grid-template-columns: 260px 1fr;
  gap: 0;
  height: calc(100vh - 100px);
  background: var(--bg-surface);
  border: 1px solid var(--border-dim);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.conversations-pane {
  border-right: 1px solid var(--border-dim);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.conversations-header {
  padding: 16px;
  border-bottom: 1px solid var(--border-dim);
}
.convo-empty { padding: 20px 16px; font-size: 0.85rem; }
.convo-list { flex: 1; overflow-y: auto; }
.convo-item {
  display: flex; align-items: center; gap: 10px;
  padding: 12px 16px;
  text-decoration: none;
  border-bottom: 1px solid var(--border-dim);
  transition: background var(--transition);
}
.convo-item:hover { background: var(--bg-hover); }
.convo-item.active { background: var(--accent-dim); }
.convo-item.router-link-active { background: var(--accent-dim); }
.convo-name { font-family: var(--font-display); font-weight: 700; font-size: 0.88rem; color: var(--text-bright); }
.convo-tag { font-size: 0.73rem; }
.convo-info { min-width: 0; }

.message-thread {
  display: flex; flex-direction: column; overflow: hidden;
}
.thread-empty {
  flex: 1; display: flex; flex-direction: column;
  align-items: center; justify-content: center;
  color: var(--text-muted); gap: 8px;
}
.thread-empty .icon { font-size: 2.5rem; opacity: 0.3; }

.thread-header {
  padding: 14px 18px;
  border-bottom: 1px solid var(--border-dim);
  background: var(--bg-raised);
}
.thread-user {
  display: flex; align-items: center; gap: 10px;
  text-decoration: none;
}
.thread-username { font-family: var(--font-display); font-weight: 700; color: var(--text-bright); }

.thread-messages {
  flex: 1; overflow-y: auto; padding: 16px 18px;
  display: flex; flex-direction: column;
}
.thread-empty-msg { text-align: center; padding: 40px; font-size: 0.88rem; }
.message-list { display: flex; flex-direction: column; gap: 8px; margin-top: auto; }

.message { display: flex; }
.message.mine { justify-content: flex-end; }
.msg-bubble {
  max-width: 70%;
  background: var(--bg-raised);
  border: 1px solid var(--border-dim);
  border-radius: var(--radius);
  padding: 8px 12px;
}
.mine .msg-bubble {
  background: var(--accent-dim);
  border-color: rgba(0,212,255,0.2);
}
.msg-text { font-size: 0.9rem; color: var(--text-bright); line-height: 1.5; margin-bottom: 3px; }
.msg-time { font-size: 0.68rem; color: var(--text-dim); font-family: var(--font-mono); }

.thread-input {
  padding: 12px 16px;
  border-top: 1px solid var(--border-dim);
  display: flex; gap: 10px; background: var(--bg-raised);
}
</style>
