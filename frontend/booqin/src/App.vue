<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
import HelloWorld from './components/HelloWorld.vue'
import SearchBar from "@/components/SearchBar.vue";
import SearchResultComponent from "@/components/SearchResultComponent.vue";
import {type Ref, ref} from "vue";
import type {SearchResult} from "@/models/search/SearchResult.ts";

const API_URL = "http://localhost:8080/v1/"
const searchResult: Ref<SearchResult, SearchResult> = ref({books:[], users:[], collections:[]})

const onSearch = (searchContent:string, selectedCriteria:number) => {
  fetch(API_URL + "search", {
    method: "POST",
    headers: {"Content-Type": "application/json" },
    body: JSON.stringify({content: searchContent, criteria:selectedCriteria})
  })
      .then(resp => resp.json())
      .then(data => {
        console.log(data)
        console.log("ici")
        searchResult.value = data
        console.log("Retrieved data : " + searchResult.value)
      })
}
</script>

<template>
  <header>
    <title>Booqin</title>

    <div class="wrapper">
      <HelloWorld msg="Welcome to Booqin !" class="text-3xl font-bold underline"/>
      <SearchBar @onSearch="(content, criteria) => onSearch(content, criteria)"/>
      <SearchResultComponent :searchResult="searchResult"/>
    </div>
  </header>

  <RouterView />
</template>

