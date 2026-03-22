<template>
  <div class="profile-view" v-if="!loading">
    <div class="profile-banner">
      <div class="profile-banner-glow"></div>
    </div>

    <div class="profile-header card">
      <div class="profile-avatar-wrap">
        <div class="avatar avatar-xl profile-avatar">
          <img v-if="user.avatarUrl" :src="user.avatarUrl" style="width:100%;height:100%;object-fit:cover;border-radius:50%" />
          <span v-else>{{ user.username?.[0]?.toUpperCase() }}</span>
        </div>
        <div v-if="user.level" class="profile-level-badge">LVL {{ user.level }}</div>
      </div>

      <div class="profile-info">
        <div class="profile-names">
          <h1 class="profile-username">{{ user.username }}</h1>
          <span v-if="user.gamerTag" class="badge badge-accent">{{ user.gamerTag }}</span>
          <span v-if="user.role && user.role !== 'USER'" class="badge badge-gold">{{ user.role }}</span>
        </div>
        <p v-if="user.bio" class="profile-bio">{{ user.bio }}</p>
        <div class="profile-stats">
          <div class="stat-block">
            <div class="stat-value">{{ user.followersCount }}</div>
            <div class="stat-label">Followers</div>
          </div>
          <div class="stat-block">
            <div class="stat-value">{{ user.followingCount }}</div>
            <div class="stat-label">Following</div>
          </div>
          <div class="stat-block">
            <div class="stat-value glow-text">{{ user.xp?.toLocaleString() }}</div>
            <div class="stat-label">XP</div>
          </div>
        </div>
      </div>

      <div class="profile-actions" v-if="!isOwnProfile">
        <button class="btn" :class="user.isFollowing ? 'btn-ghost' : 'btn-primary'"
          @click="toggleFollow" :disabled="followLoading">
          {{ user.isFollowing ? 'Unfollow' : 'Follow' }}
        </button>
        <RouterLink :to="`/messages/${user.id}`" class="btn btn-ghost">Message</RouterLink>
      </div>
      <div class="profile-actions" v-else>
        <button class="btn btn-ghost" @click="showEditModal = true">✎ Edit Profile</button>
      </div>
    </div>

    <!-- XP progress bar -->
    <div class="xp-section">
      <div class="xp-labels">
        <span class="text-muted" style="font-size:0.78rem;font-family:var(--font-display);letter-spacing:.06em">
          LEVEL {{ user.level }} PROGRESS
        </span>
        <span class="text-accent font-mono" style="font-size:0.78rem">{{ xpInLevel }} / {{ xpForNextLevel }} XP</span>
      </div>
      <div class="xp-bar-track">
        <div class="xp-bar-fill" :style="{ width: xpPercent + '%' }"></div>
      </div>
    </div>

    <!-- Tabs -->
    <div class="profile-tabs">
      <button v-for="tab in tabs" :key="tab.key" class="tab-btn"
        :class="{ active: activeTab === tab.key }" @click="setTab(tab.key)">
        {{ tab.label }}
      </button>
    </div>

    <!-- Posts -->
    <div v-if="activeTab === 'posts'">
      <div v-if="postsLoading" class="tab-loading"><LoadingSpinner size="page" /></div>
      <div v-else-if="userPosts.length === 0" class="empty-state">
        <div class="icon">📝</div><h3>No posts yet</h3>
      </div>
      <div v-else class="post-list">
        <PostCard v-for="post in userPosts" :key="post.id" :post="post"
          @like="toggleLike" @delete="deletePost" />
        <div v-if="hasMorePosts" class="load-more">
          <button class="btn btn-ghost btn-sm" @click="loadMorePosts">Load more</button>
        </div>
      </div>
    </div>

    <!-- Achievements -->
    <div v-if="activeTab === 'achievements'">
      <div v-if="achievementsLoading" class="tab-loading"><LoadingSpinner size="page" /></div>
      <div v-else-if="achievements.length === 0" class="empty-state">
        <div class="icon">◆</div><h3>No achievements yet</h3>
      </div>
      <div v-else class="achievements-grid">
        <div v-for="a in achievements" :key="a.id" class="achievement-card">
          <div class="achievement-icon" :style="{ background: a.badgeColor || 'var(--accent-dim)' }">
            {{ a.iconUrl || '◆' }}
          </div>
          <div class="achievement-info">
            <div class="achievement-name">{{ a.name }}</div>
            <div class="achievement-desc text-muted">{{ a.description }}</div>
            <div class="achievement-xp text-gold font-mono">+{{ a.xpReward }} XP</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Reviews -->
    <div v-if="activeTab === 'reviews'">
      <div v-if="reviewsLoading" class="tab-loading"><LoadingSpinner size="page" /></div>
      <div v-else-if="reviews.length === 0" class="empty-state">
        <div class="icon">⭐</div><h3>No reviews yet</h3>
      </div>
      <div v-else class="review-list">
        <div v-for="r in reviews" :key="r.id" class="review-card card">
          <div class="review-header">
            <div class="review-game-info">
              <div v-if="r.game?.coverImageUrl" class="review-game-cover">
                <img :src="r.game.coverImageUrl" :alt="r.game.title" class="review-cover-img" loading="lazy" />
              </div>
              <RouterLink :to="`/games/${r.game?.id}`" class="review-game-name">◈ {{ r.game?.title }}</RouterLink>
            </div>
            <div class="review-rating">
              <span class="text-gold font-mono" style="font-size:1.1rem">{{ r.rating }}</span>
              <span class="text-muted">/10</span>
            </div>
          </div>
          <p v-if="r.content" class="review-content">{{ r.content }}</p>
          <div class="review-helpful text-muted" style="font-size:0.78rem;font-family:var(--font-mono)">
            ✓ {{ r.helpfulVotes }} found this helpful
          </div>
        </div>
      </div>
    </div>
  </div>

  <div v-else class="tab-loading" style="margin-top:60px">
    <LoadingSpinner size="page" label="Loading profile..." />
  </div>

  <!-- Edit Profile Modal -->
  <Modal v-model="showEditModal" title="✎ Edit Profile">
    <div class="field">
      <label class="label">Bio</label>
      <textarea v-model="editForm.bio" class="input" rows="3" placeholder="Tell the community about yourself..." maxlength="500"></textarea>
    </div>
    <div class="field">
      <label class="label">Gamer Tag</label>
      <input v-model="editForm.gamerTag" class="input" maxlength="50" />
    </div>
    <template #footer>
      <button class="btn btn-ghost" @click="showEditModal = false">Cancel</button>
      <button class="btn btn-primary" @click="saveProfile" :disabled="savingProfile">
        {{ savingProfile ? 'Saving...' : 'Save Changes' }}
      </button>
    </template>
  </Modal>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, RouterLink } from 'vue-router'
