<script setup lang="ts">

import { ref, reactive } from "vue";
import {SPA_BOOK_DETAILS, API_REGISTER_BOOK} from "@/url.ts";
import {useRouter} from "vue-router";

interface BookInfos {
  title: string;
  author: string;
  publisher: string;
  publishedYear: number | null;
  pagesCount: number | null;
  isbn10: string;
  isbn13: string;
  description: string;
  cover: null;
  categories: string[];
}

const book = reactive<BookInfos>({
  title: "",
  author: "",
  publisher: "",
  publishedYear: null,
  pagesCount: null,
  isbn10: "",
  isbn13: "",
  description: "",
  cover: null,
  categories: [],
});

const router = useRouter();
const newCategory = ref("");
const previewImage = ref<string | null>(null);
const errors = ref<Partial<BookInfos>>({});
const errorMessage = ref<string | null>(null);
const similarBook = ref<{ id: number, title: string, author: string, publisher: string, publishedYear: number } | null>(null);
const coverFile = ref<File | null>(null);
const inputRef = ref<HTMLInputElement | null>(null);

const addCategory = () => {
  const category: string = newCategory.value.trim();
  if (category && !book.categories.includes(category)) {
    book.categories.push(category);
    newCategory.value = "";
  }
};

const removeCategory = (category: string) => {
  book.categories = book.categories.filter((c) => c !== category);
};

const handleFileUpload = (event: Event) => {
  const file = (event.target as HTMLInputElement).files?.[0];
  if (file) {
    coverFile.value = file;

    // preview
    const reader = new FileReader();
    reader.onload = (e) => {
      previewImage.value = e.target?.result as string;
    };
    reader.readAsDataURL(file);
  }
};

const removeImage = () => {
  coverFile.value = null;
  previewImage.value = null;

  if (inputRef.value) {
    inputRef.value.value = "";
  }
};

const submitForm = async () => {
  errors.value = {};
  errorMessage.value = "";
  similarBook.value = null;

  const formData = new FormData();
  formData.append("bookInfos", new Blob([JSON.stringify(book)], { type: "application/json" }));

  if (coverFile.value) {
    formData.append("cover", coverFile.value);
  }

  try {
    const response = await fetch(API_REGISTER_BOOK, {
      method: "POST",
      body: formData,
    });

    const data = await response.json();
    if (!response.ok) {
      switch (response.status) {
        case 401:
          console.log("User not authorized => redirect to login page")
          await router.push('/spa/login');
          break;
        case 400:
        case 413:
          errors.value = data;
          break;
        case 409:
          similarBook.value = data;
          break;
        default:
          errorMessage.value = `Unexpected error : ${response.status}`;
      }
      return;
    }
    await router.push(SPA_BOOK_DETAILS(data.id));
  } catch (error) {
    console.error(error);
    errorMessage.value = "Failed to submit!";
  }
};

</script>

