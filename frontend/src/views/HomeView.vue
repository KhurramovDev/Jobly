<template>
  <div>
    <!-- Hero Section -->
    <section class="relative overflow-hidden py-24 px-4">
      <div class="absolute inset-0 bg-gradient-radial from-primary-900/30 via-transparent to-transparent"></div>
      <div class="absolute top-20 left-1/2 -translate-x-1/2 w-96 h-96 bg-primary-600/10 rounded-full blur-3xl pointer-events-none"></div>

      <div class="relative max-w-4xl mx-auto text-center animate-fade-in">
        <div class="inline-flex items-center gap-2 px-4 py-1.5 rounded-full bg-primary-500/10 border border-primary-500/20 text-primary-400 text-sm font-medium mb-6">
          <SparklesIcon class="w-4 h-4" />
          Uzbekiston #1 ish portal
        </div>
        <h1 class="text-5xl md:text-6xl font-black text-white mb-6 leading-tight">
          O'zingizga mos<br/>
          <span class="bg-gradient-to-r from-primary-400 to-violet-400 bg-clip-text text-transparent">ishni toping</span>
        </h1>
        <p class="text-xl text-gray-400 mb-10 max-w-2xl mx-auto">
          Yuzlab kompaniyalar va minglab vakansiyalar. Rezyumeyingizni yarating va ariza topshiring.
        </p>

        <!-- Search Bar -->
        <div class="glass-card p-2 flex flex-col sm:flex-row gap-2 max-w-2xl mx-auto">
          <div class="flex items-center gap-3 flex-1 px-4 py-2">
            <SearchIcon class="w-5 h-5 text-gray-500 flex-shrink-0" />
            <input v-model="keyword" @keyup.enter="search" placeholder="Kalit so'z (masalan: Java Developer)"
              class="bg-transparent text-gray-100 placeholder-gray-500 w-full focus:outline-none text-sm" />
          </div>
          <div class="flex items-center gap-3 flex-1 px-4 py-2 border-t sm:border-t-0 sm:border-l border-white/8">
            <MapPinIcon class="w-5 h-5 text-gray-500 flex-shrink-0" />
            <input v-model="location" @keyup.enter="search" placeholder="Joylashuv (masalan: Toshkent)"
              class="bg-transparent text-gray-100 placeholder-gray-500 w-full focus:outline-none text-sm" />
          </div>
          <button @click="search" class="btn-primary m-1">
            <SearchIcon class="w-4 h-4" />
            Qidirish
          </button>
        </div>

        <!-- Quick Filter Chips -->
        <div class="flex flex-wrap items-center justify-center gap-2 mt-6">
          <button v-for="jt in jobTypes" :key="jt.value"
            @click="filterByType(jt.value)"
            :class="['px-3 py-1.5 rounded-full text-xs font-medium border transition-all duration-200',
              selectedType === jt.value
                ? 'bg-primary-600 border-primary-500 text-white'
                : 'bg-dark-700 border-white/10 text-gray-400 hover:border-white/20 hover:text-gray-200']">
            {{ jt.label }}
          </button>
        </div>
      </div>
    </section>

    <!-- Stats Bar -->
    <section class="border-y border-white/8 bg-dark-800/50 py-6 px-4">
      <div class="max-w-7xl mx-auto flex flex-wrap items-center justify-center gap-8 md:gap-16">
        <div class="text-center">
          <p class="text-2xl font-bold text-white">{{ totalJobs }}</p>
          <p class="text-xs text-gray-500 mt-0.5">Aktiv vakansiyalar</p>
        </div>
        <div class="w-px h-8 bg-white/10 hidden md:block"></div>
        <div class="text-center">
          <p class="text-2xl font-bold text-white">4</p>
          <p class="text-xs text-gray-500 mt-0.5">Yetakchi kompaniyalar</p>
        </div>
        <div class="w-px h-8 bg-white/10 hidden md:block"></div>
        <div class="text-center">
          <p class="text-2xl font-bold text-white">100%</p>
          <p class="text-xs text-gray-500 mt-0.5">Bepul foydalanish</p>
        </div>
      </div>
    </section>

    <!-- Jobs Grid -->
    <section class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
      <div class="flex items-center justify-between mb-8">
        <div>
          <h2 class="section-title">{{ searchActive ? 'Qidiruv natijalari' : 'So\'nggi vakansiyalar' }}</h2>
          <p class="text-sm text-gray-500 mt-1">{{ totalJobs }} ta vakansiya topildi</p>
        </div>
        <select v-model="selectedType" @change="search"
          class="bg-dark-700 border border-white/10 text-gray-300 text-sm rounded-xl px-3 py-2 focus:outline-none focus:ring-2 focus:ring-primary-500">
          <option value="">Barcha turlar</option>
          <option value="REMOTE">Remote</option>
          <option value="ONSITE">Onsite</option>
          <option value="HYBRID">Hybrid</option>
        </select>
      </div>

      <div v-if="loading" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div v-for="i in 6" :key="i" class="card animate-pulse h-48">
          <div class="h-4 bg-dark-500 rounded w-3/4 mb-3"></div>
          <div class="h-3 bg-dark-500 rounded w-1/2 mb-6"></div>
          <div class="h-3 bg-dark-500 rounded w-full mb-2"></div>
          <div class="h-3 bg-dark-500 rounded w-4/5"></div>
        </div>
      </div>

      <div v-else-if="jobs.length" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 animate-slide-up">
        <JobCard v-for="job in jobs" :key="job.id" :job="job" />
      </div>

      <div v-else class="text-center py-20">
        <BriefcaseIcon class="w-12 h-12 text-gray-600 mx-auto mb-4" />
        <p class="text-gray-400">Hech qanday vakansiya topilmadi</p>
        <button @click="resetSearch" class="btn-secondary mt-4 text-sm">Barcha vakansiyalar</button>
      </div>

      <!-- Pagination -->
      <div v-if="totalPages > 1" class="flex items-center justify-center gap-2 mt-12">
        <button @click="changePage(currentPage - 1)" :disabled="currentPage === 0" class="btn-secondary py-2 px-3 disabled:opacity-40">
          <ChevronLeftIcon class="w-4 h-4" />
        </button>
        <span class="text-sm text-gray-400 px-4">{{ currentPage + 1 }} / {{ totalPages }}</span>
        <button @click="changePage(currentPage + 1)" :disabled="currentPage >= totalPages - 1" class="btn-secondary py-2 px-3 disabled:opacity-40">
          <ChevronRightIcon class="w-4 h-4" />
        </button>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { SearchIcon, MapPinIcon, SparklesIcon, BriefcaseIcon, ChevronLeftIcon, ChevronRightIcon } from '@lucide/vue'
