<template>
  <div class="marketplace-view">
    <div class="market-tabs">
      <button v-for="t in tabs" :key="t.key" class="tab-btn" :class="{ active: tab === t.key }" @click="tab = t.key">
        {{ t.label }}
      </button>
      <div class="tab-spacer"></div>
      <button class="btn btn-primary btn-sm" @click="showCreate = true">+ Create Listing</button>
    </div>

    <!-- Browse -->
    <template v-if="tab === 'browse'">
      <div class="market-toolbar">
        <input v-model="query" class="input" placeholder="⌕ Search listings..." @input="debounceSearch" style="max-width:360px" />
      </div>
      <LoadingSpinner v-if="loading" size="page" />
      <div v-else-if="listings.length === 0" class="empty-state">
        <div class="icon">⟐</div><h3>No active listings</h3>
      </div>
      <div v-else class="listings-grid">
        <div v-for="l in listings" :key="l.id" class="listing-card card">
          <!-- Game cover -->
          <div class="listing-cover">
            <img
              v-if="l.game?.coverImageUrl"
              :src="l.game.coverImageUrl"
              :alt="l.game.title"
              class="listing-cover-img"
              loading="lazy"
              @error="e => e.target.parentElement.classList.add('img-error')"
            />
            <span v-else class="listing-cover-icon">⟐</span>
          </div>
          <div class="listing-info">
            <RouterLink :to="`/games/${l.game?.id}`" class="listing-game">◈ {{ l.game?.title }}</RouterLink>
            <div class="listing-title">{{ l.title }}</div>
            <div class="listing-meta">
              <span class="badge badge-muted">{{ l.condition?.replace('_',' ') }}</span>
              <span class="badge" :class="statusClass(l.status)">{{ l.status }}</span>
            </div>
            <p v-if="l.description" class="listing-desc text-muted">{{ truncate(l.description, 80) }}</p>
          </div>
          <div class="listing-footer">
            <div>
              <div class="listing-price">${{ l.price }}</div>
              <div class="listing-seller text-muted" style="font-size:0.75rem">
                by <RouterLink :to="`/profile/${l.seller?.id}`" class="text-accent">{{ l.seller?.username }}</RouterLink>
              </div>
            </div>
            <button
              v-if="l.seller?.id !== myId && l.status === 'ACTIVE'"
              class="btn btn-primary btn-sm"
              @click="openPurchase(l)"
            >Buy</button>
          </div>
        </div>
      </div>
      <div v-if="hasMore" style="text-align:center;padding:16px 0">
        <button class="btn btn-ghost" @click="loadMore" :disabled="loadingMore">
          {{ loadingMore ? 'Loading...' : 'Load more' }}
        </button>
      </div>
    </template>

    <!-- My listings -->
    <template v-if="tab === 'mine'">
      <LoadingSpinner v-if="loading" size="page" />
      <div v-else-if="myListings.length === 0" class="empty-state">
        <div class="icon">⟐</div>
        <h3>No listings yet</h3>
        <p>List games from your library to sell</p>
      </div>
      <div v-else class="listings-grid">
        <div v-for="l in myListings" :key="l.id" class="listing-card card">
          <div class="listing-cover">
            <img
              v-if="l.game?.coverImageUrl"
              :src="l.game.coverImageUrl"
              :alt="l.game.title"
              class="listing-cover-img"
              loading="lazy"
            />
            <span v-else class="listing-cover-icon">⟐</span>
          </div>
          <div class="listing-info">
            <div class="listing-title">{{ l.title }}</div>
            <div class="listing-meta">
              <span class="badge" :class="statusClass(l.status)">{{ l.status }}</span>
            </div>
          </div>
          <div class="listing-footer">
            <div class="listing-price">${{ l.price }}</div>
            <button v-if="l.status === 'ACTIVE'" class="btn btn-danger btn-sm" @click="cancel(l)">Cancel</button>
          </div>
        </div>
      </div>
    </template>

    <!-- Purchase history -->
    <template v-if="tab === 'history'">
      <LoadingSpinner v-if="loading" size="page" />
      <div v-else-if="transactions.length === 0" class="empty-state">
        <div class="icon">◫</div><h3>No transactions yet</h3>
      </div>
      <div v-else class="transaction-list">
        <div v-for="tx in transactions" :key="tx.id" class="tx-card card">
          <div class="tx-cover">
            <img
              v-if="tx.listing?.game?.coverImageUrl"
              :src="tx.listing.game.coverImageUrl"
              :alt="tx.listing.game.title"
              class="tx-cover-img"
              loading="lazy"
            />
            <span v-else class="tx-cover-icon">⟐</span>
          </div>
          <div class="tx-info">
            <div class="tx-title">{{ tx.listing?.title }}</div>
            <div class="tx-game text-muted" style="font-size:0.8rem">◈ {{ tx.listing?.game?.title }}</div>
            <div class="tx-parties text-muted">
              {{ tx.buyer?.id === myId ? 'Purchased from' : 'Sold to' }}
              <RouterLink
                :to="`/profile/${tx.buyer?.id === myId ? tx.seller?.id : tx.buyer?.id}`"
                class="text-accent"
              >{{ tx.buyer?.id === myId ? tx.seller?.username : tx.buyer?.username }}</RouterLink>
            </div>
            <div class="text-dim" style="font-size:0.72rem;font-family:var(--font-mono)">{{ formatDate(tx.createdAt) }}</div>
          </div>
          <div class="tx-amount">
            <span :class="tx.buyer?.id === myId ? 'text-danger' : 'text-success'" class="font-mono" style="font-size:1.1rem;font-weight:700">
              {{ tx.buyer?.id === myId ? '-' : '+' }}${{ tx.finalPrice }}
            </span>
            <div style="margin-top:4px">
              <span class="badge badge-success" v-if="tx.transactionStatus === 'COMPLETED'">Completed</span>
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- Purchase modal -->
    <Modal v-model="showPurchase" :title="`Buy: ${purchasingListing?.title}`">
      <div class="purchase-preview">
        <div class="purchase-cover">
          <img
            v-if="purchasingListing?.game?.coverImageUrl"
            :src="purchasingListing.game.coverImageUrl"
            :alt="purchasingListing.game.title"
            class="purchase-cover-img"
          />
        </div>
        <div>
          <div class="price-big">${{ purchasingListing?.price }}</div>
          <div class="text-muted" style="font-size:0.85rem;margin-top:4px">◈ {{ purchasingListing?.game?.title }}</div>
          <div class="text-muted" style="font-size:0.8rem">Condition: {{ purchasingListing?.condition?.replace('_',' ') }}</div>
        </div>
      </div>
      <div class="field" style="margin-top:16px">
        <label class="label">Message to seller (optional)</label>
        <textarea v-model="purchaseMsg" class="input" rows="3" placeholder="Any notes for the seller..."></textarea>
      </div>
      <template #footer>
        <button class="btn btn-ghost" @click="showPurchase = false">Cancel</button>
        <button class="btn btn-primary" @click="confirmPurchase" :disabled="purchasing">
          {{ purchasing ? 'Processing...' : `Confirm Purchase — $${purchasingListing?.price}` }}
        </button>
      </template>
    </Modal>

    <!-- Create listing modal -->
    <Modal v-model="showCreate" title="⟐ Create Listing">
      <div class="field">
        <label class="label">Game from Library</label>
        <div class="game-picker" v-if="myGames.length">
          <div
            v-for="ug in myGames"
            :key="ug.id"
            class="game-picker-item"
            :class="{ selected: createForm.userGameId === ug.id }"
            @click="createForm.userGameId = ug.id"
          >
            <div class="game-picker-cover">
              <img v-if="ug.game?.coverImageUrl" :src="ug.game.coverImageUrl" :alt="ug.game.title" class="game-picker-img" />
              <span v-else class="game-picker-icon">◈</span>
            </div>
            <div class="game-picker-title">{{ ug.game?.title }}</div>
          </div>
        </div>
        <p v-else class="text-muted" style="font-size:0.85rem">
          Your library is empty. <RouterLink to="/games" class="text-accent">Add games first →</RouterLink>
        </p>
      </div>
      <div class="field">
        <label class="label">Listing Title</label>
        <input v-model="createForm.title" class="input" maxlength="200" placeholder="e.g. Selling my copy of Elden Ring" />
      </div>
      <div class="field">
        <label class="label">Price ($)</label>
        <input v-model.number="createForm.price" class="input" type="number" min="0.01" step="0.01" placeholder="0.00" />
      </div>
      <div class="field">
        <label class="label">Condition</label>
        <select v-model="createForm.condition" class="input">
          <option value="NEW">New</option>
          <option value="LIKE_NEW">Like New</option>
          <option value="VERY_GOOD">Very Good</option>
          <option value="GOOD">Good</option>
          <option value="ACCEPTABLE">Acceptable</option>
        </select>
      </div>
      <div class="field">
        <label class="label">Description (optional)</label>
        <textarea v-model="createForm.description" class="input" rows="3" placeholder="Any additional details..."></textarea>
      </div>
      <template #footer>
        <button class="btn btn-ghost" @click="showCreate = false">Cancel</button>
        <button class="btn btn-primary" @click="submitCreate" :disabled="creating || !createForm.userGameId || !createForm.title || !createForm.price">
          {{ creating ? 'Creating...' : 'Create Listing' }}
        </button>
      </template>
    </Modal>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { getListings, searchListings, getMyListings, cancelListing, purchase, getPurchases, getSales, createListing } from '@/api/marketplace'
