<script setup>
    import { ref } from 'vue'
    import { useRoute, useRouter } from 'vue-router'
    import { useAuthStore } from '@/stores/auth'
    import { mensagemDeErro } from '@/services/api'

    const auth = useAuthStore()
    const router = useRouter()
    const route = useRoute()

    const email = ref('')
    const senha = ref('')
    const erro = ref('')
    const carregando = ref(false)

    async function entrar() {
        erro.value = ''
        carregando.value = true
        try {
            await auth.login(email.value, senha.value)
            // volta para a página que a pessoa tentou abrir antes do login
            const voltar = typeof route.query.voltar === 'string' && route.query.voltar.startsWith('/') ? route.query.voltar : '/dashboard'
            router.push(voltar)
        } catch (e) {
            erro.value = mensagemDeErro(e)
        } finally {
            carregando.value = false
        }
    }
</script>
<template>
    <main class="grid min-h-screen bg-linear-to-br/hsl from-sky-900 from-30% via-slate-800 to-blue-900 place-items-center shadow-2xl">
        <div class="bg-white/10 backdrop-blur-md border border-white/20 shadow-xl p-6 sm:p-10 rounded-xl text-center max-w-sm w-[calc(100%-2rem)]">
            <header>
                <RouterLink to="/"><img src="/cti-logo.png" alt="CTI" class="h-20 block mx-auto"></RouterLink>
                <h1 class="font-bold text-3xl sm:text-4xl text-white">Login</h1>
                <p class="text-md text-white mb-2">Faça login na sua conta</p>
            </header>
            <form @submit.prevent="entrar" class="flex flex-col gap-2">
                <div class="flex flex-col gap-2 text-left">
                    <label for="email" class="text-white">E-mail </label>
                    <input id="email" v-model="email" type="email" required autocomplete="email" placeholder="seu email" class="border-1 border-white rounded-xl text-center w-full text-white">
                </div>
                <div class="flex flex-col gap-2 text-left">
                    <label for="senha" class="text-white">Senha </label>
                    <input id="senha" v-model="senha" type="password" required autocomplete="current-password" placeholder="sua senha" class="border-1 border-white rounded-xl text-center w-full text-white">
                </div>
                <p v-if="erro" class="text-red-300 text-sm" role="alert">{{ erro }}</p>
                <button type="submit" :disabled="carregando" class="bg-blue-700 text-white rounded-xl text-center px-3 py-1 hover:bg-white hover:border-sky-700 hover:text-sky-700 transition duration-300 cursor-pointer disabled:opacity-50 disabled:cursor-wait mt-2">
                    {{ carregando ? 'Entrando...' : 'Login' }}
                </button>
            </form>
            <footer class="text-sm mt-3">
                <p class="text-white">Não tem uma conta?<RouterLink to="/cadastro" class="text-sky-300"> Cadastre-se!</RouterLink></p>
            </footer>
        </div>
    </main>
</template>
