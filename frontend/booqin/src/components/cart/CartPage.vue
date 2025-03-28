<script setup lang="ts">

import type {BookDetails} from "@/models/book/BookDetails.ts";
import {onMounted, ref, type Ref} from "vue";
import {API_GET_CART, API_REMOVE_FROM_CART} from "@/url.ts";
import {useRouter} from "vue-router";

interface CartDetails {
  id: number,
  items: BookDetails[]
}

onMounted(() => {
  fetchUserCart();
});
const cart: Ref<CartDetails, CartDetails> = ref({id : 0, items : []})
const router = useRouter()

const fetchUserCart = () => {
  fetch(API_GET_CART, {
    method: "GET",
    headers: {"Content-Type": "application/json" }
  })
      .then(resp => {
        if (resp.status == 401) {
          console.log("User not authorized => redirect to login page")
          router.push('/spa/login')
        }
        return resp.json()
      })
      .then(data => {
        cart.value = data
      })
};

const removeBookFromCart = (bookId: string) => {
  fetch(API_REMOVE_FROM_CART(bookId), {
    method: "POST",
    headers: {"Content-Type": "application/json" }
  })
      .then(resp => resp.json())
      .then(data => {
        cart.value = data
      })
}

</script>

<template>

  <body class="bg-gray-100">

  <div class="container mx-auto p-6" v-if="cart.items.length > 0">
    <h1 class="text-3xl font-bold mb-6 text-center">{{ $t('cart.page.present')}}</h1>

    <div class="bg-white shadow-lg rounded-lg p-6">
      <table class="w-full text-left border-collapse">
        <thead>
        <tr class="bg-gray-200">
          <th class="p-4">{{ $t('cart.table.book')}}</th>
          <th class="p-4">{{ $t('cart.table.price')}}</th>
          <th class="p-4">{{ $t('cart.table.actions')}}</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="book in cart.items" class="border-b">
          <td class="p-4 flex items-center">
            <img v-if="book.cover != null" :src="book.cover" alt="Book Cover"
                 class="w-48 h-64 object-cover object-center rounded-lg shadow-md flex-shrink-0">
            <div v-else class="w-48 h-64 flex items-center justify-center bg-gray-200 text-gray-500 rounded-lg">
              <p>{{$t('book.details.noImage')}}</p>
            </div>
            <span class="font-semibold" style="padding-left: 10px">{{book.title}}</span>
          </td>
          <td class="p-4 font-semibold text-green-600">{{$t('cart.bookprice')}}</td>
          <td class="p-4">
            <button type="button" @click="removeBookFromCart(''+book.id)" class="bg-red-500 hover:bg-red-600 text-white px-4 py-2 rounded">
              ❌ Remove
            </button>
          </td>
        </tr>
        </tbody>
      </table>

      <div class="flex justify-between items-center mt-6">
                <span class="text-xl font-bold">
                    Total: <span class="text-green-600">{{'$' + (6 * cart.items.length)}}</span>
                </span>
        <RouterLink :to="{name: 'payment-form'}" class="bg-blue-600 hover:bg-blue-700 text-white px-6 py-3 rounded font-semibold">
          ✅ Proceed to Checkout
        </RouterLink>
      </div>
    </div>
  </div>

  <div class="container mx-auto p-6" v-else>
    <h1 class="text-3xl font-bold mb-6 text-center">{{ $t('cart.page.empty')}}</h1>
  </div>
  </body>
</template>

<style scoped>

</style>