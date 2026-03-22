<template>
  <div class="comments">
    <div class="comment-input-row">
      <div class="avatar avatar-sm" style="overflow:hidden;flex-shrink:0">
        <img v-if="me?.avatarUrl" :src="me.avatarUrl" style="width:100%;height:100%;object-fit:cover" />
        <span v-else>{{ me?.username?.[0]?.toUpperCase() }}</span>
      </div>
      <div class="comment-input-wrap">
        <input
          v-model="newComment"
          class="input"
          style="height:36px;font-size:0.88rem"
          placeholder="Write a comment..."
          @keydown.enter="submitComment"
        />
      </div>
      <button class="btn btn-primary btn-sm" :disabled="!newComment.trim() || submitting" @click="submitComment">
        Send
      </button>
    </div>

    <div v-if="loading" class="comments-loading">
      <LoadingSpinner size="sm" />
    </div>

    <TransitionGroup v-else name="slide-up" tag="div" class="comment-list">
      <div v-for="c in comments" :key="c.id" class="comment">
        <RouterLink :to="`/profile/${c.author.id}`" class="comment-author-link">
          <div class="avatar avatar-sm" style="overflow:hidden;flex-shrink:0">
            <img v-if="c.author.avatarUrl" :src="c.author.avatarUrl" style="width:100%;height:100%;object-fit:cover" />
            <span v-else>{{ c.author.username?.[0]?.toUpperCase() }}</span>
          </div>
        </RouterLink>
        <div class="comment-bubble">
          <div class="comment-header">
            <span class="comment-name">{{ c.author.username }}</span>
            <span class="comment-time text-dim">{{ timeAgo(c.createdAt) }}</span>
          </div>
          <p class="comment-text">{{ c.content }}</p>
          <div class="comment-actions">
            <button class="comment-like-btn" :class="{ active: c.isLiked }" @click="toggleLike(c)">
              {{ c.isLiked ? '♥' : '♡' }} {{ c.likesCount }}
            </button>
            <button v-if="c.author.id === myId" class="comment-delete-btn" @click="removeComment(c)">Delete</button>
          </div>
        </div>
      </div>
    </TransitionGroup>

    <div v-if="!loading && hasMore" class="load-more">
      <button class="btn btn-ghost btn-sm" @click="loadMore">Load more comments</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { RouterLink } from 'vue-router'
import { getComments, addComment, deleteComment, likeComment, unlikeComment } from '@/api/posts'
import { useAuthStore } from '@/stores/auth'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'

const props = defineProps({ postId: Number })

const auth       = useAuthStore()
const me         = auth.currentUser
const myId       = auth.userId

const comments   = ref([])
const newComment = ref('')
const loading    = ref(true)
const submitting = ref(false)
const page       = ref(0)
const hasMore    = ref(false)

onMounted(() => fetchComments())

async function fetchComments() {
  loading.value = true
  try {
    const { data } = await getComments(props.postId, { page: 0, size: 10 })
    comments.value = data.data.content
    hasMore.value  = !data.data.last
    page.value = 1
  } finally { loading.value = false }
}

async function loadMore() {
  const { data } = await getComments(props.postId, { page: page.value, size: 10 })
  comments.value.push(...data.data.content)
  hasMore.value = !data.data.last
  page.value++
}

async function submitComment() {
  if (!newComment.value.trim() || submitting.value) return
  submitting.value = true
  try {
    const { data } = await addComment(props.postId, { content: newComment.value })
    comments.value.unshift(data.data)
    newComment.value = ''
  } finally { submitting.value = false }
}

async function removeComment(c) {
  await deleteComment(props.postId, c.id)
  comments.value = comments.value.filter(x => x.id !== c.id)
}

async function toggleLike(c) {
  if (c.isLiked) {
    await unlikeComment(props.postId, c.id)
    c.isLiked = false; c.likesCount--
  } else {
    await likeComment(props.postId, c.id)
    c.isLiked = true; c.likesCount++
  }
}

function timeAgo(dateStr) {
  if (!dateStr) return ''
  const diff = Date.now() - new Date(dateStr).getTime()
  const m = Math.floor(diff / 60000)
  if (m < 1) return 'just now'
  if (m < 60) return `${m}m`
  const h = Math.floor(m / 60)
  if (h < 24) return `${h}h`
  return `${Math.floor(h/24)}d`
}
</script>

<style scoped>
.comments { padding: 12px 0 4px; }
.comment-input-row { display: flex; align-items: center; gap: 8px; margin-bottom: 16px; }
.comment-input-wrap { flex: 1; }
.comments-loading { display: flex; justify-content: center; padding: 16px; }

.comment-list { display: flex; flex-direction: column; gap: 10px; }
.comment { display: flex; gap: 8px; align-items: flex-start; }
.comment-author-link { text-decoration: none; flex-shrink: 0; }
.comment-bubble {
  background: var(--bg-raised);
  border-radius: var(--radius);
  padding: 8px 12px;
  flex: 1;
  min-width: 0;
}
.comment-header { display: flex; align-items: center; gap: 8px; margin-bottom: 3px; }
.comment-name {
  font-family: var(--font-display);
  font-weight: 700;
  font-size: 0.82rem;
  color: var(--text-bright);
}
.comment-time { font-size: 0.72rem; }
.comment-text { font-size: 0.87rem; color: var(--text-primary); line-height: 1.5; }
.comment-actions { display: flex; gap: 12px; margin-top: 4px; }
.comment-like-btn, .comment-delete-btn {
  background: none; border: none;
  font-size: 0.75rem; cursor: pointer;
  color: var(--text-muted);
  font-family: var(--font-display);
  font-weight: 600;
  padding: 0;
  transition: color var(--transition);
}
.comment-like-btn:hover { color: var(--danger); }
.comment-like-btn.active { color: var(--danger); }
.comment-delete-btn:hover { color: var(--danger); }
.load-more { text-align: center; padding-top: 8px; }
</style>