import { getLibrary } from '@/api/library'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import { useDebounceFn } from '@vueuse/core'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'
import Modal from '@/components/ui/Modal.vue'

const auth  = useAuthStore()
const toast = useToastStore()
const myId  = auth.userId

const tab             = ref('browse')
const tabs = [
  { key: 'browse',  label: '⟐ Browse' },
  { key: 'mine',    label: 'My Listings' },
  { key: 'history', label: 'History' },
]
const listings         = ref([])
const myListings       = ref([])
const transactions     = ref([])
const myGames          = ref([])
const loading          = ref(true)
const loadingMore      = ref(false)
const hasMore          = ref(false)
const page             = ref(0)
const query            = ref('')
const showPurchase     = ref(false)
const purchasingListing= ref(null)
const purchaseMsg      = ref('')
const purchasing       = ref(false)
const showCreate       = ref(false)
const creating         = ref(false)
const createForm       = ref({ userGameId: null, title: '', price: null, condition: 'GOOD', description: '' })

onMounted(async () => {
  await fetchTab()
  try {
    const { data } = await getLibrary(myId, { size: 100 })
    myGames.value = data.data.content
  } catch {}
})

watch(tab, () => fetchTab())

async function fetchTab() {
  loading.value = true; page.value = 0
  try {
    if (tab.value === 'browse') {
      const { data } = await getListings({ page: 0, size: 20 })
      listings.value = data.data.content; hasMore.value = !data.data.last; page.value = 1
    } else if (tab.value === 'mine') {
      const { data } = await getMyListings({ size: 50 })
      myListings.value = data.data.content
    } else {
      const [pr, sl] = await Promise.all([getPurchases({ size: 50 }), getSales({ size: 50 })])
      transactions.value = [...pr.data.data.content, ...sl.data.data.content]
        .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
    }
  } finally { loading.value = false }
}

