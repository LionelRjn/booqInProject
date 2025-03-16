<script setup lang="ts">

import BookComponent from "@/components/book/BookComponent.vue";
import type {BookSearchInfos} from "@/models/search/BookSearchInfos.ts";

const props = defineProps<{
  books: BookSearchInfos[],
  hide: boolean
}>()

</script>

<template>
  <div v-if="books.length > 0" id="books" :class="hide ? 'hidden' : 'visible'">
    <h1> Books : </h1>
    <div class="grid grid-cols-2 md:grid-cols-12 gap-4">
      <div v-for="book in books">
        <BookComponent :book="book"/>
      </div>
    </div>
  </div>
</template>

<style scoped>

</style>