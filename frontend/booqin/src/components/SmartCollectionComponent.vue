<script setup lang="ts">

import {reactive, type Ref, ref} from 'vue';
import {API_SMART_COLLECTION, SPA_COLLECTION_DETAILS} from "@/url.ts";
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
const errors : Ref<string[], string[]> = ref([]);
const collectionId = ref('')
const collectionName = ref('')

const closeToast = (id:string) => {
  let toast = document.getElementById(id);
  toast?.classList.replace("visible", "hidden");
}
const isTitleCriterionValid = () : boolean => {
  return criteria.title != null && criteria.title.length > 0;
}
const isAuthorNameCriterionValid = () :boolean =>{
  return criteria.authorName != null && criteria.authorName.length > 0;
}
const isPublisherCriterionValid = () : boolean => {
  return criteria.publisher != null && criteria.publisher.length > 0;
}
const isCategoriesNameCriterionValid = () :boolean => {
  return criteria.category != null && criteria.category.length > 0;
}
const  isAtLeastOneCriterionValid = () :boolean => {
  return isTitleCriterionValid() || isAuthorNameCriterionValid() || isPublisherCriterionValid() || isCategoriesNameCriterionValid();
}

const  datesAreValid = () : boolean => {
  if (criteria.publishedBefore != null) {
    if (criteria.publishedAfter != null) {
      return criteria.publishedBefore > criteria.publishedAfter;
    } else {
      return criteria.publishedBefore > 0;
    }
  }
  if (criteria.publishedAfter != null) {
    return criteria.publishedAfter > 0;
  }
  return false;
}

const validate = () => {
  if (!isAtLeastOneCriterionValid() && criteria.publishedAfter == null && criteria.publishedBefore == null) {
    errors.value.push("At least one Criterion must be filled in");
    return;
  }
  if (isAtLeastOneCriterionValid()) {
    return;
  }
  if (!datesAreValid()) {
    errors.value.push("Dates are contradictory with each other");
  }
}

const onFormSubmit = (e : Event) => {
  errors.value = []
  e.preventDefault()
  if (criteria.collectionName.length == 0) {
    errors.value.push("Collection Name can't be empty")
  }
  validate()
  if (errors.value.length > 0) return;


  fetch(API_SMART_COLLECTION, {
    method: "POST",
    headers: {"Content-Type": "application/json" },
    body: JSON.stringify(criteria)
  })
      .then(resp => resp.json())
      .then(data => {
        if (data.success) {
          collectionId.value = data.id;
          collectionName.value = data.title
          let successToast = document.getElementById("toast-success");
          successToast?.classList.replace("hidden", "visible");
          setTimeout(() => closeToast("toast-success"), 10_000);
        } else {
          let failureToast = document.getElementById("toast-warning");
          failureToast?.classList.replace("hidden", "visible");
          setTimeout(() => closeToast("toast-warning"), 10_000);
        }
      })
}
</script>

