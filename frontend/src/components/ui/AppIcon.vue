<script setup lang="ts">
defineProps<{
  name:
    | 'users'
    | 'calendar'
    | 'chart'
    | 'plus'
    | 'refresh'
    | 'search'
    | 'check'
    | 'alert'
    | 'brand'
    | 'trash'
}>()
</script>
<template>
  <svg
    class="app-icon"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    stroke-width="1.7"
    stroke-linecap="round"
    stroke-linejoin="round"
    aria-hidden="true"
  >
    <template v-if="name === 'users'">
      <circle cx="9" cy="8" r="3" />
      <path d="M3 20v-2a6 6 0 0 1 12 0v2M16 5a3 3 0 0 1 0 6m2 3a5 5 0 0 1 3 5" />
    </template>
    <template v-else-if="name === 'calendar'">
      <rect x="3" y="5" width="18" height="16" rx="3" />
      <path d="M7 3v4m10-4v4M3 11h18m-13 5h3m3 0h2" />
    </template>
    <template v-else-if="name === 'chart'"><path d="M4 4v16h16M8 15v-4m5 4V7m5 8V4" /></template>
    <path v-else-if="name === 'plus'" d="M12 5v14M5 12h14" />
    <path
      v-else-if="name === 'refresh'"
      d="M20 7v5h-5M4 17v-5h5M5 8a8 8 0 0 1 13-3l2 7M4 12l2 7a8 8 0 0 0 13-3"
    />
    <template v-else-if="name === 'search'">
      <circle cx="10" cy="10" r="6" />
      <path d="m15 15 5 5" />
    </template>
    <path v-else-if="name === 'check'" d="m5 12 4 4L19 6" />
    <template v-else-if="name === 'alert'">
      <circle cx="12" cy="12" r="9" />
      <path d="M12 7v6m0 4h.01" />
    </template>
    <path v-else-if="name === 'trash'" d="M3 6h18M9 6V3h6v3M5 6l1 15h12l1-15M10 10v7m4-7v7" />
    <path v-else d="M4 18V6h16v12H4Zm4-8h8m-8 4h8m-4-4v8" />
  </svg>
</template>
