<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 animate-fade-in">
    <div class="flex items-center justify-between mb-8">
      <div>
        <h1 class="page-title">Employer Dashboard</h1>
        <p class="text-gray-400 mt-1">Kompaniyangiz va vakansiyalar statistikasi</p>
      </div>
      <RouterLink to="/employer/post-job" class="btn-primary">
        <PlusIcon class="w-4 h-4" /> Yangi vakansiya
      </RouterLink>
    </div>

    <!-- Stat cards -->
    <div class="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-10">
      <div class="stat-card">
        <div class="w-12 h-12 rounded-xl bg-primary-600/20 flex items-center justify-center flex-shrink-0">
          <BriefcaseIcon class="w-6 h-6 text-primary-400" />
        </div>
        <div>
          <p class="text-2xl font-bold text-white">{{ jobs.length }}</p>
          <p class="text-sm text-gray-400">Jami vakansiyalar</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="w-12 h-12 rounded-xl bg-emerald-600/20 flex items-center justify-center flex-shrink-0">
          <UsersIcon class="w-6 h-6 text-emerald-400" />
        </div>
        <div>
          <p class="text-2xl font-bold text-white">{{ applications.length }}</p>
          <p class="text-sm text-gray-400">Jami arizalar</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="w-12 h-12 rounded-xl bg-yellow-600/20 flex items-center justify-center flex-shrink-0">
          <ClockIcon class="w-6 h-6 text-yellow-400" />
        </div>
        <div>
          <p class="text-2xl font-bold text-white">{{ pendingCount }}</p>
          <p class="text-sm text-gray-400">Kutilayotgan arizalar</p>
        </div>
      </div>
    </div>

    <!-- My Jobs -->
    <div class="mb-8">
      <div class="flex items-center justify-between mb-4">
        <h2 class="section-title">Mening vakansiyalarim</h2>
        <RouterLink to="/employer/applications" class="text-sm text-primary-400 hover:text-primary-300 transition-colors">
          Barcha arizalar →
        </RouterLink>
      </div>
      <div v-if="loadingJobs" class="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div v-for="i in 2" :key="i" class="card animate-pulse h-32"></div>
      </div>
      <div v-else-if="!jobs.length" class="card text-center py-10">
        <BriefcaseIcon class="w-10 h-10 text-gray-600 mx-auto mb-3" />
        <p class="text-gray-400 mb-4">Hali vakansiya joylashtirilmagan</p>
        <RouterLink to="/employer/post-job" class="btn-primary text-sm">Birinchi vakansiyani qo'shish</RouterLink>
      </div>
      <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div v-for="job in jobs" :key="job.id" class="card group">
          <div class="flex items-start justify-between mb-3">
            <div>
              <h3 class="font-semibold text-white group-hover:text-primary-300 transition-colors">{{ job.title }}</h3>
              <div class="flex items-center gap-2 mt-1">
                <span :class="job.active ? 'badge-accepted' : 'badge-rejected'">
                  {{ job.active ? 'Aktiv' : 'Nofaol' }}
                </span>
                <span class="text-xs text-gray-500">{{ formatDate(job.createdAt) }}</span>
              </div>
            </div>
            <span class="text-emerald-400 text-sm font-bold">
              {{ job.salaryMin }}$<span v-if="job.salaryMax">–{{ job.salaryMax }}$</span>
            </span>
          </div>
          <div class="flex items-center gap-3 pt-3 border-t border-white/8">
            <span class="text-xs text-gray-500 flex items-center gap-1">
              <MapPinIcon class="w-3 h-3" /> {{ job.location }}
            </span>
            <span v-if="job.jobType" class="text-xs text-gray-500">· {{ job.jobType }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Recent Applications -->
    <div v-if="applications.length">
      <h2 class="section-title mb-4">So'nggi arizalar</h2>
      <div class="card overflow-hidden p-0">
        <div class="overflow-x-auto">
          <table class="w-full">
            <thead>
              <tr class="border-b border-white/8 bg-dark-800/50">
                <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Nomzod</th>
                <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Lavozim</th>
                <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Sana</th>
                <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Holat</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-white/5">
              <tr v-for="app in applications.slice(0,5)" :key="app.id" class="hover:bg-dark-600/30 transition-colors">
                <td class="px-6 py-4">
                  <p class="font-medium text-white text-sm">{{ app.candidateName }}</p>
                  <p class="text-xs text-gray-500">{{ app.candidateEmail }}</p>
                </td>
                <td class="px-6 py-4 text-gray-400 text-sm">{{ app.jobTitle }}</td>
                <td class="px-6 py-4 text-gray-500 text-sm">{{ formatDate(app.appliedAt) }}</td>
                <td class="px-6 py-4"><StatusBadge :status="app.status" /></td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { PlusIcon, BriefcaseIcon, UsersIcon, ClockIcon, MapPinIcon } from '@lucide/vue'
import StatusBadge from '../../components/StatusBadge.vue'
import { jobService, applicationService } from '../../services'

const jobs = ref([])
const applications = ref([])
const loadingJobs = ref(true)

const pendingCount = computed(() => applications.value.filter(a => a.status === 'PENDING').length)

function formatDate(d) {
  if (!d) return ''
  return new Date(d).toLocaleDateString('uz-UZ', { day: '2-digit', month: 'short', year: 'numeric' })
}

onMounted(async () => {
  try {
    const [jobsRes, appsRes] = await Promise.all([
      jobService.getMyJobs(),
      applicationService.getEmployerApplications()
    ])
    jobs.value = jobsRes.data
    applications.value = appsRes.data
  } catch (e) { console.error(e) }
  finally { loadingJobs.value = false }
})
</script>
