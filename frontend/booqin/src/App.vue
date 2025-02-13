<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
import HelloWorld from './components/HelloWorld.vue'
</script>

<template>
  <header>
    <title>Booqin</title>

    <div class="wrapper">
      <HelloWorld msg="Welcome to Booqin !" class="text-3xl font-bold underline"/>

      <h1>{{ $t('hello.world') }}</h1>

      <nav>
        <RouterLink to="/">Home</RouterLink>
        <RouterLink to="/about">About</RouterLink>
      </nav>
    </div>
  </header>

  <RouterView />
</template>

