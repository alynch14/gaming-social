<template>
  <div v-if="!loading" class="game-detail">
    <!-- Game hero -->
    <div class="game-hero card">
      <div class="game-hero-cover">
        <img
          v-if="game.coverImageUrl"
          :src="game.coverImageUrl"
          :alt="game.title"
          class="game-hero-img"
          @error="e => e.target.style.display = 'none'"
        />
        <div v-else class="game-cover-placeholder">
          <span style="font-size:4rem;color:var(--border-subtle)">◈</span>
        </div>
      </div>
      <div class="game-hero-info">
        <div class="game-hero-meta">
          <span class="badge badge-muted" v-if="game.platform">{{ game.platform }}</span>
          <span class="badge badge-muted" v-if="game.genre">{{ game.genre }}</span>
          <span class="badge badge-muted" v-if="game.releaseYear">{{ game.releaseYear }}</span>
        </div>
        <h1 class="game-title">{{ game.title }}</h1>
        <div class="game-credits text-muted" v-if="game.developer">
          {{ game.developer }}<span v-if="game.publisher"> · {{ game.publisher }}</span>
        </div>
        <div class="game-rating-block" v-if="game.averageRating">
          <span class="rating-big text-gold">{{ game.averageRating.toFixed(1) }}</span>
          <span class="rating-denom text-muted">/10</span>
          <span class="text-muted" style="font-size:0.8rem;margin-left:8px">{{ game.reviewCount }} reviews</span>
        </div>
        <p v-if="game.description" class="game-description">{{ game.description }}</p>
        <div class="game-hero-actions">
          <button class="btn btn-primary" @click="showAddToLibrary = true">+ Add to Library</button>
          <button class="btn btn-ghost" @click="tab = 'Posts'">View Posts</button>
        </div>
      </div>
    </div>

    <!-- Tabs -->
    <div class="page-tabs">
      <button v-for="t in tabs" :key="t" class="tab-btn" :class="{ active: tab === t }" @click="tab = t">{{ t }}</button>
    </div>

    <!-- Reviews tab -->
    <div v-if="tab === 'Reviews'">
      <div class="card write-review" v-if="!myReview">
        <div class="section-header"><h3 class="section-title"><span>Write a Review</span></h3></div>
        <div class="review-form">
          <div class="field">
            <label class="label">Rating (1–10)</label>
            <div class="rating-input">
              <button
                v-for="n in 10" :key="n"
                class="rating-btn"
                :class="{ active: reviewForm.rating >= n }"
                @click="reviewForm.rating = n"
              >{{ n }}</button>
            </div>
          </div>
          <div class="field">
            <label class="label">Review</label>
            <textarea v-model="reviewForm.content" class="input" rows="4" placeholder="Share your experience with this game..."></textarea>
          </div>
          <button class="btn btn-primary" :disabled="!reviewForm.rating || submittingReview" @click="submitReview">
            {{ submittingReview ? 'Submitting...' : 'Submit Review' }}
          </button>
        </div>
      </div>

      <div v-if="reviewsLoading" class="tab-loading"><LoadingSpinner size="page" /></div>
      <div v-else-if="reviews.length === 0" class="empty-state">
        <div class="icon">⭐</div>
        <h3>No reviews yet — be the first!</h3>
      </div>
      <div v-else class="review-list">
        <div v-for="r in reviews" :key="r.id" class="review-card card">
          <div class="review-header">
            <RouterLink :to="`/profile/${r.user.id}`" class="review-author">
              <div class="avatar avatar-sm" style="overflow:hidden">
                <img v-if="r.user.avatarUrl" :src="r.user.avatarUrl" style="width:100%;height:100%;object-fit:cover" />
                <span v-else>{{ r.user.username?.[0]?.toUpperCase() }}</span>
              </div>
              <span class="review-author-name">{{ r.user.username }}</span>
            </RouterLink>
            <div class="review-score">
              <span class="text-gold font-mono" style="font-size:1.2rem;font-weight:700">{{ r.rating }}</span>
              <span class="text-dim">/10</span>
            </div>
          </div>
          <p v-if="r.content" class="review-content">{{ r.content }}</p>
          <div class="review-footer">
            <button class="action-btn" :class="{ active: r.hasVotedHelpful }" @click="toggleHelpful(r)">
              ✓ Helpful ({{ r.helpfulVotes }})
            </button>
            <span class="text-dim" style="font-size:0.75rem">{{ formatDate(r.createdAt) }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Posts tab -->
    <div v-if="tab === 'Posts'">
      <div v-if="postsLoading" class="tab-loading"><LoadingSpinner size="page" /></div>
      <div v-else-if="gamePosts.length === 0" class="empty-state">
        <div class="icon">◫</div><h3>No posts about this game yet</h3>
      </div>
      <div v-else class="post-list">
        <PostCard v-for="p in gamePosts" :key="p.id" :post="p" @like="toggleLike" />
      </div>
    </div>
  </div>

  <LoadingSpinner v-else size="page" label="Loading game..." style="margin-top:80px" />

  <!-- Add to Library modal -->
  <Modal v-model="showAddToLibrary" title="+ Add to Library">
    <div class="field">
      <label class="label">Status</label>
      <select v-model="libraryForm.status" class="input">
        <option value="BACKLOG">Backlog</option>
        <option value="PLAYING">Playing</option>
        <option value="COMPLETED">Completed</option>
        <option value="WISHLIST">Wishlist</option>
        <option value="ON_HOLD">On Hold</option>
        <option value="DROPPED">Dropped</option>
      </select>
    </div>
    <div class="field">
      <label class="label">Hours Played</label>
      <input v-model.number="libraryForm.hoursPlayed" class="input" type="number" min="0" placeholder="0" />
    </div>
    <div class="field">
      <label class="label">Your Rating (1–10, optional)</label>
      <input v-model.number="libraryForm.userRating" class="input" type="number" min="1" max="10" placeholder="Leave blank to rate later" />
    </div>
    <template #footer>
      <button class="btn btn-ghost" @click="showAddToLibrary = false">Cancel</button>
      <button class="btn btn-primary" @click="addToLibrary" :disabled="addingToLibrary">
        {{ addingToLibrary ? 'Adding...' : 'Add to Library' }}
      </button>
    </template>
  </Modal>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, RouterLink } from 'vue-router'
