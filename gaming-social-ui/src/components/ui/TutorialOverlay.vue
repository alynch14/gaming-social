<template>
  <Teleport to="body">
    <Transition name="tutorial-fade">
      <div v-if="tutorial.isActive" class="tutorial-root">

        <!-- ── Spotlight mode (targeted element) ── -->
        <template v-if="hasTarget && targetRect">
          <!-- SVG mask layer punches a hole over the target -->
          <svg class="tutorial-mask" :viewBox="`0 0 ${vw} ${vh}`" preserveAspectRatio="none">
            <defs>
              <mask id="spotlight-mask">
                <rect width="100%" height="100%" fill="white" />
                <rect
                  :x="targetRect.x - PADDING"
                  :y="targetRect.y - PADDING"
                  :width="targetRect.width + PADDING * 2"
                  :height="targetRect.height + PADDING * 2"
                  :rx="8"
                  fill="black"
                />
              </mask>
            </defs>
            <rect width="100%" height="100%" fill="rgba(5,6,8,0.82)" mask="url(#spotlight-mask)" />
            <!-- Glowing border around target -->
            <rect
              :x="targetRect.x - PADDING"
              :y="targetRect.y - PADDING"
              :width="targetRect.width + PADDING * 2"
              :height="targetRect.height + PADDING * 2"
              :rx="8"
              fill="none"
              stroke="var(--accent)"
              stroke-width="2"
              stroke-dasharray="6 3"
              opacity="0.8"
            />
          </svg>

          <!-- Tooltip bubble positioned next to the target -->
          <Transition name="modal-slide">
            <div
              v-if="!tutorial.isTransitioning"
              class="tutorial-tooltip"
              :style="tooltipStyle"
              :class="`tooltip-${step.position}`"
            >
              <div class="tooltip-arrow" :class="`arrow-${step.position}`"></div>
              <div class="tooltip-icon">{{ step.icon }}</div>
              <div class="tooltip-step-counter">{{ tutorial.stepIndex + 1 }} / {{ tutorial.totalSteps }}</div>
              <h3 class="tooltip-title">{{ step.title }}</h3>
              <p class="tooltip-desc">{{ step.description }}</p>
              <div class="tooltip-progress">
                <div class="tooltip-progress-fill" :style="{ width: tutorial.progressPct + '%' }"></div>
              </div>
              <div class="tooltip-actions">
                <button class="tut-skip-btn" @click="tutorial.skip()">Skip tour</button>
                <div class="tut-nav">
                  <button v-if="tutorial.stepIndex > 0" class="btn btn-ghost btn-sm" @click="prev">← Back</button>
                  <button class="btn btn-primary btn-sm" @click="next">
                    {{ tutorial.isLastStep ? 'Finish ✓' : 'Next →' }}
                  </button>
                </div>
              </div>
            </div>
          </Transition>
        </template>

        <!-- ── Corner mode (route-based steps — page stays visible) ── -->
        <template v-else-if="isCornerMode">
          <!-- Subtle dark vignette at bottom — does NOT cover the page -->
          <div class="tutorial-corner-vignette"></div>

          <Transition name="corner-slide">
            <div
              v-if="!tutorial.isTransitioning"
              class="tutorial-corner-panel"
            >
              <div class="modal-grid-bg"></div>

              <div class="corner-header">
                <div class="corner-icon-wrap">
                  <span class="corner-icon">{{ step.icon }}</span>
                </div>
                <div class="corner-meta">
                  <div class="modal-counter">Step {{ tutorial.stepIndex + 1 }} of {{ tutorial.totalSteps }}</div>
                  <div class="modal-step-indicator">
                    <div
                      v-for="(_, i) in tutorial.totalSteps"
                      :key="i"
                      class="step-dot"
                      :class="{
                        active:    i === tutorial.stepIndex,
                        completed: i < tutorial.stepIndex
                      }"
                      @click="jumpTo(i)"
                    ></div>
                  </div>
                </div>
              </div>

              <h2 class="modal-title corner-title">{{ step.title }}</h2>
              <p class="modal-desc corner-desc">{{ step.description }}</p>

              <div class="modal-progress">
                <div class="modal-progress-fill" :style="{ width: tutorial.progressPct + '%' }"></div>
              </div>

              <div class="modal-actions">
                <button class="tut-skip-btn" @click="tutorial.skip()">Skip tour</button>
                <div class="tut-nav">
                  <button v-if="tutorial.stepIndex > 0" class="btn btn-ghost btn-sm" @click="prev">← Back</button>
                  <button class="btn btn-primary btn-sm" @click="next">
                    {{ tutorial.isLastStep ? '🎉 Start Playing' : 'Next →' }}
                  </button>
                </div>
              </div>
            </div>
          </Transition>
        </template>

        <!-- ── Center modal mode (welcome / done steps) ── -->
        <template v-else>
          <div class="tutorial-backdrop" @click.self="tutorial.skip()"></div>

          <Transition name="modal-slide">
            <div
              v-if="!tutorial.isTransitioning"
              class="tutorial-modal"
              :class="{ 'is-welcome': step.id === 'welcome', 'is-done': step.id === 'done' }"
            >
              <!-- Decorative grid background inside card -->
              <div class="modal-grid-bg"></div>

              <div class="modal-step-indicator">
                <div
                  v-for="(_, i) in tutorial.totalSteps"
                  :key="i"
                  class="step-dot"
                  :class="{
                    active:    i === tutorial.stepIndex,
                    completed: i < tutorial.stepIndex
                  }"
                  @click="jumpTo(i)"
                ></div>
              </div>

              <div class="modal-icon-wrap">
                <span class="modal-icon">{{ step.icon }}</span>
                <div class="modal-icon-ring"></div>
              </div>

              <div class="modal-counter">Step {{ tutorial.stepIndex + 1 }} of {{ tutorial.totalSteps }}</div>
              <h2 class="modal-title">{{ step.title }}</h2>
              <p class="modal-desc">{{ step.description }}</p>

              <div class="modal-progress">
                <div class="modal-progress-fill" :style="{ width: tutorial.progressPct + '%' }"></div>
              </div>

              <div class="modal-actions">
                <button class="tut-skip-btn" @click="tutorial.skip()">
                  {{ step.id === 'done' ? '' : 'Skip tour' }}
                </button>
                <div class="tut-nav">
                  <button v-if="tutorial.stepIndex > 0" class="btn btn-ghost" @click="prev">← Back</button>
                  <button class="btn btn-primary btn-lg" @click="next">
                    {{ tutorial.isLastStep ? '🎉 Start Playing' : 'Next →' }}
                  </button>
                </div>
              </div>
            </div>
          </Transition>
        </template>

      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { computed, watch, ref, nextTick, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTutorialStore } from '@/stores/tutorial'

