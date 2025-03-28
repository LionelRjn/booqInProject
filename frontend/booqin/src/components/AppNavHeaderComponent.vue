<script setup lang="ts">
import { ref , onMounted, onUnmounted} from 'vue';
import type {NotificationDTO} from "@/models/notification/NotificationDTO.ts";
import {useRouter} from "vue-router";
import {API_LOGOUT, SPA_LOGIN} from "@/url.ts";
const sidebarOpen = ref(false);
const notificationsOpen = ref(false);
const notifications = ref<NotificationDTO[]>([]);
const router = useRouter()

const toggleSidebar = () => {
  sidebarOpen.value = !sidebarOpen.value;
};

const fetchNotifications = async () => {
  try {
    const response = await fetch('/api/v1/notifications', {
      method: 'GET',
      headers: { 'Content-Type': 'application/json' }
    });

    if (response.status === 401) {
      await router.push('/spa/login');
      return;
    }

    if (!response.ok) throw new Error('Network response was not ok');

    notifications.value = await response.json();
  } catch (error) {
    console.error('Failed to fetch notifications:', error);
    notifications.value = [];
  }
};

const toggleNotifications = () => {
  notificationsOpen.value = !notificationsOpen.value;

  if (notificationsOpen.value) {
    fetchNotifications();
  }
};

const deleteNotification = async (notificationId: number) => {
  try {
    const response = await fetch(`/api/v1/notifications/${notificationId}`, {
      method: 'DELETE',
    });
    if (response.status == 401) {
      console.log("User not authorized => redirect to login page")
      await router.push(SPA_LOGIN)
    }
    if (!response.ok) {
      throw new Error('Failed to delete notification');
    }
    notifications.value = notifications.value.filter(n => n.id !== notificationId);
  } catch (error) {
    console.error('Error deleting notification:', error);
  }
};

const deleteAllNotifications = async () => {
  try {
    const response = await fetch('/api/v1/notifications', {
      method: 'DELETE',
    });

    if (response.status == 401) {
      console.log("User not authorized => redirect to login page")
      await router.push('/spa/login')
    }
    if (!response.ok) {
      throw new Error('Failed to delete all notifications');
    }
    notifications.value = [];
  } catch (error) {
    console.error('Error deleting all notifications:', error);
  }
};

const handleClickOutside = (event: MouseEvent) => {
  const dropdown = document.getElementById('notifications-dropdown');
  const button = document.getElementById('notifications-button');

  if (dropdown && button &&
      !dropdown.contains(event.target as Node) &&
      !button.contains(event.target as Node)) {
    notificationsOpen.value = false;
  }
};


const logout = async () => {
  try {
    const response = await fetch(API_LOGOUT, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
    });

    if (response.ok) {
      await router.push(SPA_LOGIN);
    } else {
      console.error("Erreur lors de la déconnexion");
    }
  } catch (error) {
    console.error("Erreur de connexion au serveur lors de la déconnexion");
  }
};