async function loadMore() {
  loadingMore.value = true
  const { data } = await getListings({ page: page.value, size: 20 })
  listings.value.push(...data.data.content)
  hasMore.value = !data.data.last; page.value++; loadingMore.value = false
}

const debounceSearch = useDebounceFn(async () => {
  loading.value = true
  try {
    const { data } = query.value.trim()
      ? await searchListings(query.value, { size: 20 })
      : await getListings({ page: 0, size: 20 })
    listings.value = data.data.content; hasMore.value = !data.data.last
  } finally { loading.value = false }
}, 350)

const openPurchase = (l) => { purchasingListing.value = l; showPurchase.value = true; purchaseMsg.value = '' }

async function confirmPurchase() {
  purchasing.value = true
  try {
    await purchase(purchasingListing.value.id, { buyerMessage: purchaseMsg.value })
    toast.success('Purchase successful!')
    showPurchase.value = false; await fetchTab()
  } catch (e) {
    toast.error(e.response?.data?.message || 'Purchase failed')
  } finally { purchasing.value = false }
}

async function cancel(l) {
  if (!confirm('Cancel this listing?')) return
  await cancelListing(l.id)
  myListings.value = myListings.value.filter(x => x.id !== l.id)
  toast.success('Listing cancelled')
}

async function submitCreate() {
  if (!createForm.value.userGameId || !createForm.value.title || !createForm.value.price) return
  creating.value = true
  try {
    await createListing(createForm.value)
    toast.success('Listing created!')
    showCreate.value = false
    createForm.value = { userGameId: null, title: '', price: null, condition: 'GOOD', description: '' }
    tab.value = 'mine'; await fetchTab()
  } catch (e) {
    toast.error(e.response?.data?.message || 'Failed to create listing')
  } finally { creating.value = false }
}