const tutorial = useTutorialStore()
const router   = useRouter()

const PADDING  = 12   // px padding around the spotlight hole
const vw       = ref(window.innerWidth)
const vh       = ref(window.innerHeight)
const targetRect = ref(null)

const step = computed(() => tutorial.currentStep)

const hasTarget = computed(() =>
  !!step.value?.target && !!targetRect.value
)

// Corner mode: route-specific steps with no target element
const isCornerMode = computed(() =>
  step.value?.position === 'corner'
)

// ── Update viewport size on resize ──────────────────────────────
function onResize() { vw.value = window.innerWidth; vh.value = window.innerHeight; measureTarget() }
onMounted(() => window.addEventListener('resize', onResize))
onUnmounted(() => window.removeEventListener('resize', onResize))

// ── Navigate and measure target whenever the step changes ────────
watch(() => tutorial.stepIndex, () => handleStepChange(), { immediate: true })
watch(() => tutorial.isActive,  (active) => { if (active) handleStepChange() })

async function handleStepChange() {
  if (!tutorial.isActive) return
  const s = step.value
  if (!s) return

  const needsNavigation = s.route && router.currentRoute.value.path !== s.route

  // Step 1: animate the current modal/panel OUT before navigating
  if (needsNavigation) {
    tutorial.setTransitioning(true)
    // Allow the exit CSS transition to complete (corner-slide / modal-slide leave = 200ms)
    await new Promise(r => setTimeout(r, 220))
  }

  // Step 2: navigate to the step's route
  if (needsNavigation) {
    await router.push(s.route)
  }

  // Step 3: wait for the new page's DOM to render
  await nextTick()
  await new Promise(r => setTimeout(r, 300))   // allow route transition to finish
  measureTarget()

  // Step 4: reveal the modal/panel for the new step
  if (needsNavigation) {
    tutorial.setTransitioning(false)
  }
}

