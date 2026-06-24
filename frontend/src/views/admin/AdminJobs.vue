<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 animate-fade-in">
    <div class="flex items-center justify-between mb-8">
      <div>
        <h1 class="page-title">Ishlarni boshqarish</h1>
        <p class="text-gray-400 mt-1">Tizimdagi barcha vakansiyalar</p>
      </div>
      <div class="flex items-center gap-3">
        <input v-model="searchQuery" placeholder="Qidirish..." class="input-field w-48 py-2 text-sm" />
      </div>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="space-y-3">
      <div v-for="i in 5" :key="i" class="card animate-pulse h-16"></div>
    </div>

    <!-- Empty -->
    <div v-else-if="!filteredJobs.length" class="text-center py-20">
      <BriefcaseIcon class="w-12 h-12 text-gray-600 mx-auto mb-4" />
      <p class="text-gray-400">Vakansiya topilmadi</p>
    </div>

    <!-- Table -->
    <div v-else class="card overflow-hidden p-0">
      <div class="overflow-x-auto">
        <table class="w-full">
          <thead>
            <tr class="border-b border-white/8 bg-dark-800/50">
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Lavozim</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Kompaniya</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Maosh</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Turi</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Holat</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Amal</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-white/5">
            <tr v-for="job in filteredJobs" :key="job.id" class="hover:bg-dark-600/30 transition-colors">
              <td class="px-6 py-4">
                <RouterLink :to="`/jobs/${job.id}`" class="font-medium text-white hover:text-primary-300 transition-colors text-sm">
                  {{ job.title }}
                </RouterLink>
                <p class="text-xs text-gray-500 mt-0.5">{{ formatDate(job.createdAt) }}</p>
              </td>
              <td class="px-6 py-4 text-gray-300 text-sm">{{ job.companyName }}</td>
              <td class="px-6 py-4 text-emerald-400 text-sm font-medium">
                <template v-if="job.salaryMin">{{ job.salaryMin }}$<template v-if="job.salaryMax">–{{ job.salaryMax }}$</template></template>
                <span v-else class="text-gray-500">–</span>
              </td>
              <td class="px-6 py-4">
                <span v-if="job.jobType" :class="`badge-${job.jobType?.toLowerCase()}`">{{ job.jobType }}</span>
              </td>
              <td class="px-6 py-4">
                <span :class="job.active ? 'badge-accepted' : 'badge-rejected'">
                  {{ job.active ? 'Aktiv' : 'Nofaol' }}
                </span>
              </td>
              <td class="px-6 py-4">
                <button @click="deleteJob(job.id)"
                  class="btn-danger text-xs py-1.5 px-3">
                  <TrashIcon class="w-3.5 h-3.5" />
                  O'chirish
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Delete Confirm Modal -->
    <Teleport to="body">
      <div v-if="confirmDelete" class="fixed inset-0 z-50 flex items-center justify-center p-4">
        <div class="absolute inset-0 bg-black/60 backdrop-blur-sm" @click="confirmDelete = null"></div>
        <div class="glass-card p-6 w-full max-w-sm relative z-10 animate-slide-up">
          <div class="w-12 h-12 rounded-2xl bg-red-500/20 flex items-center justify-center mx-auto mb-4">
            <TrashIcon class="w-6 h-6 text-red-400" />
          </div>
          <h3 class="text-lg font-bold text-white text-center mb-2">Vakansiyani o'chirish</h3>
          <p class="text-gray-400 text-sm text-center mb-6">Bu amalni qaytarib bo'lmaydi. Davom etasizmi?</p>
          <div class="flex gap-3">
            <button @click="confirmDelete = null" class="btn-secondary flex-1 justify-center">Bekor qilish</button>
            <button @click="confirmDeleteAction" class="flex-1 justify-center py-2.5 px-4 bg-red-600 hover:bg-red-500 text-white font-semibold rounded-xl transition-colors flex items-center gap-2">
              <TrashIcon class="w-4 h-4" /> O'chirish
            </button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { BriefcaseIcon, TrashIcon } from '@lucide/vue'
import { adminService } from '../../services'

const jobs = ref([])
const loading = ref(true)
const searchQuery = ref('')
const confirmDelete = ref(null)

const filteredJobs = computed(() => {
  if (!searchQuery.value) return jobs.value
  const q = searchQuery.value.toLowerCase()
  return jobs.value.filter(j =>
    j.title?.toLowerCase().includes(q) || j.companyName?.toLowerCase().includes(q)
  )
})

function formatDate(d) {
  if (!d) return ''
  return new Date(d).toLocaleDateString('uz-UZ', { day: '2-digit', month: 'short', year: 'numeric' })
}

function deleteJob(id) { confirmDelete.value = id }

async function confirmDeleteAction() {
  if (!confirmDelete.value) return
  try {
    await adminService.deleteJob(confirmDelete.value)
    jobs.value = jobs.value.filter(j => j.id !== confirmDelete.value)
  } catch (e) { console.error(e) }
  finally { confirmDelete.value = null }
}

onMounted(async () => {
  try {
    const res = await adminService.getAllJobs()
    jobs.value = res.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
})
</script>
