import { createApp } from 'vue'
import { createPinia, setActivePinia } from 'pinia'
import App from './App.vue'
import router from './router'
import './assets/global.css'

// Create and activate Pinia BEFORE the router so that the beforeEach
// guard can safely call useAuthStore() during the initial navigation.
const pinia = createPinia()
setActivePinia(pinia)

const app = createApp(App)
app.use(pinia)
app.use(router)
app.mount('#app')
