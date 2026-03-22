<template>
  <div class="submit-game-view">
    <!-- Header -->
    <div class="submit-header">
      <h1 class="submit-title">◈ Submit a Game</h1>
      <p class="submit-desc text-muted">
        Don't see a game in our catalog? Fill in what you know and our admins will
        verify it before adding it. The more detail you provide, the faster it gets approved.
      </p>
    </div>

    <!-- My submissions history -->
    <div v-if="mySubmissions.length" class="my-submissions card">
      <div class="section-header" style="margin-bottom:14px">
        <h3 class="section-title"><span>My Previous Submissions</span></h3>
        <button class="btn btn-ghost btn-sm" @click="showHistory = !showHistory">
          {{ showHistory ? 'Hide' : 'Show' }}
        </button>
      </div>
      <div v-if="showHistory" class="submission-history">
        <div v-for="s in mySubmissions" :key="s.id" class="submission-row">
          <div class="submission-row-info">
            <div class="submission-row-title">{{ s.title }}</div>
            <div class="submission-row-meta text-muted">{{ s.platform }} · {{ s.genre }}</div>
          </div>
          <div class="submission-row-right">
            <span class="badge" :class="statusBadge(s.status)">{{ s.status }}</span>
            <span v-if="s.reviewNote" class="submission-note text-muted">{{ s.reviewNote }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Form -->
    <div class="submit-form card">
      <form @submit.prevent="handleSubmit">
        <div class="form-grid">
          <!-- Left column -->
          <div class="form-col">
            <div class="field">
              <label class="label">Game Title <span class="required">*</span></label>
              <input v-model="form.title" class="input" required maxlength="200"
                placeholder="e.g. Hollow Knight: Silksong" />
            </div>

            <div class="form-row">
              <div class="field flex-1">
                <label class="label">Genre</label>
                <select v-model="form.genre" class="input">
                  <option value="">Select genre</option>
                  <option v-for="g in genres" :key="g" :value="g">{{ g }}</option>
                </select>
              </div>
              <div class="field flex-1">
                <label class="label">Release Year</label>
                <input v-model.number="form.releaseYear" class="input" type="number"
                  min="1970" :max="currentYear + 3" placeholder="e.g. 2024" />
              </div>
            </div>

            <div class="field">
              <label class="label">Platform(s)</label>
              <input v-model="form.platform" class="input" maxlength="200"
                placeholder="e.g. PC, PlayStation 5, Nintendo Switch" />
            </div>

            <div class="form-row">
              <div class="field flex-1">
                <label class="label">Developer</label>
                <input v-model="form.developer" class="input" maxlength="150"
                  placeholder="e.g. Team Cherry" />
              </div>
              <div class="field flex-1">
                <label class="label">Publisher</label>
                <input v-model="form.publisher" class="input" maxlength="150"
                  placeholder="e.g. Team Cherry" />
              </div>
            </div>

            <div class="field">
              <label class="label">Cover Image URL</label>
              <input v-model="form.coverImageUrl" class="input" type="url"
                placeholder="https://..." @input="previewUrl = form.coverImageUrl" />
              <p class="field-hint text-muted">
                Link to an official cover image (e.g. from Steam, IGDB, or the official site).
              </p>
            </div>
          </div>

          <!-- Right column -->
          <div class="form-col">
            <!-- Cover preview -->
            <div class="cover-preview">
              <div class="cover-preview-wrap">
                <img
                  v-if="previewUrl"
                  :src="previewUrl"
                  alt="Cover preview"
                  class="cover-preview-img"
                  @error="previewError = true; previewUrl = ''"
                />
                <div v-else class="cover-preview-placeholder">
                  <span class="cover-preview-icon">◈</span>
                  <span class="text-dim" style="font-size:0.78rem">Cover preview</span>
                </div>
              </div>
            </div>

            <div class="field" style="margin-top:16px">
              <label class="label">Description</label>
              <textarea v-model="form.description" class="input" rows="6" maxlength="2000"
                placeholder="Describe the game — genre, storyline, what makes it unique..."></textarea>
              <div class="char-count text-dim">
                {{ form.description.length }} / 2000
              </div>
            </div>
          </div>
        </div>

        <!-- Info banner -->
        <div class="submit-info-banner">
          <span class="submit-info-icon">◉</span>
          <p>
            Submissions are reviewed by our moderation team before appearing in the catalog.
            Duplicate submissions, fake games, or spam will be rejected.
            You'll receive a notification once your submission is reviewed.
          </p>
        </div>

        <div v-if="error" class="submit-error">{{ error }}</div>

        <div class="submit-footer">
          <RouterLink to="/games" class="btn btn-ghost">← Back to Catalog</RouterLink>
          <button type="submit" class="btn btn-primary btn-lg" :disabled="submitting || !form.title.trim()">
            <span v-if="submitting" class="btn-spinner"></span>
            {{ submitting ? 'Submitting...' : '◈ Submit for Review' }}
          </button>
        </div>
      </form>
    </div>

    <!-- Success message -->
    <Transition name="slide-up">
      <div v-if="successMsg" class="submit-success">
        <span class="submit-success-icon">✓</span>
        <div>
          <div class="submit-success-title">Submission received!</div>
          <p class="text-muted" style="font-size:0.88rem">{{ successMsg }}</p>
        </div>
        <RouterLink to="/games" class="btn btn-primary btn-sm">Browse Catalog →</RouterLink>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { submitGame, getMySubmissions } from '@/api/gameSubmissions'
import { useToastStore } from '@/stores/toast'

const toast = useToastStore()

const currentYear = new Date().getFullYear()
const genres = [
  'Action RPG', 'Action Adventure', 'RPG', 'JRPG', 'Strategy', 'Turn-Based Strategy',
  'Real-Time Strategy', 'Shooter', 'FPS', 'TPS', 'Roguelike', 'Metroidvania',
  'Platformer', 'Simulation', 'Survival', 'Horror', 'Survival Horror', 'Puzzle',
  'Sports', 'Fighting', 'Racing', 'MMO', 'Visual Novel', 'Idle', 'Tower Defense',
]

const form = ref({
  title: '', genre: '', platform: '', developer: '', publisher: '',
  releaseYear: null, coverImageUrl: '', description: '',
})
const previewUrl    = ref('')
const previewError  = ref(false)
const submitting    = ref(false)
const error         = ref('')
const successMsg    = ref('')
const mySubmissions = ref([])
const showHistory   = ref(true)

onMounted(async () => {
  try {
    const { data } = await getMySubmissions({ size: 20 })
    mySubmissions.value = data.data.content
  } catch {}
})

async function handleSubmit() {
  error.value = ''
  submitting.value = true
  try {
    const payload = { ...form.value }
    if (!payload.releaseYear) delete payload.releaseYear
    if (!payload.coverImageUrl) delete payload.coverImageUrl

    await submitGame(payload)

    successMsg.value = `"${form.value.title}" has been submitted. Our team will review it shortly!`
    toast.success('Game submitted for review!')

    // Refresh submissions list
    const { data } = await getMySubmissions({ size: 20 })
    mySubmissions.value = data.data.content
    showHistory.value = true

    // Reset form
    form.value = { title: '', genre: '', platform: '', developer: '', publisher: '',
      releaseYear: null, coverImageUrl: '', description: '' }
    previewUrl.value = ''
  } catch (e) {
    error.value = e.response?.data?.message || 'Failed to submit. Please try again.'
  } finally {
    submitting.value = false
  }
}

const statusBadge = s => ({
  PENDING: 'badge-gold', APPROVED: 'badge-success', REJECTED: 'badge-danger',
}[s] || 'badge-muted')
</script>

<style scoped>
.submit-game-view { display: flex; flex-direction: column; gap: 24px; max-width: 900px; }

.submit-header { padding: 4px 0; }
.submit-title { font-size: 1.8rem; margin-bottom: 8px; }
.submit-desc { font-size: 0.92rem; line-height: 1.65; max-width: 600px; }

.my-submissions { padding: 18px 20px; }
.submission-history { display: flex; flex-direction: column; gap: 8px; }
.submission-row {
  display: flex; align-items: center; justify-content: space-between;
  padding: 10px 0; border-bottom: 1px solid var(--border-dim); gap: 12px;
}
.submission-row:last-child { border-bottom: none; }
.submission-row-title { font-family: var(--font-display); font-weight: 700; color: var(--text-bright); font-size: 0.9rem; }
.submission-row-meta { font-size: 0.78rem; }
.submission-row-right { display: flex; align-items: center; gap: 10px; flex-shrink: 0; }
.submission-note { font-size: 0.75rem; max-width: 200px; }

.submit-form { padding: 28px 30px; }
.form-grid { display: grid; grid-template-columns: 1fr 280px; gap: 28px; margin-bottom: 24px; }
.form-col { display: flex; flex-direction: column; }
.form-row { display: flex; gap: 12px; }
.required { color: var(--danger); }
.field-hint { font-size: 0.75rem; margin-top: 4px; }
.char-count { font-size: 0.72rem; font-family: var(--font-mono); text-align: right; margin-top: 3px; }

.cover-preview { display: flex; justify-content: center; }
.cover-preview-wrap {
  width: 180px; height: 240px;
  border-radius: var(--radius); overflow: hidden;
  background: var(--bg-raised); border: 1px solid var(--border-dim);
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  gap: 8px;
}
.cover-preview-img { width: 100%; height: 100%; object-fit: cover; }
.cover-preview-placeholder { display: flex; flex-direction: column; align-items: center; gap: 8px; }
.cover-preview-icon { font-size: 2.5rem; color: var(--border-subtle); }

.submit-info-banner {
  display: flex; gap: 12px; align-items: flex-start;
  background: var(--bg-raised); border: 1px solid var(--border-dim);
  border-radius: var(--radius); padding: 14px 16px; margin-bottom: 20px;
}
.submit-info-icon { font-size: 1.2rem; color: var(--accent); flex-shrink: 0; margin-top: 1px; }
.submit-info-banner p { font-size: 0.84rem; color: var(--text-muted); line-height: 1.6; }

.submit-error {
  background: rgba(255,61,90,0.1); border: 1px solid rgba(255,61,90,0.25);
  border-radius: var(--radius-sm); color: var(--danger);
  padding: 10px 14px; font-size: 0.87rem; margin-bottom: 16px;
}
.submit-footer { display: flex; justify-content: space-between; align-items: center; }

.submit-success {
  display: flex; align-items: center; gap: 16px;
  background: rgba(0,232,120,0.08); border: 1px solid rgba(0,232,120,0.25);
  border-radius: var(--radius-lg); padding: 20px 24px;
}
.submit-success-icon { font-size: 1.8rem; color: var(--success); flex-shrink: 0; }
.submit-success-title { font-family: var(--font-display); font-weight: 700; color: var(--success); margin-bottom: 2px; }

.btn-spinner {
  display: inline-block; width: 14px; height: 14px;
  border: 2px solid rgba(0,0,0,0.3); border-top-color: var(--bg-void);
  border-radius: 50%; animation: spin 600ms linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

@media (max-width: 700px) {
  .form-grid { grid-template-columns: 1fr; }
  .cover-preview { display: none; }
}
</style>
