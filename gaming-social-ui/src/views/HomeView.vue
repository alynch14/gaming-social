<template>
  <div class="home-view">
    <div class="feed-col">
      <CreatePost @posted="handleNewPost" />

      <div v-if="loading && posts.length === 0" class="feed-loading">
        <LoadingSpinner size="page" label="Loading feed..." />
      </div>

      <div v-else-if="posts.length === 0" class="empty-state">
        <div class="icon">📡</div>
        <h3>Your feed is quiet</h3>
        <p>Follow some players to see their posts here</p>
        <RouterLink to="/search" class="btn btn-primary" style="margin-top:16px">Find Players</RouterLink>
      </div>

      <TransitionGroup v-else name="slide-up" tag="div" class="feed">
        <template v-for="post in posts" :key="post.id">
          <PostCard
            :post="post"
            @like="toggleLike"
            @comment="openComments"
            @delete="deletePost"
          />
          <div v-if="activeComments === post.id" class="comments-panel">
            <CommentSection :postId="post.id" />
          </div>
        </template>
      </TransitionGroup>

      <div v-if="hasMore && posts.length > 0" class="load-more">
        <button class="btn btn-ghost" :disabled="loadingMore" @click="loadMore">
          {{ loadingMore ? 'Loading...' : 'Load more posts' }}
        </button>
      </div>
    </div>

    <!-- Right sidebar -->
    <aside class="home-sidebar">
      <!-- Trending games -->
      <div class="card sidebar-card">
        <div class="sidebar-card-title">◈ Trending Games</div>
        <div v-if="trendingGames.length === 0" class="sidebar-empty">Loading...</div>
        <RouterLink
          v-for="g in trendingGames"
          :key="g.id"
          :to="`/games/${g.id}`"
          class="sidebar-game"
        >
          <div class="sidebar-game-cover">
            <img v-if="g.coverImageUrl" :src="g.coverImageUrl" :alt="g.title" class="sidebar-cover-img" loading="lazy" />
            <span v-else class="sidebar-cover-placeholder">◈</span>
          </div>
          <div class="sidebar-game-info">
            <div class="sidebar-game-name">{{ g.title }}</div>
            <div class="sidebar-game-meta text-muted">{{ g.genre }}</div>
          </div>
        </RouterLink>
      </div>

      <!-- Leaderboard peek -->
      <div class="card sidebar-card">
        <div class="sidebar-card-title">▲ Top Players</div>
        <div v-for="(entry, i) in topPlayers" :key="entry.user.id" class="sidebar-player">
          <span class="sidebar-rank" :class="{ gold: i === 0, silver: i === 1, bronze: i === 2 }">
            {{ i === 0 ? '◆' : i === 1 ? '◇' : `#${i+1}` }}
          </span>
          <RouterLink :to="`/profile/${entry.user.id}`" class="sidebar-player-name">
            {{ entry.user.username }}
          </RouterLink>
          <span class="sidebar-player-xp font-mono text-muted">{{ entry.xp?.toLocaleString() }}</span>
        </div>
        <RouterLink to="/leaderboard" class="sidebar-see-all">View full leaderboard →</RouterLink>
      </div>
    </aside>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { getFeed, createPost as apiCreatePost, likePost, unlikePost, deletePost as apiDeletePost } from '@/api/posts'
import { getAllGames } from '@/api/games'
import { getTopByXp } from '@/api/leaderboard'
import { useToastStore } from '@/stores/toast'
import CreatePost from '@/components/post/CreatePost.vue'
import PostCard from '@/components/post/PostCard.vue'
import CommentSection from '@/components/post/CommentSection.vue'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'

const toast         = useToastStore()
const posts         = ref([])
const loading       = ref(true)
const loadingMore   = ref(false)
const hasMore       = ref(false)
const page          = ref(0)
const activeComments= ref(null)
const trendingGames = ref([])
const topPlayers    = ref([])

onMounted(async () => {
  await Promise.all([fetchFeed(), fetchSidebar()])
})

async function fetchFeed() {
  loading.value = true
  try {
    const { data } = await getFeed({ page: 0, size: 10 })
    posts.value = data.data.content
    hasMore.value = !data.data.last
    page.value = 1
  } finally { loading.value = false }
}

