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
      <button data-collapse-toggle="navbar-default" type="button" class="inline-flex items-center p-2 w-10 h-10 justify-center text-sm text-gray-500 rounded-lg md:hidden hover:bg-gray-100 focus:outline-none focus:ring-2 focus:ring-gray-200 dark:text-gray-400 dark:hover:bg-gray-700 dark:focus:ring-gray-600" aria-controls="navbar-default" aria-expanded="false">
        <span class="sr-only">Open main menu</span>
        <svg class="w-5 h-5" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 17 14">
          <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M1 1h15M1 7h15M1 13h15"/>
        </svg>
      </button>
      <div class="hidden w-full md:block md:w-auto" id="navbar-default">
        <ul class="font-medium flex flex-col p-4 md:p-0 mt-4 border border-gray-100 rounded-lg bg-gray-50 md:flex-row md:space-x-8 rtl:space-x-reverse md:mt-0 md:border-0 md:bg-white dark:bg-gray-800 md:dark:bg-gray-900 dark:border-gray-700">
          <li>
            <RouterLink :to="{name : 'home'}" class="block py-2 px-3 text-white bg-blue-700 rounded-sm md:bg-transparent md:text-blue-700 md:p-0 dark:text-white md:dark:text-blue-500"
               aria-current="page">{{ $t('home.navbar.button.home') }}</RouterLink>
          </li>
          <li>
            <RouterLink :to="{name : 'profile'}" class="block py-2 px-3 text-gray-900 rounded-sm hover:bg-gray-100 md:hover:bg-transparent md:border-0 md:hover:text-blue-700 md:p-0 dark:text-white md:dark:hover:text-blue-500
                    dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent">{{ $t('home.navbar.button.profile') }}</RouterLink>
          </li>
          <li>
            <RouterLink :to="{name : 'register-book-form'}" class="block py-2 px-3 text-gray-900 rounded-sm hover:bg-gray-100 md:hover:bg-transparent md:border-0 md:hover:text-blue-700 md:p-0 dark:text-white md:dark:hover:text-blue-500
                    dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent">{{ $t('home.navbar.button.addBook') }}</RouterLink>
          </li>
          <li>
            <RouterLink :to="{name : 'smart-collection'}" class="block py-2 px-3 text-gray-900 rounded-sm hover:bg-gray-100 md:hover:bg-transparent md:border-0 md:hover:text-blue-700 md:p-0 dark:text-white md:dark:hover:text-blue-500
                    dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent">{{$t('smartcollection.button.title')}}</RouterLink>
          </li>
          <li>
            <RouterLink :to="{name : 'borrowing-requests'}" class="block py-2 px-3 text-gray-900 rounded-sm hover:bg-gray-100 md:hover:bg-transparent md:border-0 md:hover:text-blue-700 md:p-0 dark:text-white md:dark:hover:text-blue-500
                    dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent">{{$t('home.navbar.button.borrowingRequests')}}</RouterLink>
          </li>
          <li>
            <RouterLink :to="{name : 'borrowings'}" class="block py-2 px-3 text-gray-900 rounded-sm hover:bg-gray-100 md:hover:bg-transparent md:border-0 md:hover:text-blue-700 md:p-0 dark:text-white md:dark:hover:text-blue-500
                    dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent">{{$t('home.navbar.button.borrowings')}}</RouterLink>
          </li>
        </ul>
      </div>
    </div>
  </nav>
      <div class="flex-1 flex justify-end items-center space-x-8">
        <div class="hidden md:flex space-x-8">
          <RouterLink :to="{ name: 'login' }" class="text-gray-900 dark:text-white hover:text-blue-700 dark:hover:text-blue-500">
            {{ $t('home.navbar.button.login') }}
          </RouterLink>
          <RouterLink :to="{ name: 'register' }" class="text-gray-900 dark:text-white hover:text-blue-700 dark:hover:text-blue-500">
            {{ $t('home.navbar.button.register') }}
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