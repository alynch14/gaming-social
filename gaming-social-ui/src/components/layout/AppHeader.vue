<template>
  <header class="app-header">
    <div class="header-left">
      <h1 class="page-title">{{ pageTitle }}</h1>
    </div>
    <div class="header-right">
      <!-- Quick search -->
      <div class="quick-search" ref="searchRef">
        <input
          v-model="searchQuery"
          @input="onSearch"
          @focus="showResults = true"
          @keydown.escape="showResults = false"
          placeholder="Search games, users, posts..."
          class="input search-input"
        />
        <span class="search-icon">⌕</span>

        <Transition name="slide-up">
          <div v-if="showResults && searchQuery.length > 1" class="search-dropdown">
            <div v-if="searching" class="search-loading">Searching...</div>
            <template v-else-if="results">
              <div v-if="results.users?.length" class="search-section">
                <div class="search-section-label">Players</div>
                <div v-for="u in results.users" :key="u.id" class="search-item" @click="goUser(u)">
                  <div class="avatar avatar-sm">{{ u.username?.[0]?.toUpperCase() }}</div>
                  <div>
                    <div class="search-item-title">{{ u.username }}</div>
                    <div class="search-item-sub text-muted">{{ u.gamerTag }}</div>
                  </div>
                </div>
              </div>
              <div v-if="results.games?.length" class="search-section">
                <div class="search-section-label">Games</div>
                <div v-for="g in results.games" :key="g.id" class="search-item" @click="goGame(g)">
                  <span class="search-game-icon">◈</span>
                  <div>
                    <div class="search-item-title">{{ g.title }}</div>
                    <div class="search-item-sub text-muted">{{ g.platform }}</div>
                  </div>
                </div>
              </div>
              <div v-if="!results.users?.length && !results.games?.length && !results.posts?.length" class="search-empty">
                No results for "{{ searchQuery }}"
              </div>
              <RouterLink :to="`/search?q=${searchQuery}`" class="search-more" @click="showResults = false">
                See all results →
              </RouterLink>
            </template>
          </div>
        </Transition>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import { search } from '@/api/search'
import { onClickOutside, useDebounceFn } from '@vueuse/core'

const route  = useRoute()
const router = useRouter()

const searchQuery = ref('')
const showResults = ref(false)
const results     = ref(null)
const searching   = ref(false)
const searchRef   = ref(null)

onClickOutside(searchRef, () => { showResults.value = false })

const pageTitles = {
  Home: '◈ Feed',
  Games: '◈ Game Catalog',
  GameDetail: '◈ Game Details',
  Library: '☰ My Library',
  Friends: '⬡ Friends',
  Messages: '◫ Messages',
  Conversation: '◫ Messages',
  Achievements: '◆ Achievements',
  Leaderboard: '▲ Leaderboard',
  Marketplace: '⟐ Marketplace',
  Search: '⌕ Search',
  Notifications: '◉ Notifications',
  Profile: '⬡ Profile',
}
const pageTitle = computed(() => pageTitles[route.name] || 'GuildNet')

const doSearch = useDebounceFn(async () => {
  if (searchQuery.value.length < 2) return
  searching.value = true
  try {
    const { data } = await search(searchQuery.value, 4)
    results.value = data.data
  } catch {} finally { searching.value = false }
}, 350)

const onSearch = () => {
  results.value = null
  if (searchQuery.value.length >= 2) doSearch()
}

const goUser = (u) => { router.push(`/profile/${u.id}`); showResults.value = false; searchQuery.value = '' }
const goGame = (g) => { router.push(`/games/${g.id}`);   showResults.value = false; searchQuery.value = '' }
</script>

<style scoped>
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  height: 60px;
  background: var(--bg-deep);
  border-bottom: 1px solid var(--border-dim);
  position: sticky;
  top: 0;
  z-index: 50;
}

.page-title {
  font-family: var(--font-display);
  font-size: 1rem;
  font-weight: 700;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  color: var(--text-muted);
}

.header-right { display: flex; align-items: center; gap: 16px; }

.quick-search {
  position: relative;
  width: 280px;
}
.search-input {
  padding-left: 36px;
  font-size: 0.87rem;
  height: 36px;
}
.search-icon {
  position: absolute;
  left: 11px; top: 50%;
  transform: translateY(-50%);
  color: var(--text-dim);
  font-size: 1rem;
  pointer-events: none;
}

.search-dropdown {
  position: absolute;
  top: calc(100% + 6px);
  left: 0; right: 0;
  background: var(--bg-raised);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius);
  overflow: hidden;
  box-shadow: 0 16px 40px rgba(0,0,0,0.6);
  z-index: 200;
}
.search-loading { padding: 16px; text-align: center; color: var(--text-muted); font-size: 0.85rem; }
.search-section { padding: 8px 0; border-bottom: 1px solid var(--border-dim); }
.search-section:last-child { border-bottom: none; }
.search-section-label {
  font-family: var(--font-display);
  font-size: 0.65rem;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--text-dim);
  padding: 4px 14px 2px;
}
.search-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 14px;
  cursor: pointer;
  transition: background var(--transition);
}
.search-item:hover { background: var(--bg-hover); }
.search-item-title { font-size: 0.88rem; color: var(--text-bright); font-weight: 500; }
.search-item-sub { font-size: 0.75rem; }
.search-game-icon { font-size: 1.2rem; color: var(--accent); width: 32px; text-align: center; }
.search-empty { padding: 20px; text-align: center; color: var(--text-muted); font-size: 0.85rem; }
.search-more {
  display: block;
  padding: 10px 14px;
  text-align: center;
  font-family: var(--font-display);
  font-size: 0.8rem;
  font-weight: 600;
  letter-spacing: 0.06em;
  color: var(--accent);
  border-top: 1px solid var(--border-dim);
  transition: background var(--transition);
}
.search-more:hover { background: var(--accent-dim); }
</style>
