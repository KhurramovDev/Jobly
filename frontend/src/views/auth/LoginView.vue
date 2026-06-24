<template>
  <div class="min-h-screen flex items-center justify-center px-4 py-12">
    <div class="w-full max-w-md animate-slide-up">
      <div class="text-center mb-8">
        <div class="w-12 h-12 rounded-2xl bg-gradient-to-br from-primary-500 to-primary-700 flex items-center justify-center mx-auto mb-4 shadow-lg shadow-primary-900/40">
          <BriefcaseIcon class="w-6 h-6 text-white" />
        </div>
        <h1 class="text-2xl font-bold text-white">Tizimga kirish</h1>
        <p class="text-gray-400 mt-2 text-sm">Jobly portaliga xush kelibsiz</p>
      </div>

      <div class="card">
        <form @submit.prevent="handleLogin" class="space-y-5">
          <div>
            <label class="label">Email manzil</label>
            <input v-model="form.email" type="email" required placeholder="example@email.com" class="input-field" id="login-email" />
          </div>
          <div>
            <label class="label">Parol</label>
            <input v-model="form.password" type="password" required placeholder="••••••••" class="input-field" id="login-password" />
          </div>

          <div v-if="error" class="p-3 rounded-xl bg-red-500/10 border border-red-500/30 text-red-400 text-sm">{{ error }}</div>

          <button type="submit" :disabled="loading" class="btn-primary w-full justify-center py-3" id="login-btn">
            <LoaderIcon v-if="loading" class="w-4 h-4 animate-spin" />
            <LogInIcon v-else class="w-4 h-4" />
            {{ loading ? 'Kirish...' : 'Kirish' }}
          </button>
        </form>

        <p class="text-center text-sm text-gray-500 mt-6">
          Akkauntingiz yo'qmi?
          <RouterLink to="/register" class="text-primary-400 hover:text-primary-300 font-medium">Ro'yxatdan o'ting</RouterLink>
        </p>

        <!-- Demo accounts -->
        <div class="mt-6 pt-6 border-t border-white/8">
          <p class="text-xs text-gray-500 text-center mb-3">Test akkauntlar (parol: password)</p>
          <div class="grid grid-cols-1 gap-2">
            <button v-for="demo in demoAccounts" :key="demo.email"
              @click="fillDemo(demo)"
              class="flex items-center gap-2 px-3 py-2 rounded-lg bg-dark-600 hover:bg-dark-500 border border-white/8 transition-colors text-left">
              <span class="text-base">{{ demo.icon }}</span>
              <div>
                <p class="text-xs font-medium text-gray-200">{{ demo.label }}</p>
                <p class="text-xs text-gray-500">{{ demo.email }}</p>
              </div>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { BriefcaseIcon, LogInIcon, LoaderIcon } from '@lucide/vue'
import { useAuthStore } from '../../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const error = ref('')
const form = ref({ email: '', password: '' })

const demoAccounts = [
  { email: 'admin@jobportal.com', icon: '🛡️', label: 'Admin' },
  { email: 'employer1@company.com', icon: '🏢', label: 'Ish beruvchi (EPAM)' },
  { email: 'seeker1@example.com', icon: '👤', label: 'Nomzod (Jasur)' },
]

function fillDemo(demo) {
  form.value.email = demo.email
  form.value.password = 'password'
}

async function handleLogin() {
  loading.value = true
  error.value = ''
  try {
    const data = await auth.login(form.value)
    if (data.role === 'ROLE_ADMIN') router.push('/admin/dashboard')
    else if (data.role === 'ROLE_EMPLOYER') router.push('/employer/dashboard')
    else router.push('/seeker/dashboard')
  } catch (e) {
    error.value = e.response?.data?.error || 'Email yoki parol noto\'g\'ri'
  } finally {
    loading.value = false
  }
}
</script>
