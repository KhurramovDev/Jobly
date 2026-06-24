<template>
  <div class="min-h-screen flex items-center justify-center px-4 py-12">
    <div class="w-full max-w-md animate-slide-up">
      <div class="text-center mb-8">
        <div class="w-12 h-12 rounded-2xl bg-gradient-to-br from-primary-500 to-primary-700 flex items-center justify-center mx-auto mb-4 shadow-lg shadow-primary-900/40">
          <UserPlusIcon class="w-6 h-6 text-white" />
        </div>
        <h1 class="text-2xl font-bold text-white">Ro'yxatdan o'tish</h1>
        <p class="text-gray-400 mt-2 text-sm">Joblyga qo'shiling va imkoniyatlarni oching</p>
      </div>

      <div class="card">
        <form @submit.prevent="handleRegister" class="space-y-5">
          <div>
            <label class="label">Email manzil</label>
            <input v-model="form.email" type="email" required placeholder="example@email.com" class="input-field" id="reg-email" />
          </div>
          <div>
            <label class="label">Parol (kamida 6 belgi)</label>
            <input v-model="form.password" type="password" required minlength="6" placeholder="••••••••" class="input-field" id="reg-password" />
          </div>
          <div>
            <label class="label">Rol tanlang</label>
            <div class="grid grid-cols-2 gap-3">
              <button type="button" @click="form.role = 'ROLE_SEEKER'"
                :class="['flex flex-col items-center gap-2 p-4 rounded-xl border-2 transition-all duration-200',
                  form.role === 'ROLE_SEEKER'
                    ? 'border-primary-500 bg-primary-500/10 text-primary-300'
                    : 'border-white/10 bg-dark-600 text-gray-400 hover:border-white/20']">
                <UserIcon class="w-6 h-6" />
                <span class="text-sm font-medium">Nomzod</span>
                <span class="text-xs opacity-70">Ish qidiraman</span>
              </button>
              <button type="button" @click="form.role = 'ROLE_EMPLOYER'"
                :class="['flex flex-col items-center gap-2 p-4 rounded-xl border-2 transition-all duration-200',
                  form.role === 'ROLE_EMPLOYER'
                    ? 'border-primary-500 bg-primary-500/10 text-primary-300'
                    : 'border-white/10 bg-dark-600 text-gray-400 hover:border-white/20']">
                <BuildingIcon class="w-6 h-6" />
                <span class="text-sm font-medium">Ish beruvchi</span>
                <span class="text-xs opacity-70">Xodim yollayman</span>
              </button>
            </div>
          </div>

          <div v-if="error" class="p-3 rounded-xl bg-red-500/10 border border-red-500/30 text-red-400 text-sm">{{ error }}</div>
          <div v-if="success" class="p-3 rounded-xl bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 text-sm">
            ✅ Muvaffaqiyatli ro'yxatdan o'tdingiz! Endi kirish mumkin.
          </div>

          <button type="submit" :disabled="loading || !form.role" class="btn-primary w-full justify-center py-3" id="reg-btn">
            <LoaderIcon v-if="loading" class="w-4 h-4 animate-spin" />
            <UserPlusIcon v-else class="w-4 h-4" />
            {{ loading ? 'Ro\'yxatdan o\'tilmoqda...' : 'Ro\'yxatdan o\'tish' }}
          </button>
        </form>

        <p class="text-center text-sm text-gray-500 mt-6">
          Akkauntingiz bormi?
          <RouterLink to="/login" class="text-primary-400 hover:text-primary-300 font-medium">Kirish</RouterLink>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { UserPlusIcon, UserIcon, BuildingIcon, LoaderIcon } from '@lucide/vue'
import { useAuthStore } from '../../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const error = ref('')
const success = ref(false)
const form = ref({ email: '', password: '', role: '' })

async function handleRegister() {
  if (!form.value.role) { error.value = 'Iltimos, rol tanlang'; return }
  loading.value = true
  error.value = ''
  try {
    await auth.register(form.value)
    success.value = true
    setTimeout(() => router.push('/login'), 1500)
  } catch (e) {
    error.value = e.response?.data?.error || e.response?.data?.email || 'Xatolik yuz berdi'
  } finally {
    loading.value = false
  }
}
</script>
