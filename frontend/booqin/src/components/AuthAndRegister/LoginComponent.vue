<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import {API_LOGIN, SPA_HOME} from "@/url.ts";

const router = useRouter();
const username = ref("");
const password = ref("");
const errorMessage = ref("");

const login = async () => {
  errorMessage.value = "";
  try {
    const response = await fetch(API_LOGIN, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username: username.value, password: password.value })
    });

    if (!response.ok) {
      throw new Error("Nom d'utilisateur ou mot de passe incorrect");
    }

    await router.push(SPA_HOME);
  } catch (error: any) {
    errorMessage.value = error.message;
  }
};
</script>

<template>
  <div class="bg-gray-100 h-screen flex items-center justify-center">
    <div class="bg-white p-8 rounded-lg shadow-lg w-96">
      <h1 class="text-2xl font-semibold text-gray-700 text-center">Connexion</h1>

      <form @submit.prevent="login" class="mt-6">
        <div class="mb-4">
          <label for="username" class="block text-left text-gray-600">Nom d'utilisateur :</label>
          <input v-model="username" type="text" id="username" required
                 class="w-full p-2 border border-gray-300 rounded mt-1 focus:ring-2 focus:ring-blue-400">
        </div>

        <div class="mb-4">
          <label for="password" class="block text-left text-gray-600">Mot de passe :</label>
          <input v-model="password" type="password" id="password" required
                 class="w-full p-2 border border-gray-300 rounded mt-1 focus:ring-2 focus:ring-blue-400">
        </div>

        <p v-if="errorMessage" class="text-red-500 text-sm mt-2">{{ errorMessage }}</p>

        <button type="submit" class="w-full bg-blue-500 text-white p-2 rounded mt-4 hover:bg-blue-600">
          Se connecter
        </button>
      </form>

      <div class="mt-4 text-sm text-gray-600 text-center">
        <p>Pas encore confirmé l'inscription ? <a href="/spa/validate" class="text-blue-500 hover:underline">Confirmer le compte</a></p>
        <p>Pas encore inscrit ? <a href="/spa/register" class="text-blue-500 hover:underline">Créer un compte</a></p>
      </div>
    </div>
  </div>
</template>
