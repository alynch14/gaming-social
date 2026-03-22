<template>
  <Teleport to="body">
    <Transition name="tutorial-fade">
      <div v-if="tutorial.isActive" class="tutorial-root">
        <!-- Backdrop -->
        <div class="tutorial-backdrop" @click.self="tutorial.skip()"></div>

        <!-- Spotlight ring around target element (if any) -->
        <Transition name="spotlight">
          <div
            v-if="spotlightStyle"
            class="tutorial-spotlight"
            :style="spotlightStyle"
          ></div>
        </Transition>

        <!-- Panel -->
        <Transition name="panel-pop" mode="out-in">
          <div
            :key="tutorial.stepIndex"
            class="tutorial-panel"
            :class="`pos-${tutorial.currentStep.position}`"
            :style="panelStyle"
          >
            <!-- Progress bar -->
            <div class="tut-progress-track">
              <div class="tut-progress-fill" :style="{ width: tutorial.progressPct + '%' }"></div>
            </div>

            <!-- Step counter -->
            <div class="tut-meta">
              <span class="tut-step-icon">{{ tutorial.currentStep.icon }}</span>
              <span class="tut-step-count">{{ tutorial.stepIndex + 1 }} / {{ tutorial.totalSteps }}</span>
            </div>

            <!-- Content -->
            <h3 class="tut-title">{{ tutorial.currentStep.title }}</h3>
            <p class="tut-desc">{{ tutorial.currentStep.description }}</p>

            <!-- Dot indicators -->
            <div class="tut-dots">
              <button
                v-for="(_, i) in TUTORIAL_STEPS"
                :key="i"
                class="tut-dot"
                :class="{ active: i === tutorial.stepIndex, past: i < tutorial.stepIndex }"
                @click="tutorial.stepIndex = i"
                :aria-label="`Go to step ${i+1}`"
              ></button>
            </div>

            <!-- Actions -->
            <div class="tut-actions">
              <button class="btn btn-ghost btn-sm" @click="tutorial.skip()">
                Skip tour
              </button>
              <div class="tut-nav">
                <button
                  v-if="tutorial.stepIndex > 0"
                  class="btn btn-ghost btn-sm"
                  @click="handlePrev"
                >← Back</button>
                <button
                  class="btn btn-primary btn-sm"
                  @click="handleNext"
                >
                  {{ tutorial.isLastStep ? '✓ Finish' : 'Next →' }}
                </button>
              </div>
            </div>
          </div>
        </Transition>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { computed, watch, ref, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useTutorialStore, TUTORIAL_STEPS } from '@/stores/tutorial'

const tutorial = useTutorialStore()
const router   = useRouter()

const targetRect = ref(null)

// Whenever step changes, navigate to the step's route and find the target element
watch(() => tutorial.stepIndex, async (idx) => {
  const step = TUTORIAL_STEPS[idx]
  if (step.route && router.currentRoute.value.path !== step.route) {
    await router.push(step.route)
  }
  await nextTick()
  await new Promise(r => setTimeout(r, 320)) // wait for page transition
  updateTarget(step.target)
}, { immediate: true })

function updateTarget(selector) {
  if (!selector) { targetRect.value = null; return }
  const el = document.querySelector(selector)
  if (el) {
    const r = el.getBoundingClientRect()
    targetRect.value = { top: r.top, left: r.left, width: r.width, height: r.height }
  } else {
    targetRect.value = null
  }
}

const PANEL_W = 380
const PANEL_H = 300
const PAD     = 20

const panelStyle = computed(() => {
  const pos = tutorial.currentStep.position
  if (pos === 'center' || !targetRect.value) {
    return {
      position: 'fixed',
      top:  '50%',
      left: '50%',
      transform: 'translate(-50%, -50%)',
    }
  }
  const r = targetRect.value
  const vw = window.innerWidth
  const vh = window.innerHeight

  if (pos === 'bottom') {
    const left = Math.min(Math.max(r.left, PAD), vw - PANEL_W - PAD)
    const top  = Math.min(r.bottom + 12, vh - PANEL_H - PAD)
    return { position: 'fixed', top: top + 'px', left: left + 'px' }
  }
  if (pos === 'right') {
    const left = Math.min(r.right + 16, vw - PANEL_W - PAD)
    const top  = Math.min(r.top, vh - PANEL_H - PAD)
    return { position: 'fixed', top: top + 'px', left: left + 'px' }
  }
  return { position: 'fixed', top: '50%', left: '50%', transform: 'translate(-50%,-50%)' }
})

