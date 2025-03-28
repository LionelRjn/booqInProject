<script setup lang="ts">
import {computed, onMounted, ref} from 'vue';
import {type LoanableBook, LoanableBookStatus} from "@/models/book/LoanableBook.ts";
import type {Page} from "@/models/Page.ts";
import {
  API_COLLECTION_BORROWED,
  API_COLLECTION_TO_LEND,
  API_LOANS_DELETE, API_LOANS_UPDATE_STATUS,
  SPA_BOOK_DETAILS,
  SPA_BORROWING_DETAILS
} from "@/url.ts";
import {useRoute} from "vue-router";
import i18n from "@/i18n.ts";


const route = useRoute();

const isOwner = computed(() => route.path.includes('to-lend'));
const endpoint = computed(() =>
    isOwner.value ? API_COLLECTION_TO_LEND : API_COLLECTION_BORROWED
);

const paginateLoanableBooks = ref<Page<LoanableBook> | null>(null);
const loanableBooks = ref<LoanableBook[]>([]);
const page = ref(0);
const size = 10;
const totalItems = ref(0);
const hasNext = ref(false);

enum ModalAction { DELETE, STATUS, NONE }

const modal = ref({
  visible: false,
  action: ModalAction.NONE,
  bookId: null as number | null,
  title: '',
  message: '',
  yesMessage: '',
  noMessage: '',
});

const title = computed(() =>
    isOwner.value ? i18n.global.t('home.navbar.button.toLend') : i18n.global.t('home.navbar.button.borrowed')
);

const startItem = computed(() => page.value * size + 1);
const endItem = computed(() =>
    Math.min((page.value + 1) * size, totalItems.value)
);

onMounted(() => {
  fetchBooks();
});

async function fetchBooks(p = 0) {
  page.value = p;
  fetch(endpoint.value(p.toString(), size.toString()), {
    method: "GET",
    headers: { "Content-Type": "application/json" },
  })
      .then((resp) => resp.json())
      .then((data) => {
        console.log(data);
        paginateLoanableBooks.value = data;
        loanableBooks.value = paginateLoanableBooks.value?.content || [];
        totalItems.value = paginateLoanableBooks.value?.totalElements || 0;
        hasNext.value = (paginateLoanableBooks.value?.totalPages || 0) > p + 1;
      });
}

function translateStatus(status: LoanableBookStatus) {
  return i18n.global.t('loanable.book.status.' + status)
}

function getBookUrl(book: LoanableBook) {
  return book.status === LoanableBookStatus.LOANABLE
      ? SPA_BOOK_DETAILS(book.book.id.toString())
      : SPA_BORROWING_DETAILS(book.currentLoan!.id.toString());
}

function openModal(action: ModalAction, book: LoanableBook) {
  modal.value = {
    visible: true,
    action,
    bookId: book.id,
    title:
        action === ModalAction.DELETE
            ? i18n.global.t('collection.modal.delete.book.title')
            : i18n.global.t('collection.modal.status.book.title'),
    message:
        action === ModalAction.DELETE
            ? i18n.global.t('collection.modal.delete.book.message')
            : i18n.global.t('collection.modal.status.book.message', [translateStatus(book.nextStatus)]),
    yesMessage:
        action === ModalAction.DELETE
            ? i18n.global.t('collection.modal.delete.book.yes')
            : i18n.global.t('collection.modal.status.book.yes'),
    noMessage:
        action === ModalAction.DELETE
            ? i18n.global.t('collection.modal.delete.book.no')
            : i18n.global.t('collection.modal.status.book.no'),
  };
}

async function confirmModal() {
  const id = modal.value.bookId;
  if (!id) return;

  const endpoint =
      modal.value.action === ModalAction.DELETE
          ? API_LOANS_DELETE(id.toString())
          : API_LOANS_UPDATE_STATUS(id.toString())

  await fetch(endpoint, {
    method: 'POST',
  });

  modal.value.visible = false;
  // if deleting the last book in the page, go back to the previous one
  if (loanableBooks.value.length == 1 && page.value > 0) {
    page.value--;
  }
  await fetchBooks(page.value);
}
</script>