function measureTarget() {
  const s = step.value
  if (!s?.target) { targetRect.value = null; return }

  const el = document.querySelector(s.target)
  if (!el) { targetRect.value = null; return }

  // Scroll element into view if needed
  el.scrollIntoView({ behavior: 'smooth', block: 'center' })

  setTimeout(() => {
    const rect = el.getBoundingClientRect()
    targetRect.value = {
      x: rect.left,
      y: rect.top,
      width: rect.width,
      height: rect.height,
    }
    vw.value = window.innerWidth
    vh.value = window.innerHeight
  }, 200)
}

// ── Position tooltip relative to the highlighted element ─────────
const tooltipStyle = computed(() => {
  if (!targetRect.value) return {}
  const { x, y, width, height } = targetRect.value
  const TOOLTIP_W = 320
  const TOOLTIP_OFFSET = 20

  if (step.value?.position === 'right') {
    let left = x + width + PADDING + TOOLTIP_OFFSET
    // If would overflow right edge, flip to left
    if (left + TOOLTIP_W > vw.value - 16) left = x - PADDING - TOOLTIP_W - TOOLTIP_OFFSET
    const top = Math.max(16, Math.min(y - 20, vh.value - 320))
    return { position: 'fixed', left: left + 'px', top: top + 'px', width: TOOLTIP_W + 'px' }
  }

  if (step.value?.position === 'bottom') {
    let left = x + width / 2 - TOOLTIP_W / 2
    left = Math.max(16, Math.min(left, vw.value - TOOLTIP_W - 16))
    const top = y + height + PADDING + TOOLTIP_OFFSET
    return { position: 'fixed', left: left + 'px', top: top + 'px', width: TOOLTIP_W + 'px' }
  }

  if (step.value?.position === 'top') {
    let left = x + width / 2 - TOOLTIP_W / 2
    left = Math.max(16, Math.min(left, vw.value - TOOLTIP_W - 16))
    const top = y - height - PADDING - TOOLTIP_OFFSET - 180
    return { position: 'fixed', left: left + 'px', top: top + 'px', width: TOOLTIP_W + 'px' }
  }

  // left
  const right = vw.value - (x - PADDING - TOOLTIP_OFFSET)
  const top = Math.max(16, y - 20)
  return { position: 'fixed', right: right + 'px', top: top + 'px', width: TOOLTIP_W + 'px' }
})

// ── Navigation ───────────────────────────────────────────────────
async function next() {
  tutorial.next()
}

async function prev() {
  tutorial.prev()
}

function jumpTo(i) {
  if (i <= tutorial.stepIndex) {
    tutorial.stepIndex = i
    handleStepChange()
  }
}
</script>

<style scoped>
/* ── Root overlay ───────────────────────────────────────────── */
.tutorial-root {
  position: fixed;
  inset: 0;
  z-index: 8000;
  pointer-events: none;
}

/* ── SVG spotlight mask (covers the page except the target) ──── */
.tutorial-mask {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  pointer-events: all;
}

/* ── Backdrop for center-modal steps ──────────────────────────── */
.tutorial-backdrop {
  position: absolute;
  inset: 0;
  background: rgba(5, 6, 8, 0.85);
  backdrop-filter: blur(4px);
  pointer-events: all;
}

/* ── Subtle vignette for corner mode — page stays visible ──────── */
.tutorial-corner-vignette {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 220px;
  background: linear-gradient(to top, rgba(5, 6, 8, 0.55) 0%, transparent 100%);
  pointer-events: none;
}

/* ── Corner panel — bottom-right, compact ──────────────────────── */
.tutorial-corner-panel {
  position: fixed;
  bottom: 24px;
  right: 24px;
  width: min(380px, calc(100vw - 48px));
  background: var(--bg-surface);
  border: 1px solid var(--accent);
  border-radius: var(--radius-lg);
  padding: 18px 20px 16px;
  pointer-events: all;
  overflow: hidden;
  box-shadow:
    0 20px 60px rgba(0, 0, 0, 0.6),
    0 0 0 1px var(--accent-dim),
    0 0 40px rgba(0, 212, 255, 0.08);
  z-index: 8001;
}

.corner-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
  position: relative;
  z-index: 1;
}

.corner-icon-wrap {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 212, 255, 0.08);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 50%;
  flex-shrink: 0;
}

.corner-icon {
  font-size: 1.3rem;
  color: var(--accent);
  text-shadow: 0 0 12px var(--accent-glow);
  line-height: 1;
}