import { getUser, followUser, unfollowUser, updateProfile } from '@/api/users'
import { getPostsByUser, likePost, unlikePost, deletePost as apiDeletePost } from '@/api/posts'
import { getUserAchievements } from '@/api/achievements'
import { getUserReviews } from '@/api/games'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import PostCard from '@/components/post/PostCard.vue'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'
import Modal from '@/components/ui/Modal.vue'

const route = useRoute()
const auth  = useAuthStore()
const toast = useToastStore()

const user             = ref({})
const loading          = ref(true)
const followLoading    = ref(false)
const showEditModal    = ref(false)
const savingProfile    = ref(false)
const editForm         = ref({ bio: '', gamerTag: '' })
const activeTab        = ref('posts')
const tabs = [
  { key: 'posts',        label: '◫ Posts' },
  { key: 'achievements', label: '◆ Achievements' },
  { key: 'reviews',      label: '⭐ Reviews' },
]

const isOwnProfile = computed(() => auth.userId === user.value?.id)

const xpPerLevel     = 100
const xpInLevel      = computed(() => user.value.xp != null && user.value.level
  ? user.value.xp % (user.value.level * xpPerLevel) : 0)
const xpForNextLevel = computed(() => (user.value.level || 1) * xpPerLevel)
const xpPercent      = computed(() => Math.min(100, (xpInLevel.value / xpForNextLevel.value) * 100))

