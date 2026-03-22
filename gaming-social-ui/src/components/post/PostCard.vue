<template>
  <article class="post-card">
    <!-- Header -->
    <div class="post-header">
      <RouterLink :to="`/profile/${post.author.id}`" class="post-author">
        <div class="avatar avatar-sm" style="overflow:hidden">
          <img v-if="post.author.avatarUrl" :src="post.author.avatarUrl" :alt="post.author.username" style="width:100%;height:100%;object-fit:cover" />
          <span v-else>{{ post.author.username?.[0]?.toUpperCase() }}</span>
        </div>
        <div>
          <div class="post-author-name">{{ post.author.username }}</div>
          <div class="post-meta">
            <span v-if="post.game" class="post-game">
              <RouterLink :to="`/games/${post.game.id}`" class="post-game-link">◈ {{ post.game.title }}</RouterLink>
              <span class="text-dim"> · </span>
            </span>
            <span class="text-dim">{{ timeAgo(post.createdAt) }}</span>
          </div>
        </div>
      </RouterLink>

      <div class="post-actions" v-if="isOwn">
        <button class="icon-btn" @click.stop="$emit('delete', post)" title="Delete">✕</button>
      </div>
    </div>

    <!-- Content -->
    <p class="post-content">{{ post.content }}</p>

    <img v-if="post.imageUrl" :src="post.imageUrl" class="post-image" :alt="'Post image'" />

    <!-- Footer -->
    <div class="post-footer">
      <button class="action-btn" :class="{ active: post.isLiked }" @click="$emit('like', post)">
        <span class="action-icon">{{ post.isLiked ? '♥' : '♡' }}</span>
        <span>{{ post.likesCount }}</span>
      </button>

      <RouterLink :to="`/`" class="action-btn" @click.prevent="$emit('comment', post)">
        <span class="action-icon">◫</span>
        <span>{{ post.commentsCount }}</span>
      </RouterLink>

      <div class="post-footer-right">
        <span v-if="post.game" class="badge badge-muted" style="font-size:0.68rem">{{ post.game.platform }}</span>
      </div>
    </div>
  </article>
</template>

<script setup>
import { computed } from 'vue'
import { RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const props = defineProps({ post: Object })
defineEmits(['like', 'comment', 'delete'])

const auth  = useAuthStore()
const isOwn = computed(() => auth.userId === props.post?.author?.id)

function timeAgo(dateStr) {
  if (!dateStr) return ''
  const diff = Date.now() - new Date(dateStr).getTime()
  const m = Math.floor(diff / 60000)
  if (m < 1)  return 'just now'
  if (m < 60) return `${m}m ago`
  const h = Math.floor(m / 60)
  if (h < 24) return `${h}h ago`
  const d = Math.floor(h / 24)
  if (d < 7)  return `${d}d ago`
  return new Date(dateStr).toLocaleDateString()
}
</script>

<style scoped>
.post-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-dim);
  border-radius: var(--radius-lg);
  padding: 18px 20px;
  transition: border-color var(--transition);
}
.post-card:hover { border-color: var(--border-subtle); }

.post-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 12px;
}
.post-author {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  color: inherit;
}
.post-author-name {
  font-family: var(--font-display);
  font-weight: 700;
  font-size: 0.95rem;
  color: var(--text-bright);
}
.post-meta { font-size: 0.78rem; color: var(--text-muted); }
.post-game-link { color: var(--accent); text-decoration: none; }
.post-game-link:hover { text-decoration: underline; }

.post-content {
  color: var(--text-primary);
  font-size: 0.95rem;
  line-height: 1.65;
  margin-bottom: 12px;
  white-space: pre-wrap;
  word-break: break-word;
}

.post-image {
  width: 100%;
  max-height: 400px;
  object-fit: cover;
  border-radius: var(--radius);
  border: 1px solid var(--border-dim);
  margin-bottom: 12px;
}

.post-footer {
  display: flex;
  align-items: center;
  gap: 4px;
  padding-top: 10px;
  border-top: 1px solid var(--border-dim);
}
.post-footer-right { margin-left: auto; }

.action-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 5px 10px;
  border: none;
  background: none;
  color: var(--text-muted);
  font-family: var(--font-display);
  font-size: 0.85rem;
  font-weight: 600;
  cursor: pointer;
  border-radius: var(--radius-sm);
  transition: all var(--transition);
  text-decoration: none;
}
.action-btn:hover { background: var(--bg-hover); color: var(--text-bright); }
.action-btn.active { color: var(--danger); }
.action-btn.active:hover { background: rgba(255,61,90,0.1); }
.action-icon { font-size: 1rem; }

.post-actions .icon-btn {
  background: none; border: none;
  color: var(--text-dim); cursor: pointer;
  font-size: 0.8rem; padding: 4px 8px;
  border-radius: var(--radius-sm);
  transition: all var(--transition);
}
.post-actions .icon-btn:hover { background: var(--bg-hover); color: var(--danger); }
</style>
