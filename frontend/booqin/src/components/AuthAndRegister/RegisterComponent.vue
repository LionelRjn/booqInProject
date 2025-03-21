<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { API_REGISTER_USER, SPA_VALIDATE } from "@/url.ts";

const router = useRouter();
const user = reactive({
  username: "",
  firstname: "",
  lastname: "",
  email: "",
  password: "",
});

const address = reactive({
  streetNumber: "",
  streetName: "",
  zipCode: "",
  city: "",
  country: "",
});

const countries = ["FRANCE", "SPAIN", "GERMANY", "USA", "UK"];
const errorMessage = ref("");

const validateForm = () => {
  // Expressions régulières pour les champs de texte
  const namePattern = /^[a-zA-ZÀ-ÿ]+$/; // Permet uniquement des lettres (avec accents)
  const usernamePattern = /^[a-zA-ZÀ-ÿ]+$/; // Permet uniquement des lettres (avec accents)


  // 1. Validation du nom (prénom)
  if (!namePattern.test(user.firstname)) {
    errorMessage.value = "Le prénom ne peut contenir que des lettres.";
    return false;
  }

  // 2. Validation du nom de famille
  if (!namePattern.test(user.lastname)) {
    errorMessage.value = "Le nom ne peut contenir que des lettres.";
    return false;
  }

  // 3. Validation du nom d'utilisateur
  if (!usernamePattern.test(user.username)) {
    errorMessage.value = "Le nom d'utilisateur ne peut contenir que des lettres.";
    return false;
  }

  // 4. Validation du numéro de rue (doit être un nombre positif)
  const streetNumber = Number(address.streetNumber);
  if (isNaN(streetNumber) || streetNumber < 0) {
    errorMessage.value = "Le numéro de rue ne peut pas être négatif ou invalide.";
    return false;
  }

  // 5. Validation du code postal (doit être un nombre positif)
  const zipCode = Number(address.zipCode);
  if (isNaN(zipCode) || zipCode < 0) {
    errorMessage.value = "Le code postal ne peut pas être négatif ou invalide.";
    return false;
  }



  return true;
};


const register = async () => {
  if (!validateForm()) return;

  errorMessage.value = "";
  try {
    const response = await fetch(API_REGISTER_USER, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        ...user,
        address: { ...address },
      }),
    });

    if (!response.ok) {
      const errorData = await response.json();
      console.error("Erreur lors de l'inscription:", errorData);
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
  <div class="bg-gray-100 min-h-screen flex items-center justify-center pt-20">
    <div class="bg-white p-6 rounded-lg shadow-lg w-80 sm:w-96">
      <h1 class="text-xl sm:text-2xl font-semibold text-gray-700 text-center">Inscription</h1>
      <form @submit.prevent="register" class="mt-4">
        <div v-for="(label, field) in { username: 'Nom d\'utilisateur', firstname: 'Prénom', lastname: 'Nom', email: 'Email', password: 'Mot de passe' }" :key="field" class="mb-3">
          <label :for="field" class="block text-left text-gray-600 text-sm">{{ label }} :</label>
          <input v-model="user[field]" :type="field === 'password' ? 'password' : 'text'" :id="field" required class="w-full p-2 border border-gray-300 rounded mt-1 text-sm focus:ring-2 focus:ring-blue-400">
        </div>

        <h2 class="text-md font-semibold text-gray-700 mt-3">Adresse</h2>
        <div v-for="(label, field) in { streetNumber: 'Numéro de rue', streetName: 'Nom de la rue', zipCode: 'Code postal', city: 'Ville' }" :key="field" class="mb-3">
          <label :for="field" class="block text-left text-gray-600 text-sm">{{ label }} :</label>
          <input v-model="address[field]" type="text" :id="field" required class="w-full p-2 border border-gray-300 rounded mt-1 text-sm focus:ring-2 focus:ring-blue-400">
        </div>

        <div class="mb-3">
          <label for="country" class="block text-left text-gray-600 text-sm">Pays :</label>
          <select v-model="address.country" id="country" required class="w-full p-2 border border-gray-300 rounded mt-1 text-sm focus:ring-2 focus:ring-blue-400">
            <option value="" disabled>Sélectionner un pays</option>
            <option v-for="c in countries" :key="c" :value="c">{{ c }}</option>
          </select>
        </div>

        <p v-if="errorMessage" class="text-red-500 text-sm mt-2">{{ errorMessage }}</p>
        <button type="submit" class="w-full bg-blue-500 text-white p-2 rounded mt-4 hover:bg-blue-600 text-sm">S'inscrire</button>
      </form>
      <div class="mt-3 text-xs text-gray-600 text-center">
        <p>Déjà un compte ? <a href="/login" class="text-blue-500 hover:underline">Connexion</a></p>
      </div>
    </div>
  </div>
</template>
