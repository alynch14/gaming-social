<template>
  <Teleport to="body">
    <div class="toast-container">
      <TransitionGroup name="toast">
        <div
          v-for="t in store.toasts"
          :key="t.id"
          class="toast"
          :class="`toast-${t.type}`"
          @click="store.remove(t.id)"
        >
          <span class="toast-icon">{{ icons[t.type] }}</span>
          <span class="toast-msg">{{ t.message }}</span>
        </div>
      </TransitionGroup>
    </div>
  </Teleport>
</template>

<script setup>
import { useToastStore } from '@/stores/toast'
const store = useToastStore()
const icons = { success: '✓', error: '✕', info: '◉' }
</script>

<style scoped>
.toast-container {
  position: fixed;
  bottom: 24px;
  right: 24px;
  z-index: 9999;
  display: flex;
  flex-direction: column;
  gap: 8px;
  pointer-events: none;
}
.toast {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 18px;
  border-radius: var(--radius);
  font-family: var(--font-display);
  font-size: 0.9rem;
  font-weight: 600;
  letter-spacing: 0.04em;
  pointer-events: all;
  cursor: pointer;
  min-width: 240px;
  border: 1px solid;
  backdrop-filter: blur(12px);
}
.toast-success {
  background: rgba(0,232,120,0.12);
  border-color: rgba(0,232,120,0.3);
  color: var(--success);
}
.toast-error {
  background: rgba(255,61,90,0.12);
  border-color: rgba(255,61,90,0.3);
  color: var(--danger);
}
.toast-info {
  background: var(--accent-dim);
  border-color: rgba(0,212,255,0.3);
  color: var(--accent);
}
.toast-icon { font-size: 1rem; flex-shrink: 0; }
.toast-msg  { flex: 1; color: var(--text-bright); }

.toast-enter-active { transition: all 300ms cubic-bezier(0.34,1.56,0.64,1); }
.toast-leave-active { transition: all 200ms ease-in; }
.toast-enter-from   { opacity: 0; transform: translateX(60px); }
.toast-leave-to     { opacity: 0; transform: translateX(60px); }
.toast-move         { transition: transform 300ms ease; }
</style>
