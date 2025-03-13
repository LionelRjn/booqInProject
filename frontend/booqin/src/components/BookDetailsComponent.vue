<script setup lang="ts">
import {useRoute} from "vue-router";
import {ref, watch} from "vue";
import {type BookDetails} from "@/models/book/BookDetails.ts";
import {API_ADD_TO_CART, API_BOOK_DETAILS} from "@/url.ts";

const route = useRoute()
const bookDetails = ref<BookDetails | null>(null)
const error = ref<string | null>(null)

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

const addToCart = () => {
  fetch(API_ADD_TO_CART(bookDetails.value!.id.toString()), {
    method: "POST",
    headers: {"Content-Type": "application/json" }
  })
      .then(resp => {
        if (resp.status !== 201) {
          error.value = "Code : " + resp.status.toString() + (resp.statusText.length > 0) ? " Status text : " + resp.statusText : ""
          return bookDetails.value
        } else{
          // TODO Toast for success
          return resp.json()
        }
      })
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
</script>

<template>
  <body class="bg-gray-100 text-gray-900">

  <div v-if="bookDetails === null"/>
  <div v-else class="container mx-auto px-4 py-10">

    <div class="max-w-3xl mx-auto bg-white shadow-lg rounded-lg overflow-hidden">
      <div class="flex flex-col md:flex-row">

        <div class="md:w-1/3 p-4 flex justify-center">
          <img v-if="bookDetails.cover !== null" :src="bookDetails.cover" alt="Book Cover"
               class="w-48 h-auto rounded-lg shadow-md">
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

          <div v-if="bookDetails.loanableBooksQuantity > 0">
            <button v-if="bookDetails.loanableBooksQuantity > 0" @click="addToCart" class="mt-4 inline-block bg-blue-600 text-white px-4 py-2 rounded">
              {{ $t('book.detailspage.buttons.borrow')}}
            </button>
            <p v-if="error != null" style="color: red"> An error has occurred : {{error}}</p>
          </div>

        </div>
      </div>
    </div>
  </div>
  </body>
</template>

<style scoped>

</style>