const userPosts           = ref([])
const postsLoading        = ref(false)
const hasMorePosts        = ref(false)
const postsPage           = ref(0)
const achievements        = ref([])
const achievementsLoading = ref(false)
const reviews             = ref([])
const reviewsLoading      = ref(false)

onMounted(() => loadProfile())
watch(() => route.params.id, () => loadProfile())

async function loadProfile() {
  loading.value = true
  activeTab.value = 'posts'
  userPosts.value = []; achievements.value = []; reviews.value = []
  try {
    const { data } = await getUser(route.params.id)
    user.value = data.data
    editForm.value = { bio: user.value.bio || '', gamerTag: user.value.gamerTag || '' }
    await fetchPosts()
  } finally { loading.value = false }
}

async function fetchPosts() {
  postsLoading.value = true
  try {
    const { data } = await getPostsByUser(user.value.id, { page: 0, size: 10 })
    userPosts.value = data.data.content
    hasMorePosts.value = !data.data.last
    postsPage.value = 1
  } finally { postsLoading.value = false }
}

async function loadMorePosts() {
  const { data } = await getPostsByUser(user.value.id, { page: postsPage.value, size: 10 })
  userPosts.value.push(...data.data.content)
  hasMorePosts.value = !data.data.last
  postsPage.value++
}

async function setTab(key) {
  activeTab.value = key
  if (key === 'achievements' && achievements.value.length === 0) {
    achievementsLoading.value = true
    try {
      const { data } = await getUserAchievements(user.value.id)
      achievements.value = data.data
    } catch { achievements.value = [] }
    finally { achievementsLoading.value = false }
  }
  if (key === 'reviews' && reviews.value.length === 0) {
    reviewsLoading.value = true
    try {
      const { data } = await getUserReviews(user.value.id, { size: 50 })
      reviews.value = data.data.content
    } catch { reviews.value = [] }
    finally { reviewsLoading.value = false }
  }
}

async function toggleFollow() {
  followLoading.value = true
  try {
    if (user.value.isFollowing) {
      await unfollowUser(user.value.id)
      user.value.isFollowing = false; user.value.followersCount--
    } else {
      await followUser(user.value.id)
      user.value.isFollowing = true; user.value.followersCount++
    }
  } finally { followLoading.value = false }
}

async function saveProfile() {
  savingProfile.value = true
  try {
    const { data } = await updateProfile(editForm.value)
    user.value = { ...user.value, ...data.data }
    showEditModal.value = false
    toast.success('Profile updated!')
    if (isOwnProfile.value) auth.refreshUser()
  } catch { toast.error('Failed to update profile') }
  finally { savingProfile.value = false }
}

async function toggleLike(post) {
  if (post.isLiked) { await unlikePost(post.id); post.isLiked = false; post.likesCount-- }
  else              { await likePost(post.id);    post.isLiked = true;  post.likesCount++ }
}

async function deletePost(post) {
  if (!confirm('Delete post?')) return
  await apiDeletePost(post.id)
  userPosts.value = userPosts.value.filter(p => p.id !== post.id)
  toast.success('Post deleted')
}
</script>

<style scoped>
.profile-view { display: flex; flex-direction: column; gap: 20px; }

