<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 animate-fade-in">
    <div class="mb-8">
      <h1 class="page-title">Arizalar nazorati</h1>
      <p class="text-gray-400 mt-1">Vakansiyalaringizga kelgan barcha arizalar</p>
    </div>

    <!-- Filters -->
    <div class="flex flex-wrap gap-3 mb-6">
      <button v-for="f in filters" :key="f.value"
        @click="activeFilter = f.value"
        :class="['px-4 py-2 rounded-xl text-sm font-medium border transition-all duration-200',
          activeFilter === f.value
            ? 'bg-primary-600 border-primary-500 text-white'
            : 'bg-dark-700 border-white/10 text-gray-400 hover:text-white hover:border-white/20']">
        {{ f.label }}
        <span class="ml-1.5 text-xs opacity-70">({{ countByStatus(f.value) }})</span>
      </button>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="space-y-3">
      <div v-for="i in 4" :key="i" class="card animate-pulse h-20"></div>
    </div>

    <!-- Empty -->
    <div v-else-if="!filteredApps.length" class="text-center py-20">
      <UsersIcon class="w-12 h-12 text-gray-600 mx-auto mb-4" />
      <p class="text-gray-400">Bu kategoriyada ariza topilmadi</p>
    </div>

    <!-- Table -->
    <div v-else class="card overflow-hidden p-0">
      <div class="overflow-x-auto">
        <table class="w-full">
          <thead>
            <tr class="border-b border-white/8 bg-dark-800/50">
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Nomzod</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Lavozim</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Sana</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Holat</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Amal</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-white/5">
            <tr v-for="app in filteredApps" :key="app.id" class="hover:bg-dark-600/30 transition-colors">
              <td class="px-6 py-4">
                <p class="font-medium text-white text-sm">{{ app.candidateName }}</p>
                <p class="text-xs text-gray-500">{{ app.candidateEmail }}</p>
              </td>
              <td class="px-6 py-4 text-gray-300 text-sm">{{ app.jobTitle }}</td>
              <td class="px-6 py-4 text-gray-500 text-sm">{{ formatDate(app.appliedAt) }}</td>
              <td class="px-6 py-4"><StatusBadge :status="app.status" /></td>
              <td class="px-6 py-4">
                <select v-model="app.status" @change="updateStatus(app)"
                  class="text-xs bg-dark-600 border border-white/10 text-gray-300 rounded-lg px-2 py-1.5 focus:outline-none focus:ring-1 focus:ring-primary-500 cursor-pointer">
                  <option value="PENDING">Kutilmoqda</option>
                  <option value="REVIEWING">Ko'rilmoqda</option>
                  <option value="INTERVIEW">Suhbat</option>
                  <option value="ACCEPTED">Qabul qilish</option>
                  <option value="REJECTED">Rad etish</option>
                </select>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { UsersIcon } from '@lucide/vue'
import StatusBadge from '../../components/StatusBadge.vue'
import { applicationService } from '../../services'

const applications = ref([])
const loading = ref(true)
const activeFilter = ref('ALL')

const filters = [
  { label: 'Barchasi', value: 'ALL' },
  { label: 'Kutilmoqda', value: 'PENDING' },
  { label: "Ko'rilmoqda", value: 'REVIEWING' },
  { label: 'Suhbat', value: 'INTERVIEW' },
  { label: 'Qabul', value: 'ACCEPTED' },
  { label: 'Rad etildi', value: 'REJECTED' },
]

const filteredApps = computed(() =>
  activeFilter.value === 'ALL' ? applications.value : applications.value.filter(a => a.status === activeFilter.value)
)

function countByStatus(status) {
  if (status === 'ALL') return applications.value.length
  return applications.value.filter(a => a.status === status).length
}

async function updateStatus(app) {
  try {
    await applicationService.updateStatus(app.id, app.status)
  } catch (e) { console.error(e) }
}

function formatDate(d) {
  if (!d) return ''
  return new Date(d).toLocaleDateString('uz-UZ', { day: '2-digit', month: 'short', year: 'numeric' })
}

onMounted(async () => {
  try {
    const res = await applicationService.getEmployerApplications()
    applications.value = res.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
})
</script>
