import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  { path: '/login',    name: 'Login',    component: () => import('@/views/LoginView.vue'),    meta: { guest: true } },
  { path: '/register', name: 'Register', component: () => import('@/views/RegisterView.vue'), meta: { guest: true } },
  {
    path: '/',
    component: () => import('@/components/layout/AppLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '',                    name: 'Home',          component: () => import('@/views/HomeView.vue') },
      { path: 'profile/:id',         name: 'Profile',       component: () => import('@/views/ProfileView.vue') },
      { path: 'games',               name: 'Games',         component: () => import('@/views/GamesView.vue') },
      { path: 'games/submit',        name: 'GameSubmit',    component: () => import('@/views/GameSubmitView.vue') },
      { path: 'games/my-submissions',name: 'MySubmissions', component: () => import('@/views/MySubmissionsView.vue') },
      { path: 'games/:id',           name: 'GameDetail',    component: () => import('@/views/GameDetailView.vue') },
      { path: 'library',             name: 'Library',       component: () => import('@/views/LibraryView.vue') },
      { path: 'friends',             name: 'Friends',       component: () => import('@/views/FriendsView.vue') },
      { path: 'messages',            name: 'Messages',      component: () => import('@/views/MessagesView.vue') },
      { path: 'messages/:id',        name: 'Conversation',  component: () => import('@/views/MessagesView.vue') },
      { path: 'achievements',        name: 'Achievements',  component: () => import('@/views/AchievementsView.vue') },
      { path: 'leaderboard',         name: 'Leaderboard',   component: () => import('@/views/LeaderboardView.vue') },
      { path: 'marketplace',         name: 'Marketplace',   component: () => import('@/views/MarketplaceView.vue') },
      { path: 'search',              name: 'Search',        component: () => import('@/views/SearchView.vue') },
      { path: 'notifications',       name: 'Notifications', component: () => import('@/views/NotificationsView.vue') },
      {
        path: 'admin',
        name: 'Admin',
        component: () => import('@/views/AdminDashboardView.vue'),
        meta: { requiresAdmin: true },
      },
    ],
  },
  { path: '/:pathMatch(.*)*', redirect: '/' },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach((to) => {
  try {
    const auth = useAuthStore()
    if (to.meta.requiresAuth && !auth.isLoggedIn) return { name: 'Login' }
    if (to.meta.guest && auth.isLoggedIn) return { name: 'Home' }
    if (to.meta.requiresAdmin && auth.currentUser?.role !== 'ADMIN') return { name: 'Home' }
  } catch {
    if (to.meta.requiresAuth) return { name: 'Login' }
  }
})

export default router
