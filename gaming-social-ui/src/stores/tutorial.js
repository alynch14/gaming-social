import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const TUTORIAL_STEPS = [
  {
    id: 'welcome',
    title: 'Welcome to GuildNet! 🎮',
    description: 'Your gaming social hub. Let\'s take a quick tour of everything you can do here. You can skip at any time.',
    target: null,
    position: 'center',
    icon: '⬡',
  },
  {
    id: 'feed',
    title: 'Your Feed',
    description: 'This is your home feed — posts from players you follow. Share gaming moments, tag games you\'re playing, and react to your friends\' posts.',
    target: '.feed-col',
    position: 'right',
    icon: '◫',
    route: '/',
  },
  {
    id: 'create-post',
    title: 'Share a Moment',
    description: 'Use this box to create a post. You can tag a game, add an image, and share your latest gaming highlight with the community.',
    target: '.create-post',
    position: 'bottom',
    icon: '✎',
    route: '/',
  },
  {
    id: 'games',
    title: 'Game Catalog',
    description: 'Browse hundreds of games. Search by title, filter by genre or platform, and dive into any game\'s page to see reviews and community posts.',
    target: null,
    position: 'corner',
    icon: '◈',
    route: '/games',
  },
  {
    id: 'library',
    title: 'Your Game Library',
    description: 'Track every game you play. Mark games as Playing, Completed, Backlog, Wishlist and more. Rate them and log your hours.',
    target: null,
    position: 'corner',
    icon: '☰',
    route: '/library',
  },
  {
    id: 'achievements',
    title: 'Earn Achievements',
    description: 'Complete milestones to earn XP and unlock badges. The more you engage — post, review, complete games — the higher your level climbs.',
    target: null,
    position: 'corner',
    icon: '◆',
    route: '/achievements',
  },
  {
    id: 'leaderboard',
    title: 'Global Leaderboard',
    description: 'See how you stack up against every player on the platform. Rankings are based on total XP earned across all your activity.',
    target: null,
    position: 'corner',
    icon: '▲',
    route: '/leaderboard',
  },
  {
    id: 'marketplace',
    title: 'Marketplace',
    description: 'List games from your library to sell, or browse listings from other players. Buy and sell directly within the community.',
    target: null,
    position: 'corner',
    icon: '⟐',
    route: '/marketplace',
  },
  {
    id: 'friends',
    title: 'Friends & Social',
    description: 'Send friend requests, accept incoming ones, and build your gaming circle. You can also follow players without being mutual friends.',
    target: null,
    position: 'corner',
    icon: '⬡',
    route: '/friends',
  },
  {
    id: 'submit-game',
    title: 'Add Missing Games',
    description: 'Don\'t see a game in the catalog? Submit it! Your submission goes to our admins for review. Approved games get added for everyone.',
    target: null,
    position: 'corner',
    icon: '⊕',
    route: '/games/submit',
  },
  {
    id: 'done',
    title: 'You\'re All Set!',
    description: 'That\'s the tour. Jump in, explore, and start building your gaming profile. The community is waiting for you!',
    target: null,
    position: 'center',
    icon: '✓',
  },
]

const STORAGE_KEY = 'guildnet_tutorial_completed'
const STORAGE_STEP_KEY = 'guildnet_tutorial_step'

export const useTutorialStore = defineStore('tutorial', () => {
  const isActive      = ref(false)
  const stepIndex     = ref(0)
  const completed     = ref(localStorage.getItem(STORAGE_KEY) === 'true')
  const isTransitioning = ref(false)

  const currentStep   = computed(() => TUTORIAL_STEPS[stepIndex.value])
  const totalSteps    = computed(() => TUTORIAL_STEPS.length)
  const isLastStep    = computed(() => stepIndex.value === TUTORIAL_STEPS.length - 1)
  const progressPct   = computed(() => ((stepIndex.value + 1) / TUTORIAL_STEPS.length) * 100)

  function start(fromStep = 0) {
    stepIndex.value = fromStep
    isActive.value  = true
    completed.value = false
    isTransitioning.value = false
    localStorage.removeItem(STORAGE_KEY)
  }

  function next() {
    if (isLastStep.value) {
      finish()
    } else {
      stepIndex.value++
      localStorage.setItem(STORAGE_STEP_KEY, stepIndex.value)
    }
  }

  function prev() {
    if (stepIndex.value > 0) {
      stepIndex.value--
      localStorage.setItem(STORAGE_STEP_KEY, stepIndex.value)
    }
  }

  function skip() {
    finish()
  }

  function finish() {
    isActive.value  = false
    completed.value = true
    isTransitioning.value = false
    localStorage.setItem(STORAGE_KEY, 'true')
    localStorage.removeItem(STORAGE_STEP_KEY)
  }

  function restartTutorial() {
    start(0)
  }

  function setTransitioning(value) {
    isTransitioning.value = value
  }

  return {
    isActive, stepIndex, completed, isTransitioning,
    currentStep, totalSteps, isLastStep, progressPct,
    start, next, prev, skip, finish, restartTutorial, setTransitioning,
  }
})
