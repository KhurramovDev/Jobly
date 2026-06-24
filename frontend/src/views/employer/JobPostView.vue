<template>
  <div class="max-w-2xl mx-auto px-4 sm:px-6 py-10 animate-fade-in">
    <div class="mb-8">
      <RouterLink to="/employer/dashboard" class="inline-flex items-center gap-2 text-gray-400 hover:text-white text-sm mb-4 transition-colors">
        <ArrowLeftIcon class="w-4 h-4" /> Dashboard
      </RouterLink>
      <h1 class="page-title">Yangi vakansiya qo'shish</h1>
      <p class="text-gray-400 mt-1">Kompaniyangiz uchun yangi ish o'rni e'lon qiling</p>
    </div>

    <div class="card">
      <form @submit.prevent="submitJob" class="space-y-5">
        <div>
          <label class="label">Lavozim nomi *</label>
          <input v-model="form.title" required placeholder="masalan: Senior Java Developer" class="input-field" />
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label class="label">Joylashuv</label>
            <input v-model="form.location" placeholder="Toshkent / Remote" class="input-field" />
          </div>
          <div>
            <label class="label">Ish turi</label>
            <select v-model="form.jobType" class="input-field">
              <option value="">Tanlang...</option>
              <option value="REMOTE">Remote</option>
              <option value="ONSITE">Onsite</option>
              <option value="HYBRID">Hybrid</option>
            </select>
          </div>
          <div>
            <label class="label">Min maosh ($)</label>
            <input v-model.number="form.salaryMin" type="number" min="0" placeholder="500" class="input-field" />
          </div>
          <div>
            <label class="label">Max maosh ($)</label>
            <input v-model.number="form.salaryMax" type="number" min="0" placeholder="1000" class="input-field" />
          </div>
        </div>

        <div>
          <label class="label">Vakansiya tavsifi *</label>
          <textarea v-model="form.description" required rows="5"
            placeholder="Ish haqida batafsil ma'lumot, vazifalar, ish sharoiti..."
            class="input-field resize-none"></textarea>
        </div>

        <div>
          <label class="label">Talablar</label>
          <textarea v-model="form.requirements" rows="4"
            placeholder="Kerakli ko'nikmalar, tajriba, bilimlar..."
            class="input-field resize-none"></textarea>
        </div>

        <div v-if="error" class="p-4 rounded-xl bg-red-500/10 border border-red-500/30 text-red-400 text-sm">{{ error }}</div>
        <div v-if="success" class="p-4 rounded-xl bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 flex items-center gap-3">
          <CheckCircleIcon class="w-5 h-5 flex-shrink-0" />
          Vakansiya muvaffaqiyatli joylashtirildi!
        </div>

        <div class="flex gap-3 pt-2">
          <button type="submit" :disabled="loading" class="btn-primary flex-1 justify-center py-3">
            <LoaderIcon v-if="loading" class="w-4 h-4 animate-spin" />
            <SendIcon v-else class="w-4 h-4" />
            {{ loading ? 'Joylashtirilmoqda...' : 'E\'lon qilish' }}
          </button>
          <RouterLink to="/employer/dashboard" class="btn-secondary px-6">Bekor qilish</RouterLink>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeftIcon, SendIcon, LoaderIcon, CheckCircleIcon } from '@lucide/vue'
import { jobService } from '../../services'

const router = useRouter()
const loading = ref(false)
const success = ref(false)
const error = ref('')

const form = ref({
  title: '', description: '', requirements: '',
  location: '', jobType: '', salaryMin: null, salaryMax: null
})

async function submitJob() {
  loading.value = true
  error.value = ''
  success.value = false
  try {
    await jobService.create(form.value)
    success.value = true
    setTimeout(() => router.push('/employer/dashboard'), 1500)
  } catch (e) {
    error.value = e.response?.data?.error || 'Vakansiya qo\'shishda xatolik'
  } finally {
    loading.value = false
  }
}
</script>
