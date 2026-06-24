<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 animate-fade-in">
    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 mb-8">
      <div>
        <h1 class="page-title">Arizalar nazorati</h1>
        <p class="text-gray-400 mt-1">Tizim bo'yicha barcha ariza oqimi</p>
      </div>
      <div class="flex items-center gap-3">
        <input v-model="searchQuery" placeholder="Nomzod yoki vakansiya..." class="input-field w-56 py-2 text-sm" />
      </div>
    </div>

    <!-- Status Filter -->
    <div class="flex flex-wrap gap-2 mb-6">
      <button v-for="f in filters" :key="f.value"
        @click="activeFilter = f.value"
        :class="['px-3 py-1.5 rounded-lg text-xs font-medium border transition-all',
          activeFilter === f.value
            ? 'bg-primary-600 border-primary-500 text-white'
            : 'bg-dark-700 border-white/10 text-gray-400 hover:text-white hover:border-white/20']">
        {{ f.label }} <span class="ml-1 opacity-60">({{ countByStatus(f.value) }})</span>
      </button>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="space-y-3">
      <div v-for="i in 6" :key="i" class="card animate-pulse h-16"></div>
    </div>

    <!-- Empty -->
    <div v-else-if="!filteredApps.length" class="text-center py-20">
      <ClipboardListIcon class="w-12 h-12 text-gray-600 mx-auto mb-4" />
      <p class="text-gray-400">Ariza topilmadi</p>
    </div>

    <!-- Table -->
    <div v-else class="card overflow-hidden p-0">
      <div class="overflow-x-auto">
        <table class="w-full">
          <thead>
            <tr class="border-b border-white/8 bg-dark-800/50">
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Nomzod</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Lavozim</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Kompaniya</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Topshirildi</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Holat</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-white/5">
            <tr v-for="app in filteredApps" :key="app.id" class="hover:bg-dark-600/30 transition-colors">
              <td class="px-6 py-4">
                <div class="flex items-center gap-3">
                  <div class="w-8 h-8 rounded-full bg-gradient-to-br from-primary-600/30 to-violet-600/30 flex items-center justify-center flex-shrink-0">
                    <span class="text-xs font-bold text-primary-300">{{ app.candidateName?.charAt(0) }}</span>
                  </div>
                  <div>
                    <p class="text-sm font-medium text-white">{{ app.candidateName }}</p>
                    <p class="text-xs text-gray-500">{{ app.candidateEmail }}</p>
                  </div>
                </div>
              </td>
              <td class="px-6 py-4 text-gray-300 text-sm">{{ app.jobTitle }}</td>
              <td class="px-6 py-4 text-gray-400 text-sm">{{ app.companyName }}</td>
              <td class="px-6 py-4 text-gray-500 text-sm">{{ formatDate(app.appliedAt) }}</td>
              <td class="px-6 py-4"><StatusBadge :status="app.status" /></td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="px-6 py-3 border-t border-white/8 bg-dark-800/30">
        <p class="text-xs text-gray-500">Jami: {{ filteredApps.length }} ta ariza</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ClipboardListIcon } from '@lucide/vue'
import StatusBadge from '../../components/StatusBadge.vue'
import { adminService } from '../../services'

const applications = ref([])
const loading = ref(true)
const searchQuery = ref('')
const activeFilter = ref('ALL')

const filters = [
  { label: 'Barchasi', value: 'ALL' },
  { label: 'Kutilmoqda', value: 'PENDING' },
  { label: "Ko'rilmoqda", value: 'REVIEWING' },
  { label: 'Suhbat', value: 'INTERVIEW' },
  { label: 'Qabul', value: 'ACCEPTED' },
  { label: 'Rad', value: 'REJECTED' },
]

const filteredApps = computed(() => {
  let list = applications.value
  if (activeFilter.value !== 'ALL') list = list.filter(a => a.status === activeFilter.value)
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase()
    list = list.filter(a =>
      a.candidateName?.toLowerCase().includes(q) ||
      a.jobTitle?.toLowerCase().includes(q) ||
      a.companyName?.toLowerCase().includes(q)
    )
  }
  return list
})

function countByStatus(status) {
  if (status === 'ALL') return applications.value.length
  return applications.value.filter(a => a.status === status).length
}

function formatDate(d) {
  if (!d) return ''
  return new Date(d).toLocaleDateString('uz-UZ', { day: '2-digit', month: 'short', year: 'numeric' })
}

onMounted(async () => {
  try {
    const res = await adminService.getAllApplications()
    applications.value = res.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
})
</script>
