<script setup lang="ts">
import {useRoute} from "vue-router";
import {ref, watch} from "vue";
import type {BookResponseDTO} from "@/models/book/BookResponseDTO.ts";
import {
  API_ADD_TO_CART,
  API_ADMIN_REMOVE_BOOK,
  API_BOOK_DETAILS,
  API_BOOK_NOTIFY,
  API_LEND_BOOK,
  API_SUBSCRIBE_BOOK,
  SPA_COLLECTION_TO_LEND,
  SPA_HOME
} from "@/url.ts";
import i18n from "@/i18n.ts";
import router from "@/router";
import CommentsSection from "@/components/comments/CommentsSection.vue";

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

const closeToast = (id:string) => {
  let toast = document.getElementById(id);
  toast?.classList.replace("visible", "hidden");
}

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
          let successToast = document.getElementById("toast-success");
          successToast?.classList.replace("hidden", "visible");
          setTimeout(() => closeToast("toast-success"), 10_000);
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

// Delete the book

const showModal = ref(false);
const showResponseMessage = ref(false);
const modalMessage = ref("");
const responseMessage = ref("");
const removable = ref(true); // TODO: false for normal user, and hide every other buttons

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
    removable.value = false;
    responseMessage.value = i18n.global.t('book.delete.response.success');
  } else {
    responseMessage.value = i18n.global.t('book.delete.response.error');
  }

  openCloseModal();
  openCloseResponseMessage();
};

// Lend the book

const showLendForm = ref(false);
const quantity = ref<number>(1);
const errorLendMessage = ref<string | null>(null);

const toggleLendForm = () => {
  showLendForm.value = !showLendForm.value;
};

const submitLendForm = async () => {
  errorLendMessage.value = null;
  const response = await fetch(API_LEND_BOOK(bookResponse.value!.book.id.toString()), {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ quantity: quantity.value }),
    //credentials: "include",
  });

  if (response.ok) {
    await router.push(SPA_COLLECTION_TO_LEND);
  } else {
    //quantity.value = 1;
    //showLendForm.value = false;
    errorLendMessage.value = await response.text();
  }
};

// Waiting list

const isRegistered = ref(false);

const submitWaitingListForm = async () => {
  isRegistered.value = bookResponse.value!.book.registeredWaitingList;
  const id = bookResponse.value!.book.id;
  const response = await fetch(API_BOOK_NOTIFY(id.toString()), { method: "POST" });
  if (response.ok) {
    bookResponse.value!.book.registeredWaitingList = !bookResponse.value!.book.registeredWaitingList;
  } else {
    console.log(response)
  }
}

</script>

