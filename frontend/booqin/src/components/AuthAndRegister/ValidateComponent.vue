<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import {API_VALIDATION, SPA_LOGIN} from "@/url.ts";

const router = useRouter();
const code = ref("");
const errorMessage = ref("");

const validateCode = async () => {
  try {
    const response = await fetch(API_VALIDATION, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ code: code.value }),
    });

    if (!response.ok) {
      const errorData = await response.json();
      errorMessage.value = errorData.message || "Code invalide";
    } else {
      await router.push(SPA_LOGIN);
    }
  } catch (error) {
    errorMessage.value = "Erreur de connexion au serveur";
  }
};
</script>

<template>
  <body class="bg-gray-100 h-screen flex items-center justify-center">
  <div class="bg-white p-8 rounded-lg shadow-lg w-96">
    <h1 class="text-2xl font-semibold text-gray-700 text-center">Validation du Code</h1>

    <form @submit.prevent="validateCode" class="mt-6">
      <label for="code" class="block text-left text-gray-600">Code de Validation :</label>
      <input
          type="text"
          id="code"
          v-model="code"
          required
          class="w-full p-2 border border-gray-300 rounded mt-1"
      />

      <p v-if="errorMessage" class="text-red-500 text-sm mt-2">{{ errorMessage }}</p>

      <button
          type="submit"
          class="w-full bg-blue-500 text-white p-2 rounded mt-4 hover:bg-blue-600"
      >
        Valider
      </button>
    </form>
  </div>
  </body>
</template>

<style scoped></style>
