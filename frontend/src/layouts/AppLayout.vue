<script setup lang="ts">
import AppNavigation from '../components/common/AppNavigation.vue'
</script>

<template>
  <a class="skip-link" href="#conteudo">Ir para o conteúdo</a>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <span class="brand-mark" aria-hidden="true">E</span>
        <div><strong>Escaltria</strong><small>Gestão de escalações</small></div>
      </div>
      <AppNavigation />
    </aside>
    <div class="workspace">
      <header class="topbar">Gestão de equipes</header>
      <main id="conteudo" class="content" tabindex="-1">
        <slot />
      </main>
      <footer class="footer">Escaltria · Gestão de escalações</footer>
    </div>
  </div>
</template>
