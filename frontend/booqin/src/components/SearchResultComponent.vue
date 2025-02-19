<script setup lang="ts">

import type {SearchResult} from "@/models/search/SearchResult.ts";
import BookResultListComponent from "@/components/BookResultListComponent.vue";
import CollectionResultListComponent from "@/components/CollectionResultListComponent.vue";
import UserResultListComponent from "@/components/UserResultListComponent.vue";
import { ref} from "vue";

const props = defineProps<{
  searchResult: SearchResult
}>()

const bookListVisible = ref(true)
const collectionListVisible = ref(true)
const userListVisible = ref(true)

function onBookButtonClick() {
  bookListVisible.value = true
  collectionListVisible.value = false
  userListVisible.value = false
}

function onCollectionButtonClick() {
  bookListVisible.value = false
  collectionListVisible.value = true
  userListVisible.value = false

}

function onUserButtonClick() {
  bookListVisible.value = false
  collectionListVisible.value = false
  userListVisible.value = true
}

function onAllButtonClick() {
  bookListVisible.value = true
  collectionListVisible.value = true
  userListVisible.value = true
}

</script>

<template>
<!-- TODO Not working properly since displayed even when no search were made
  <h1 v-if="searchResult.books.length === 0 && searchResult.collections.length === 0 && searchResult.users.length === 0">No results were found</h1>
-->
  <div v-else >
    <div class="flex items-center justify-center py-4 md:py-8 flex-wrap">

      <button @click="onAllButtonClick" type="button" class="text-white bg-blue-700 hover:bg-blue-800 focus:outline-none focus:ring-4 focus:ring-blue-300 font-medium rounded-full text-sm px-5 py-2.5 text-center me-2 mb-2 dark:bg-blue-600 dark:hover:bg-blue-700 dark:focus:ring-blue-800">All</button>

      <button @click="onBookButtonClick()" v-if="searchResult.books.length > 0" type="button" class="text-gray-900 bg-white border border-gray-300 focus:outline-none hover:bg-gray-100 focus:ring-4 focus:ring-gray-100 font-medium rounded-full text-sm px-5 py-2.5 me-2 mb-2 dark:bg-gray-800 dark:text-white dark:border-gray-600 dark:hover:bg-gray-700 dark:hover:border-gray-600 dark:focus:ring-gray-700">Books</button>

      <button @click="onCollectionButtonClick()" v-if=" searchResult.collections.length > 0" type="button" class="text-gray-900 bg-white border border-gray-300 focus:outline-none hover:bg-gray-100 focus:ring-4 focus:ring-gray-100 font-medium rounded-full text-sm px-5 py-2.5 me-2 mb-2 dark:bg-gray-800 dark:text-white dark:border-gray-600 dark:hover:bg-gray-700 dark:hover:border-gray-600 dark:focus:ring-gray-700">Collections</button>

      <button @click="onUserButtonClick()" v-if="searchResult.users.length > 0" type="button" class="text-gray-900 bg-white border border-gray-300 focus:outline-none hover:bg-gray-100 focus:ring-4 focus:ring-gray-100 font-medium rounded-full text-sm px-5 py-2.5 me-2 mb-2 dark:bg-gray-800 dark:text-white dark:border-gray-600 dark:hover:bg-gray-700 dark:hover:border-gray-600 dark:focus:ring-gray-700">Users</button>
    </div>

    <BookResultListComponent :books="searchResult.books" :hide="!bookListVisible"/>


    <CollectionResultListComponent :collections="searchResult.collections" :hide="!collectionListVisible"/>


    <UserResultListComponent :users="searchResult.users" :hide="!userListVisible"/>
  </div>
</template>

<style scoped>

</style>