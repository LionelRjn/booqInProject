<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import CommentsSection from '@/components/comments/CommentsSection.vue';
import {
  API_GET_COLLECTION,
  API_ADD_COLLECTION_COMMENT,
  API_VOTE_COLLECTION,
  API_VOTE_COLLECTION_COMMENT,
  API_SUBSCRIBE_COLLECTION,
  API_DELETE_COLLECTION,
  API_DELETE_BOOK_FROM_COLLECTION,
  SPA_MY_COLLECTIONS
} from '@/url.ts';
import type { CollectionDetailsResponseDTO } from '@/models/collection/Collection.ts';
import { VoteType } from '@/models/collection/Collection.ts';

const route = useRoute();
const collection = ref<CollectionDetailsResponseDTO | null>(null);
const error = ref<string | null>(null);

// Fetch collection details
const fetchCollectionDetails = async () => {
  try {
    const response = await fetch(API_GET_COLLECTION(route.params.id.toString()));
    if (!response.ok) throw new Error('Failed to fetch collection');
    collection.value = await response.json();
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'Unknown error';
  }
};

// Handle collection subscription
const toggleSubscription = async () => {
  if (!collection.value) return;

  try {
    const response = await fetch(API_SUBSCRIBE_COLLECTION, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ collectionId: collection.value.id })
    });

    if (response.ok) {
      collection.value.isFollowing = !collection.value.isFollowing;
      collection.value.followText = collection.value.isFollowing ? 'Se désabonner' : 'S\'abonner';
    }
  } catch (err) {
    error.value = 'Failed to update subscription';
  }
};

// Handle collection voting
const voteCollection = async (voteType: VoteType) => {
  if (!collection.value) return;

  try {
    const response = await fetch(API_VOTE_COLLECTION(collection.value.id.toString()), {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ voteType })
    });

    if (response.ok) {
      const data = await response.json();
      collection.value.upVotes = data.newUpVotes;
      collection.value.downVotes = data.newDownVotes;
      collection.value.userVote = data.currentUserVote;
    }
  } catch (err) {
    error.value = 'Failed to submit vote';
  }
};

// Handle comment voting
const voteComment = async (commentId: number, voteType: VoteType) => {
  if (!collection.value) return;

  try {
    const response = await fetch(API_VOTE_COLLECTION_COMMENT(commentId.toString()), {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ voteType })
    });

    if (response.ok) {
      const data = await response.json();
      updateCommentVotes(commentId, data.newUpVotes, data.newDownVotes, data.currentUserVote);
    }
  } catch (err) {
    error.value = 'Failed to submit vote';
  }
};

// Helper to update comment votes
const updateCommentVotes = (commentId: number, upVotes: number, downVotes: number, userVote: VoteType | null) => {
  if (!collection.value) return;

  // Update in main comments
  const mainComment = collection.value.comments.find(c => c.id === commentId);
  if (mainComment) {
    mainComment.upVotes = upVotes;
    mainComment.downVotes = downVotes;
    if (userVote !== null) {
      collection.value.userVoteMap[commentId] = userVote;
    } else {
      delete collection.value.userVoteMap[commentId];
    }
    return;
  }

  // Note: For replies, we'd need to implement a recursive search if replies are nested in the DTO
};

// Handle adding a new comment
const addComment = async (content: string) => {
  if (!collection.value || !content.trim()) return;

  try {
    const response = await fetch(API_ADD_COLLECTION_COMMENT(collection.value.id.toString()), {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ content })
    });

    if (response.ok) {
      await fetchCollectionDetails();
    }
  } catch (err) {
    error.value = 'Failed to add comment';
  }
};

// Handle adding a reply
const addReply = async (parentCommentId: number, content: string) => {
  if (!collection.value || !content.trim()) return;

  try {
    const response = await fetch(API_ADD_COLLECTION_COMMENT(collection.value.id.toString()), {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        content,
        parentCommentId
      })
    });

    if (response.ok) {
      await fetchCollectionDetails();
    }
  } catch (err) {
    error.value = 'Failed to add reply';
  }
};

// Handle book removal from collection
const deleteBookFromCollection = async (bookId: number) => {
  if (!collection.value) return;

  try {
    const response = await fetch(API_DELETE_BOOK_FROM_COLLECTION(collection.value.id.toString(), bookId.toString()), {
      method: 'POST'
    });

    if (response.ok) {
      await fetchCollectionDetails();
    }
  } catch (err) {
    error.value = 'Failed to remove book from collection';
  }
};

// Handle collection deletion
const deleteCollection = async () => {
  if (!collection.value) return;

  try {
    const response = await fetch(API_DELETE_COLLECTION(collection.value.id.toString()), {
      method: 'POST'
    });

    if (response.ok) {
      window.location.href = SPA_MY_COLLECTIONS;
    }
  } catch (err) {
    error.value = 'Failed to delete collection';
  }
};