<template>
  <section class="bg-gray-100 text-gray-900">
    <div class="py-8 px-4 mx-auto max-w-2xl lg:py-16">

      <h2 class="mb-4 text-xl font-bold">{{ $t('book.form.register.title') }}</h2>

      <div v-if="errorMessage" class="text-red-600">{{ errorMessage }}</div>

      <form @submit.prevent="submitForm" enctype="multipart/form-data">
        <div class="grid gap-4 sm:grid-cols-2 sm:gap-6">
          <div class="sm:col-span-2">
            <label for="title" class="block mb-2 text-sm font-medium">{{ $t('book.form.title') }}</label>
            <input v-model="book.title" id="title" type="text" name="title" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
            <p v-if="errors.title" class="mt-2 text-sm text-red-600 dark:text-red-500">{{ errors.title }}</p>
          </div>

          <div class="sm:col-span-2">
            <label for="author" class="block mb-2 text-sm font-medium">{{ $t('book.form.authorName') }}</label>
            <input v-model="book.author" id="author" type="text" name="author" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
            <p v-if="errors.author" class="mt-2 text-sm text-red-600 dark:text-red-500">{{ errors.author }}</p>
          </div>

          <div class="sm:col-span-2">
            <label for="publisher" class="block mb-2 text-sm font-medium">{{ $t('book.form.publisher') }}</label>
            <input v-model="book.publisher" id="publisher" type="text" name="publisher" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
            <p v-if="errors.publisher" class="mt-2 text-sm text-red-600 dark:text-red-500">{{ errors.publisher }}</p>
          </div>

          <div class="w-full">
            <label for="publishedYear" class="block mb-2 text-sm font-medium">{{ $t('book.form.publishedYear') }}</label>
            <input v-model="book.publishedYear" id="publishedYear" name="publishedYear" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
            <p v-if="errors.publishedYear" class="mt-2 text-sm text-red-600 dark:text-red-500">{{ errors.publishedYear }}</p>
          </div>

          <div class="w-full">
            <label for="pagesCount" class="block mb-2 text-sm font-medium">{{ $t('book.form.pagesCount') }}</label>
            <input v-model="book.pagesCount" id="pagesCount" name="pagesCount" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
            <p v-if="errors.pagesCount" class="mt-2 text-sm text-red-600 dark:text-red-500">{{ errors.pagesCount }}</p>
          </div>

          <div>
            <label for="isbn10" class="block mb-2 text-sm font-medium">{{ $t('book.form.isbn10') }}</label>
            <input v-model="book.isbn10" id="isbn10" type="text" name="isbn10" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
            <p v-if="errors.isbn10" class="mt-2 text-sm text-red-600 dark:text-red-500">{{ errors.isbn10 }}</p>
          </div>

          <div>
            <label for="isbn13" class="block mb-2 text-sm font-medium">{{ $t('book.form.isbn13') }}</label>
            <input v-model="book.isbn13" id="isbn" type="text" name="isbn13" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500">
            <p v-if="errors.isbn13" class="mt-2 text-sm text-red-600 dark:text-red-500">{{ errors.isbn13 }}</p>
          </div>

          <div class="sm:col-span-2">
            <label class="block mb-2 text-sm font-medium">{{ $t('book.form.categories') }}</label>
            <div class="flex items-center space-x-2">
              <input v-model="newCategory" :placeholder="$t('book.form.addCategory.placeHolder')" type="text" class="bg-gray-50 border border-gray-300 text-gray-900 text-sm rounded-lg focus:ring-primary-600 focus:border-primary-600 block w-full p-2.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500"/>
              <button type="button" @click="addCategory" class="px-4 py-2 bg-blue-700 text-white rounded-md hover:bg-blue-800 focus:outline-none focus:ring focus:ring-blue-200">
                {{ $t('book.form.addCategory') }}
              </button>
            </div>
            <div v-for="category in book.categories" :key="category" class="mt-2 flex justify-between p-2 bg-gray-200 rounded-md">
              <span>{{ category }}</span>
              <button type="button" @click="removeCategory(category)" class="text-red-600">&times;</button>
            </div>
            <p v-if="errors.categories" class="mt-2 text-sm text-red-600 dark:text-red-500">{{ errors.categories }}</p>
          </div>

          <div class="sm:col-span-2">
            <label for="description" class="block mb-2 text-sm font-medium">{{ $t('book.form.description') }}</label>
            <textarea v-model="book.description" :placeholder="$t('book.form.description.placeholder')" id="description" name="description" rows="8" class="block p-2.5 w-full text-sm text-gray-900 bg-gray-50 rounded-lg border border-gray-300 focus:ring-primary-500 focus:border-primary-500 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-primary-500 dark:focus:border-primary-500"></textarea>
            <p v-if="errors.description" class="mt-2 text-sm text-red-600 dark:text-red-500">{{ errors.description }}</p>
          </div>

          <div>
            <label for="cover-input" class="block mb-2 text-sm font-medium">{{ $t('book.form.cover') }}</label>
            <input ref="inputRef" type="file" name="cover" accept="image/*" id="cover-input" @change="handleFileUpload" aria-describedby="cover_help"
                   class="block w-full text-sm text-gray-900 border border-gray-300 rounded-lg cursor-pointer bg-gray-50 dark:text-gray-400
                           focus:outline-none dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 file:mr-4 file:py-2 file:px-4
                           file:rounded-l-lg file:border-0 file:text-sm file:font-medium
                           file:bg-gray-600 file:text-white hover:file:bg-gray-500">
            <div id="cover_help" class="mt-1 text-sm text-gray-600">{{ $t('book.form.register.cover.resize') }}</div>
            <button v-if="previewImage" type="button" @click="removeImage" class="px-4 py-2 bg-blue-700 text-white rounded-md hover:bg-blue-800 focus:outline-none focus:ring focus:ring-blue-200">
              {{ $t('book.form.register.cover.delete') }}
            </button>
            <p v-if="errors.cover" class="mt-2 text-sm text-red-600 dark:text-red-500">{{ errors.cover }}</p>
          </div>

          <div v-if="previewImage">
            <img :src="previewImage" alt="Preview" style="width: 190px; height: 310px;">
          </div>
        </div>

        <button type="submit" class="inline-flex items-center px-5 py-2.5 mt-4 sm:mt-6 text-sm font-medium text-center text-white bg-blue-700 rounded-lg focus:ring-4 focus:ring-blue-200 dark:focus:ring-blue-900 hover:bg-blue-800">
          {{ $t('book.form.register.submit') }}
        </button>
      </form>

      <div v-if="similarBook">
        <hr class="h-px my-8 bg-gray-200 border-0 dark:bg-gray-700">
        <RouterLink :to="SPA_BOOK_DETAILS(similarBook.id.toString())">
          <p class="block mb-2 text-sm font-medium">{{ $t('book.form.register.similarBook') }} :</p>
          <p class="block mb-2 text-sm font-medium underline">{{ $t('book.form.register.similarBook.infos', [similarBook.title, similarBook.author, similarBook.publisher, similarBook.publishedYear]) }}</p>
        </RouterLink>
      </div>
    </div>
  </section>

</template>

<style scoped>

</style>