onMounted(() => {
  document.addEventListener('click', handleClickOutside);
  fetchNotifications();
});

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside);
});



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


          <!-- Notification Button -->
          <div class="relative">
            <a
                id="notifications-button"
                @click="toggleNotifications"
                class="size-6 relative cursor-pointer"
            >
              <svg
                  xmlns="http://www.w3.org/2000/svg"
                  fill="none"
                  viewBox="0 0 24 24"
                  stroke-width="1.5"
                  stroke="currentColor"
                  class="w-6 h-6 stroke-black dark:stroke-white"
              >
                <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    d="M14.857 17.082a23.848 23.848 0 0 0 5.454-1.31A8.967 8.967 0 0 1 18 9.75V9A6 6 0 0 0 6 9v.75a8.967 8.967 0 0 1-2.312 6.022c1.733.64 3.56 1.085 5.455 1.31m5.714 0a24.255 24.255 0 0 1-5.714 0m5.714 0a3 3 0 1 1-5.714 0"
                />
              </svg>
              <span
                  v-if="notifications.length > 0"
                  class="absolute -top-1 -right-1 bg-red-500 text-white text-xs rounded-full px-1"
              >
        {{ notifications.length }}
      </span>
            </a>

            <!-- Notifications Dropdown -->
            <div
                v-if="notificationsOpen"
                id="notifications-dropdown"
                class="absolute right-0 mt-2 w-80 bg-white border rounded shadow-md p-2 z-50"
            >
              <div class="flex justify-between items-center mb-2">
                <h3 class="text-sm font-semibold">Notifications</h3>
                <button
                    v-if="notifications.length > 0"
                    @click="deleteAllNotifications"
                    class="text-xs text-red-500 hover:text-red-700"
                >
                  Clear All
                </button>
              </div>

              <div v-if="notifications.length === 0" class="text-gray-500 p-2 text-center">
                No notifications
              </div>

              <div v-else class="space-y-2 max-h-64 overflow-y-auto">
                <div
                    v-for="notification in notifications"
                    :key="notification.id"
                    class="relative bg-gray-50 rounded-lg p-3 shadow-sm"
                >
                  <button
                      @click="deleteNotification(notification.id)"
                      class="absolute top-1 right-1 text-gray-500 hover:text-red-500"
                  >
                    <svg
                        xmlns="http://www.w3.org/2000/svg"
                        class="h-4 w-4"
                        fill="none"
                        viewBox="0 0 24 24"
                        stroke="currentColor"
                    >
                      <path
                          stroke-linecap="round"
                          stroke-linejoin="round"
                          stroke-width="2"
                          d="M6 18L18 6M6 6l12 12"
                      />
                    </svg>
                  </button>
                  <div>
                    <p class="text-sm">{{ notification.content }}</p>
                    <p class="text-xs text-gray-500 mt-1">
                      From: {{ notification.username }}
                    </p>
                  </div>
                </div>
              </div>
            </div>
          </div>


          <a @click="logout" class="text-gray-900 dark:text-white hover:text-blue-700 dark:hover:text-blue-500">
            <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="w-6 h-6 stroke-black dark:stroke-white">
              <path stroke-linecap="round" stroke-linejoin="round" d="M8.25 9V5.25A2.25 2.25 0 0 1 10.5 3h6a2.25 2.25 0 0 1 2.25 2.25v13.5A2.25 2.25 0 0 1 16.5 21h-6a2.25 2.25 0 0 1-2.25-2.25V15m-3 0-3-3m0 0 3-3m-3 3H15" />
            </svg>
          </a>


        </div>
        <button id="sidebarToggle" class="text-gray-500 dark:text-white p-2 hover:bg-gray-200 dark:hover:bg-gray-700 rounded-lg" @click="toggleSidebar">
          ☰
        </button>
      </div>
    </div>
  </nav>

  <div v-if="sidebarOpen" @click="toggleSidebar" id="sidebarOverlay" class="z-40 fixed inset-0 bg-black/50"></div>

  <div id="sidebar" class="z-50 fixed top-0 right-0 w-64 h-full bg-gray-800 text-white transform transition-transform ease-in-out duration-300 overflow-y-auto" :class="{ 'translate-x-full': !sidebarOpen, 'translate-x-0': sidebarOpen }">
    <div class="p-4 min-h-full">
      <ul class="mt-4">
        <li>
          <div class="w-full text-left py-2 px-3 font-semibold">
            <span>{{ $t('home.navbar.category.book') }}</span>
          </div>
          <hr class="border-gray-600">
          <ul class="pl-4">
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
        <li class="mt-4">
          <div class="w-full text-left py-2 px-3 font-semibold">
            <span>{{ $t('home.navbar.category.profile') }}</span>
          </div>
          <hr class="border-gray-600">
          <ul class="pl-4">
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
            <li>
              <RouterLink :to="{ name: 'to-lend' }" class="block py-2 px-3 hover:bg-gray-700">
                {{ $t('home.navbar.button.toLend') }}
              </RouterLink>
            </li>
            <li>
              <RouterLink :to="{ name: 'borrowed' }" class="block py-2 px-3 hover:bg-gray-700">
                {{ $t('home.navbar.button.borrowed') }}
              </RouterLink>
            </li>
            <li>
              <RouterLink :to="{ name: 'my-subscriptions' }" class="block py-2 px-3 hover:bg-gray-700">
                {{ $t('home.navbar.button.mySubscriptions') }}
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