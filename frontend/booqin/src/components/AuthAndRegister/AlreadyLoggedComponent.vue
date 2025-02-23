<script setup lang="ts">
import { useRouter } from "vue-router";
import {API_LOGOUT, SPA_LOGIN} from "@/url.ts";

const router = useRouter();

const logout = async () => {
  try {
    const response = await fetch(API_LOGOUT, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
    });

    if (response.ok) {
      await router.push(SPA_LOGIN);
    } else {
      console.error("Erreur lors de la déconnexion");
    }
  } catch (error) {
    console.error("Erreur de connexion au serveur lors de la déconnexion");
  }
};
</script>

<template>
  <body class="bg-gray-100 h-screen flex items-center justify-center">
  <div class="bg-white p-8 rounded-lg shadow-lg text-center max-w-md">
    <h1 class="text-2xl font-semibold text-gray-800">Vous êtes déjà connecté !</h1>
    <p class="text-gray-600 mt-3">Si vous souhaitez changer de compte, vous pouvez vous déconnecter.</p>

    <button
        @click="logout"
        class="mt-5 px-6 py-2 bg-red-500 text-white font-medium rounded-lg shadow-md hover:bg-red-600 transition duration-300"
    >
      Se déconnecter
    </button>
  </div>
  </body>
</template>

<style scoped></style>
