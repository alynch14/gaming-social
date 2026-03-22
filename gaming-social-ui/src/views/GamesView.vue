<template>
  <div class="games-view">
    <div class="games-toolbar card">
      <div class="toolbar-search">
        <input v-model="query" class="input" placeholder="⌕ Search games..." @input="debounceSearch" />
      </div>
      <select v-model="filterPlatform" class="input toolbar-select" @change="fetchGames(true)">
        <option value="">All Platforms</option>
        <option v-for="p in platforms" :key="p" :value="p">{{ p }}</option>
      </select>
      <select v-model="filterGenre" class="input toolbar-select" @change="fetchGames(true)">
        <option value="">All Genres</option>
        <option v-for="g in genres" :key="g" :value="g">{{ g }}</option>
      </select>
    </div>

    <LoadingSpinner v-if="loading" size="page" label="Loading games..." />

    <div v-else-if="games.length === 0" class="empty-state">
      <div class="icon">◈</div>
      <h3>No games found</h3>
      <p>Try a different search term or filter</p>
    </div>

    <div v-else>
      <div class="games-grid">
        <RouterLink
          v-for="game in games"
          :key="game.id"
          :to="`/games/${game.id}`"
          class="game-card"
        >
          <div class="game-cover-wrap">
            <img
              v-if="game.coverImageUrl"
              :src="game.coverImageUrl"
              :alt="game.title"
              class="game-cover-img"
              loading="lazy"
              @error="onImgError"
            />
            <div v-else class="game-cover-placeholder">
              <span class="game-cover-icon">◈</span>
            </div>
            <div v-if="game.averageRating" class="game-cover-rating">
              <span>★</span> {{ game.averageRating.toFixed(1) }}
            </div>
          </div>
          <div class="game-info">
            <div class="game-title">{{ game.title }}</div>
            <div class="game-meta">
              <span class="badge badge-muted" v-if="game.genre">{{ game.genre }}</span>
            </div>
            <div class="game-platform text-muted" v-if="game.platform">{{ shortPlatform(game.platform) }}</div>
          </div>
        </RouterLink>
      </div>

      <div v-if="hasMore" class="load-more">
        <button class="btn btn-ghost" @click="fetchGames(false)" :disabled="loadingMore">
          {{ loadingMore ? 'Loading...' : 'Load more' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { getAllGames, searchGames, getByPlatform, getByGenre } from '@/api/games'
import { useDebounceFn } from '@vueuse/core'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'

const games          = ref([])
const loading        = ref(true)
const loadingMore    = ref(false)
const hasMore        = ref(false)
const page           = ref(0)
const query          = ref('')
const filterPlatform = ref('')
const filterGenre    = ref('')

const platforms = ['PC', 'PlayStation', 'Xbox', 'Nintendo Switch', 'Mobile']
const genres    = ['Action RPG', 'Action Adventure', 'RPG', 'Roguelike', 'Metroidvania',
                   'Platformer', 'Simulation', 'Survival Horror', 'Strategy', 'Fighting']

onMounted(() => fetchGames(true))

const debounceSearch = useDebounceFn(() => fetchGames(true), 350)

async function fetchGames(reset = true) {
  if (reset) { page.value = 0; games.value = [] }
  if (reset) loading.value = true
  else loadingMore.value = true

  try {
    let res
    const params = { page: page.value, size: 20 }
    if (query.value.trim())         res = await searchGames(query.value.trim(), params)
    else if (filterPlatform.value)  res = await getByPlatform(filterPlatform.value, params)
    else if (filterGenre.value)     res = await getByGenre(filterGenre.value, params)
    else                            res = await getAllGames(params)

    games.value.push(...res.data.data.content)
    hasMore.value = !res.data.data.last
    page.value++
  } finally { loading.value = false; loadingMore.value = false }
}

// Show the first listed platform when multiple are listed
function shortPlatform(platform) {
  return platform?.split(',')[0].trim() || platform
}

function onImgError(e) {
  e.target.style.display = 'none'
  e.target.nextElementSibling && (e.target.nextElementSibling.style.display = 'flex')
}
</script>

<style scoped>
.games-view { display: flex; flex-direction: column; gap: 20px; }

.games-toolbar {
  display: flex; gap: 12px; padding: 14px 18px; flex-wrap: wrap;
}
.toolbar-search { flex: 1; min-width: 200px; }
.toolbar-select { width: 160px; height: 40px; flex-shrink: 0; }

.games-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(165px, 1fr));
  gap: 16px;
}

.game-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-dim);
  border-radius: var(--radius);
  overflow: hidden;
  text-decoration: none;
  transition: all var(--transition);
  display: flex;
  flex-direction: column;
}
.game-card:hover {
  border-color: var(--accent);
  transform: translateY(-4px);
  box-shadow: 0 14px 36px rgba(0,0,0,0.5), 0 0 0 1px var(--accent-dim);
}

.game-cover-wrap {
  position: relative;
  aspect-ratio: 2/3;
  overflow: hidden;
  background: var(--bg-raised);
}
.game-cover-img {
  width: 100%; height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 300ms ease;
}
.game-card:hover .game-cover-img { transform: scale(1.04); }

.game-cover-placeholder {
  width: 100%; height: 100%;
  display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, var(--bg-raised) 0%, var(--bg-hover) 100%);
}
.game-cover-icon { font-size: 3rem; color: var(--border-subtle); }

.game-cover-rating {
  position: absolute;
  bottom: 8px; right: 8px;
  background: rgba(5,6,8,0.85);
  color: var(--gold);
  font-family: var(--font-mono);
  font-size: 0.75rem;
  font-weight: 700;
  padding: 3px 7px;
  border-radius: 4px;
  backdrop-filter: blur(6px);
}

.game-info { padding: 10px 12px; flex: 1; }
.game-title {
  font-family: var(--font-display);
  font-weight: 700;
  font-size: 0.88rem;
  color: var(--text-bright);
  margin-bottom: 5px;
  line-height: 1.3;
  /* clamp to 2 lines */
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.game-meta { display: flex; gap: 4px; flex-wrap: wrap; margin-bottom: 4px; }
.game-platform { font-size: 0.72rem; }

.load-more { text-align: center; padding: 12px 0; }
</style>
