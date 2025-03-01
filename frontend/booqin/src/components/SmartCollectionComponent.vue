<script setup lang="ts">

import { reactive, ref } from 'vue';
import {API_REGISTER_BOOK, API_URL, SPA_BOOK_DETAILS} from "@/url.ts";
import {useRouter} from "vue-router";

interface SmartCollectionCriteria {
  collectionName: string,
  title: string,
  authorName: string,
  publishedBefore: number | null,
  publishedAfter: number | null,
  publisher: string,
  category: string
}

const criteria = reactive<SmartCollectionCriteria>({
  collectionName: "",
  title: "",
  authorName: "",
  publishedBefore: null,
  publishedAfter: null,
  publisher: "",
  category: ""
})

const router = useRouter();
const errors = ref<Partial<SmartCollectionCriteria>>({});

const onFormSubmit = (e : Event) => {
  e.preventDefault()
  fetch(API_URL + "search", {
    method: "POST",
    headers: {"Content-Type": "application/json" },
    body: JSON.stringify(criteria)
  })
      .then(resp => resp.json())
      .then(data => {
        if (data.created) {

        } else {

        }
      })
}
</script>

<template>

  <section class="bg-white dark:bg-gray-900">
    <div class="py-8 px-4 mx-auto max-w-2xl lg:py-16">
      <form action="#" @submit="onFormSubmit" method="post">
        <div class="grid gap-4 sm:grid-cols-2 sm:gap-6">

          <div class="sm:col-span-2">
            <label for="collectionname" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">{{ $t('smartcollection.form.smartcollectionname') }}</label>
            <input id="collectionname" type="text" v-model="criteria.collectionName" name="collectionname" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
            <p v-if="errors.collectionName" class="mt-2 text-sm text-red-600 dark:text-red-500"> {{ errors.collectionName}}</p>
          </div>
          <div class="sm:col-span-2">
            <label for="title" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">{{ $t('smartcollection.form.title') }}</label>
            <input id="title" type="text" v-model="criteria.title" name="title" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
            <p v-if="errors.title" class="mt-2 text-sm text-red-600 dark:text-red-500"> {{ errors.title}}</p>
          </div>
          <div class="sm:col-span-2">
            <label for="authorName" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">{{ $t('smartcollection.form.authorName') }}</label>
            <input id="authorName" type="text" v-model="criteria.authorName" name="authorName" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
            <p v-if="errors.authorName" class="mt-2 text-sm text-red-600 dark:text-red-500"> {{ errors.authorName}}</p>
          </div>
          <div class="sm:col-span-2">
            <label for="publisher" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">{{ $t('smartcollection.form.publisher') }}</label>
            <input id="publisher" type="text" v-model="criteria.publisher" name="publisher" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
            <p v-if="errors.publisher" class="mt-2 text-sm text-red-600 dark:text-red-500"> {{ errors.publisher}}</p>
          </div>

          <div class="sm:col-span-2">
            <label for="category" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">{{ $t('smartcollection.form.category') }}</label>
            <input id="category" type="text" v-model="criteria.category" name="category" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
            <p v-if="errors.category" class="mt-2 text-sm text-red-600 dark:text-red-500"> {{ errors.category}}</p>
          </div>

          <div class="w-full">
            <label for="publishedAfter" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">{{ $t('smartcollection.form.publishedAfter') }}</label>
            <input id="publishedAfter" type="text" v-model="criteria.publishedAfter" name="publishedAfter" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
            <p v-if="errors.publishedAfter" class="mt-2 text-sm text-red-600 dark:text-red-500"> {{ errors.publishedAfter}}</p>
          </div>
          <div class="w-full">
            <label for="publishedBefore" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">{{ $t('smartcollection.form.publishedBefore') }}</label>
            <input id="publishedBefore" type="text" v-model="criteria.publishedBefore" name="publishedBefore" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
            <p v-if="errors.publishedBefore" class="mt-2 text-sm text-red-600 dark:text-red-500"> {{ errors.publishedBefore}}</p>
          </div>
        </div>


        <button type="submit" class="inline-flex items-center px-5 py-2.5 mt-4 sm:mt-6 text-sm font-medium text-center text-white bg-blue-700 rounded-lg focus:ring-4 focus:ring-blue-200 dark:focus:ring-blue-900 hover:bg-blue-800">
          {{ $t('smartcollection.form.register.submit')}}
        </button>
      </form>
    </div>

    <div th:if="${errorMessage}" class="alert alert-success" style="padding-top: 10px; padding-bottom: 10px; color: white">
      <p>{{ $t('smartcollection.creation.error')}}</p>
    </div>

    <div th:if="${successMessage}" class="alert alert-success" style="padding-top: 10px; padding-bottom: 10px; color: white">
      <a th:href="${successMessage}"> {{ $t('smartcollection.creation.success')}}</a>
    </div>

  </section>
</template>

<style scoped>

</style>