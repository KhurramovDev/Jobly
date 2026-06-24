<template>
  <div class="max-w-3xl mx-auto px-4 sm:px-6 py-10 animate-fade-in">
    <div class="mb-8">
      <h1 class="page-title">Rezyumem</h1>
      <p class="text-gray-400 mt-1">Ma'lumotlaringizni to'ldiring — ish beruvchilar ko'radi</p>
    </div>

    <div class="card">
      <form @submit.prevent="saveResume" class="space-y-6">
        <!-- Personal Info -->
        <div>
          <h2 class="section-title mb-4 flex items-center gap-2">
            <UserIcon class="w-5 h-5 text-primary-400" /> Shaxsiy ma'lumotlar
          </h2>
          <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label class="label">Ism *</label>
              <input v-model="form.firstName" required placeholder="Jasur" class="input-field" />
            </div>
            <div>
              <label class="label">Familiya *</label>
              <input v-model="form.lastName" required placeholder="Toshmatov" class="input-field" />
            </div>
            <div>
              <label class="label">Telefon</label>
              <input v-model="form.phone" placeholder="+998 90 123 45 67" class="input-field" />
            </div>
            <div>
              <label class="label">Tajriba (yil)</label>
              <input v-model.number="form.experienceYears" type="number" min="0" max="50" placeholder="2" class="input-field" />
            </div>
          </div>
        </div>

        <div class="border-t border-white/8"></div>

        <!-- Summary -->
        <div>
          <h2 class="section-title mb-4 flex items-center gap-2">
            <AlignLeftIcon class="w-5 h-5 text-violet-400" /> Qisqacha ma'lumot
          </h2>
          <textarea v-model="form.summary" rows="3"
            placeholder="O'zingiz haqingizda qisqacha yozing (2-3 jumla)..."
            class="input-field resize-none"></textarea>
        </div>

        <div class="border-t border-white/8"></div>

        <!-- Skills -->
        <div>
          <h2 class="section-title mb-4 flex items-center gap-2">
            <ZapIcon class="w-5 h-5 text-yellow-400" /> Ko'nikmalar (Skills)
          </h2>
          <textarea v-model="form.skills" rows="3"
            placeholder="Masalan: Java, Spring Boot, PostgreSQL, Docker, Git"
            class="input-field resize-none"></textarea>
          <p class="text-xs text-gray-500 mt-2">Vergul bilan ajrating</p>

          <!-- Skill tags preview -->
          <div v-if="skillTags.length" class="flex flex-wrap gap-2 mt-3">
            <span v-for="skill in skillTags" :key="skill"
              class="px-2.5 py-1 rounded-lg bg-primary-600/15 border border-primary-500/25 text-primary-300 text-xs font-medium">
              {{ skill }}
            </span>
          </div>
        </div>

        <div class="border-t border-white/8"></div>

        <!-- CV Link -->
        <div>
          <h2 class="section-title mb-4 flex items-center gap-2">
            <LinkIcon class="w-5 h-5 text-cyan-400" /> CV havolasi
          </h2>
          <input v-model="form.cvFileUrl" placeholder="https://drive.google.com/..." class="input-field" />
          <p class="text-xs text-gray-500 mt-2">Google Drive, Dropbox yoki boshqa havola</p>
        </div>

        <!-- Success / Error -->
        <div v-if="success" class="p-4 rounded-xl bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 flex items-center gap-3">
          <CheckCircleIcon class="w-5 h-5 flex-shrink-0" />
          Rezyume muvaffaqiyatli saqlandi!
        </div>
        <div v-if="error" class="p-4 rounded-xl bg-red-500/10 border border-red-500/30 text-red-400 text-sm">{{ error }}</div>

        <div class="flex gap-3 pt-2">
          <button type="submit" :disabled="loading" class="btn-primary flex-1 justify-center py-3">
            <LoaderIcon v-if="loading" class="w-4 h-4 animate-spin" />
            <SaveIcon v-else class="w-4 h-4" />
            {{ loading ? 'Saqlanmoqda...' : 'Saqlash' }}
          </button>
          <RouterLink to="/seeker/dashboard" class="btn-secondary px-6">Orqaga</RouterLink>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { UserIcon, AlignLeftIcon, ZapIcon, LinkIcon, SaveIcon, LoaderIcon, CheckCircleIcon } from '@lucide/vue'
import { resumeService } from '../../services'

const form = ref({ firstName: '', lastName: '', phone: '', experienceYears: 0, summary: '', skills: '', cvFileUrl: '' })
const loading = ref(false)
const success = ref(false)
const error = ref('')

const skillTags = computed(() =>
  form.value.skills ? form.value.skills.split(',').map(s => s.trim()).filter(Boolean) : []
)

async function fetchResume() {
  try {
    const res = await resumeService.getMe()
    const r = res.data
    form.value = {
      firstName: r.firstName || '',
      lastName: r.lastName || '',
      phone: r.phone || '',
      experienceYears: r.experienceYears || 0,
      summary: r.summary || '',
      skills: r.skills || '',
      cvFileUrl: r.cvFileUrl || '',
    }
  } catch (e) { /* not created yet */ }
}

async function saveResume() {
  loading.value = true
  success.value = false
  error.value = ''
  try {
    await resumeService.save(form.value)
    success.value = true
    setTimeout(() => success.value = false, 3000)
  } catch (e) {
    error.value = e.response?.data?.error || 'Saqlashda xatolik yuz berdi'
  } finally {
    loading.value = false
  }
}

onMounted(fetchResume)
</script>