import { getGame, getGameReviews, createReview, voteHelpful as apiVoteHelpful, removeVote } from '@/api/games'
import { getPostsByGame, likePost, unlikePost } from '@/api/posts'
import { addGame } from '@/api/library'
import { useToastStore } from '@/stores/toast'
import { useAuthStore } from '@/stores/auth'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'
import PostCard from '@/components/post/PostCard.vue'
import Modal from '@/components/ui/Modal.vue'

const route  = useRoute()
const toast  = useToastStore()
const auth   = useAuthStore()

const game             = ref({})
const loading          = ref(true)
const tab              = ref('Reviews')
const tabs             = ['Reviews', 'Posts']
const reviews          = ref([])
const reviewsLoading   = ref(false)
const myReview         = ref(null)
const reviewForm       = ref({ rating: 0, content: '' })
const submittingReview = ref(false)
const gamePosts        = ref([])
const postsLoading     = ref(false)
const showAddToLibrary = ref(false)
const addingToLibrary  = ref(false)
const libraryForm      = ref({ status: 'BACKLOG', hoursPlayed: 0, userRating: null })

onMounted(async () => {
  try {
    const { data } = await getGame(route.params.id)
    game.value = data.data
    await fetchReviews()
  } finally { loading.value = false }
})

async function fetchReviews() {
  reviewsLoading.value = true
  try {
    const { data } = await getGameReviews(route.params.id, { size: 20 })
    reviews.value = data.data.content
    myReview.value = reviews.value.find(r => r.user.id === auth.userId) || null
  } finally { reviewsLoading.value = false }
}

watch(tab, async (t) => {
  if (t === 'Posts' && gamePosts.value.length === 0) {
    postsLoading.value = true
    try {
      const { data } = await getPostsByGame(route.params.id, { size: 20 })
      gamePosts.value = data.data.content
    } finally { postsLoading.value = false }
  }
})

async function submitReview() {
  if (!reviewForm.value.rating) return
  submittingReview.value = true
  try {
    await createReview(route.params.id, reviewForm.value)
    toast.success('Review submitted!')
    reviewForm.value = { rating: 0, content: '' }
    await fetchReviews()
  } catch (e) {
    toast.error(e.response?.data?.message || 'Failed to submit review')
  } finally { submittingReview.value = false }
}

async function toggleHelpful(r) {
  try {
    if (r.hasVotedHelpful) {
      await removeVote(r.id); r.hasVotedHelpful = false; r.helpfulVotes--
    } else {
      await apiVoteHelpful(r.id); r.hasVotedHelpful = true; r.helpfulVotes++
    }
  } catch {}
}

