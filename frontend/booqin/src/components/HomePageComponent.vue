<script setup lang="ts">
import SearchBar from "@/components/search/SearchBar.vue";
import SearchResultComponent from "@/components/search/SearchResultComponent.vue";
import {type Ref, ref} from "vue";
import AppNavHeaderComponent from "@/components/AppNavHeaderComponent.vue";
import type {SearchResult} from "@/models/search/SearchResult.ts";

const API_URL = "http://localhost:8080/api/v1/"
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
    <SearchBar @onSearch="(content, criteria) => onSearch(content, criteria)"/>
    <div v-if="computedSearchOnce">
      <SearchResultComponent :searchResult="searchResult"/>
    </div>
  </header>
</template>

<style scoped>

</style>