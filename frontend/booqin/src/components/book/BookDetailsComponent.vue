<script setup lang="ts">
import {useRoute} from "vue-router";
import {ref, watch} from "vue";
import type {BookResponseDTO} from "@/models/book/BookResponseDTO.ts";
import {API_ADD_TO_CART, API_ADMIN_REMOVE_BOOK, API_BOOK_DETAILS, API_SUBSCRIBE_BOOK, SPA_HOME} from "@/url.ts";
import i18n from "@/i18n.ts";

const route = useRoute();
const bookResponse = ref<BookResponseDTO | null>(null);
const error = ref<string | null>(null)

const fetchBookDetails = (newId: string) => {
  fetch(API_BOOK_DETAILS(newId), {
    method: "GET",
    headers: { "Content-Type": "application/json" },
  })
      .then((resp) => resp.json())
      .then((data) => {
        console.log("Response : " + JSON.stringify(data))
        bookResponse.value = data;
      });
};

const toggleSubscription = async () => {
  if (!bookResponse.value) return;

  const bookId = bookResponse.value.book.id;
  const url = `${API_SUBSCRIBE_BOOK}?bookId=${bookId}`;

  const response = await fetch(url, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
  });

  if (response.ok) {
    bookResponse.value.isFollowing = !bookResponse.value.isFollowing;
    bookResponse.value.followText = bookResponse.value.isFollowing ? "Se désabonner" : "S'abonner";
  }
};
const addToCart = () => {
  fetch(API_ADD_TO_CART(bookResponse.value!.book.id.toString()), {
    method: "POST",
    headers: {"Content-Type": "application/json" }
  })
      .then(resp => {
        if (resp.status !== 201) {
          error.value = "Code : " + resp.status.toString() + (resp.statusText.length > 0) ? " Status text : " + resp.statusText : ""
          return bookResponse.value!.book
        } else{
          // TODO Toast for success
          return resp.json()
        }
      })
      .then(data => {
        bookResponse.value = {isFollowing: bookResponse.value!.isFollowing, followText: bookResponse.value!.followText, book: data}
      })

}

fetchBookDetails(route.params.id.toString());

watch(
    () => route.params.id,
    (newId) => {
      fetchBookDetails(newId.toString());
    }
);

function toggleModal() {
  document.getElementById("collectionModal")?.classList.toggle("hidden");
}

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
  <div class="bg-gray-100 min-h-screen py-10 px-4">
    <div v-if="bookResponse === null" />
    <div v-else class="max-w-4xl mx-auto bg-white shadow-lg rounded-lg overflow-hidden relative">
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
            <button @click="deleteBook(bookResponse.book.id)" class="bg-red-500 text-white px-4 py-2 rounded">{{ $t('book.delete.confirmation.yes') }}</button>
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

        <!-- Colonne gauche : Image et actions -->
        <div class="md:w-1/3 p-6 flex flex-col items-center">
          <img
              v-if="bookResponse.book.cover"
              :src="bookResponse.book.cover"
              alt="Book Cover"
              class="w-48 h-auto rounded-lg shadow-md"
          />
          <div v-else class="w-48 h-64 flex items-center justify-center bg-gray-200 text-gray-500 rounded-lg">
            <p>Pas d'image</p>
          </div>

          <button
              class="w-full mt-4 py-2 rounded-full bg-blue-500 text-white hover:bg-blue-600 transition duration-200"
              @click="toggleSubscription"
          >
            {{ bookResponse.followText }}
          </button>

          <button
              class="w-full mt-2 text-center bg-gray-600 text-white px-4 py-2 rounded"
              @click="toggleModal"
          >
            Ajouter à une collection
          </button>
          <div v-if="bookResponse.book.availableCopies > 0">
            <button @click="addToCart" class="w-full mt-4 inline-block bg-blue-600 text-white px-4 py-2 rounded">
              {{ $t('book.detailspage.buttons.borrow')}}
            </button>
            <p v-if="error != null" style="color: red"> An error has occurred : {{error}}</p>
          </div>
        </div>

        <!-- Colonne droite : Infos du livre -->
        <div class="md:w-2/3 p-6">
          <h1 class="text-2xl font-bold mb-2">{{ bookResponse.book.title }}</h1>
          <p class="text-gray-700 text-sm mb-1">
            <strong>{{ $t('book.form.authorName') }} :</strong> {{ bookResponse.book.author.name }}
          </p>
          <p class="text-gray-700 text-sm mb-1">
            <strong>{{ $t('book.form.isbn10') }} :</strong> {{ bookResponse.book.isbn10 }}
          </p>
          <p class="text-gray-700 text-sm mb-1">
            <strong>{{ $t('book.form.isbn13') }} :</strong> {{ bookResponse.book.isbn13 }}
          </p>
          <p class="text-gray-700 text-sm mb-1">
            <strong>{{ $t('book.form.publisher') }} :</strong> {{ bookResponse.book.publisher }}
          </p>
          <p class="text-gray-700 text-sm mb-3">
            <strong>{{ $t('book.form.publishedYear') }} :</strong> {{ bookResponse.book.publishedYear }}
          </p>
          <p class="text-gray-700 text-sm mb-3">
            <strong>{{ $t('book.form.pagesCount') }} :</strong> {{ bookResponse.book.pagesCount }}
          </p>

          <div class="mb-4">
            <strong class="text-gray-800">{{ $t('book.form.categories') }}</strong>
            <div class="flex flex-wrap gap-2 mt-1">
              <span
                  v-for="category in bookResponse.book.categories"
                  :key="category.name"
                  class="bg-blue-100 text-blue-800 text-xs font-semibold px-3 py-1 rounded-lg"
              >
                {{ category.name }}
              </span>
            </div>
          </div>

          <p class="text-gray-600 text-sm">
            <strong>{{ $t('book.form.description') }}</strong>
          </p>
          <p class="text-gray-700 text-sm mt-1">{{ bookResponse.book.description }}</p>
        </div>
      </div>
    </div>

    <!-- Modal pour ajouter à une collection -->
    <div id="collectionModal" class="fixed inset-0 bg-gray-900 bg-opacity-50 flex items-center justify-center hidden">
      <div class="bg-white p-6 rounded-lg shadow-lg w-96">
        <h2 class="text-xl font-bold mb-4">Ajouter à une collection</h2>
        <div class="mb-4">
          <label class="flex items-center space-x-2">
            <input type="checkbox" class="form-checkbox text-blue-600" />
            <span class="text-gray-800">Nom de la collection</span>
          </label>
        </div>
        <button class="mt-4 bg-gray-600 text-white px-4 py-2 rounded" @click="toggleModal">
          Fermer
        </button>
      </div>
    </div>
  </div>
</template>



<style scoped></style>
