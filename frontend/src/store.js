import { reactive } from 'vue'

export const session = reactive({ user: JSON.parse(localStorage.getItem('user') || 'null') })

export function setSession(token, user) {
  localStorage.setItem('token', token)
  localStorage.setItem('user', JSON.stringify(user))
  session.user = user
}

export function clearSession() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  session.user = null
}
