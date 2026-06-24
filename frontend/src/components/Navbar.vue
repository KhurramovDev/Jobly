<template>
  <header class="sticky top-0 z-50 border-b border-white/8 bg-dark-900/80 backdrop-blur-xl">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <div class="flex items-center justify-between h-16">
        <!-- Logo -->
        <RouterLink to="/" class="flex items-center gap-2 group">
          <div class="w-8 h-8 rounded-lg bg-gradient-to-br from-primary-500 to-primary-700 flex items-center justify-center shadow-lg shadow-primary-900/40 group-hover:shadow-primary-600/40 transition-shadow">
            <BriefcaseIcon class="w-4 h-4 text-white" />
          </div>
          <span class="text-lg font-bold text-white">Job<span class="text-primary-400">ly</span></span>
        </RouterLink>

        <!-- Nav Links -->
        <nav class="hidden md:flex items-center gap-1">
          <RouterLink to="/" class="nav-link" active-class="nav-link-active">Vakansiyalar</RouterLink>

          <template v-if="auth.isSeeker">
            <RouterLink to="/seeker/dashboard" class="nav-link" active-class="nav-link-active">Dashboard</RouterLink>
            <RouterLink to="/seeker/resume" class="nav-link" active-class="nav-link-active">Rezyumem</RouterLink>
          </template>

          <template v-if="auth.isEmployer">
            <RouterLink to="/employer/dashboard" class="nav-link" active-class="nav-link-active">Dashboard</RouterLink>
            <RouterLink to="/employer/post-job" class="nav-link" active-class="nav-link-active">Ish qo'shish</RouterLink>
            <RouterLink to="/employer/applications" class="nav-link" active-class="nav-link-active">Arizalar</RouterLink>
          </template>

          <template v-if="auth.isAdmin">
            <RouterLink to="/admin/dashboard" class="nav-link" active-class="nav-link-active">Dashboard</RouterLink>
            <RouterLink to="/admin/jobs" class="nav-link" active-class="nav-link-active">Ishlar</RouterLink>
            <RouterLink to="/admin/applications" class="nav-link" active-class="nav-link-active">Arizalar</RouterLink>
          </template>
        </nav>

        <!-- Auth Actions -->
        <div class="flex items-center gap-3">
          <template v-if="auth.isLoggedIn">
            <div class="hidden sm:flex items-center gap-2 px-3 py-1.5 rounded-lg bg-dark-600 border border-white/8">
              <div class="w-2 h-2 rounded-full bg-emerald-400 animate-pulse"></div>
              <span class="text-xs text-gray-400">{{ auth.user?.email }}</span>
            </div>
            <button @click="handleLogout" class="btn-secondary text-sm py-2 px-4">
              <LogOutIcon class="w-4 h-4" />
              Chiqish
            </button>
          </template>
          <template v-else>
            <RouterLink to="/login" class="btn-secondary text-sm py-2 px-4">Kirish</RouterLink>
            <RouterLink to="/register" class="btn-primary text-sm py-2 px-4">Ro'yxatdan o'tish</RouterLink>
          </template>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'
import { BriefcaseIcon, LogOutIcon } from '@lucide/vue'

const auth = useAuthStore()
const router = useRouter()

function handleLogout() {
  auth.logout()
  router.push('/')
}
</script>