async function addToLibrary() {
  addingToLibrary.value = true
  try {
    await addGame({ gameId: Number(route.params.id), ...libraryForm.value })
    toast.success(`${game.value.title} added to library!`)
    showAddToLibrary.value = false
  } catch (e) {
    toast.error(e.response?.data?.message || 'Already in your library')
  } finally { addingToLibrary.value = false }
}

async function toggleLike(post) {
  if (post.isLiked) { await unlikePost(post.id); post.isLiked = false; post.likesCount-- }
  else              { await likePost(post.id);    post.isLiked = true;  post.likesCount++ }
}

const formatDate = d => d ? new Date(d).toLocaleDateString() : ''
</script>

<style scoped>
.game-detail { display: flex; flex-direction: column; gap: 20px; }

.game-hero { display: flex; gap: 28px; padding: 24px; }

.game-hero-cover {
  width: 200px;
  flex-shrink: 0;
  aspect-ratio: 2/3;
  border-radius: var(--radius);
  overflow: hidden;
  background: var(--bg-raised);
  border: 1px solid var(--border-dim);
}
.game-hero-img {
  width: 100%; height: 100%;
  object-fit: cover;
  display: block;
}
.game-cover-placeholder {
  width: 100%; height: 100%;
  display: flex; align-items: center; justify-content: center;
}

.game-hero-info { flex: 1; min-width: 0; }
.game-hero-meta { display: flex; gap: 6px; flex-wrap: wrap; margin-bottom: 10px; }
.game-title { font-size: 2rem; margin-bottom: 6px; }
.game-credits { font-size: 0.85rem; margin-bottom: 12px; }
.game-rating-block { display: flex; align-items: baseline; gap: 4px; margin-bottom: 14px; }
.rating-big { font-family: var(--font-display); font-size: 2.4rem; font-weight: 700; }
.rating-denom { font-family: var(--font-display); font-size: 1rem; }
.game-description { color: var(--text-muted); font-size: 0.9rem; line-height: 1.65; margin-bottom: 18px; }
.game-hero-actions { display: flex; gap: 10px; }

.page-tabs { display: flex; gap: 4px; border-bottom: 1px solid var(--border-dim); }
.tab-btn {
  background: none; border: none;
  font-family: var(--font-display); font-size: 0.82rem; font-weight: 700;
  letter-spacing: 0.08em; text-transform: uppercase;
  color: var(--text-muted); padding: 10px 18px; cursor: pointer;
  border-bottom: 2px solid transparent; transition: all var(--transition);
}
.tab-btn:hover { color: var(--text-bright); }
.tab-btn.active { color: var(--accent); border-bottom-color: var(--accent); }

.write-review { padding: 20px 24px; }
.review-form { display: flex; flex-direction: column; }
.rating-input { display: flex; gap: 4px; flex-wrap: wrap; }
.rating-btn {
  width: 36px; height: 36px;
  border: 1px solid var(--border-subtle); background: var(--bg-raised);
  color: var(--text-muted); border-radius: var(--radius-sm);
  font-family: var(--font-mono); font-size: 0.85rem; cursor: pointer;
  transition: all var(--transition);
}
.rating-btn.active { background: var(--gold); border-color: var(--gold); color: var(--bg-void); font-weight: 700; }
.rating-btn:hover  { border-color: var(--gold); color: var(--gold); }

.review-list { display: flex; flex-direction: column; gap: 12px; }
.review-card { padding: 16px 20px; }
.review-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; }
.review-author { display: flex; align-items: center; gap: 8px; text-decoration: none; }
.review-author-name { font-family: var(--font-display); font-weight: 700; color: var(--text-bright); }
.review-content { color: var(--text-primary); font-size: 0.9rem; line-height: 1.65; margin-bottom: 10px; }
.review-footer { display: flex; align-items: center; justify-content: space-between; }
.action-btn {
  background: none; border: none; cursor: pointer;
  font-family: var(--font-display); font-size: 0.78rem; font-weight: 600;
  color: var(--text-muted); padding: 4px 8px; border-radius: var(--radius-sm);
  transition: all var(--transition);
}
.action-btn:hover  { background: var(--bg-hover); color: var(--text-bright); }
.action-btn.active { color: var(--success); }

.tab-loading { padding: 40px; display: flex; justify-content: center; }
.post-list { display: flex; flex-direction: column; gap: 14px; }
</style>
