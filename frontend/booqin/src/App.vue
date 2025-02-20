<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
import HelloWorld from './components/HelloWorld.vue'
import SearchBar from "@/components/SearchBar.vue";
import SearchResultComponent from "@/components/SearchResultComponent.vue";
import {type Ref, ref} from "vue";
import type {SearchResult} from "@/models/search/SearchResult.ts";

const API_URL = "http://localhost:8080/v1/"
const searchResult: Ref<SearchResult, SearchResult> = ref({books:[], users:[], collections:[]})
const computedSearchOnce = ref(false)

const onSearch = (searchContent:string, selectedCriteria:number) => {
  fetch(API_URL + "search", {
    method: "POST",
    headers: {"Content-Type": "application/json" },
    body: JSON.stringify({content: searchContent, criteria:selectedCriteria})
  })
      .then(resp => resp.json())
      .then(data => {
        searchResult.value = data
        computedSearchOnce.value = true
      })
}
</script>

<template>
  <header>
    <nav class="bg-white border-gray-200 dark:bg-gray-900">
      <div class="max-w-screen-xl flex flex-wrap items-center justify-between mx-auto p-4">
        <a href="/index.html" class="flex items-center space-x-3 rtl:space-x-reverse">
          <span class="self-center text-2xl font-semibold whitespace-nowrap dark:text-white">BooqIn</span>
        </a>
        <button data-collapse-toggle="navbar-default" type="button" class="inline-flex items-center p-2 w-10 h-10 justify-center text-sm text-gray-500 rounded-lg md:hidden hover:bg-gray-100 focus:outline-none focus:ring-2 focus:ring-gray-200 dark:text-gray-400 dark:hover:bg-gray-700 dark:focus:ring-gray-600" aria-controls="navbar-default" aria-expanded="false">
          <span class="sr-only">Open main menu</span>
          <svg class="w-5 h-5" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 17 14">
            <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M1 1h15M1 7h15M1 13h15"/>
          </svg>
        </button>
        <div class="hidden w-full md:block md:w-auto" id="navbar-default">
          <ul class="font-medium flex flex-col p-4 md:p-0 mt-4 border border-gray-100 rounded-lg bg-gray-50 md:flex-row md:space-x-8 rtl:space-x-reverse md:mt-0 md:border-0 md:bg-white dark:bg-gray-800 md:dark:bg-gray-900 dark:border-gray-700">
            <li>
              <a href="/index.html" class="block py-2 px-3 text-white bg-blue-700 rounded-sm md:bg-transparent md:text-blue-700 md:p-0 dark:text-white md:dark:text-blue-500"
                 aria-current="page">Home</a>
            </li>
            <li>
              <a href="#" class="block py-2 px-3 text-gray-900 rounded-sm hover:bg-gray-100 md:hover:bg-transparent md:border-0 md:hover:text-blue-700 md:p-0 dark:text-white md:dark:hover:text-blue-500
                    dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent">Profile</a>
            </li>
          </ul>
        </div>
      </div>
    </nav>

    <SearchBar @onSearch="(content, criteria) => onSearch(content, criteria)"/>
    <div v-if="computedSearchOnce">
      <SearchResultComponent :searchResult="searchResult"/>
    </div>
  </header>

  <RouterView />
</template>

