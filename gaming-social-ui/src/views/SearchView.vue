<template>
  <div class="search-view">
    <div class="search-bar-wrap">
      <input
        v-model="query"
        class="input search-big"
        placeholder="Search players, games, posts, listings..."
        @input="debounceSearch"
        autofocus
      />
      <span class="search-big-icon">⌕</span>
    </div>

    <LoadingSpinner v-if="loading" size="page" label="Searching..." />

    <div v-else-if="!results && query" class="empty-state">
      <div class="icon">⌕</div>
      <h3>No results found</h3>
      <p>Try different keywords</p>
    </div>

    <div v-else-if="results" class="results">
      <!-- Players -->
      <div v-if="results.users?.length" class="result-section">
        <div class="section-title">⬡ <span>Players</span></div>
        <div class="user-grid">
          <RouterLink
            v-for="u in results.users"
            :key="u.id"
            :to="`/profile/${u.id}`"
            class="user-result card"
          >
            <div class="avatar avatar-md" style="overflow:hidden">
              <img v-if="u.avatarUrl" :src="u.avatarUrl" style="width:100%;height:100%;object-fit:cover" />
              <span v-else>{{ u.username?.[0]?.toUpperCase() }}</span>
            </div>
            <div>
              <div class="user-result-name">{{ u.username }}</div>
              <div class="user-result-meta text-muted">{{ u.gamerTag }} · LVL {{ u.level }}</div>
            </div>
          </RouterLink>
        </div>
      </div>

      <!-- Games -->
      <div v-if="results.games?.length" class="result-section">
        <div class="section-title">◈ <span>Games</span></div>
        <div class="game-results">
          <RouterLink
            v-for="g in results.games"
            :key="g.id"
            :to="`/games/${g.id}`"
            class="game-result card"
          >
            <div class="game-result-cover">
              <img v-if="g.coverImageUrl" :src="g.coverImageUrl" :alt="g.title" class="game-result-cover-img" loading="lazy" />
              <span v-else class="game-result-icon">◈</span>
            </div>
            <div>
              <div class="game-result-name">{{ g.title }}</div>
              <div class="game-result-meta">
                <span class="badge badge-muted" v-if="g.genre">{{ g.genre }}</span>
                <span class="badge badge-accent" v-if="g.platform">{{ g.platform?.split(',')[0].trim() }}</span>
              </div>
            </div>
          </RouterLink>
        </div>
      </div>

      <!-- Posts -->
      <div v-if="results.posts?.length" class="result-section">
        <div class="section-title">◫ <span>Posts</span></div>
        <div class="post-results">
          <PostCard
            v-for="p in results.posts"
            :key="p.id"
            :post="p"
            @like="toggleLike"
          />
        </div>
      </div>

      <!-- Marketplace -->
      <div v-if="results.listings?.length" class="result-section">
        <div class="section-title">⟐ <span>Marketplace</span></div>
        <div class="listing-results">
          <RouterLink
            v-for="l in results.listings"
            :key="l.id"
            to="/marketplace"
            class="listing-result card"
          >
            <div class="listing-result-info">
              <div class="listing-result-title">{{ l.title }}</div>
              <div class="listing-result-game text-muted">◈ {{ l.game?.title }}</div>
            </div>
            <div class="listing-result-price font-mono">${{ l.price }}</div>
          </RouterLink>
        </div>
      </div>

      <!-- Nothing matched -->
      <div v-if="!results.users?.length && !results.games?.length && !results.posts?.length && !results.listings?.length"
        class="empty-state">
        <div class="icon">⌕</div>
        <h3>No results for "{{ query }}"</h3>
      </div>
    </div>

    <div v-else class="search-intro">
      <div class="intro-icon">⌕</div>
      <p class="text-muted">Search across players, games, posts and marketplace</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, RouterLink } from 'vue-router'
import { search as apiSearch } from '@/api/search'
import { likePost, unlikePost } from '@/api/posts'
import { useDebounceFn } from '@vueuse/core'
import PostCard from '@/components/post/PostCard.vue'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'

const route   = useRoute()
const query   = ref(route.query.q || '')
const results = ref(null)
const loading = ref(false)

onMounted(() => { if (query.value) doSearch() })

const debounceSearch = useDebounceFn(doSearch, 350)

async function doSearch() {
  if (!query.value.trim()) { results.value = null; return }
  loading.value = true
  try {
    const { data } = await apiSearch(query.value.trim(), 8)
    results.value = data.data
  } finally { loading.value = false }
}

async function toggleLike(post) {
  if (post.isLiked) { await unlikePost(post.id); post.isLiked=false; post.likesCount-- }
  else { await likePost(post.id); post.isLiked=true; post.likesCount++ }
}
</script>

<style scoped>
.search-view { display: flex; flex-direction: column; gap: 28px; }

.search-bar-wrap { position: relative; }
.search-big {
  font-size: 1.1rem;
  padding: 14px 14px 14px 48px;
  height: auto;
}
.search-big-icon {
  position: absolute;
  left: 16px; top: 50%;
  transform: translateY(-50%);
  font-size: 1.3rem;
  color: var(--text-muted);
  pointer-events: none;
}

.results { display: flex; flex-direction: column; gap: 28px; }
.result-section { display: flex; flex-direction: column; gap: 14px; }

.user-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 10px;
}
.user-result {
  display: flex; align-items: center; gap: 12px;
  padding: 12px 14px; text-decoration: none;
  transition: all var(--transition);
}
.user-result:hover { border-color: var(--accent); transform: translateY(-2px); }
.user-result-name { font-family: var(--font-display); font-weight: 700; color: var(--text-bright); }
.user-result-meta { font-size: 0.77rem; }

.game-results { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 10px; }
.game-result {
  display: flex; align-items: center; gap: 14px;
  padding: 12px 14px; text-decoration: none;
  transition: all var(--transition);
}
.game-result:hover { border-color: var(--accent); }
.game-result-cover {
  width: 44px; height: 60px;
  border-radius: 4px; overflow: hidden;
  background: var(--bg-raised); flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
}
.game-result-cover-img { width: 100%; height: 100%; object-fit: cover; }
.game-result-icon { font-size: 1.5rem; color: var(--accent); }
.game-result-name { font-family: var(--font-display); font-weight: 700; color: var(--text-bright); margin-bottom: 4px; }
.game-result-meta { display: flex; gap: 5px; }

.post-results { display: flex; flex-direction: column; gap: 12px; }

.listing-results { display: flex; flex-direction: column; gap: 8px; }
.listing-result {
  display: flex; align-items: center; justify-content: space-between;
  padding: 12px 16px; text-decoration: none;
  transition: all var(--transition);
}
.listing-result:hover { border-color: var(--accent); }
.listing-result-title { font-family: var(--font-display); font-weight: 700; color: var(--text-bright); }
.listing-result-game { font-size: 0.8rem; }
.listing-result-price { font-size: 1.1rem; font-weight: 700; color: var(--text-bright); }

.search-intro {
  display: flex; flex-direction: column; align-items: center;
  padding: 80px 20px; gap: 12px;
}
.intro-icon { font-size: 4rem; opacity: 0.12; }
</style>
