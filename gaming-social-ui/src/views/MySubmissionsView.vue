<template>
  <div class="my-subs-view">
    <div class="page-header">
      <h1 class="page-title-h1">◫ My Game Submissions</h1>
      <RouterLink to="/games/submit" class="btn btn-primary btn-sm">+ Submit Another</RouterLink>
    </div>

    <LoadingSpinner v-if="loading" size="page" label="Loading submissions..." />

    <div v-else-if="submissions.length === 0" class="empty-state">
      <div class="icon">⊕</div>
      <h3>No submissions yet</h3>
      <p>Help grow the catalog by submitting games that aren't listed yet</p>
      <RouterLink to="/games/submit" class="btn btn-primary" style="margin-top:16px">Submit a Game</RouterLink>
    </div>

    <div v-else class="subs-list">
      <div v-for="s in submissions" :key="s.id" class="sub-card card">
        <div class="sub-cover">
          <img v-if="s.coverImageUrl" :src="s.coverImageUrl" :alt="s.title"
            class="sub-cover-img" @error="e => e.target.style.display='none'" />
          <span v-else class="sub-cover-placeholder">◈</span>
        </div>

        <div class="sub-info">
          <div class="sub-title">{{ s.title }}</div>
          <div class="sub-meta">
            <span v-if="s.genre"   class="badge badge-muted">{{ s.genre }}</span>
            <span v-if="s.platform" class="badge badge-muted">{{ s.platform?.split(',')[0].trim() }}</span>
            <span v-if="s.releaseYear" class="badge badge-muted">{{ s.releaseYear }}</span>
          </div>
          <div class="sub-details text-muted">
            <span v-if="s.developer">by {{ s.developer }}</span>
            <span v-if="s.developer && s.publisher"> · </span>
            <span v-if="s.publisher">{{ s.publisher }}</span>
          </div>
          <p v-if="s.description" class="sub-desc text-muted">{{ truncate(s.description, 120) }}</p>
        </div>

        <div class="sub-status">
          <span class="badge" :class="statusClass(s.status)">{{ statusLabel(s.status) }}</span>
          <div class="sub-date text-dim font-mono">{{ formatDate(s.createdAt) }}</div>
          <div v-if="s.reviewNote" class="sub-note">
            <div class="sub-note-label">Admin note:</div>
            <div class="sub-note-text">{{ s.reviewNote }}</div>
          </div>
          <div v-if="s.reviewedBy" class="text-dim" style="font-size:0.72rem;margin-top:4px">
            Reviewed by {{ s.reviewedBy.username }}
          </div>
        </div>
      </div>

      <div v-if="hasMore" class="load-more">
        <button class="btn btn-ghost btn-sm" @click="loadMore">Load more</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { getMySubmissions } from '@/api/gameSubmissions'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'

const submissions = ref([])
const loading     = ref(true)
const hasMore     = ref(false)
const page        = ref(0)

onMounted(async () => {
  const { data } = await getMySubmissions({ page: 0, size: 20 })
  submissions.value = data.data.content
  hasMore.value = !data.data.last
  page.value = 1
  loading.value = false
})

async function loadMore() {
  const { data } = await getMySubmissions({ page: page.value, size: 20 })
  submissions.value.push(...data.data.content)
  hasMore.value = !data.data.last
  page.value++
}

const truncate = (s, n) => s?.length > n ? s.slice(0, n) + '...' : s
const formatDate = d => d ? new Date(d).toLocaleDateString() : ''
const statusClass = s => ({ PENDING:'badge-gold', APPROVED:'badge-success', REJECTED:'badge-danger' }[s] || 'badge-muted')
const statusLabel = s => ({ PENDING:'⏳ Pending', APPROVED:'✓ Approved', REJECTED:'✕ Rejected' }[s] || s)
</script>

<style scoped>
.my-subs-view { display: flex; flex-direction: column; gap: 20px; }
.page-header { display: flex; align-items: center; justify-content: space-between; }
.page-title-h1 { font-size: 1.5rem; }

.subs-list { display: flex; flex-direction: column; gap: 12px; }
.sub-card { display: flex; gap: 16px; align-items: flex-start; padding: 16px 18px; }

.sub-cover {
  width: 64px; height: 86px; border-radius: var(--radius-sm); overflow: hidden;
  background: var(--bg-raised); flex-shrink: 0; border: 1px solid var(--border-dim);
  display: flex; align-items: center; justify-content: center;
}
.sub-cover-img { width: 100%; height: 100%; object-fit: cover; display: block; }
.sub-cover-placeholder { font-size: 1.6rem; color: var(--border-subtle); }

.sub-info { flex: 1; min-width: 0; }
.sub-title { font-family: var(--font-display); font-weight: 700; font-size: 1rem; color: var(--text-bright); margin-bottom: 6px; }
.sub-meta { display: flex; gap: 5px; flex-wrap: wrap; margin-bottom: 5px; }
.sub-details { font-size: 0.8rem; margin-bottom: 6px; }
.sub-desc { font-size: 0.82rem; line-height: 1.5; }

.sub-status { flex-shrink: 0; text-align: right; min-width: 110px; }
.sub-date { font-size: 0.7rem; margin-top: 6px; }
.sub-note {
  margin-top: 8px; padding: 8px 10px;
  background: var(--bg-raised); border-radius: var(--radius-sm);
  border-left: 2px solid var(--border-subtle); text-align: left;
}
.sub-note-label { font-size: 0.68rem; font-family: var(--font-display); letter-spacing: .08em; text-transform: uppercase; color: var(--text-dim); margin-bottom: 3px; }
.sub-note-text { font-size: 0.8rem; color: var(--text-muted); line-height: 1.4; }
.load-more { text-align: center; padding: 8px 0; }
</style>
