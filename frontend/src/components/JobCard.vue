<template>
  <RouterLink :to="`/jobs/${job.id}`" class="card group cursor-pointer block hover:shadow-xl hover:shadow-black/20 hover:-translate-y-1 transition-all duration-300">
    <!-- Company + Type -->
    <div class="flex items-start justify-between mb-4">
      <div class="flex items-center gap-3">
        <div class="w-10 h-10 rounded-xl bg-gradient-to-br from-primary-600/30 to-primary-800/30 border border-primary-500/20 flex items-center justify-center flex-shrink-0">
          <BuildingIcon class="w-5 h-5 text-primary-400" />
        </div>
        <div>
          <p class="text-sm font-semibold text-gray-200">{{ job.companyName }}</p>
          <p class="text-xs text-gray-500">{{ job.location }}</p>
        </div>
      </div>
      <span :class="jobTypeBadge">{{ job.jobType }}</span>
    </div>

    <!-- Title -->
    <h3 class="text-base font-bold text-white mb-2 group-hover:text-primary-300 transition-colors line-clamp-2">
      {{ job.title }}
    </h3>

    <!-- Description -->
    <p class="text-sm text-gray-400 line-clamp-2 mb-4">{{ job.description }}</p>

    <!-- Salary + Date -->
    <div class="flex items-center justify-between pt-4 border-t border-white/8">
      <div class="flex items-center gap-1 text-emerald-400 text-sm font-semibold">
        <DollarSignIcon class="w-4 h-4" />
        <span v-if="job.salaryMin && job.salaryMax">{{ job.salaryMin }}$ – {{ job.salaryMax }}$</span>
        <span v-else-if="job.salaryMin">{{ job.salaryMin }}$+</span>
        <span v-else class="text-gray-500">Kelishiladi</span>
      </div>
      <span class="text-xs text-gray-500">{{ timeAgo(job.createdAt) }}</span>
    </div>
  </RouterLink>
</template>

<script setup>
import { computed } from 'vue'
import { BuildingIcon, DollarSignIcon } from '@lucide/vue'

const props = defineProps({ job: Object })

const jobTypeBadge = computed(() => {
  const t = props.job.jobType?.toLowerCase()
  if (t === 'remote') return 'badge-remote'
  if (t === 'onsite') return 'badge-onsite'
  if (t === 'hybrid') return 'badge-hybrid'
  return 'badge'
})

function timeAgo(dateStr) {
  if (!dateStr) return ''
  const diff = Date.now() - new Date(dateStr).getTime()
  const days = Math.floor(diff / 86400000)
  if (days === 0) return 'Bugun'
  if (days === 1) return 'Kecha'
  if (days < 7) return `${days} kun oldin`
  const weeks = Math.floor(days / 7)
  return `${weeks} hafta oldin`
}
</script>
