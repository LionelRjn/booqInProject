<script setup lang="ts">
import {useRoute, useRouter} from "vue-router";
import {ref, watch} from "vue";
import type {BookResponseDTO} from "@/models/book/BookResponseDTO.ts";
import {
  API_ADD_TO_CART,
  API_ADMIN_REMOVE_BOOK,
  API_BOOK_DETAILS, API_BORROWING_DETAILS,
  API_SHIPPING_LABEL_DETAILS,
  API_SUBSCRIBE_BOOK,
  SPA_HOME
} from "@/url.ts";
import i18n from "@/i18n.ts";
import type {ShippingLabelDetails} from "@/models/book/ShippingLabelDetails.ts";
import type {BorrowingDetails} from "@/models/user/BorrowingDetails.ts";

const route = useRoute();
const borrowing = ref<BorrowingDetails | null>(null);
const router = useRouter()

const fetchBorrowingDetails = (newId: string) => {
  fetch(API_BORROWING_DETAILS(newId), {
    method: "GET",
    headers: { "Content-Type": "application/json" },
  })
      .then((resp) =>  {
        if (resp.status == 401) {
          console.log("User not authorized => redirect to login page")
          router.push('/spa/login')
        }
        return resp.json()
      })
      .then((data) => {
        borrowing.value = data;
      });
};

fetchBorrowingDetails(route.params.id.toString());

watch(
    () => route.params.id,
    (newId) => {
      fetchBorrowingDetails(newId.toString());
    }
);

</script>

<template>
  <body class="bg-gray-100">
  <div v-if="!borrowing"></div>
  <div v-else class="max-w-3xl mx-auto bg-white shadow-lg rounded-lg p-6 mt-10">

    <!-- Titre -->
    <h1 class="text-2xl font-semibold text-gray-800 mb-4">Borrowing</h1>

    <!-- Informations sur le livre -->
    <div class="flex items-center space-x-4 border-b pb-4">
      <img v-if="borrowing.book.cover != null" :src="borrowing.book.cover" alt="Book Cover" class="w-24 h-32 object-cover rounded shadow">
      <div v-else class="w-24 h-32 object-cover rounded shadow flex items-center justify-center bg-gray-200 text-gray-500">
        <p>{{$t('book.details.noImage')}}"</p>
      </div>
      <div>
        <h2 class="text-xl font-semibold text-gray-700">{{borrowing.book.title}}</h2>
        <p class="text-gray-500">{{$t('borrowing.details.authorby')}} {{borrowing.book.authorName}}</p>
        <p class="text-gray-600 font-medium">ISBN: <span>{{borrowing.book.isbn10}}</span></p>
      </div>
    </div>

    <!-- Informations sur l'emprunteur et le prêteur -->
    <div class="grid grid-cols-2 gap-6 mt-6">
      <div class="p-4 border rounded-lg bg-gray-50">
        <h3 class="text-lg font-semibold text-gray-700" >{{$t('borrowing.details.borrower')}}</h3>
        <p class="text-gray-600" >{{borrowing.borrower.username}}</p>
        <p class="text-gray-500 text-sm" >{{borrowing.borrower.email}}</p>
      </div>
      <div class="p-4 border rounded-lg bg-gray-50">
        <h3 class="text-lg font-semibold text-gray-700" >{{$t('borrowing.details.lender')}}</h3>
        <p class="text-gray-600" >{{borrowing.lender.username}}</p>
        <p class="text-gray-500 text-sm" >{{borrowing.lender.email}}</p>
      </div>
    </div>

    <!-- Détails de l'emprunt -->
    <div class="mt-6 p-4 border rounded-lg bg-gray-50">
      <h3 class="text-lg font-semibold text-gray-700" >{{$t('borrowing.details.loandetails')}}</h3>
      <p class="text-gray-600">{{$t('borrowing.details.start')}} <span class="font-medium">{{borrowing.startDate}}</span></p>
      <p class="text-gray-600">{{$t('borrowing.details.end')}} <span class="font-medium text-red-500" >{{borrowing.endDate}}</span></p>
      <p class="text-gray-600 mt-2" v-if="borrowing.endDate < new Date()">Status: <span class="font-medium text-green-600" >{{$t('borrowing.details.finished')}}</span></p>
      <p class="text-gray-600 mt-2" v-else>Status: <span class="font-medium text-green-600">{{$t('borrowing.details.active')}}</span></p>
    </div>

  </div>

  </body>
</template>



<style scoped>
</style>
