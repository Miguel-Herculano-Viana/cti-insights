<script setup>
    import { computed, ref, watch } from 'vue'
    import { useRoute } from 'vue-router'
    import Sidebar from './components/Sidebar.vue'

    const route = useRoute()
    const mostrarSidebar = computed(() => route.meta.requiresAuth)
    const menuAberto = ref(false) // só usado no celular

    // trocou de página: fecha o menu do celular
    watch(() => route.fullPath, () => (menuAberto.value = false))
</script>
<template>
  <div v-if="mostrarSidebar" class="md:flex min-h-screen bg-gray-900 text-white">
    <!-- barra do topo: só no celular (some a partir de md) -->
    <header class="md:hidden sticky top-0 z-30 flex items-center justify-between px-4 py-3 bg-linear-to-r from-blue-800 via-slate-800 to-sky-800">
      <span class="font-bold">CTI Insights</span>
      <button @click="menuAberto = true" aria-label="Abrir menu" class="text-2xl leading-none px-2 cursor-pointer">☰</button>
    </header>

    <!-- fundo escuro atrás do menu aberto (celular) -->
    <div v-if="menuAberto" @click="menuAberto = false" class="md:hidden fixed inset-0 z-40 bg-black/60"></div>

    <Sidebar :aberto="menuAberto" @fechar="menuAberto = false" />

    <main class="flex-1 min-w-0 p-4 sm:p-6 md:p-10 bg-linear-to-br from-slate-900 via-gray-900 to-blue-950 min-h-screen">
      <RouterView />
    </main>
  </div>
  <RouterView v-else />
</template>
