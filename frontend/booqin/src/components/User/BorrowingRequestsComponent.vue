<script setup lang="ts">

import {onMounted, ref, type Ref} from "vue";
import {API_BORROWING_REQUESTS, SPA_SHIPPING_LABEL_DETAILS} from "@/url.ts";
import type {BorrowingRequestsResponse} from "@/models/book/BorrowingRequestsDetails.ts";
import {useRouter} from "vue-router";

onMounted(() => {
  fetchUserBorrowingRequests();
});
const borrowingRequestsResponse: Ref<BorrowingRequestsResponse, BorrowingRequestsResponse> = ref({borrowingRequests : []})
const router = useRouter()

const fetchUserBorrowingRequests = () => {
  fetch(API_BORROWING_REQUESTS, {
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
            {{ $t('user.borrowingrequests.table.borrower')}}
          </th>
          <th scope="col" class="px-6 py-3">
            {{ $t('user.borrowingrequests.table.bookName')}}
          </th>
          <th scope="col" class="px-6 py-3">
            {{ $t('user.borrowingrequests.table.startDate')}}
          </th>
          <th scope="col" class="px-6 py-3">
            {{ $t('user.borrowingrequests.table.endDate')}}
          </th>
        </tr>
        </thead>
        <tbody>
          <tr class="bg-white border-b dark:bg-gray-800 dark:border-gray-700 border-gray-200" v-for="b in borrowingRequestsResponse.borrowingRequests">
            <td class="px-6 py-4">
              <RouterLink :to="SPA_SHIPPING_LABEL_DETAILS(b.shippingLabelId.toString())"> {{ b.borrower.username }} </RouterLink>
            </td>
            <th scope="row" class="px-6 py-4 font-medium text-gray-900 whitespace-nowrap dark:text-white">
              <RouterLink :to="SPA_SHIPPING_LABEL_DETAILS(b.shippingLabelId.toString())">{{ b.bookName }} </RouterLink>
            </th>
            <td class="px-6 py-4">
              <RouterLink :to="SPA_SHIPPING_LABEL_DETAILS(b.shippingLabelId.toString())"> {{b.startDate}} </RouterLink>
            </td>
            <td class="px-6 py-4">
              <RouterLink :to="SPA_SHIPPING_LABEL_DETAILS(b.shippingLabelId.toString())">{{b.endDate}} </RouterLink>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

  </div>
</template>

<style scoped>

</style>