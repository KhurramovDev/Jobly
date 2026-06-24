<template>
  <span :class="badgeClass">{{ label }}</span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ status: String })

const label = computed(() => {
  const map = {
    PENDING: 'Kutilmoqda', REVIEWING: "Ko'rilmoqda", INTERVIEW: 'Suhbat',
    ACCEPTED: 'Qabul qilindi', REJECTED: 'Rad etildi'
  }
  return map[props.status] || props.status
})

const badgeClass = computed(() => {
  const map = {
    PENDING: 'badge-pending', REVIEWING: 'badge-reviewing', INTERVIEW: 'badge-interview',
    ACCEPTED: 'badge-accepted', REJECTED: 'badge-rejected'
  }
  return map[props.status] || 'badge'
})
</script>
