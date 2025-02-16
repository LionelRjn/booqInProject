<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
import HelloWorld from './components/HelloWorld.vue'
import SearchBar from "@/components/SearchBar.vue";
</script>

<template>
  <header>
    <title>Booqin</title>

    <div class="wrapper">
      <HelloWorld msg="Welcome to Booqin !" class="text-3xl font-bold underline"/>
      <SearchBar/>
    </div>
  </header>

  <RouterView />
</template>

