<script setup lang="ts">
import { ref } from 'vue';

const sidebarOpen = ref(false);
const dropdowns = ref<{ [key: string]: boolean }>({
  submenu1: false,
  submenu2: false,
});

const toggleSidebar = () => {
  sidebarOpen.value = !sidebarOpen.value;
};

const toggleDropdown = (menu: string) => {
  dropdowns.value[menu] = !dropdowns.value[menu];
};
</script>

<template>
  <nav class="bg-white border-gray-200 dark:bg-gray-900">
    <div class="max-w-screen-xl flex flex-wrap items-center justify-between mx-auto p-4">
      <RouterLink :to="{ name: 'home' }" class="flex items-center space-x-3 rtl:space-x-reverse">
        <span class="self-center text-2xl font-semibold whitespace-nowrap dark:text-white">BooqIn</span>
      </RouterLink>
      <div class="flex-1 flex justify-end items-center space-x-8">
        <div class="hidden md:flex space-x-8">
          <RouterLink :to="{ name: 'login' }" class="text-gray-900 dark:text-white hover:text-blue-700 dark:hover:text-blue-500">
            {{ $t('home.navbar.button.login') }}
          </RouterLink>
          <RouterLink :to="{ name: 'register' }" class="text-gray-900 dark:text-white hover:text-blue-700 dark:hover:text-blue-500">
            {{ $t('home.navbar.button.register') }}
          </RouterLink>
          <RouterLink :to="{ name: 'cart' }" class="text-gray-900 dark:text-white hover:text-blue-700 dark:hover:text-blue-500">
            {{ $t('home.navbar.button.cart') }}
          </RouterLink>

        </div>
        <button id="sidebarToggle" class="text-gray-500 dark:text-white p-2 hover:bg-gray-200 dark:hover:bg-gray-700 rounded-lg" @click="toggleSidebar">
          ☰
        </button>
      </div>
    </div>
  </nav>

  <div id="sidebar" class="fixed top-0 right-0 w-64 h-full bg-gray-800 text-white transform transition-transform ease-in-out duration-300" :class="{ 'translate-x-full': !sidebarOpen, 'translate-x-0': sidebarOpen }">
    <div class="p-4">
      <button id="closeSidebar" class="text-white text-lg" @click="toggleSidebar">✖</button>
      <ul class="mt-4">
        <li>
          <button class="w-full text-left py-2 px-3 flex justify-between items-center hover:bg-gray-700" @click="toggleDropdown('submenu1')">
            <span>{{ $t('home.navbar.category.book') }}</span>
            <span>▼</span>
          </button>
          <ul id="submenu1" class="pl-4" v-show="dropdowns.submenu1">
            <li>
              <RouterLink :to="{ name: 'register-book-form' }" class="block py-2 px-3 hover:bg-gray-700">
                {{ $t('home.navbar.button.addBook') }}
              </RouterLink>
            </li>
            <li>
              <RouterLink :to="{ name: 'smart-collection' }" class="block py-2 px-3 hover:bg-gray-700">
                {{ $t('smartcollection.button.title') }}
              </RouterLink>
            </li>
          </ul>
        </li>
        <li>
          <button class="w-full text-left py-2 px-3 flex justify-between items-center hover:bg-gray-700" @click="toggleDropdown('submenu2')">
            <span>{{ $t('home.navbar.category.profile') }}</span>
            <span>▼</span>
          </button>
          <ul id="submenu2" class="pl-4" v-show="dropdowns.submenu2">
            <li>
              <RouterLink :to="{ name: 'profile' }" class="block py-2 px-3 hover:bg-gray-700">
                {{ $t('home.navbar.button.profile') }}
              </RouterLink>
            </li>
            <li>
              <RouterLink :to="{ name: 'borrowing-requests' }" class="block py-2 px-3 hover:bg-gray-700">
                {{ $t('home.navbar.button.borrowingRequests') }}
              </RouterLink>
            </li>
            <li>
              <RouterLink :to="{ name: 'borrowings' }" class="block py-2 px-3 hover:bg-gray-700">
                {{ $t('home.navbar.button.borrowings') }}
              </RouterLink>
            </li>
            <li>
              <RouterLink :to="{ name: 'my-collections' }" class="block py-2 px-3 hover:bg-gray-700">
                {{ $t('home.navbar.button.myCollections') }}
              </RouterLink>
            </li>
          </ul>
        </li>
      </ul>
    </div>
  </div>
</template>

<style scoped>

</style>