.corner-meta {
  flex: 1;
  min-width: 0;
}

.corner-title {
  font-size: 1.05rem !important;
  text-align: left !important;
  margin-bottom: 6px !important;
}

.corner-desc {
  font-size: 0.84rem !important;
  text-align: left !important;
  margin-bottom: 14px !important;
  -webkit-line-clamp: 3;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* ── Centered modal card ──────────────────────────────────────── */
.tutorial-modal {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: min(520px, calc(100vw - 32px));
  background: var(--bg-surface);
  border: 1px solid var(--border-subtle);
  border-radius: 16px;
  padding: 36px 40px 28px;
  pointer-events: all;
  box-shadow:
    0 40px 80px rgba(0, 0, 0, 0.7),
    0 0 0 1px rgba(0, 212, 255, 0.08),
    0 0 60px rgba(0, 212, 255, 0.05);
  overflow: hidden;
}

/* Subtle animated grid inside the card */
.modal-grid-bg {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(0, 212, 255, 0.025) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 212, 255, 0.025) 1px, transparent 1px);
  background-size: 32px 32px;
  pointer-events: none;
}

.is-welcome { border-color: rgba(0, 212, 255, 0.25); }
.is-done    { border-color: rgba(0, 232, 120, 0.25); }
.is-done .modal-icon { text-shadow: 0 0 30px rgba(0, 232, 120, 0.6); }
.is-done .modal-icon-ring { border-color: var(--success); box-shadow: 0 0 20px rgba(0,232,120,0.3); }

/* Step dots progress indicator */
.modal-step-indicator {
  display: flex;
  gap: 5px;
  margin-bottom: 20px;
  justify-content: center;
  position: relative;
  z-index: 1;
  flex-wrap: wrap;
}
.step-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--border-subtle);
  cursor: pointer;
  transition: all 200ms ease;
}
.step-dot.completed { background: rgba(0, 212, 255, 0.4); cursor: pointer; }
.step-dot.active    { background: var(--accent); width: 20px; border-radius: 3px; box-shadow: 0 0 8px var(--accent-glow); }

/* Large decorative icon */
.modal-icon-wrap {
  position: relative;
  width: 72px;
  height: 72px;
  margin: 0 auto 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1;
}
.modal-icon {
  font-size: 2.4rem;
  color: var(--accent);
  text-shadow: 0 0 24px var(--accent-glow);
  position: relative;
  z-index: 1;
  line-height: 1;
}
.modal-icon-ring {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  border: 2px solid rgba(0, 212, 255, 0.25);
  box-shadow: 0 0 20px rgba(0, 212, 255, 0.15);
  animation: ring-pulse 2.5s ease-in-out infinite;
}
@keyframes ring-pulse {
  0%, 100% { opacity: 0.5; transform: scale(1); }
  50%       { opacity: 1;   transform: scale(1.08); }
}

.modal-counter {
  text-align: center;
  font-family: var(--font-mono);
  font-size: 0.72rem;
  color: var(--text-dim);
  margin-bottom: 4px;
  letter-spacing: 0.08em;
  position: relative;
  z-index: 1;
}
.modal-title {
  font-size: 1.5rem;
  text-align: center;
  margin-bottom: 12px;
  letter-spacing: 0.02em;
  position: relative;
  z-index: 1;
}
.modal-desc {
  text-align: center;
  font-size: 0.95rem;
  line-height: 1.7;
  color: var(--text-primary);
  margin-bottom: 24px;
  position: relative;
  z-index: 1;
}

/* Progress bar */
.modal-progress {
  height: 3px;
  background: var(--bg-raised);
  border-radius: 2px;
  overflow: hidden;
  margin-bottom: 16px;
  position: relative;
  z-index: 1;
}
.modal-progress-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--accent), var(--accent-hover));
  border-radius: 2px;
  box-shadow: 0 0 8px var(--accent-glow);
  transition: width 400ms cubic-bezier(0.4, 0, 0.2, 1);
}

.modal-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  position: relative;
  z-index: 1;
}

/* ── Tooltip (spotlight mode) ─────────────────────────────────── */
.tutorial-tooltip {
  background: var(--bg-surface);
  border: 1px solid var(--accent);
  border-radius: var(--radius-lg);
  padding: 18px 20px;
  pointer-events: all;
  box-shadow:
    0 20px 40px rgba(0, 0, 0, 0.6),
    0 0 0 1px var(--accent-dim),
    0 0 30px rgba(0, 212, 255, 0.12);
  z-index: 8001;
}

