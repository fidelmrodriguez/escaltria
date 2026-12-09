<template>
  <header>
    <h1>Escaltria</h1>
    <nav aria-label="Navegação principal">
      <RouterLink to="/integrantes">Integrantes</RouterLink> |
      <RouterLink to="/escalacoes">Escalações</RouterLink> |
      <RouterLink to="/consultas">Consultas</RouterLink>
    </nav>
  </header>
  <main>
    <RouterView />
  </main>
</template>
