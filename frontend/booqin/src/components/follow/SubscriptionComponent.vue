<script setup lang="ts">
import { ref, onMounted } from "vue";
import { API_MY_SUBSCRIPTIONS } from "@/url.ts";
import type { UserDetailsDTO } from "@/models/user/UserDetailsDTO.ts";
import type { BookDetails } from "@/models/book/BookDetails.ts";
import type { CollectionDTO } from "@/models/collection/CollectionDTO.ts";
import type { FollowUserDetailsDTO } from "@/models/follow/FollowUserDetailsDTO.ts";
import {useRouter} from "vue-router";

const user = ref<UserDetailsDTO | null>(null);
const followedUsers = ref<FollowUserDetailsDTO[]>([]);
const followedBooks = ref<BookDetails[]>([]);
const followedCollections = ref<CollectionDTO[]>([]);
const activeTab = ref("users-section");
const router = useRouter()

const fetchSubscriptions = async () => {
  console.log("Fetching subscriptions...");
  try {
    const response = await fetch(API_MY_SUBSCRIPTIONS, {
      method: "GET",
      headers: { "Content-Type": "application/json" },
      credentials: "include",
    });
    if (response.status == 401) {
      console.log("User not authorized => redirect to login page")
      await router.push('/spa/login')
    }
    if (!response.ok) {
      throw new Error("Failed to fetch subscriptions");
    }
    const data = await response.json();

    user.value = data.user;
    followedUsers.value = data.followedUsers;
    followedBooks.value = data.followedBooks;
    followedCollections.value = data.followedCollections;
  } catch (error) {
    console.error("Error fetching subscriptions:", error);
  }
};

const unfollow = async (endpoint: string, id: number) => {
  try {
    const response = await fetch(endpoint, {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      credentials: "include",
      body: new URLSearchParams({ [endpoint.includes("User") ? "followedId" : endpoint.includes("Book") ? "bookId" : "collectionId"]: id.toString() })
    });
    if (!response.ok) {
      throw new Error("Failed to unsubscribe");
    }
    fetchSubscriptions();
  } catch (error) {
    console.error("Error unsubscribing:", error);
  }
};



onMounted(fetchSubscriptions);
</script>

<template>
  <div class="bg-gray-100 min-h-screen p-6">
    <h1 class="text-3xl font-bold mb-6 text-center">Mes Abonnements</h1>

    <div class="flex justify-center mb-6 border-b">
      <button
          class="tab-item px-4 py-2 cursor-pointer"
          :class="{ 'font-bold border-b-2 border-blue-500': activeTab === 'users-section' }"
          @click="activeTab = 'users-section'"
      >
        Utilisateurs
      </button>
      <button
          class="tab-item px-4 py-2 cursor-pointer"
          :class="{ 'font-bold border-b-2 border-blue-500': activeTab === 'books-section' }"
          @click="activeTab = 'books-section'"
      >
        Livres
      </button>
      <button
          class="tab-item px-4 py-2 cursor-pointer"
          :class="{ 'font-bold border-b-2 border-blue-500': activeTab === 'collections-section' }"
          @click="activeTab = 'collections-section'"
      >
        Collections
      </button>
    </div>

    <div v-if="activeTab === 'users-section'" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <div v-for="user in followedUsers" :key="user.id" class="bg-white rounded-lg shadow-md p-4 border relative">
        <a :href="`/users/${user.id}`" class="text-xl font-semibold mb-2 text-blue-600 hover:underline">{{ user.username }}</a>
        <p class="text-gray-600">{{ user.firstname }} {{ user.lastname }}</p>
        <button @click="unfollow('/api/v1/subscribeUser', user.id)" class="absolute top-2 right-2 bg-red-500 text-white rounded-full px-2 py-1">✖</button>
      </div>
      <div v-if="followedUsers.length === 0" class="text-gray-600 text-center col-span-full">Vous ne suivez aucun utilisateur pour le moment.</div>
    </div>

    <div v-if="activeTab === 'books-section'" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <div v-for="book in followedBooks" :key="book.id" class="bg-white rounded-lg shadow-md p-4 border relative">
        <a :href="`/books/${book.id}`" class="text-xl font-semibold mb-2 text-blue-600 hover:underline">{{ book.title }}</a>
        <p class="text-gray-600">{{ book.author.name }}</p>
        <img v-if="book.cover" :src="book.cover" alt="Couverture du livre" class="mt-2 w-full h-48 object-cover">
        <button @click="unfollow('/api/v1/subscribeBook', book.id)" class="absolute top-2 right-2 bg-red-500 text-white rounded-full px-2 py-1">✖</button>
      </div>
      <div v-if="followedBooks.length === 0" class="text-gray-600 text-center col-span-full">Vous ne suivez aucun livre pour le moment.</div>
    </div>

    <div v-if="activeTab === 'collections-section'" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <div v-for="collection in followedCollections" :key="collection.id" class="bg-white rounded-lg shadow-md p-4 border relative">
        <a :href="`/collection/${collection.id}`" class="text-xl font-semibold mb-2 text-blue-600 hover:underline">{{ collection.title }}</a>
        <span class="text-sm font-medium" :class="collection.visible ? 'text-green-500' : 'text-red-500'">
          {{ collection.visible ? 'Publique' : 'Privée' }}
        </span>
        <p class="text-gray-600" v-if="collection.owner">Propriétaire : {{ collection.owner }}</p>
        <button @click="unfollow('/api/v1/subscribeCollection', collection.id)" class="absolute top-2 right-2 bg-red-500 text-white rounded-full px-2 py-1">✖</button>
      </div>
      <div v-if="followedCollections.length === 0" class="text-gray-600 text-center col-span-full">Vous ne suivez aucune collection pour le moment.</div>
    </div>
  </div>
</template>

<style scoped>
.tab-item {
  transition: all 0.3s ease;
}
</style>
