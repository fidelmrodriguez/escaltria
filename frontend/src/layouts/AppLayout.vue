<script setup lang="ts">
import AppIcon from '../components/ui/AppIcon.vue'
import AppNavigation from '../components/common/AppNavigation.vue'
</script>

<template>
  <a class="skip-link" href="#conteudo">Ir para o conteúdo</a>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <span class="brand-mark" aria-hidden="true"><AppIcon name="brand" /></span>
        <div><strong>Escaltria</strong><small>Gestão de escalações</small></div>
      </div>
      <span class="nav-caption">ESPAÇO DE TRABALHO</span>
      <AppNavigation />
      <div class="sidebar-note">
        <strong>Planeje. Escale. Analise.</strong
        ><small>Do cadastro ao histórico, em um só lugar.</small>
      </div>
    </aside>
    <div class="workspace">
      <header class="topbar">
        <span>Workspace <span class="topbar-slash">/</span> Gestão de equipes</span
        ><span class="environment"><i /> Escaltria</span>
      </header>
      <main id="conteudo" class="content" tabindex="-1">
        <slot />
      </main>
      <footer class="footer">Escaltria · Gestão de escalações</footer>
    </div>
  </div>
</template>