const truncate = (s, n) => s?.length > n ? s.slice(0, n) + '...' : s
const formatDate = d => d ? new Date(d).toLocaleDateString() : ''
const statusClass = s => ({ ACTIVE:'badge-accent', SOLD:'badge-muted', CANCELLED:'badge-danger', PENDING_TRANSFER:'badge-gold' }[s] || 'badge-muted')
</script>

<style scoped>
.marketplace-view { display: flex; flex-direction: column; gap: 20px; }

.market-tabs { display: flex; align-items: center; gap: 4px; border-bottom: 1px solid var(--border-dim); }
.tab-btn {
  background: none; border: none; font-family: var(--font-display); font-size: 0.82rem;
  font-weight: 700; letter-spacing: 0.08em; text-transform: uppercase;
  color: var(--text-muted); padding: 10px 16px; cursor: pointer;
  border-bottom: 2px solid transparent; transition: all var(--transition);
}
.tab-btn:hover { color: var(--text-bright); }
.tab-btn.active { color: var(--accent); border-bottom-color: var(--accent); }
.tab-spacer { flex: 1; }
.market-toolbar { display: flex; gap: 12px; }

.listings-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 14px; }
.listing-card { padding: 14px; display: flex; flex-direction: column; gap: 10px; }

.listing-cover {
  height: 140px; border-radius: var(--radius-sm); overflow: hidden;
  background: var(--bg-raised); border: 1px solid var(--border-dim);
  display: flex; align-items: center; justify-content: center;
}
.listing-cover-img { width: 100%; height: 100%; object-fit: cover; display: block; }
.listing-cover-icon { font-size: 2.5rem; color: var(--border-subtle); }

.listing-game { font-size: 0.72rem; color: var(--accent); text-decoration: none; font-family: var(--font-display); font-weight: 600; }
.listing-title { font-family: var(--font-display); font-weight: 700; color: var(--text-bright); font-size: 0.92rem; }
.listing-meta { display: flex; gap: 5px; }
.listing-desc { font-size: 0.78rem; line-height: 1.5; }
.listing-footer { display: flex; align-items: center; justify-content: space-between; padding-top: 8px; border-top: 1px solid var(--border-dim); }
.listing-price { font-family: var(--font-mono); font-size: 1.2rem; font-weight: 700; color: var(--text-bright); }

.transaction-list { display: flex; flex-direction: column; gap: 10px; }
.tx-card { display: flex; align-items: center; gap: 14px; padding: 14px 18px; }
.tx-cover { width: 48px; height: 64px; border-radius: var(--radius-sm); overflow: hidden; background: var(--bg-raised); flex-shrink: 0; display: flex; align-items: center; justify-content: center; }
.tx-cover-img { width: 100%; height: 100%; object-fit: cover; }
.tx-cover-icon { font-size: 1.4rem; color: var(--border-subtle); }
.tx-info { flex: 1; }
.tx-title { font-family: var(--font-display); font-weight: 700; color: var(--text-bright); font-size: 0.9rem; }
.tx-parties { font-size: 0.82rem; }
.tx-amount { text-align: right; flex-shrink: 0; }

.purchase-preview { display: flex; gap: 16px; align-items: flex-start; }
.purchase-cover { width: 80px; height: 110px; border-radius: var(--radius-sm); overflow: hidden; background: var(--bg-raised); flex-shrink: 0; }
.purchase-cover-img { width: 100%; height: 100%; object-fit: cover; }
.price-big { font-family: var(--font-mono); font-size: 2rem; font-weight: 700; color: var(--text-bright); }

/* Game picker in create modal */
.game-picker { display: flex; gap: 8px; flex-wrap: wrap; max-height: 200px; overflow-y: auto; padding: 4px 0; }
.game-picker-item {
  display: flex; flex-direction: column; align-items: center; gap: 4px;
  width: 72px; cursor: pointer; padding: 6px;
  border: 2px solid transparent; border-radius: var(--radius);
  transition: all var(--transition);
}
.game-picker-item:hover  { border-color: var(--border-subtle); background: var(--bg-hover); }
.game-picker-item.selected { border-color: var(--accent); background: var(--accent-dim); }
.game-picker-cover { width: 52px; height: 70px; border-radius: 4px; overflow: hidden; background: var(--bg-raised); display: flex; align-items: center; justify-content: center; }
.game-picker-img { width: 100%; height: 100%; object-fit: cover; }
.game-picker-icon { font-size: 1.4rem; color: var(--border-subtle); }
.game-picker-title { font-size: 0.65rem; text-align: center; color: var(--text-muted); line-height: 1.3; word-break: break-word; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
</style>