/* Tooltip arrow */
.tooltip-arrow {
  position: absolute;
  width: 10px;
  height: 10px;
  background: var(--bg-surface);
  border: 1px solid var(--accent);
  transform: rotate(45deg);
}
.arrow-right { left: -6px; top: 24px; border-right: none; border-bottom: none; }
.arrow-left  { right: -6px; top: 24px; border-left: none; border-top: none; }
.arrow-bottom {
  top: -6px;
  left: 50%;
  transform: translateX(-50%) rotate(45deg);
  border-right: none;
  border-bottom: none;
}
.arrow-top {
  bottom: -6px;
  left: 50%;
  transform: translateX(-50%) rotate(45deg);
  border-left: none;
  border-top: none;
}

.tooltip-icon {
  font-size: 1.4rem;
  color: var(--accent);
  text-shadow: 0 0 12px var(--accent-glow);
  margin-bottom: 4px;
}
.tooltip-step-counter {
  font-family: var(--font-mono);
  font-size: 0.68rem;
  color: var(--text-dim);
  margin-bottom: 4px;
}
.tooltip-title {
  font-size: 1rem;
  margin-bottom: 8px;
  letter-spacing: 0.02em;
}
.tooltip-desc {
  font-size: 0.84rem;
  line-height: 1.65;
  color: var(--text-primary);
  margin-bottom: 14px;
}

/* Shared progress bar */
.tooltip-progress {
  height: 2px;
  background: var(--bg-raised);
  border-radius: 1px;
  overflow: hidden;
  margin-bottom: 14px;
}
.tooltip-progress-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--accent), var(--accent-hover));
  box-shadow: 0 0 6px var(--accent-glow);
  transition: width 400ms ease;
}

/* Shared actions row */
.tooltip-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

/* Skip/finish text button */
.tut-skip-btn {
  background: none;
  border: none;
  font-family: var(--font-display);
  font-size: 0.75rem;
  font-weight: 600;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  color: var(--text-dim);
  cursor: pointer;
  padding: 4px 0;
  transition: color var(--transition);
}
.tut-skip-btn:hover { color: var(--text-muted); }
.tut-skip-btn:empty { visibility: hidden; }

/* Nav group */
.tut-nav {
  display: flex;
  gap: 8px;
  align-items: center;
}

/* ── Enter / Leave transition for the overall root ─────────────── */
.tutorial-fade-enter-active { transition: opacity 300ms ease; }
.tutorial-fade-leave-active { transition: opacity 200ms ease; }
.tutorial-fade-enter-from   { opacity: 0; }
.tutorial-fade-leave-to     { opacity: 0; }

/* ── Center modal slide-in / slide-out ─────────────────────────── */
.modal-slide-enter-active {
  transition: opacity 280ms ease, transform 280ms cubic-bezier(0.34, 1.56, 0.64, 1);
}
.modal-slide-leave-active {
  transition: opacity 180ms ease, transform 180ms cubic-bezier(0.4, 0, 1, 1);
}
.tutorial-modal.modal-slide-enter-from,
.tutorial-tooltip.modal-slide-enter-from {
  opacity: 0;
  transform: translate(-50%, calc(-50% + 24px)) scale(0.94);
}
.tutorial-modal.modal-slide-leave-to,
.tutorial-tooltip.modal-slide-leave-to {
  opacity: 0;
  transform: translate(-50%, calc(-50% - 16px)) scale(0.96);
}
/* For tooltip the transform doesn't use translate(-50%…) so we override */
.tutorial-tooltip.modal-slide-enter-from { transform: translateY(16px) scale(0.94); }
.tutorial-tooltip.modal-slide-leave-to   { transform: translateY(-8px)  scale(0.96); }

/* ── Corner panel slide up / slide down ────────────────────────── */
.corner-slide-enter-active {
  transition: opacity 260ms ease, transform 260ms cubic-bezier(0.34, 1.4, 0.64, 1);
}
.corner-slide-leave-active {
  transition: opacity 180ms ease, transform 180ms cubic-bezier(0.4, 0, 1, 1);
}
.corner-slide-enter-from {
  opacity: 0;
  transform: translateY(32px) scale(0.96);
}
.corner-slide-leave-to {
  opacity: 0;
  transform: translateY(24px) scale(0.97);
}
</style>
