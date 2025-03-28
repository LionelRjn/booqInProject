<script setup lang="ts">

import type {BookCollectionSearchInfos} from "@/models/search/BookCollectionSearchInfos.ts";
import {SPA_BOOK_DETAILS, SPA_COLLECTION_DETAILS} from "@/url.ts";

const props = defineProps<{
  collections: BookCollectionSearchInfos[],
  hide: boolean
}>()

</script>

<template>
  <div v-if="collections.length > 0" id="collections" :class="hide ? 'hidden' : 'visible'">
    <h1> Collections : </h1>
    <div class="grid grid-cols-2 md:grid-cols-12 gap-4">
      <div v-for="collection in collections">
        <RouterLink :to="SPA_COLLECTION_DETAILS(collection.id.toString())">
        <img src="../../assets/bookshelf.svg" class="h-fit w-full rounded-lg" alt="BookCollectionSearchInfos Image"/>
        <p class="mt-2 text-sm text-center text-gray-500 dark:text-gray-400">{{ collection.title }}</p>
        </RouterLink>
      </div>
    </div>
  </div>
</template>

<style scoped>

</style>