async function fetchSidebar() {
  try {
    const [gamesRes, lbRes] = await Promise.all([
      getAllGames({ size: 5 }),
      getTopByXp(5)
    ])
    trendingGames.value = gamesRes.data.data.content
    topPlayers.value    = lbRes.data.data
  } catch {}
}

async function loadMore() {
  loadingMore.value = true
  try {
    const { data } = await getFeed({ page: page.value, size: 10 })
    posts.value.push(...data.data.content)
    hasMore.value = !data.data.last
    page.value++
  } finally { loadingMore.value = false }
}

async function handleNewPost(payload) {
  try {
    const { data } = await apiCreatePost(payload)
    posts.value.unshift(data.data)
    toast.success('Post published!')
  } catch { toast.error('Failed to create post') }
}

async function toggleLike(post) {
  try {
    if (post.isLiked) {
      await unlikePost(post.id)
      post.isLiked = false; post.likesCount--
    } else {
      await likePost(post.id)
      post.isLiked = true; post.likesCount++
    }
  } catch {}
}

function openComments(post) {
  activeComments.value = activeComments.value === post.id ? null : post.id
}

async function deletePost(post) {
  if (!confirm('Delete this post?')) return
  try {
    await apiDeletePost(post.id)
    posts.value = posts.value.filter(p => p.id !== post.id)
    toast.success('Post deleted')
  } catch { toast.error('Failed to delete') }
}
</script>

<style scoped>
.home-view {
  display: grid;
  grid-template-columns: 1fr 280px;
  gap: 24px;
  align-items: start;
}

.feed-col { display: flex; flex-direction: column; gap: 14px; }
.feed-loading { padding: 40px 0; }
.feed { display: flex; flex-direction: column; gap: 14px; }

.comments-panel {
  background: var(--bg-surface);
  border: 1px solid var(--border-dim);
  border-radius: var(--radius-lg);
  padding: 16px 20px;
  margin-top: -8px;
  border-top-left-radius: 0;
  border-top-right-radius: 0;
}

.load-more { text-align: center; padding: 8px 0; }

/* Sidebar */
.home-sidebar { display: flex; flex-direction: column; gap: 16px; position: sticky; top: 80px; }
.sidebar-card { padding: 16px; }
.sidebar-card-title {
  font-family: var(--font-display);
  font-size: 0.72rem;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--text-muted);
  margin-bottom: 12px;
}
.sidebar-empty { color: var(--text-dim); font-size: 0.82rem; }

.sidebar-game {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 7px 0;
  border-bottom: 1px solid var(--border-dim);
  text-decoration: none;
  transition: all var(--transition);
}
.sidebar-game:last-of-type { border-bottom: none; }
.sidebar-game:hover .sidebar-game-name { color: var(--accent); }
.sidebar-game-cover {
  width: 32px; height: 44px;
  border-radius: 3px; overflow: hidden;
  background: var(--bg-raised); flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
}
.sidebar-cover-img { width: 100%; height: 100%; object-fit: cover; }
.sidebar-cover-placeholder { font-size: 0.9rem; color: var(--border-subtle); }
.sidebar-game-name { font-size: 0.85rem; color: var(--text-bright); font-weight: 500; line-height: 1.3; }
.sidebar-game-meta { font-size: 0.71rem; }

.sidebar-player {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 5px 0;
}
.sidebar-rank {
  font-family: var(--font-display);
  font-weight: 700;
  font-size: 0.82rem;
  width: 22px;
  text-align: center;
  color: var(--text-muted);
}
.sidebar-rank.gold   { color: var(--gold); }
.sidebar-rank.silver { color: #b0bec5; }
.sidebar-rank.bronze { color: #a1887f; }
.sidebar-player-name {
  flex: 1;
  font-size: 0.87rem;
  color: var(--text-bright);
  text-decoration: none;
  font-weight: 500;
}
.sidebar-player-name:hover { color: var(--accent); }
.sidebar-player-xp { font-size: 0.75rem; }

.sidebar-see-all {
  display: block;
  text-align: center;
  font-family: var(--font-display);
  font-size: 0.75rem;
  font-weight: 600;
  letter-spacing: 0.06em;
  color: var(--accent);
  margin-top: 10px;
  text-decoration: none;
}
.sidebar-see-all:hover { text-decoration: underline; }

@media (max-width: 900px) {
  .home-view { grid-template-columns: 1fr; }
  .home-sidebar { display: none; }
}
</style>