// Handle comment deletion
const deleteComment = async (commentId: number) => {
  if (!collection.value) return;

  try {
    const response = await fetch(`/api/v1/collections/admin/remove-comment/${collection.value.id}/${commentId}`, {
      method: 'POST'
    });

    if (response.ok) {
      await fetchCollectionDetails();
    }
  } catch (err) {
    error.value = 'Failed to delete comment';
  }
};

onMounted(fetchCollectionDetails);
</script>

<template>
  <div class="p-6 bg-gray-100 text-gray-900">
    <div v-if="error" class="text-red-500">{{ error }}</div>

    <div v-if="collection" class="max-w-3xl mx-auto bg-white p-6 rounded-lg shadow-lg relative">
      <!-- Collection header with delete button -->
      <button
        v-if="collection.isCollectionDeletable"
        type="button"
        @click="deleteCollection"
        class="absolute top-2 right-2 px-2 py-1 bg-red-600 text-white text-sm rounded hover:bg-red-500"
      >
        ✖
      </button>

      <div class="mb-4">
        <p class="text-2xl font-bold text-gray-700">{{ collection.title }}</p>
        <p class="mt-2 text-gray-700 font-semibold">
          Visibilité : <span :class="collection.visible ? 'text-blue-500' : 'text-gray-500'">
            {{ collection.visible ? 'Publique' : 'Privée' }}
          </span>
        </p>

        <p v-if="collection.user" class="mt-2 text-gray-700 font-semibold">
          Créateur :
          <router-link
            :to="`/users/${collection.user.id}`"
            class="text-blue-500 hover:underline"
          >
            {{ collection.user.username }}
          </router-link>
        </p>

        <div v-if="collection.user">
          <p class="mt-2 text-gray-700 font-semibold">Description :</p>
          <p class="text-gray-700">{{ collection.description }}</p>
        </div>
      </div>

      <!-- Subscription button -->
      <div v-if="collection.id" class="mt-4">
        <button
          v-if="collection.followText !== 'No Button'"
          @click="toggleSubscription"
          class="py-1.5 px-4 rounded-md hover:bg-blue-600 transition duration-200 bg-blue-500 text-white text-sm"
        >
          {{ collection.followText }}
        </button>
      </div>

      <!-- Voting buttons -->
      <div class="flex items-center space-x-4 mt-4">
        <!-- UPVOTE button -->
        <button
          @click="voteCollection(VoteType.UPVOTE)"
          :class="[
            'flex items-center space-x-1 transition-colors duration-200',
            collection.userVote === VoteType.UPVOTE ? 'text-blue-600 font-bold' : 'text-gray-500 hover:text-blue-500'
          ]"
        >
          👍 <span>{{ collection.upVotes }}</span>
        </button>

        <!-- DOWNVOTE button -->
        <button
          @click="voteCollection(VoteType.DOWNVOTE)"
          :class="[
            'flex items-center space-x-1 transition-colors duration-200',
            collection.userVote === VoteType.DOWNVOTE ? 'text-red-600 font-bold' : 'text-gray-500 hover:text-red-500'
          ]"
        >
          👎 <span>{{ collection.downVotes }}</span>
        </button>
      </div>

      <!-- Books in collection -->
      <h2 class="text-xl font-semibold mt-6">Livres de la collection</h2>
      <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mt-4">
        <div
          v-for="book in collection.books"
          :key="book.id"
          class="border p-2 rounded-lg bg-gray-50 relative"
        >
          <router-link :to="`/books/${book.id}`">
            <img
              v-if="book.coverImage"
              :src="book.coverImage"
              alt="Couverture du livre"
              class="w-full h-40 object-contain rounded"
            >
            <div v-else class="w-full h-40 bg-gray-200 flex items-center justify-center rounded">
              Pas d'image disponible
            </div>
            <p class="text-center mt-2 text-sm font-medium">{{ book.title }}</p>
          </router-link>

          <!-- Delete book button -->
          <button
            v-if="collection.editable"
            @click="deleteBookFromCollection(book.id)"
            class="absolute top-2 right-2 px-1 py-0 bg-red-600 text-white text-sm rounded hover:bg-red-500"
          >
            ✖
          </button>
        </div>
      </div>

      <!-- Comments section -->
      <CommentsSection
        v-if="collection.id"
        :entity-id="collection.id"
        base-path="collections"
        :comments="collection.comments"
        :is-admin="collection.isAdmin"
        :user-vote-map="collection.userVoteMap"
        @vote="voteComment"
        @delete="deleteComment"
        @add-comment="addComment"
        @add-reply="addReply"
      />
    </div>
  </div>
</template>