const spotlightStyle = computed(() => {
  if (!targetRect.value) return null
  const { top, left, width, height } = targetRect.value
  const PAD = 8
  return {
    position: 'fixed',
    top:    (top  - PAD) + 'px',
    left:   (left - PAD) + 'px',
    width:  (width  + PAD * 2) + 'px',
    height: (height + PAD * 2) + 'px',
  }
})

async function handleNext() {
  tutorial.next()
}

async function handlePrev() {
  tutorial.prev()
}
</script>

<style scoped>
.tutorial-root {
  position: fixed;
  inset: 0;
  z-index: 8000;
  pointer-events: none;
}

.tutorial-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(5, 6, 8, 0.78);
  backdrop-filter: blur(2px);
  pointer-events: all;
  cursor: default;
}

.tutorial-spotlight {
  border-radius: var(--radius);
  box-shadow:
    0 0 0 3px var(--accent),
    0 0 0 6px var(--accent-dim),
    0 0 40px var(--accent-glow);
  pointer-events: none;
  transition: all 300ms cubic-bezier(0.4, 0, 0.2, 1);
  z-index: 8001;
}

.tutorial-panel {
  background: var(--bg-surface);
  border: 1px solid var(--accent);
  border-radius: var(--radius-lg);
  padding: 0;
  width: 380px;
  box-shadow:
    0 32px 80px rgba(0,0,0,0.7),
    0 0 0 1px var(--accent-dim),
    0 0 60px var(--accent-glow);
  pointer-events: all;
  overflow: hidden;
  z-index: 8002;
}

/* Progress bar */
.tut-progress-track {
  height: 3px;
  background: var(--bg-raised);
}
.tut-progress-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--accent), var(--accent-hover));
  transition: width 300ms ease;
  box-shadow: 0 0 8px var(--accent-glow);
}

.tut-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px 0;
}
.tut-step-icon {
  font-size: 1.4rem;
  color: var(--accent);
  text-shadow: 0 0 12px var(--accent-glow);
}
.tut-step-count {
  font-family: var(--font-mono);
  font-size: 0.72rem;
  color: var(--text-dim);
  letter-spacing: 0.1em;
}

.tut-title {
  font-family: var(--font-display);
  font-size: 1.2rem;
  font-weight: 700;
  color: var(--text-bright);
  padding: 8px 20px 0;
  letter-spacing: 0.02em;
}

.tut-desc {
  font-size: 0.9rem;
  color: var(--text-primary);
  line-height: 1.6;
  padding: 8px 20px 0;
}

.tut-dots {
  display: flex;
  gap: 5px;
  padding: 14px 20px 0;
  flex-wrap: wrap;
}
.tut-dot {
  width: 7px; height: 7px;
  border-radius: 50%;
  background: var(--bg-raised);
  border: 1px solid var(--border-subtle);
  cursor: pointer;
  padding: 0;
  transition: all var(--transition);
}
.tut-dot.past   { background: var(--accent-dim); border-color: var(--accent); }
.tut-dot.active {
  background: var(--accent);
  border-color: var(--accent);
  box-shadow: 0 0 6px var(--accent-glow);
  transform: scale(1.3);
}

.tut-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px 16px;
  border-top: 1px solid var(--border-dim);
  margin-top: 14px;
}
.tut-nav { display: flex; gap: 8px; }

/* Transitions */
.tutorial-fade-enter-active,
.tutorial-fade-leave-active { transition: opacity 250ms; }
.tutorial-fade-enter-from,
.tutorial-fade-leave-to { opacity: 0; }

.panel-pop-enter-active { transition: all 280ms cubic-bezier(0.34, 1.56, 0.64, 1); }
.panel-pop-leave-active { transition: all 160ms ease-in; }
.panel-pop-enter-from   { opacity: 0; transform: scale(0.92) translateY(8px); }
.panel-pop-leave-to     { opacity: 0; transform: scale(0.96) translateY(-4px); }

.spotlight-enter-active,
.spotlight-leave-active { transition: all 250ms ease; }
.spotlight-enter-from,
.spotlight-leave-to { opacity: 0; transform: scale(0.97); }
</style>
