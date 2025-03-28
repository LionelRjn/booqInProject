<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";

const router = useRouter();
const user = ref({
  username: "",
  firstname: "",
  lastname: "",
  email: "",
  address: {
    streetNumber: 0,
    streetName: "",
    zipCode: 0,
    city: "",
    country: ""
  },
  active: false,
});

const fetchUserDetails = async () => {
  try {
    const response = await fetch("http://localhost:8080/api/v1/profile", {
      method: "GET",
      headers: { "Content-Type": "application/json" },
    });
    if (response.status == 401) {
      console.log("User not authorized => redirect to login page")
      await router.push('/spa/login')
    }
    if (response.ok) {
      const data = await response.json();
      console.log("Données reçues :", data);
      user.value = data;
    } else {
      console.error("Erreur lors de la récupération des détails de l'utilisateur");
    }
  } catch (error) {
    console.error("Erreur de connexion au serveur");
  }
};

onMounted(() => {
  fetchUserDetails();
});
</script>

<template>
  <body class="bg-gray-100 h-screen flex items-center justify-center">
  <div class="bg-white p-6 rounded-lg shadow-lg w-full max-w-lg">
    <h2 class="text-3xl font-semibold text-center text-gray-800 mb-4">Détails de l'utilisateur</h2>

    <div class="space-y-1">
      <div class="flex justify-between items-center text-sm">
        <span class="text-gray-600 font-medium">Nom d'utilisateur:</span>
        <span class="text-gray-800">{{ user.username }}</span>
      </div>

      <div class="flex justify-between items-center text-sm">
        <span class="text-gray-600 font-medium">Prénom:</span>
        <span class="text-gray-800">{{ user.firstname }}</span>
      </div>

      <div class="flex justify-between items-center text-sm">
        <span class="text-gray-600 font-medium">Nom:</span>
        <span class="text-gray-800">{{ user.lastname }}</span>
      </div>

      <div class="flex justify-between items-center text-sm">
        <span class="text-gray-600 font-medium">Email:</span>
        <span class="text-gray-800">{{ user.email }}</span>
      </div>

      <div class="flex justify-between items-center text-sm" v-if="user.address">
        <span class="text-gray-600 font-medium">Adresse:</span>
        <span class="text-gray-800">
    {{ user.address.streetNumber }} {{ user.address.streetName }},
    {{ user.address.zipCode }} {{ user.address.city }},
    {{ user.address.country }}
  </span>
      </div>


    </div>
  </div>
  </body>
</template>

<style scoped></style>
