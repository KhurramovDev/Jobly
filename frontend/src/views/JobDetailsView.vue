<template>
  <div class="max-w-4xl mx-auto px-4 sm:px-6 py-12 animate-fade-in">
    <!-- Loading -->
    <div v-if="loading" class="space-y-4">
      <div class="h-8 bg-dark-700 rounded-xl w-3/4 animate-pulse"></div>
      <div class="h-4 bg-dark-700 rounded w-1/2 animate-pulse"></div>
      <div class="h-40 bg-dark-700 rounded-2xl animate-pulse mt-6"></div>
    </div>

    <!-- Error -->
    <div v-else-if="!job" class="text-center py-20">
      <p class="text-gray-400">Vakansiya topilmadi.</p>
      <RouterLink to="/" class="btn-secondary mt-4 inline-flex">Orqaga</RouterLink>
    </div>

    <template v-else>
      <!-- Back -->
      <RouterLink to="/" class="inline-flex items-center gap-2 text-gray-400 hover:text-white text-sm mb-8 transition-colors">
        <ArrowLeftIcon class="w-4 h-4" /> Barcha vakansiyalar
      </RouterLink>

      <!-- Header Card -->
      <div class="card mb-6">
        <div class="flex flex-col sm:flex-row sm:items-start sm:justify-between gap-4">
          <div class="flex items-start gap-4">
            <div class="w-14 h-14 rounded-2xl bg-gradient-to-br from-primary-600/30 to-primary-800/30 border border-primary-500/20 flex items-center justify-center flex-shrink-0">
              <BuildingIcon class="w-7 h-7 text-primary-400" />
            </div>
            <div>
              <h1 class="text-2xl font-bold text-white mb-1">{{ job.title }}</h1>
              <p class="text-primary-400 font-medium">{{ job.companyName }}</p>
              <div class="flex flex-wrap items-center gap-3 mt-3">
                <span class="flex items-center gap-1.5 text-sm text-gray-400">
                  <MapPinIcon class="w-4 h-4" /> {{ job.location || 'Ko\'rsatilmagan' }}
                </span>
                <span :class="jobTypeBadge">{{ job.jobType }}</span>
              </div>
            </div>
          </div>

          <div class="flex flex-col items-start sm:items-end gap-3">
            <div class="text-lg font-bold text-emerald-400">
              <template v-if="job.salaryMin && job.salaryMax">{{ job.salaryMin }}$ – {{ job.salaryMax }}$</template>
              <template v-else-if="job.salaryMin">{{ job.salaryMin }}$+</template>
              <template v-else>Kelishiladi</template>
            </div>
            <span class="text-xs text-gray-500">{{ formatDate(job.createdAt) }}</span>
          </div>
        </div>
      </div>

      <!-- Description -->
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div class="lg:col-span-2 space-y-6">
          <div class="card">
            <h2 class="section-title mb-4">Vakansiya haqida</h2>
            <p class="text-gray-300 leading-relaxed whitespace-pre-wrap">{{ job.description }}</p>
          </div>
          <div v-if="job.requirements" class="card">
            <h2 class="section-title mb-4">Talablar</h2>
            <p class="text-gray-300 leading-relaxed whitespace-pre-wrap">{{ job.requirements }}</p>
          </div>
        </div>

        <!-- Apply Sidebar -->
        <div class="space-y-4">
          <div class="glass-card p-6">
            <template v-if="auth.isSeeker">
              <button v-if="!applied" @click="apply" :disabled="applying"
                class="btn-primary w-full justify-center text-base py-3">
                <SendIcon class="w-5 h-5" />
                {{ applying ? 'Topshirilmoqda...' : 'Ariza topshirish' }}
              </button>
              <div v-else class="flex items-center gap-3 p-4 rounded-xl bg-emerald-500/10 border border-emerald-500/30">
                <CheckCircleIcon class="w-5 h-5 text-emerald-400 flex-shrink-0" />
                <p class="text-emerald-400 text-sm font-medium">Ariza muvaffaqiyatli topshirildi!</p>
              </div>
            </template>
            <template v-else-if="!auth.isLoggedIn">
              <p class="text-gray-400 text-sm mb-4 text-center">Ariza topshirish uchun tizimga kiring</p>
              <RouterLink to="/login" class="btn-primary w-full justify-center">Kirish</RouterLink>
            </template>
            <template v-else>
              <p class="text-gray-400 text-sm text-center">Faqat nomzodlar ariza topshira oladi</p>
            </template>

            <div v-if="error" class="mt-3 p-3 rounded-xl bg-red-500/10 border border-red-500/30 text-red-400 text-sm">
              {{ error }}
            </div>
          </div>

          <!-- Job Meta -->
          <div class="card space-y-3">
            <div class="flex items-center gap-3 text-sm">
              <CalendarIcon class="w-4 h-4 text-gray-500" />
              <span class="text-gray-400">Joylashtirildi: {{ formatDate(job.createdAt) }}</span>
            </div>
            <div class="flex items-center gap-3 text-sm">
              <BriefcaseIcon class="w-4 h-4 text-gray-500" />
              <span class="text-gray-400">{{ job.jobType || 'Ko\'rsatilmagan' }}</span>
            </div>
            <div class="flex items-center gap-3 text-sm">
              <MapPinIcon class="w-4 h-4 text-gray-500" />
              <span class="text-gray-400">{{ job.location || "Ko'rsatilmagan" }}</span>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeftIcon, BuildingIcon, MapPinIcon, SendIcon, CheckCircleIcon, CalendarIcon, BriefcaseIcon } from '@lucide/vue'
import { useAuthStore } from '../stores/auth'
import { jobService, applicationService } from '../services'

const route = useRoute()
const auth = useAuthStore()
const job = ref(null)
const loading = ref(true)
const applying = ref(false)
const applied = ref(false)
const error = ref('')

const jobTypeBadge = computed(() => {
  const t = job.value?.jobType?.toLowerCase()
  if (t === 'remote') return 'badge-remote'
  if (t === 'onsite') return 'badge-onsite'
  if (t === 'hybrid') return 'badge-hybrid'
  return 'badge'
})

async function fetchJob() {
  try {
    const res = await jobService.getById(route.params.id)
    job.value = res.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

async function apply() {
  applying.value = true
  error.value = ''
  try {
    await applicationService.apply(route.params.id)
    applied.value = true
  } catch (e) {
    error.value = e.response?.data?.error || 'Xatolik yuz berdi'
  } finally {
    applying.value = false
  }
}

function formatDate(d) {
  if (!d) return ''
  return new Date(d).toLocaleDateString('uz-UZ', { year: 'numeric', month: 'long', day: 'numeric' })
}

onMounted(fetchJob)
</script>
