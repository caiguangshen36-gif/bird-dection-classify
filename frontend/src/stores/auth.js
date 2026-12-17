import { defineStore } from 'pinia'
import { currentUser, login as loginRequest, register as registerRequest } from '../api/auth'

const USER_KEY = 'bird-user'
const TOKEN_KEY = 'bird-token'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch {
    return null
  }
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: readUser(),
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    isAdmin: (state) => state.user?.role === 'ADMIN',
    displayName: (state) => state.user?.nickname || state.user?.username || '',
  },
  actions: {
    setSession(token, user) {
      this.token = token
      this.user = user
      localStorage.setItem(TOKEN_KEY, token)
      localStorage.setItem(USER_KEY, JSON.stringify(user))
    },
    clear() {
      this.token = ''
      this.user = null
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    },
    async login(payload) {
      const body = await loginRequest(payload)
      this.setSession(body.data.token, body.data.user)
    },
    async register(payload) {
      const body = await registerRequest(payload)
      this.setSession(body.data.token, body.data.user)
    },
    async fetchMe() {
      const body = await currentUser()
      this.user = body.data
      localStorage.setItem(USER_KEY, JSON.stringify(body.data))
    },
  },
})