<template>
  <div class="bg-gray-100 min-h-screen py-10 px-4">
    <div v-if="bookResponse === null" />
    <div v-else class="max-w-4xl mx-auto bg-white shadow-lg rounded-lg overflow-hidden relative">
      <div class="flex flex-col md:flex-row">
        <button
            v-if="removable"
            type="button"
            class="absolute top-2 right-2 px-2 py-1 bg-red-600 text-white text-sm rounded hover:bg-red-500"
            @click="openCloseModal"
        >
          ✖
        </button>

        <!-- Fenêtre de confirmation -->
        <div v-if="showModal" class="fixed inset-0 flex items-center justify-center bg-black/50">
          <div class="bg-white p-5 rounded-lg shadow-lg text-center">
            <p class="text-lg">{{ $t('book.delete.confirmation.message') }}</p>
            <div class="mt-4 flex justify-center gap-4">
              <button @click="deleteBook(bookResponse.book.id)" class="bg-red-500 text-white px-4 py-2 rounded">{{ $t('book.delete.confirmation.yes') }}</button>
              <button @click="openCloseModal" class="bg-gray-300 px-4 py-2 rounded">{{ $t('book.delete.confirmation.no') }}</button>
            </div>
          </div>
        </div>

        <!-- Réponse requête -->
        <div v-if="showResponseMessage" class="fixed inset-0 flex items-center justify-center bg-black/50">
          <div class="bg-white p-5 rounded-lg shadow-lg text-center relative w-96">
            <button @click="openCloseResponseMessage" class="absolute top-2 right-2 text-gray-600 hover:text-gray-900">
              ✖
            </button>

            <p class="text-lg">{{ responseMessage }}</p>
            <RouterLink :to="SPA_HOME">
              <p class="bg-blue-500 text-white px-4 py-2 rounded mt-4 inline-block">
                {{ $t('error.page.homeButton') }}
              </p>
            </RouterLink>
          </div>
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
            <p>{{ $t('book.details.noImage') }}</p>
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
          <div v-if="bookResponse.book.availableCopies > 0" class="w-full">
            <button @click="addToCart" class="w-full text-center mt-2 px-4 py-2 rounded bg-blue-600 text-white">
              {{ $t('book.detailspage.buttons.borrow')}}
            </button>
            <p v-if="error != null" style="color: red"> An error has occurred : {{error}}</p>
          </div>
          <div v-else class="w-full">
            <form @submit.prevent="submitWaitingListForm"
                  class="w-full mt-4">

              <button
                  type="submit"
                  class="w-full text-center block bg-gray-500 hover:bg-gray-600 text-white px-4 py-2 rounded">
                {{ bookResponse.book.registeredWaitingList ? $t('book.detailspage.buttons.unnotify') : $t('book.detailspage.buttons.notify') }}
              </button>
            </form>
          </div>

          <button
              @click="toggleLendForm"
              class="w-full text-center mt-2 px-4 py-2 rounded hover:bg-green-600 transition duration-200 bg-green-500 text-white"
          >
            {{ $t('button.lend.label') }}
          </button>

          <!-- Lend form -->
          <div v-if="showLendForm" class="mt-2">
            <form @submit.prevent="submitLendForm">
              <input
                  v-model="quantity"
                  type="number"
                  min="1"
                  max="100"
                  required
                  class="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  placeholder="Nombre d'exemplaires"
              />
              <p v-if="errorLendMessage" class="mt-2 text-sm text-red-600">
                {{ errorLendMessage }}
              </p>
              <button
                  type="submit"
                  class="mt-4 inline-block bg-blue-500 text-white hover:bg-blue-600 px-4 py-2 rounded"
              >
                {{ $t('button.confirm.label') }}
              </button>
            </form>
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

  <div id="toast-success" class="hidden fixed top-5 right-5 items-center w-full max-w-xs p-4 mb-4 text-gray-500 bg-white rounded-lg shadow-sm dark:text-gray-400 dark:bg-gray-800" role="alert">
    <div class="inline-flex items-center justify-center shrink-0 w-8 h-8 text-green-500 bg-green-100 rounded-lg dark:bg-green-800 dark:text-green-200">
      <svg class="w-5 h-5" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="currentColor" viewBox="0 0 20 20">
        <path d="M10 .5a9.5 9.5 0 1 0 9.5 9.5A9.51 9.51 0 0 0 10 .5Zm3.707 8.207-4 4a1 1 0 0 1-1.414 0l-2-2a1 1 0 0 1 1.414-1.414L9 10.586l3.293-3.293a1 1 0 0 1 1.414 1.414Z"/>
      </svg>
      <span class="sr-only">Check icon</span>
    </div>

    <p class="ms-3 text-sm font-normal"> {{$t('cart.added.success')}}</p>
    <button type="button" @click="closeToast('toast-success')" class="ms-auto -mx-1.5 -my-1.5 bg-white text-gray-400 hover:text-gray-900 rounded-lg focus:ring-2 focus:ring-gray-300 p-1.5 hover:bg-gray-100 inline-flex items-center justify-center h-8 w-8 dark:text-gray-500 dark:hover:text-white dark:bg-gray-800 dark:hover:bg-gray-700" data-dismiss-target="#toast-success" aria-label="Close">
      <span class="sr-only">Close</span>
      <svg class="w-3 h-3" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 14 14">
        <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="m1 1 6 6m0 0 6 6M7 7l6-6M7 7l-6 6"/>
      </svg>
    </button>
  </div>
</template>



<style scoped></style>
