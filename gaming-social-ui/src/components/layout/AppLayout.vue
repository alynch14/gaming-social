<template>
  <div class="app-layout">
    <AppSidebar />
    <div class="main-content">
      <AppHeader />
      <main class="page-content">
        <RouterView v-slot="{ Component }">
          <Transition name="page" mode="out-in">
            <component :is="Component" :key="$route.path" />
          </Transition>
        </RouterView>
      </main>
    </div>
  </div>

  <!-- Interactive tutorial overlay — shown for new users automatically,
       or whenever the user clicks "Restart Tutorial" in the sidebar -->
  <TutorialOverlay />
</template>

<script setup>
import { onMounted } from 'vue'
import { RouterView } from 'vue-router'
import AppSidebar       from './AppSidebar.vue'
import AppHeader        from './AppHeader.vue'
import TutorialOverlay  from '@/components/ui/TutorialOverlay.vue'
import { useNotificationStore } from '@/stores/notifications'
import { useAuthStore }         from '@/stores/auth'
import { useTutorialStore }     from '@/stores/tutorial'

const notifStore = useNotificationStore()
const authStore  = useAuthStore()
const tutorial   = useTutorialStore()

onMounted(() => {
  if (authStore.isLoggedIn) {
    notifStore.fetchUnreadCount()
    setInterval(() => notifStore.fetchUnreadCount(), 30000)

    // Auto-start the tutorial for first-time users (those who have never
    // completed or skipped it).  localStorage.getItem returns null if the
    // key was never set, which is the case on fresh registration.
    if (!tutorial.completed) {
      // Small delay so the feed finishes rendering before the overlay appears
      setTimeout(() => tutorial.start(0), 800)
    }
  }
})
</script>

<style scoped>
.app-layout {
  display: flex;
  min-height: 100vh;
  background: var(--bg-void);
}
.main-content {
  flex: 1;
  margin-left: var(--nav-width);
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  min-width: 0;
}
.page-content {
  flex: 1;
  padding: 28px 32px;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
}

@media (max-width: 768px) {
  .main-content { margin-left: 0; }
  .page-content { padding: 16px; }
}
</style>