.profile-banner {
  height: 160px;
  background: linear-gradient(135deg, #0a0f1a 0%, #0d1729 40%, #0a1a2e 100%);
  border-radius: var(--radius-lg);
  position: relative; overflow: hidden;
  border: 1px solid var(--border-dim);
}
.profile-banner-glow {
  position: absolute; top: -60px; left: -60px;
  width: 300px; height: 300px;
  background: radial-gradient(ellipse, rgba(0,212,255,0.12) 0%, transparent 70%);
}
.profile-header {
  display: flex; align-items: flex-start; gap: 24px;
  margin-top: -60px; padding: 20px 24px; position: relative;
}
.profile-avatar-wrap { position: relative; flex-shrink: 0; }
.profile-avatar { border: 3px solid var(--accent); box-shadow: 0 0 20px var(--accent-glow); }
.profile-level-badge {
  position: absolute; bottom: -6px; right: -6px;
  background: var(--bg-deep); border: 1px solid var(--accent);
  color: var(--accent); font-family: var(--font-display);
  font-size: 0.65rem; font-weight: 700; letter-spacing: 0.08em;
  padding: 2px 6px; border-radius: 10px; white-space: nowrap;
}
.profile-info { flex: 1; min-width: 0; }
.profile-names { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; margin-bottom: 6px; }
.profile-username { font-size: 1.6rem; margin: 0; }
.profile-bio { color: var(--text-muted); font-size: 0.9rem; margin: 8px 0 14px; }
.profile-stats { display: flex; gap: 28px; }
.profile-actions { display: flex; gap: 10px; align-items: flex-start; margin-left: auto; flex-shrink: 0; }

.xp-section { padding: 0 2px; }
.xp-labels { display: flex; justify-content: space-between; margin-bottom: 6px; }

.profile-tabs { display: flex; gap: 4px; border-bottom: 1px solid var(--border-dim); }
.tab-btn {
  background: none; border: none; font-family: var(--font-display);
  font-size: 0.82rem; font-weight: 700; letter-spacing: 0.08em;
  text-transform: uppercase; color: var(--text-muted); padding: 10px 16px;
  cursor: pointer; border-bottom: 2px solid transparent; transition: all var(--transition);
}
.tab-btn:hover { color: var(--text-bright); }
.tab-btn.active { color: var(--accent); border-bottom-color: var(--accent); }

.tab-loading { padding: 40px; display: flex; justify-content: center; }
.post-list { display: flex; flex-direction: column; gap: 14px; }
.load-more { text-align: center; padding: 12px 0; }

.achievements-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 12px; }
.achievement-card {
  background: var(--bg-surface); border: 1px solid var(--border-dim);
  border-radius: var(--radius); padding: 14px;
  display: flex; gap: 12px; align-items: flex-start;
  transition: border-color var(--transition);
}
.achievement-card:hover { border-color: var(--gold); }
.achievement-icon {
  width: 44px; height: 44px; border-radius: var(--radius-sm);
  display: flex; align-items: center; justify-content: center;
  font-size: 1.2rem; flex-shrink: 0;
}
.achievement-name { font-family: var(--font-display); font-weight: 700; color: var(--text-bright); font-size: 0.92rem; }
.achievement-desc { font-size: 0.8rem; margin: 2px 0; }
.achievement-xp { font-size: 0.78rem; font-weight: 600; }

.review-list { display: flex; flex-direction: column; gap: 14px; }
.review-card { padding: 16px 20px; }
.review-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; gap: 12px; }
.review-game-info { display: flex; align-items: center; gap: 10px; }
.review-game-cover { width: 40px; height: 54px; border-radius: 4px; overflow: hidden; flex-shrink: 0; }
.review-cover-img { width: 100%; height: 100%; object-fit: cover; }
.review-game-name { font-family: var(--font-display); font-weight: 700; color: var(--accent); text-decoration: none; }
.review-game-name:hover { text-decoration: underline; }
.review-rating { display: flex; align-items: baseline; gap: 2px; flex-shrink: 0; }
.review-content { font-size: 0.9rem; line-height: 1.65; color: var(--text-primary); margin-bottom: 10px; }
.review-helpful { font-family: var(--font-mono); }
</style>
