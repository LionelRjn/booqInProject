<script setup lang="ts">
import {ref, watch} from 'vue';
import {useRoute} from 'vue-router';
import {API_SUBSCRIBE_USER, API_USER_DETAILS} from '@/url.ts';
import type { UserDetailsReponse } from "@/models/user/UserDetailsResponse.ts";

const route = useRoute();
const userResponse = ref<UserDetailsReponse | null>(null);
const followText = ref<string>('');

const fetchUserDetails = (newId: string) => {
  fetch(API_USER_DETAILS(newId), {
    method: "GET",
    headers: { "Content-Type": "application/json" },
  })
      .then((resp) => resp.json())
      .then((data) => {
        console.log("API Response:", data);
        userResponse.value = data;
        followText.value = data.followText;
      })
      .catch((error) => {
        console.error("Erreur lors de la récupération des détails de l'utilisateur", error);
      });
};

const toggleSubscription = async () => {
  if (!userResponse.value) return;

  const userId = userResponse.value.user.id;
  const url = `${API_SUBSCRIBE_USER}?followedId=${userId}`;  // Changed parameter name to match backend

  const response = await fetch(url, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
  });

  if (response.ok) {
    userResponse.value.isFollowing = !userResponse.value.isFollowing;
    userResponse.value.followText = userResponse.value.isFollowing ? "Se désabonner" : "S'abonner";
  }
};


fetchUserDetails(route.params.id.toString());

watch(
    () => route.params.id,
    (newId) => {
      fetchUserDetails(newId.toString());
    }
);



</script>
<template>
  <div class="min-h-screen flex items-center justify-center bg-gray-100">
    <div class="bg-white p-6 rounded-lg shadow-lg w-full max-w-md">
      <!-- Affichage de l'image et du nom de l'utilisateur -->
      <div v-if="userResponse" class="flex items-center mb-6">
        <img :src=" '/images/user.svg'" class="w-24 h-24 rounded-full shadow-lg" alt="User image" />
        <h1 class="text-3xl font-bold text-gray-800 ml-4">{{ userResponse.user.username }}</h1>
      </div>

      <!-- Bouton de suivi de l'utilisateur (si applicable) -->
      <div v-if="followText !== 'No Button'">
        <button
            class="w-full mt-4 py-2 rounded-full bg-blue-500 text-white hover:bg-blue-600 transition duration-200"
            @click="toggleSubscription"
        >
          {{ userResponse?.followText }}
        </button>
      </div>


      <!-- Affichage du nombre de collections publiques -->
      <div v-if="userResponse?.user.bookCollections.length" class="space-y-4 mt-6">
        <div class="flex justify-between items-center">
          <span class="text-gray-600 font-medium">Nombre de collections publiques: </span>
          <span class="text-gray-800 font-semibold">{{ userResponse?.user.bookCollections.filter(collection => collection.visible).length }}</span>
        </div>
      </div>

      <!-- Liste des collections visibles -->
      <div class="bg-gray-50 p-4 rounded-lg shadow-inner max-h-64 overflow-y-auto mt-6">
        <div class="space-y-4">
          <div v-for="collection in userResponse?.user.bookCollections.filter(collection => collection.visible)"  :key="collection.id" class="bg-white rounded-lg shadow-sm p-4 border">
            <a :href="`/collection/${collection.id}`" class="text-lg font-semibold mb-2 text-blue-600 hover:underline">{{ collection.title }}</a>
          </div>
        </div>
      </div>


    </div>
  </div>
</template>
