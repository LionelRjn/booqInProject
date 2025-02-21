<script setup lang="ts">
import type {BookSearchInfos} from "@/models/search/BookSearchInfos.ts";

const props = defineProps<{
  book: BookSearchInfos
}>()
const routeBook = "/books2/" + props.book.id

</script>

<template>

  <RouterLink to="/spa/books/1">
    <img class="h-64 w-full rounded-lg" v-if="book.cover != null" :src="'data:image/jpeg;base64,'+ book.cover" alt="">
    <div v-if="book.cover == null" class="h-64 w-full flex items-center justify-center bg-gray-200 text-gray-500 rounded-lg">
      <p>No image</p>
    </div>
  </RouterLink>
  <p class="mt-2 text-sm text-center text-gray-500 dark:text-gray-400"> {{book.title}} </p>

</template>

<style scoped>

</style>