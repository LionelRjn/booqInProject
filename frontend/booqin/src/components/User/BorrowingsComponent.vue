<script setup lang="ts">

import {onMounted, ref, type Ref} from "vue";
import {API_BORROWING_REQUESTS, API_BORROWINGS, SPA_BORROWING_DETAILS, SPA_SHIPPING_LABEL_DETAILS} from "@/url.ts";
import type {BorrowingsResponse} from "@/models/book/BorrowingsDetails.ts";
import {useRouter} from "vue-router";

onMounted(() => {
  fetchUserBorrowings();
});
const borrowingsResponse: Ref<BorrowingsResponse, BorrowingsResponse> = ref({borrowings : []})
const router = useRouter()

const fetchUserBorrowings = () => {
  fetch(API_BORROWINGS, {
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
        borrowingsResponse.value = data
      })
};

</script>

<template>

  <div v-if="borrowingsResponse.borrowings.length > 0" id="borrowings" class="visible">
    <div class="relative overflow-x-auto">
      <table class="w-full text-sm text-left rtl:text-right text-gray-500 dark:text-gray-400">
        <thead class="text-xs text-gray-700 uppercase bg-gray-50 dark:bg-gray-700 dark:text-gray-400">
        <tr>
          <th scope="col" class="px-6 py-3">
            {{ $t('user.borrowings.table.owner')}}
          </th>
          <th scope="col" class="px-6 py-3">
            {{ $t('user.borrowings.table.bookName')}}
          </th>
          <th scope="col" class="px-6 py-3">
            {{ $t('user.borrowings.table.startDate')}}
          </th>
          <th scope="col" class="px-6 py-3">
            {{ $t('user.borrowings.table.endDate')}}
          </th>
        </tr>
        </thead>
        <tbody>
        <tr class="bg-white border-b dark:bg-gray-800 dark:border-gray-700 border-gray-200" v-for="b in borrowingsResponse.borrowings">
          <td class="px-6 py-4">
            <RouterLink :to="SPA_BORROWING_DETAILS(b.id.toString())"> {{ b.owner.username }} </RouterLink>
          </td>
          <th scope="row" class="px-6 py-4 font-medium text-gray-900 whitespace-nowrap dark:text-white">
            <RouterLink :to="SPA_BORROWING_DETAILS(b.id.toString())">{{ b.bookName }} </RouterLink>
          </th>
          <td class="px-6 py-4">
            <RouterLink :to="SPA_BORROWING_DETAILS(b.id.toString())"> {{b.startDate}} </RouterLink>
          </td>
          <td class="px-6 py-4">
            <RouterLink :to="SPA_BORROWING_DETAILS(b.id.toString())">{{b.endDate}} </RouterLink>
          </td>
        </tr>
        </tbody>
      </table>
    </div>

  </div>
</template>

<style scoped>

</style>