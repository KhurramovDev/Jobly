<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 animate-fade-in">
    <div class="mb-8">
      <div class="flex items-center gap-3 mb-2">
        <div class="w-8 h-8 rounded-lg bg-red-500/20 flex items-center justify-center">
          <ShieldIcon class="w-4 h-4 text-red-400" />
        </div>
        <span class="text-xs font-semibold text-red-400 uppercase tracking-wider">Admin Panel</span>
      </div>
      <h1 class="page-title">Bosh panel</h1>
      <p class="text-gray-400 mt-1">Tizimning umumiy holati va statistikasi</p>
    </div>

    <!-- Stats -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-10">
      <div v-for="stat in stats" :key="stat.label" class="stat-card">
        <div :class="`w-12 h-12 rounded-xl ${stat.bg} flex items-center justify-center flex-shrink-0`">
          <component :is="stat.icon" :class="`w-6 h-6 ${stat.color}`" />
        </div>
        <div>
          <p class="text-2xl font-bold text-white">
            <span v-if="loadingStats" class="inline-block w-8 h-6 bg-dark-500 rounded animate-pulse"></span>
            <span v-else>{{ stat.value }}</span>
          </p>
          <p class="text-sm text-gray-400">{{ stat.label }}</p>
        </div>
      </div>
    </div>

    <!-- Quick Nav -->
    <div class="grid grid-cols-1 sm:grid-cols-2 gap-4 mb-10">
      <RouterLink to="/admin/jobs" class="card flex items-center gap-4 hover:border-primary-500/30 transition-all group">
        <div class="w-12 h-12 rounded-xl bg-primary-600/20 flex items-center justify-center group-hover:bg-primary-600/30 transition-colors">
          <BriefcaseIcon class="w-6 h-6 text-primary-400" />
        </div>
        <div>
          <p class="font-semibold text-white">Ishlarni boshqarish</p>
          <p class="text-sm text-gray-500 mt-0.5">Barcha vakansiyalarni ko'rish va o'chirish</p>
        </div>
        <ChevronRightIcon class="w-4 h-4 text-gray-600 ml-auto group-hover:text-gray-400 transition-colors" />
      </RouterLink>
      <RouterLink to="/admin/applications" class="card flex items-center gap-4 hover:border-violet-500/30 transition-all group">
        <div class="w-12 h-12 rounded-xl bg-violet-600/20 flex items-center justify-center group-hover:bg-violet-600/30 transition-colors">
          <ClipboardListIcon class="w-6 h-6 text-violet-400" />
        </div>
        <div>
          <p class="font-semibold text-white">Arizalar nazorati</p>
          <p class="text-sm text-gray-500 mt-0.5">Tizim bo'yicha barcha arizalar oqimi</p>
        </div>
        <ChevronRightIcon class="w-4 h-4 text-gray-600 ml-auto group-hover:text-gray-400 transition-colors" />
      </RouterLink>
    </div>

    <!-- Recent Applications stream -->
    <div>
      <h2 class="section-title mb-4">So'nggi faoliyat</h2>
      <div v-if="loadingApps" class="space-y-3">
        <div v-for="i in 5" :key="i" class="card animate-pulse h-16"></div>
      </div>
      <div v-else-if="!recentApps.length" class="card text-center py-10">
        <p class="text-gray-400">Hali hech qanday ariza topilmadi</p>
      </div>
      <div v-else class="space-y-2">
        <div v-for="app in recentApps" :key="app.id"
          class="card flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3 py-4">
          <div class="flex items-center gap-3">
            <div class="w-9 h-9 rounded-full bg-gradient-to-br from-primary-600/30 to-violet-600/30 flex items-center justify-center flex-shrink-0">
              <span class="text-xs font-bold text-primary-300">{{ app.candidateName?.charAt(0) }}</span>
            </div>
            <div>
              <p class="text-sm font-medium text-white">
                <span class="text-primary-300">{{ app.candidateName }}</span>
                <span class="text-gray-400"> → </span>
                <span>{{ app.jobTitle }}</span>
              </p>
              <p class="text-xs text-gray-500">{{ app.companyName }} · {{ formatDate(app.appliedAt) }}</p>
            </div>
          </div>
          <StatusBadge :status="app.status" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, markRaw } from 'vue'
import {
  ShieldIcon, BriefcaseIcon, UsersIcon, ClipboardListIcon,
  CheckCircleIcon, ChevronRightIcon
} from '@lucide/vue'
import StatusBadge from '../../components/StatusBadge.vue'
import { adminService } from '../../services'

const dashStats = ref(null)
const recentApps = ref([])
const loadingStats = ref(true)
const loadingApps = ref(true)

const stats = computed(() => [
  { label: 'Foydalanuvchilar', value: dashStats.value?.totalUsers ?? 0,    icon: markRaw(UsersIcon),         bg: 'bg-blue-600/20',    color: 'text-blue-400'    },
  { label: 'Jami vakansiyalar', value: dashStats.value?.totalJobs ?? 0,    icon: markRaw(BriefcaseIcon),     bg: 'bg-primary-600/20', color: 'text-primary-400' },
  { label: 'Aktiv vakansiyalar', value: dashStats.value?.activeJobs ?? 0,  icon: markRaw(CheckCircleIcon),   bg: 'bg-emerald-600/20', color: 'text-emerald-400' },
  { label: 'Jami arizalar',     value: dashStats.value?.totalApplications ?? 0, icon: markRaw(ClipboardListIcon), bg: 'bg-violet-600/20',  color: 'text-violet-400'  },
])

function formatDate(d) {
  if (!d) return ''
  return new Date(d).toLocaleDateString('uz-UZ', { day: '2-digit', month: 'short', year: 'numeric' })
}

onMounted(async () => {
  try {
    const [statsRes, appsRes] = await Promise.all([
      adminService.getDashboardStats(),
      adminService.getAllApplications()
    ])
    dashStats.value = statsRes.data
    recentApps.value = appsRes.data.slice(0, 10)
  } catch (e) { console.error(e) }
  finally { loadingStats.value = false; loadingApps.value = false }
})
</script>
