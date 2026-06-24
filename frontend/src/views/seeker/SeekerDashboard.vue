<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 animate-fade-in">
    <!-- Header -->
    <div class="mb-8">
      <h1 class="page-title">Mening arizalarim</h1>
      <p class="text-gray-400 mt-1">Topshirgan arizalaringiz holati</p>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="space-y-4">
      <div v-for="i in 3" :key="i" class="card animate-pulse h-24"></div>
    </div>

    <!-- Empty -->
    <div v-else-if="!applications.length" class="text-center py-20">
      <div class="w-16 h-16 rounded-2xl bg-dark-700 flex items-center justify-center mx-auto mb-4">
        <ClipboardListIcon class="w-8 h-8 text-gray-500" />
      </div>
      <p class="text-gray-400 font-medium mb-2">Hali ariza topshirilmagan</p>
      <p class="text-gray-500 text-sm mb-6">Vakansiyalar ro'yxatidan mos ishni toping</p>
      <RouterLink to="/" class="btn-primary">Vakansiyalarni ko'rish</RouterLink>
    </div>

    <!-- Applications Table -->
    <div v-else class="card overflow-hidden p-0">
      <div class="overflow-x-auto">
        <table class="w-full">
          <thead>
            <tr class="border-b border-white/8 bg-dark-800/50">
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Lavozim</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Kompaniya</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Topshirildi</th>
              <th class="text-left text-xs font-semibold text-gray-400 px-6 py-4 uppercase tracking-wider">Holat</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-white/5">
            <tr v-for="app in applications" :key="app.id"
              class="hover:bg-dark-600/30 transition-colors">
              <td class="px-6 py-4">
                <RouterLink :to="`/jobs/${app.jobId}`" class="font-medium text-white hover:text-primary-300 transition-colors">
                  {{ app.jobTitle }}
                </RouterLink>
              </td>
              <td class="px-6 py-4 text-gray-400 text-sm">{{ app.companyName }}</td>
              <td class="px-6 py-4 text-gray-500 text-sm">{{ formatDate(app.appliedAt) }}</td>
              <td class="px-6 py-4">
                <StatusBadge :status="app.status" />
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Quick links -->
    <div class="mt-8 grid grid-cols-1 sm:grid-cols-2 gap-4">
      <RouterLink to="/" class="card flex items-center gap-4 hover:border-primary-500/30 transition-all group">
        <div class="w-10 h-10 rounded-xl bg-primary-600/20 flex items-center justify-center group-hover:bg-primary-600/30 transition-colors">
          <SearchIcon class="w-5 h-5 text-primary-400" />
        </div>
        <div>
          <p class="font-medium text-white text-sm">Yangi vakansiya topish</p>
          <p class="text-xs text-gray-500 mt-0.5">Barcha e'lonlarni ko'rish</p>
        </div>
      </RouterLink>
      <RouterLink to="/seeker/resume" class="card flex items-center gap-4 hover:border-primary-500/30 transition-all group">
        <div class="w-10 h-10 rounded-xl bg-violet-600/20 flex items-center justify-center group-hover:bg-violet-600/30 transition-colors">
          <FileTextIcon class="w-5 h-5 text-violet-400" />
        </div>
        <div>
          <p class="font-medium text-white text-sm">Rezyumeni tahrirlash</p>
          <p class="text-xs text-gray-500 mt-0.5">Ma'lumotlaringizni yangilang</p>
        </div>
      </RouterLink>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ClipboardListIcon, SearchIcon, FileTextIcon } from '@lucide/vue'
import StatusBadge from '../../components/StatusBadge.vue'
import { applicationService } from '../../services'

const applications = ref([])
const loading = ref(true)

async function fetchApplications() {
  try {
    const res = await applicationService.getMyApplications()
    applications.value = res.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

function formatDate(d) {
  if (!d) return ''
  return new Date(d).toLocaleDateString('uz-UZ', { day: '2-digit', month: 'short', year: 'numeric' })
}

onMounted(fetchApplications)
</script>
