<script setup lang="ts">

import {ref} from "vue";

enum Criteria {
  ALL = "ALL",
  BOOKS = "BOOKS",
  COLLECTIONS = "COLLECTIONS",
  USERS = "USERS",
  AUTHORS = "AUTHORS",
  CATEGORIES = "CATEGORIES"
}

const criterias : Criteria[] = [Criteria.ALL, Criteria.BOOKS, Criteria.COLLECTIONS, Criteria.USERS, Criteria.AUTHORS, Criteria.CATEGORIES]
const selectedCriteria = ref(Criteria.ALL)
const searchContent = ref('')

const onFormSubmit = (event: Event) => {
  event.preventDefault()
  console.log("Submit form")
  // TODO Post request to backend rest api
}

</script>

<template>
  <form class="max-w-lg mx-auto" @submit="onFormSubmit" method="post">
    <div class="flex">
      <label for="search-dropdown" class="mb-2 text-sm font-medium text-gray-900 sr-only dark:text-white"></label>
      <label for="dropdown-button" class="mb-2 text-sm font-medium text-gray-900 sr-only dark:text-white">Search Criteria</label>
      <select v-model="selectedCriteria" id="dropdown-button" class="shrink-0 z-10 inline-flex items-center py-2.5 px-4 text-sm font-medium text-center text-gray-900 bg-gray-100 border border-gray-300 rounded-s-lg hover:bg-gray-200 focus:ring-4 focus:outline-none focus:ring-gray-100 dark:bg-gray-700 dark:hover:bg-gray-600 dark:focus:ring-gray-700 dark:text-white dark:border-gray-600">
        <option v-for="criteria in criterias" :key="criteria" :value="criteria"
                class="inline-flex w-full px-4 py-2 hover:bg-gray-100 dark:hover:bg-gray-600 dark:hover:text-white">{{criteria}}</option>
      </select>
      <div class="relative w-full">
        <input v-model="searchContent" type="search" id="search-dropdown" class="block p-2.5 w-full z-20 text-sm text-gray-900 bg-gray-50 rounded-e-lg border-s-gray-50 border-s-2 border border-gray-300 focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:border-s-gray-700  dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:border-blue-500" placeholder="Search Books, Collections, Users..." required />
        <button type="submit" class="absolute top-0 end-0 p-2.5 text-sm font-medium h-full text-white bg-blue-700 rounded-e-lg border border-blue-700 hover:bg-blue-800 focus:ring-4 focus:outline-none focus:ring-blue-300 dark:bg-blue-600 dark:hover:bg-blue-700 dark:focus:ring-blue-800">
          <svg class="w-4 h-4" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
            <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="m19 19-4-4m0-7A7 7 0 1 1 1 8a7 7 0 0 1 14 0Z"/>
          </svg>
          <span class="sr-only">Search</span>
        </button>
      </div>
    </div>
  </form>
</template>

<style scoped>

</style>