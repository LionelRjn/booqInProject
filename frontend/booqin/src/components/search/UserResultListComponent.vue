<script setup lang="ts">

import type {UserSearchInfos} from "@/models/search/UserSearchInfos.ts";
import {useRoute} from "vue-router";

const props = defineProps<{
  users: UserSearchInfos[],
  hide: boolean
}>();

const route = useRoute();


const navigateToUser = (userId: string | number) => {
  window.location.href = `/spa/users/${userId}`;
};


</script>

<template>
  <div v-if="users.length > 0" id="users" :class="hide ? 'hidden' : 'visible'">
    <h1> Users : </h1>
    <div class="grid grid-cols-2 md:grid-cols-12 gap-4">
      <div v-for="user in users"
           @click="navigateToUser(user.id)" >
        <img src="../../assets/user.svg" class="h-fit w-full rounded-lg" alt="UserSearchInfos image"/>
        <p class="mt-2 text-sm text-center text-gray-500 dark:text-gray-400">{{user.username}}</p>
      </div>
    </div>
  </div>
</template>

<style scoped>

</style>