<template>

  <section class="bg-white dark:bg-gray-900">
    <div class="py-8 px-4 mx-auto max-w-2xl lg:py-41">
      <form action="#" @submit="onFormSubmit" method="post">
        <div class="grid gap-4 sm:grid-cols-2 sm:gap-6">

          <div v-if="errors.length">
            <ul>
              <li v-for="error in errors" style="color: red">{{ error }}</li>
            </ul>
          </div>

          <div class="sm:col-span-2">
            <label for="collectionname" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">{{ $t('smartcollection.form.smartcollectionname') }}</label>
            <input id="collectionname" type="text" v-model="criteria.collectionName" name="collectionname" class="required bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
          </div>
          <div class="sm:col-span-2">
            <label for="title" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">{{ $t('smartcollection.form.title') }}</label>
            <input id="title" type="text" v-model="criteria.title" name="title" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
          </div>
          <div class="sm:col-span-2">
            <label for="authorName" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">{{ $t('smartcollection.form.authorName') }}</label>
            <input id="authorName" type="text" v-model="criteria.authorName" name="authorName" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
          </div>
          <div class="sm:col-span-2">
            <label for="publisher" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">{{ $t('smartcollection.form.publisher') }}</label>
            <input id="publisher" type="text" v-model="criteria.publisher" name="publisher" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
          </div>

          <div class="sm:col-span-2">
            <label for="category" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">{{ $t('smartcollection.form.category') }}</label>
            <input id="category" type="text" v-model="criteria.category" name="category" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
          </div>

          <div class="w-full">
            <label for="publishedAfter" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">{{ $t('smartcollection.form.publishedAfter') }}</label>
            <input id="publishedAfter" type="text" v-model="criteria.publishedAfter" name="publishedAfter" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
          </div>
          <div class="w-full">
            <label for="publishedBefore" class="block mb-2 text-sm font-medium text-gray-900 dark:text-white">{{ $t('smartcollection.form.publishedBefore') }}</label>
            <input id="publishedBefore" type="text" v-model="criteria.publishedBefore" name="publishedBefore" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
          </div>
        </div>


        <button type="submit" class="inline-flex items-center px-5 py-2.5 mt-4 sm:mt-6 text-sm font-medium text-center text-white bg-blue-700 rounded-lg focus:ring-4 focus:ring-blue-200 dark:focus:ring-blue-900 hover:bg-blue-800">
          {{ $t('smartcollection.form.register.submit')}}
        </button>
      </form>
    </div>

    <div id="toast-success" class="hidden fixed top-5 right-5 items-center w-full max-w-xs p-4 mb-4 text-gray-500 bg-white rounded-lg shadow-sm dark:text-gray-400 dark:bg-gray-800" role="alert">
      <div class="inline-flex items-center justify-center shrink-0 w-8 h-8 text-green-500 bg-green-100 rounded-lg dark:bg-green-800 dark:text-green-200">
        <svg class="w-5 h-5" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="currentColor" viewBox="0 0 20 20">
          <path d="M10 .5a9.5 9.5 0 1 0 9.5 9.5A9.51 9.51 0 0 0 10 .5Zm3.707 8.207-4 4a1 1 0 0 1-1.414 0l-2-2a1 1 0 0 1 1.414-1.414L9 10.586l3.293-3.293a1 1 0 0 1 1.414 1.414Z"/>
        </svg>
        <span class="sr-only">Check icon</span>
      </div>

      <RouterLink :to="SPA_COLLECTION_DETAILS(collectionId)">
        <div class="ms-3 text-sm font-normal">Collection {{collectionName}} was successfully created !</div>
      </RouterLink>
      <button type="button" onclick="closeToast('toast-success')" class="ms-auto -mx-1.5 -my-1.5 bg-white text-gray-400 hover:text-gray-900 rounded-lg focus:ring-2 focus:ring-gray-300 p-1.5 hover:bg-gray-100 inline-flex items-center justify-center h-8 w-8 dark:text-gray-500 dark:hover:text-white dark:bg-gray-800 dark:hover:bg-gray-700" data-dismiss-target="#toast-success" aria-label="Close">
        <span class="sr-only">Close</span>
        <svg class="w-3 h-3" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 14 14">
          <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="m1 1 6 6m0 0 6 6M7 7l6-6M7 7l-6 6"/>
        </svg>
      </button>
    </div>
    <div id="toast-warning" class="hidden fixed top-5 right-5 items-center w-full max-w-xs p-4 text-gray-500 bg-white rounded-lg shadow-sm dark:text-gray-400 dark:bg-gray-800" role="alert">
      <div class="inline-flex items-center justify-center shrink-0 w-8 h-8 text-orange-500 bg-orange-100 rounded-lg dark:bg-orange-700 dark:text-orange-200">
        <svg class="w-5 h-5" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="currentColor" viewBox="0 0 20 20">
          <path d="M10 .5a9.5 9.5 0 1 0 9.5 9.5A9.51 9.51 0 0 0 10 .5ZM10 15a1 1 0 1 1 0-2 1 1 0 0 1 0 2Zm1-4a1 1 0 0 1-2 0V6a1 1 0 0 1 2 0v5Z"/>
        </svg>
        <span class="sr-only">Warning icon</span>
      </div>
      <div class="ms-3 text-sm font-normal">{{$t('smartcollection.creation.error')}}</div>
      <button type="button" onclick="closeToast('toast-warning')" class="ms-auto -mx-1.5 -my-1.5 bg-white text-gray-400 hover:text-gray-900 rounded-lg focus:ring-2 focus:ring-gray-300 p-1.5 hover:bg-gray-100 inline-flex items-center justify-center h-8 w-8 dark:text-gray-500 dark:hover:text-white dark:bg-gray-800 dark:hover:bg-gray-700" data-dismiss-target="#toast-warning" aria-label="Close">
        <span class="sr-only">Close</span>
        <svg class="w-3 h-3" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 14 14">
          <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="m1 1 6 6m0 0 6 6M7 7l6-6M7 7l-6 6"/>
        </svg>
      </button>
    </div>

  </section>



</template>

<style scoped>

</style>