import JobCard from '../components/JobCard.vue'
import { jobService } from '../services'

const keyword = ref('')
const location = ref('')
const selectedType = ref('')
const jobs = ref([])
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(1)
const totalJobs = ref(0)
const searchActive = ref(false)

const jobTypes = [
  { label: 'Barcha', value: '' },
  { label: '🌐 Remote', value: 'REMOTE' },
  { label: '🏢 Onsite', value: 'ONSITE' },
  { label: '🔄 Hybrid', value: 'HYBRID' },
]

async function fetchJobs(page = 0) {
  loading.value = true
  try {
    const params = {
      page,
      size: 9,
      keyword: keyword.value || undefined,
      location: location.value || undefined,
      jobType: selectedType.value || undefined,
    }
    const res = await jobService.search(params)
    jobs.value = res.data.content
    totalPages.value = res.data.totalPages
    totalJobs.value = res.data.totalElements
    currentPage.value = page
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function search() {
  searchActive.value = !!(keyword.value || location.value || selectedType.value)
  fetchJobs(0)
}

function filterByType(type) {
  selectedType.value = type
  search()
}

function resetSearch() {
  keyword.value = ''
  location.value = ''
  selectedType.value = ''
  searchActive.value = false
  fetchJobs(0)
}

function changePage(page) {
  fetchJobs(page)
}

onMounted(() => fetchJobs())
</script>
