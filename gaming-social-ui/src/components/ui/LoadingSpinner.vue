<template>
  <div class="spinner-wrap" :style="{ minHeight: size === 'page' ? '200px' : undefined }">
    <div class="spinner" :class="`spinner-${size}`"></div>
    <span v-if="label" class="spinner-label">{{ label }}</span>
  </div>
</template>

<script setup>
defineProps({ size: { default: 'md' }, label: String })
</script>

<style scoped>
.spinner-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  width: 100%;
}
.spinner {
  border-radius: 50%;
  border: 2px solid var(--border-dim);
  border-top-color: var(--accent);
  animation: spin 600ms linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
.spinner-sm { width: 18px; height: 18px; }
.spinner-md { width: 32px; height: 32px; border-width: 3px; }
.spinner-lg { width: 48px; height: 48px; border-width: 3px; }
.spinner-page { width: 48px; height: 48px; border-width: 3px; }
.spinner-label {
  font-family: var(--font-display);
  font-size: 0.8rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--text-muted);
}
</style>
