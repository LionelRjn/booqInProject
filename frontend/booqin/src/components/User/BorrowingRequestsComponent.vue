<script setup lang="ts">

import {onMounted, ref, type Ref} from "vue";
import {API_BORROWING_REQUESTS} from "@/url.ts";
import type {BorrowingRequestsResponse} from "@/models/book/BorrowingRequestsDetails.ts";

onMounted(() => {
  fetchUserBorrowingRequests();
});
const borrowingRequestsResponse: Ref<BorrowingRequestsResponse, BorrowingRequestsResponse> = ref({borrowingRequests : []})


const fetchUserBorrowingRequests = () => {
  fetch(API_BORROWING_REQUESTS, {
    method: "GET",
    headers: {"Content-Type": "application/json" }
  })
      .then(resp => resp.json())
      .then(data => {
        borrowingRequestsResponse.value = data
      })
};

</script>

<template>

  <div v-if="borrowingRequestsResponse.borrowingRequests.length > 0" id="borrowing-requests" class="visible">
    <div class="relative overflow-x-auto">
      <table class="w-full text-sm text-left rtl:text-right text-gray-500 dark:text-gray-400">
        <thead class="text-xs text-gray-700 uppercase bg-gray-50 dark:bg-gray-700 dark:text-gray-400">
        <tr>
          <th scope="col" class="px-6 py-3">
            Book name
          </th>
          <th scope="col" class="px-6 py-3">
            Status
          </th>
          <th scope="col" class="px-6 py-3">
            Start Date
          </th>
          <th scope="col" class="px-6 py-3">
            End Date
          </th>
        </tr>
        </thead>
        <tbody>
        <tr class="bg-white border-b dark:bg-gray-800 dark:border-gray-700 border-gray-200" v-for="b in borrowingRequestsResponse.borrowingRequests">
          <th scope="row" class="px-6 py-4 font-medium text-gray-900 whitespace-nowrap dark:text-white"> {{ b.bookName }} </th>
          <td class="px-6 py-4"> {{ b.loanStatus }} </td>
          <td class="px-6 py-4"> {{b.startDate}} </td>
          <td class="px-6 py-4"> {{b.endDate}} </td>
        </tr>
        </tbody>
      </table>
    </div>

  </div>
</template>

<style scoped>

</style>