<template>
  <div class="p-6 bg-gray-100 text-gray-900">
    <div class="max-w-3xl mx-auto bg-white p-6 rounded-lg shadow-lg">
      <h1 class="text-2xl font-bold">{{ title }}</h1>

      <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mt-4">
        <div
            v-for="book in loanableBooks"
            :key="book.id"
            class="border p-2 rounded-lg bg-gray-50 relative"
        >
          <a :href="getBookUrl(book)">
            <img
                v-if="book.book.cover"
                :src="book.book.cover"
                alt="Couverture du livre"
                class="w-full h-40 object-contain rounded"
            />
            <div
                v-else
                class="w-full h-40 bg-gray-200 flex items-center justify-center rounded"
            >
              <p>{{ $t('book.details.noImage') }}</p>
            </div>
            <p class="text-center mt-2 text-sm font-medium">{{ book.book.title }}</p>
          </a>

          <p class="text-center mt-1 text-xs font-semibold">
            {{ translateStatus(book.status) }}
          </p>

          <p
              class="text-center mt-1 text-xs font-medium text-gray-700"
              v-if="book.currentLoan"
          >
            {{ isOwner
              ? $t('collection.borrowedBy', [book.currentLoan.borrower.username])
              : $t('collection.lendBy', [book.owner.username]) }}
          </p>

          <button
              v-if="book.canChangeStatus"
              class="block mx-auto mt-1 px-2 py-1 bg-blue-500 text-white text-xs rounded hover:bg-blue-400 transition"
              @click="openModal(ModalAction.STATUS, book)"
          >
            Changer statut
          </button>

          <button
              v-if="isOwner && book.status === LoanableBookStatus.LOANABLE"
              class="absolute top-2 right-2 px-1 py-0 bg-red-600 text-white text-sm rounded hover:bg-red-500"
              @click="openModal(ModalAction.DELETE, book)"
          >
            ✖
          </button>
        </div>
      </div>

      <!-- Pagination -->
      <div class="flex flex-col items-center mt-6">
        <span class="text-sm text-gray-700">
          <span class="mx-1">{{ $t('pagination.showing') }}</span>
          <span class="font-semibold text-gray-900">{{ startItem }}</span>
          <span class="mx-1">{{ $t('pagination.to') }}</span>
          <span class="font-semibold text-gray-900">{{ endItem }}</span>
          <span class="mx-1">{{ $t('pagination.of') }}</span>
          <span class="font-semibold text-gray-900">{{ totalItems }}</span>
          <span class="mx-1">{{ $t('pagination.entries') }}</span>
        </span>

        <div class="inline-flex mt-2 space-x-1">
          <button
              :disabled="page === 0"
              class="px-3 py-1 bg-gray-200 text-gray-800 rounded hover:bg-gray-300 transition"
              @click="fetchBooks(page - 1)"
          >
            ←
          </button>
          <span class="px-3 py-1 bg-blue-500 text-white rounded">{{ page + 1 }}</span>
          <button
              :disabled="!hasNext"
              class="px-3 py-1 bg-gray-200 text-gray-800 rounded hover:bg-gray-300 transition"
              @click="fetchBooks(page + 1)"
          >
            →
          </button>
        </div>
      </div>
    </div>

    <!-- Modale -->
    <div
        v-if="modal.visible"
        class="fixed inset-0 bg-black/50 flex items-center justify-center"
    >
      <div class="bg-white p-5 rounded-lg shadow-lg text-center">
        <h2 class="text-lg font-semibold">{{ modal.title }}</h2>
        <p class="mt-2">{{ modal.message }}</p>
        <div class="mt-4 flex justify-center gap-4">
          <button
              @click="confirmModal"
              class="bg-red-500 text-white px-4 py-2 rounded"
          >
            {{ modal.yesMessage }}
          </button>
          <button
              @click="modal.visible = false"
              class="bg-gray-300 px-4 py-2 rounded"
          >
            {{ modal.noMessage }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
