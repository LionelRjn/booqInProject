<script setup lang="ts">
import {useRoute} from "vue-router";
import {ref, watch} from "vue";
import type {BookDetails} from "@/models/book/BookDetails.ts";
import {API_ADMIN_REMOVE_BOOK, API_BOOK_DETAILS, SPA_BOOK_DETAILS, SPA_HOME} from "@/url.ts";
import router from "@/router";
import i18n from "@/i18n.ts";

const route = useRoute()
const bookDetails = ref<BookDetails | null>(null)

const fetchBookDetails = (newId: string) => {
  fetch(API_BOOK_DETAILS(newId), {
    method: "GET",
    headers: {"Content-Type": "application/json" }
  })
      .then(resp => resp.json())
      .then(data => {
        bookDetails.value = data
      })
}

fetchBookDetails(route.params.id.toString())

watch(
    () => route.params.id,
    (newId, oldId) => {
      fetchBookDetails(newId.toString())
    }
)

const showModal = ref(false);
const showResponseMessage = ref(false);
const modalMessage = ref("");
const responseMessage = ref("");

const openCloseModal = () => {
  showModal.value = !showModal.value;
};

const openCloseResponseMessage = () => {
  showResponseMessage.value = !showResponseMessage.value;
}

const deleteBook = async (id: number) => {
  const response = await fetch(API_ADMIN_REMOVE_BOOK(id.toString()), { method: "POST" });
  console.log(response)
  if (response.ok) {
    responseMessage.value = i18n.global.t('book.delete.response.success');
  } else {
    responseMessage.value = i18n.global.t('book.delete.response.error');
  }

  if (!response.ok) {
    throw new Error("Erreur lors de la suppression");
  }

  openCloseModal();
  openCloseResponseMessage();
};
</script>

<template>
  <body class="bg-gray-100 text-gray-900">

  <div v-if="bookDetails === null"/>
  <div v-else class="container mx-auto px-4 py-10">

    <div class="max-w-3xl mx-auto bg-white shadow-lg rounded-lg overflow-hidden relative">
      <div class="flex flex-col md:flex-row">
        <button
            type="button"
            class="absolute top-2 right-2 bg-red-500 text-white rounded-full p-1 text-xs"
            @click="openCloseModal"
        >
          X
        </button>

        <!-- Fenêtre de confirmation -->
        <div v-if="showModal" class="absolute top-1/3 left-1/2 transform -translate-x-1/2 bg-white p-5 rounded-lg shadow-lg text-center w-96">
          <p class="text-lg">{{ $t('book.delete.confirmation.message') }}</p>
          <div class="mt-4 flex justify-center gap-4">
            <button @click="deleteBook(bookDetails.id)" class="bg-red-500 text-white px-4 py-2 rounded">{{ $t('book.delete.confirmation.yes') }}</button>
            <button @click="openCloseModal" class="bg-gray-300 px-4 py-2 rounded">{{ $t('book.delete.confirmation.no') }}</button>
          </div>
        </div>

        <!-- Réponse requête -->
        <div v-if="showResponseMessage" class="absolute top-1/3 left-1/2 transform -translate-x-1/2 bg-white p-5 rounded-lg shadow-lg text-center w-96">
          <button @click="openCloseResponseMessage" class="absolute top-2 right-2 text-gray-600 hover:text-gray-900">
            ✕
          </button>
            <p class="text-lg">{{ responseMessage }}</p>
            <RouterLink :to="SPA_HOME">
              <p class="bg-blue-500 text-white px-4 py-2 rounded mt-4 inline-block">{{ $t('error.page.homeButton') }}</p>
            </RouterLink>
        </div>

        <div class="md:w-1/3 p-4 flex justify-center">
          <img v-if="bookDetails.cover !== null" :src="bookDetails.cover" alt="Book Cover"
               class="w-48 h-64 object-cover object-center rounded-lg shadow-md flex-shrink-0">
          <div v-else class="w-48 h-64 flex items-center justify-center bg-gray-200 text-gray-500 rounded-lg">
            <p>{{ $t('book.details.noImage') }}</p>
          </div>
        </div>

        <div class="md:w-2/3 p-6">
          <h1 class="text-2xl font-bold mb-2" >{{bookDetails.title}}</h1>
          <p class="text-gray-700 text-sm mb-1"><strong>{{ $t('book.form.authorName') }} :</strong> <span>{{ bookDetails.author.name }}</span></p>
          <p class="text-gray-700 text-sm mb-1"><strong>{{ $t('book.form.isbn') }} :</strong> <span >{{bookDetails.isbn}}</span></p>
          <p class="text-gray-700 text-sm mb-1"><strong>{{ $t('book.form.publisher') }} :</strong> <span >{{bookDetails.publisher}}</span></p>
          <p class="text-gray-700 text-sm mb-3"><strong>{{ $t('book.form.publishedYear') }} :</strong> <span >{{bookDetails.publishedYear}}</span></p>
          <p class="text-gray-700 text-sm mb-3"><strong>{{ $t('book.form.pagesCount') }} :</strong> <span >{{bookDetails.pagesCount}}</span></p>

          <div class="mb-4">
            <strong class="text-gray-800">{{ $t('book.form.categories') }}</strong>
            <div class="flex flex-wrap gap-2 mt-1">
              <span v-for="category in bookDetails.categories" class="bg-blue-100 text-blue-800 text-xs font-semibold px-3 py-1 rounded-lg">
                {{category.name}}
              </span>
            </div>
          </div>

          <p class="text-gray-600 text-sm"><strong >{{ $t('book.form.description') }}</strong></p>
          <p class="text-gray-700 text-sm mt-1" >{{bookDetails.description}}</p>
        </div>
      </div>
    </div>
  </div>
  </body>
</template>

<style scoped>

</style>