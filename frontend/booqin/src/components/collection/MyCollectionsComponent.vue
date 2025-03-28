<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import type {
  MyCollectionsResponseDTO,
  CollectionDetailsInMyCollectionsDTO,
  CollectionInputDTO
} from '@/models/collection/Collection';
import {
  API_MY_COLLECTIONS,
  API_CREATE_EMPTY_COLLECTION,
  API_EDIT_COLLECTION,
  API_DELETE_COLLECTION,
  API_GET_COLLECTION,
  API_GET_FOLLOWED_COLLECTION,
  API_UPDATE_COLLECTION, SPA_COLLECTION_DETAILS
} from '@/url';

const router = useRouter();

// State
const collectionsData = ref<MyCollectionsResponseDTO>({
  userFollowedCollections: [],
  collections: [],
  likedCollection: null
});
const isLoading = ref(true);
const error = ref<string | null>(null);
const successMessage = ref<string | null>(null);
const activeTab = ref('all-collections');

// Modals state
const showDeleteModal = ref(false);
const showNewCollectionModal = ref(false);
const showEditCollectionModal = ref(false);
const collectionToDelete = ref<{id: number, title: string} | null>(null);
const collectionToEdit = ref<CollectionDetailsInMyCollectionsDTO | null>(null);

// New collection form
const newCollection = ref<CollectionInputDTO>({
  title: '',
  description: '',
  visible: false
});
const errorMessage = ref('');

// Fetch collections data
const fetchCollections = async () => {
  try {
    isLoading.value = true;
    const response = await fetch(API_MY_COLLECTIONS, {
      //credentials: 'include'
    });

    if (!response.ok) {
      throw new Error('Failed to fetch collections');
    }

    const data = await response.json();
    collectionsData.value = {
      userFollowedCollections: data.userFollowedCollections || [],
      collections: data.collections || [],
      likedCollection: data.likedCollection || null
    };
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'An unknown error occurred';
  } finally {
    isLoading.value = false;
  }
};

// Create new collection
const createCollection = async () => {
  if (!newCollection.value.title.trim()) {
    errorMessage.value = 'Le titre est requis';
    return;
  }

  isLoading.value = true;
  errorMessage.value = '';

  try {
    const response = await fetch(API_CREATE_EMPTY_COLLECTION, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      credentials: 'include',
      body: JSON.stringify(newCollection.value)
    });

    if (!response.ok) {
      const errorData = await response.json();
      throw new Error(errorData.message || 'Échec de la création');
    }

    const createdCollection = await response.json();

    // Fermer le modal et réinitialiser le formulaire
    showNewCollectionModal.value = false;
    newCollection.value = { title: '', description: '', visible: false };

    // Rafraîchir la liste des collections
    fetchCollections();

  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : 'Une erreur inconnue est survenue';
  } finally {
    isLoading.value = false;
  }
};

// Prepare collection for editing
const prepareEditCollection = (collection: CollectionDetailsInMyCollectionsDTO) => {
  collectionToEdit.value = { ...collection };
  showEditCollectionModal.value = true;
};

// Update collection
const updateCollection = async () => {
  if (!collectionToEdit.value) return;

  try {
    const response = await fetch(API_UPDATE_COLLECTION, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(collectionToEdit.value),
      //credentials: 'include'
    });

    if (!response.ok) {
      throw new Error('Failed to update collection');
    }

    const updatedCollection = await response.json();

    if (updatedCollection && updatedCollection.id) {
      // Update in collections list
      const index = collectionsData.value.collections.findIndex(c => c.id === updatedCollection.id);
      if (index !== -1) {
        collectionsData.value.collections[index] = updatedCollection;
      }

      // Update in liked collection if needed
      if (collectionsData.value.likedCollection?.id === updatedCollection.id) {
        collectionsData.value.likedCollection = updatedCollection;
      }

      successMessage.value = 'Collection mise à jour avec succès !';
      showEditCollectionModal.value = false;

      setTimeout(() => {
        successMessage.value = null;
      }, 3000);
    }
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'Failed to update collection';
  }
};

// Delete collection
const confirmDeleteCollection = async () => {
  if (!collectionToDelete.value?.id) {
    error.value = 'No collection selected for deletion';
    return;
  }

  try {
    const response = await fetch(API_DELETE_COLLECTION(collectionToDelete.value.id.toString()), {
      method: 'POST',
      //credentials: 'include'
    });

    if (!response.ok) {
      throw new Error('Failed to delete collection');
    }

    // Remove from collections list
    collectionsData.value.collections = collectionsData.value.collections.filter(
      c => c.id !== collectionToDelete.value?.id
    );

    // Also check if it's in userFollowedCollections or likedCollection
    collectionsData.value.userFollowedCollections = collectionsData.value.userFollowedCollections.filter(
      c => c.id !== collectionToDelete.value?.id
    );

    if (collectionsData.value.likedCollection?.id === collectionToDelete.value.id) {
      collectionsData.value.likedCollection = null;
    }

    successMessage.value = 'Collection supprimée avec succès !';
    showDeleteModal.value = false;
    collectionToDelete.value = null;

    setTimeout(() => {
      successMessage.value = null;
    }, 3000);
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'Failed to delete collection';
  }
};

