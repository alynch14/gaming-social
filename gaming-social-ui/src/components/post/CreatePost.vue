<template>
  <div class="create-post">
    <div class="create-post-header">
      <div class="avatar avatar-md" style="overflow:hidden;flex-shrink:0">
        <img v-if="user?.avatarUrl" :src="user.avatarUrl" style="width:100%;height:100%;object-fit:cover" />
        <span v-else>{{ user?.username?.[0]?.toUpperCase() }}</span>
      </div>
      <textarea
        v-model="content"
        class="input post-input"
        :placeholder="placeholder"
        rows="3"
        @focus="expanded = true"
      ></textarea>
    </div>

    <Transition name="slide-up">
      <div v-if="expanded" class="create-post-options">
        <div class="option-row">
          <div class="field flex-1" style="margin-bottom:0">
            <select v-model="gameId" class="input input-sm">
              <option value="">◈ Tag a game (optional)</option>
              <option v-for="g in games" :key="g.id" :value="g.id">{{ g.title }}{{ g.platform ? ' (' + g.platform.split(',')[0].trim() + ')' : '' }}</option>
            </select>
          </div>
          <div class="create-post-actions">
            <button class="btn btn-ghost btn-sm" @click="cancel">Cancel</button>
            <button class="btn btn-primary btn-sm" :disabled="!content.trim() || loading" @click="submit">
              <span v-if="loading" class="btn-spinner"></span>
              Post
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { getAllGames } from '@/api/games'

const emit = defineEmits(['posted'])
defineProps({ placeholder: { default: "What's on your mind? Share your gaming moments..." } })

const auth    = useAuthStore()
const user    = auth.currentUser
const content = ref('')
const gameId  = ref('')
const expanded= ref(false)
const loading = ref(false)
const games   = ref([])

onMounted(async () => {
  try {
    const { data } = await getAllGames({ size: 100 })
    games.value = data.data.content
  } catch {}
})

async function submit() {
  if (!content.value.trim()) return
  loading.value = true
  try {
    emit('posted', { content: content.value, gameId: gameId.value || null })
    content.value = ''
    gameId.value  = ''
    expanded.value = false
  } finally {
    loading.value = false
  }
}

function cancel() {
  content.value = ''
  gameId.value  = ''
  expanded.value = false
}
</script>

<style scoped>
.create-post {
  background: var(--bg-surface);
  border: 1px solid var(--border-dim);
  border-radius: var(--radius-lg);
  padding: 16px 18px;
  transition: border-color var(--transition);
}
.create-post:focus-within { border-color: var(--border-subtle); }

.create-post-header { display: flex; gap: 12px; align-items: flex-start; }
.post-input {
  min-height: 72px;
  resize: none;
  border-color: transparent;
  background: transparent;
  padding: 4px 0;
}
.post-input:focus { box-shadow: none; border-color: transparent; }

.create-post-options { padding-top: 12px; border-top: 1px solid var(--border-dim); margin-top: 8px; }
.option-row { display: flex; align-items: center; gap: 12px; }
.input-sm { height: 34px; font-size: 0.85rem; }
.create-post-actions { display: flex; gap: 8px; flex-shrink: 0; }

.btn-spinner {
  display: inline-block; width: 12px; height: 12px;
  border: 2px solid rgba(0,0,0,0.3); border-top-color: var(--bg-void);
  border-radius: 50%; animation: spin 600ms linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
</style>
