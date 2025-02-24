<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import {API_REGISTER_USER, SPA_VALIDATE} from "@/url.ts";

const router = useRouter();
const username = ref("");
const firstname = ref("");
const lastname = ref("");
const email = ref("");
const password = ref("");
const errorMessage = ref("");

const register = async () => {
  errorMessage.value = "";
  try {
    const response = await fetch(API_REGISTER_USER, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        username: username.value,
        firstname: firstname.value,
        lastname: lastname.value,
        email: email.value,
        password: password.value
      })
    });

    if (!response.ok) {
      const errorData = await response.json(); // Récupérer le corps de la réponse
      console.error("Erreur lors de l'inscription:", errorData);

      // Vérifier la valeur de l'id pour déterminer le type d'erreur
      if (errorData.id === 0) {
        errorMessage.value = "Ce nom d'utilisateur est déjà utilisé.";
      } else if (errorData.id === 1) {
        errorMessage.value = "Cet e-mail est déjà utilisé.";
      } else {
        errorMessage.value = "Une erreur est survenue lors de l'inscription.";
      }
      throw new Error(errorMessage.value);
    }

    await router.push(SPA_VALIDATE);
  } catch (error: any) {
    errorMessage.value = error.message;
  }
};
</script>

<template>
  <div class="bg-gray-100 h-screen flex items-center justify-center">
    <div class="bg-white p-8 rounded-lg shadow-lg w-96">
      <h1 class="text-2xl font-semibold text-gray-700 text-center">Inscription</h1>

      <form @submit.prevent="register" class="mt-6">
        <div class="mb-4">
          <label for="username" class="block text-left text-gray-600">Nom d'utilisateur :</label>
          <input v-model="username" type="text" id="username" required
                 class="w-full p-2 border border-gray-300 rounded mt-1 focus:ring-2 focus:ring-blue-400">
        </div>

        <div class="mb-4">
          <label for="firstname" class="block text-left text-gray-600">Prénom :</label>
          <input v-model="firstname" type="text" id="firstname" required
                 class="w-full p-2 border border-gray-300 rounded mt-1 focus:ring-2 focus:ring-blue-400">
        </div>

        <div class="mb-4">
          <label for="lastname" class="block text-left text-gray-600">Nom :</label>
          <input v-model="lastname" type="text" id="lastname" required
                 class="w-full p-2 border border-gray-300 rounded mt-1 focus:ring-2 focus:ring-blue-400">
        </div>

        <div class="mb-4">
          <label for="email" class="block text-left text-gray-600">Email :</label>
          <input v-model="email" type="email" id="email" required
                 class="w-full p-2 border border-gray-300 rounded mt-1 focus:ring-2 focus:ring-blue-400">
        </div>

        <div class="mb-4">
          <label for="password" class="block text-left text-gray-600">Mot de passe :</label>
          <input v-model="password" type="password" id="password" required
                 class="w-full p-2 border border-gray-300 rounded mt-1 focus:ring-2 focus:ring-blue-400">
        </div>

        <p v-if="errorMessage" class="text-red-500 text-sm mt-2">{{ errorMessage }}</p>

        <button type="submit" class="w-full bg-blue-500 text-white p-2 rounded mt-4 hover:bg-blue-600">
          S'inscrire
        </button>
      </form>

      <div class="mt-4 text-sm text-gray-600 text-center">
        <p>Déjà un compte ? <a href="/login" class="text-blue-500 hover:underline">Connexion</a></p>
      </div>
    </div>
  </div>
</template>