// Navigate to collection details
const navigateToCollection = (id: number) => {
  router.push(SPA_COLLECTION_DETAILS(id.toString()));
};

// Navigate to followed collection
const navigateToFollowedCollection = (userId: number) => {
  router.push(API_GET_FOLLOWED_COLLECTION(userId.toString()));
};

// Initialize
onMounted(() => {
  fetchCollections();
});
</script>

<template>
  <div class="min-h-screen bg-gray-100 py-8 px-4">
    <h1 class="text-3xl font-bold mb-6 text-center">Mes Collections</h1>

    <!-- Success Message -->
    <div
      v-if="successMessage"
      class="fixed bottom-5 left-5 w-full max-w-sm p-4 text-sm text-green-800 bg-green-100 border border-green-300 rounded-lg shadow-md transition-opacity duration-500"
    >
      <p>{{ successMessage }}</p>
    </div>

    <!-- Error Message -->
    <div
      v-if="error"
      class="fixed bottom-5 left-5 w-full max-w-sm p-4 text-sm text-red-800 bg-red-100 border border-red-300 rounded-lg shadow-md"
    >
      <p>{{ error }}</p>
      <button
        @click="error = null"
        class="absolute top-2 right-2 text-red-600 hover:text-red-900"
      >
        ✖
      </button>
    </div>

    <!-- Loading State -->
    <div v-if="isLoading" class="flex justify-center items-center py-20">
      <div class="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-blue-500"></div>
    </div>

    <!-- Content -->
    <div v-else>
      <!-- New Collection Button -->
      <div class="flex justify-center mb-6">
        <button
          @click="showNewCollectionModal = true"
          class="px-4 py-2 bg-gray-700 text-white rounded hover:bg-gray-600"
        >
          + Nouvelle Collection
        </button>
      </div>

      <!-- Tabs -->
      <div class="flex justify-center mb-6 border-b">
        <button
          class="px-4 py-2 cursor-pointer"
          :class="{
            'font-bold border-b-2 border-blue-500': activeTab === 'all-collections'
          }"
          @click="activeTab = 'all-collections'"
        >
          Tous
        </button>
        <button
          class="px-4 py-2 cursor-pointer"
          :class="{
            'font-bold border-b-2 border-blue-500': activeTab === 'public-collections'
          }"
          @click="activeTab = 'public-collections'"
        >
          Collection publique
        </button>
        <button
          class="px-4 py-2 cursor-pointer"
          :class="{
            'font-bold border-b-2 border-blue-500': activeTab === 'private-collections'
          }"
          @click="activeTab = 'private-collections'"
        >
          Collection privée
        </button>
      </div>

      <!-- All Collections Tab -->
      <div v-show="activeTab === 'all-collections'">
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <!-- User's Collections -->
          <div
            v-for="collection in collectionsData.collections"
            :key="collection.id"
            class="bg-white rounded-lg shadow-md p-4 border"
          >
            <a
              @click="navigateToCollection(collection.id)"
              class="text-xl font-semibold mb-2 text-blue-600 hover:underline cursor-pointer"
            >
              {{ collection.title }}
            </a>
            <p class="text-gray-600">{{ collection.description }}</p>

            <span
              class="text-sm font-medium"
              :class="collection.visible ? 'text-green-500' : 'text-red-500'"
            >
              {{ collection.visible ? 'Publique' : 'Privée' }}
            </span>

            <div class="mt-4 flex space-x-2">
              <!-- Edit Button -->
              <button
                @click="prepareEditCollection(collection)"
                class="px-3 py-1 bg-blue-600 text-white text-sm rounded hover:bg-blue-500"
              >
                Modifier
              </button>

              <!-- Delete Button -->
              <button
                type="button"
                @click="() => {
                  collectionToDelete = { id: collection.id, title: collection.title };
                  showDeleteModal = true;
                }"
                class="px-2 py-1 bg-red-600 text-white text-sm rounded hover:bg-red-500"
              >
                ✖
              </button>
            </div>
          </div>

          <!-- Followed Collections -->
          <div
            v-for="collection in collectionsData.userFollowedCollections"
            :key="'followed-' + collection.id"
            class="bg-white rounded-lg shadow-md p-4 border"
          >
            <a
              @click="navigateToFollowedCollection(collection.user.id)"
              class="text-xl font-semibold mb-2 text-blue-600 hover:underline cursor-pointer"
            >
              {{ collection.title }}
            </a>
            <p class="text-gray-600">{{ collection.description }}</p>

            <span
              class="text-sm font-medium"
              :class="collection.visible ? 'text-green-500' : 'text-red-500'"
            >
              {{ collection.visible ? 'Publique' : 'Privée' }}
            </span>
          </div>

          <!-- Liked Collection -->
          <div
            v-if="collectionsData.likedCollection"
            class="bg-white rounded-lg shadow-md p-4 border"
          >
            <a
              @click="navigateToCollection(collectionsData.likedCollection.id)"
              class="text-xl font-semibold mb-2 text-purple-600 hover:underline cursor-pointer"
            >
              {{ collectionsData.likedCollection.title }}
            </a>
            <span>👍</span>
            <p class="text-gray-600">{{ collectionsData.likedCollection.description }}</p>

            <span
              class="text-sm font-medium"
              :class="collectionsData.likedCollection.visible ? 'text-green-500' : 'text-red-500'"
            >
              {{ collectionsData.likedCollection.visible ? 'Publique' : 'Privée' }}
            </span>
          </div>
        </div>
      </div>

      <!-- Public Collections Tab -->
      <div v-show="activeTab === 'public-collections'">
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <div
            v-for="collection in collectionsData.collections.filter(c => c.visible)"
            :key="collection.id"
            class="bg-green-100 rounded-lg shadow-md p-4 border"
          >
            <a
              @click="navigateToCollection(collection.id)"
              class="text-xl font-semibold mb-2 text-blue-600 hover:underline cursor-pointer"
            >
              {{ collection.title }}
            </a>
            <p class="text-gray-600">{{ collection.description }}</p>

            <div class="mt-4 flex space-x-2">
              <button
                @click="prepareEditCollection(collection)"
                class="px-3 py-1 bg-blue-600 text-white text-sm rounded hover:bg-blue-500"
              >
                Modifier
              </button>

              <button
                type="button"
                @click="() => {
                  collectionToDelete = { id: collection.id, title: collection.title };
                  showDeleteModal = true;
                }"
                class="px-2 py-1 bg-red-600 text-white text-sm rounded hover:bg-red-500"
              >
                ✖
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Private Collections Tab -->
      <div v-show="activeTab === 'private-collections'">
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <div
            v-for="collection in collectionsData.collections.filter(c => !c.visible)"
            :key="collection.id"
            class="bg-red-100 rounded-lg shadow-md p-4 border"
          >
            <a
              @click="navigateToCollection(collection.id)"
              class="text-xl font-semibold mb-2 text-blue-600 hover:underline cursor-pointer"
            >
              {{ collection.title }}
            </a>
            <p class="text-gray-600">{{ collection.description }}</p>

            <div class="mt-4 flex space-x-2">
              <button
                @click="prepareEditCollection(collection)"
                class="px-3 py-1 bg-blue-600 text-white text-sm rounded hover:bg-blue-500"
              >
                Modifier
              </button>

              <button
                type="button"
                @click="() => {
                  collectionToDelete = { id: collection.id, title: collection.title };
                  showDeleteModal = true;
                }"
                class="px-2 py-1 bg-red-600 text-white text-sm rounded hover:bg-red-500"
              >
                ✖
              </button>
            </div>
          </div>

          <!-- Followed Collections in Private Tab -->
          <div
            v-for="collection in collectionsData.userFollowedCollections"
            :key="'followed-' + collection.id"
            class="bg-white rounded-lg shadow-md p-4 border"
          >
            <a
              @click="navigateToFollowedCollection(collection.user.id)"
              class="text-xl font-semibold mb-2 text-blue-600 hover:underline cursor-pointer"
            >
              {{ collection.title }}
            </a>
            <p class="text-gray-600">{{ collection.description }}</p>

            <span
              class="text-sm font-medium"
              :class="collection.visible ? 'text-green-500' : 'text-red-500'"
            >
              {{ collection.visible ? 'Publique' : 'Privée' }}
            </span>
          </div>

          <!-- Liked Collection in Private Tab -->
          <div
            v-if="collectionsData.likedCollection"
            class="bg-red-100 rounded-lg shadow-md p-4 border"
          >
            <a
              @click="navigateToCollection(collectionsData.likedCollection.id)"
              class="text-xl font-semibold mb-2 text-purple-600 hover:underline cursor-pointer"
            >
              {{ collectionsData.likedCollection.title }}
            </a>
            <span>👍</span>
            <p class="text-gray-600">{{ collectionsData.likedCollection.description }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- Delete Confirmation Modal -->
    <div
      v-if="showDeleteModal"
      class="fixed inset-0 flex items-center justify-center bg-black/50"
    >
      <div class="bg-white p-5 rounded-lg shadow-lg text-center">
        <p class="text-lg">
          Voulez-vous vraiment supprimer la collection "{{ collectionToDelete?.title }}" ?
        </p>

        <div class="mt-4 flex justify-center gap-4">
          <button
            @click="confirmDeleteCollection"
            class="bg-red-500 text-white px-4 py-2 rounded"
          >
            Oui
          </button>
          <button
            @click="showDeleteModal = false"
            class="bg-gray-300 px-4 py-2 rounded"
          >
            Non
          </button>
        </div>
      </div>
    </div>

    <!-- New Collection Modal -->
    <div
      v-if="showNewCollectionModal"
      class="fixed inset-0 flex items-center justify-center bg-black/50"
    >
      <div class="bg-white p-5 rounded-lg shadow-lg text-center">
        <h2 class="text-xl font-bold text-gray-800">Créer une nouvelle collection</h2>

        <form @submit.prevent="createCollection" class="space-y-4">
          <div class="space-y-1">
            <label for="title" class="block text-sm font-medium text-gray-700">Titre :</label>
            <input
              v-model="newCollection.title"
              type="text"
              id="title"
              placeholder="Entrez le titre"
              class="w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-blue-500 focus:outline-none"
              required
            >
          </div>

          <div class="space-y-1">
            <label for="description" class="block text-sm font-medium text-gray-700">Description :</label>
            <textarea
              v-model="newCollection.description"
              id="description"
              placeholder="Entrez la description"
              class="w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-blue-500 focus:outline-none"
            ></textarea>
          </div>

          <div class="space-y-1">
            <label for="visibility" class="block text-sm font-medium text-gray-700">Visibilité :</label>
            <select
              v-model="newCollection.visible"
              id="visibility"
              class="w-full px-3 py-2 border rounded-lg bg-white focus:ring-2 focus:ring-blue-500 focus:outline-none"
            >
              <option :value="true">Publique</option>
              <option :value="false">Privée</option>
            </select>
          </div>

          <div class="flex justify-end gap-2 pt-4">
            <button
              type="submit"
              class="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition"
            >
              Créer
            </button>
            <button
              type="button"
              @click="showNewCollectionModal = false"
              class="bg-gray-600 text-white px-4 py-2 rounded-lg hover:bg-gray-700 transition"
            >
              Annuler
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Edit Collection Modal -->
    <div
      v-if="showEditCollectionModal && collectionToEdit"
      class="fixed inset-0 flex items-center justify-center bg-black/50"
    >
      <div class="bg-white p-5 rounded-lg shadow-lg text-center">
        <h2 class="text-xl font-bold text-gray-800">Modifier collection</h2>

        <form @submit.prevent="updateCollection" class="space-y-4">
          <input type="hidden" name="id" :value="collectionToEdit.id" />

          <div class="space-y-1">
            <label for="editTitle" class="block text-sm font-medium text-gray-700">Titre :</label>
            <input
              v-model="collectionToEdit.title"
              type="text"
              id="editTitle"
              placeholder="Entrez le titre"
              class="w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-blue-500 focus:outline-none"
              required
            >
          </div>

          <div class="space-y-1">
            <label for="editDescription" class="block text-sm font-medium text-gray-700">Description :</label>
            <textarea
              v-model="collectionToEdit.description"
              id="editDescription"
              placeholder="Entrez la description"
              class="w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-blue-500 focus:outline-none"
            ></textarea>
          </div>

          <div class="space-y-1">
            <label for="editVisibility" class="block text-sm font-medium text-gray-700">Visibilité :</label>
            <select
              v-model="collectionToEdit.visible"
              id="editVisibility"
              class="w-full px-3 py-2 border rounded-lg bg-white focus:ring-2 focus:ring-blue-500 focus:outline-none"
            >
              <option :value="true">Publique</option>
              <option :value="false">Privée</option>
            </select>
          </div>

          <div class="flex justify-end gap-2 pt-4">
            <button
              type="submit"
              class="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition"
            >
              Sauvegarder
            </button>
            <button
              type="button"
              @click="showEditCollectionModal = false"
              class="bg-gray-600 text-white px-4 py-2 rounded-lg hover:bg-gray-700 transition"
            >
              Annuler
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Custom styles if needed */
</style>