<script setup lang="ts">
import { ref, onMounted, watch } from 'vue';
import { useRoute } from 'vue-router';
import {
  API_GET_COLLECTION,
  API_ADD_COLLECTION_COMMENT,
  API_GET_COLLECTION_COMMENT_REPLIES,
  API_VOTE_COLLECTION,
  API_VOTE_COLLECTION_COMMENT,
  API_SUBSCRIBE_COLLECTION,
  API_DELETE_COLLECTION,
  API_DELETE_BOOK_FROM_COLLECTION, SPA_MY_COLLECTIONS
} from '@/url.ts';
import type { CollectionDetailsResponseDTO } from '@/models/collection/Collection.ts';
import { VoteType } from '@/models/collection/Collection.ts';
import type { CommentDTO } from '@/models/comment/Comment.ts';

const route = useRoute();
const collection = ref<CollectionDetailsResponseDTO | null>(null);
const newComment = ref('');
const replyContent = ref<Record<number, string>>({});
const showReplyForm = ref<Record<number, boolean>>({});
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
      collection.value.upVotes = data.upVotes;
      collection.value.downVotes = data.downVotes;
      collection.value.userVote = data.userVote;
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
      // Update the specific comment's votes in the collection.comments array
      const commentIndex = collection.value.comments.findIndex(c => c.id === commentId);
      if (commentIndex !== -1) {
        collection.value.comments[commentIndex].upVotes = data.upVotes;
        collection.value.comments[commentIndex].downVotes = data.downVotes;
        collection.value.userVoteMap[commentId] = data.userVote;
      }
    }
  } catch (err) {
    error.value = 'Failed to submit vote';
  }
};

// Handle adding a new comment
const addComment = async () => {
  if (!collection.value || !newComment.value.trim()) return;

  try {
    const response = await fetch(API_ADD_COLLECTION_COMMENT(collection.value.id.toString()), {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ content: newComment.value })
    });

    if (response.ok) {
      newComment.value = '';
      await fetchCollectionDetails(); // Refresh comments
    }
  } catch (err) {
    error.value = 'Failed to add comment';
  }
};

// Handle adding a reply
const addReply = async (parentCommentId: number) => {
  if (!collection.value || !replyContent.value[parentCommentId]?.trim()) return;

  try {
    const response = await fetch(API_ADD_COLLECTION_COMMENT(collection.value.id.toString()), {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        content: replyContent.value[parentCommentId],
        parentCommentId
      })
    });

    if (response.ok) {
      replyContent.value[parentCommentId] = '';
      showReplyForm.value[parentCommentId] = false;
      await fetchCollectionDetails(); // Refresh comments
    }
  } catch (err) {
    error.value = 'Failed to add reply';
  }
};

// Toggle reply form visibility
const toggleReplyForm = (commentId: number) => {
  showReplyForm.value[commentId] = !showReplyForm.value[commentId];
  if (showReplyForm.value[commentId]) {
    replyContent.value[commentId] = '';
  }
};

// Fetch replies for a comment
const fetchReplies = async (commentId: number) => {
  try {
    const response = await fetch(API_GET_COLLECTION_COMMENT_REPLIES(commentId.toString()));
    if (response.ok) {
      const replies = await response.json();
      if (collection.value) {
        collection.value.comments = collection.value.comments.map(comment =>
          comment.id === commentId ? { ...comment, replies } : comment
        );
      }
    }
  } catch (err) {
    error.value = 'Failed to fetch replies';
    console.error(err);
  }
};

// Gestion basique de l'affichage avec un Set
const showingReplies = ref(new Set<number>());

const toggleReplies = (commentId: number) => {
  if (showingReplies.value.has(commentId)) {
    showingReplies.value.delete(commentId);
  } else {
    showingReplies.value.add(commentId);
    if (!collection.value?.comments.find(c => c.id === commentId)?.replies) {
      fetchReplies(commentId);
    }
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
      await fetchCollectionDetails(); // Refresh collection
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
      // Redirect to collections page or home after deletion
      window.location.href = SPA_MY_COLLECTIONS;
    }
  } catch (err) {
    error.value = 'Failed to delete collection';
  }
};

// Format date as "time ago"
const timeAgo = (dateString: string): string => {
  const date = new Date(dateString);
  const now = new Date();
  const seconds = Math.floor((now.getTime() - date.getTime()) / 1000);

  if (seconds < 60) return `il y a ${seconds} secondes`;
  const minutes = Math.floor(seconds / 60);
  if (minutes < 60) return `il y a ${minutes} minutes`;
  const hours = Math.floor(minutes / 60);
  if (hours < 24) return `il y a ${hours} heures`;
  const days = Math.floor(hours / 24);
  if (days < 30) return `il y a ${days} jours`;
  const months = Math.floor(days / 30);
  if (months < 12) return `il y a ${months} mois`;
  const years = Math.floor(months / 12);
  return `il y a ${years} ans`;
};


// to delete comments
const commentToDelete = ref<number | null>(null);
const showDeleteModal = ref(false);

const confirmDeleteComment = (commentId: number) => {
  commentToDelete.value = commentId;
  showDeleteModal.value = true;
};

const deleteComment = async () => {
  if (!commentToDelete.value || !collection.value) return;

  try {
    const response = await fetch(`/api/v1/collections/admin/remove-comment/${collection.value.id}/${commentToDelete.value}`, {
      method: 'POST'
    });

    if (response.ok) {
      await fetchCollectionDetails();
    }
  } catch (err) {
    error.value = 'Échec de la suppression du commentaire';
    console.error(err);
  } finally {
    showDeleteModal.value = false;
  }
};





// Initialize
onMounted(fetchCollectionDetails);
watch(() => route.params.id, fetchCollectionDetails);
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
      <div class="max-w-2xl mx-auto bg-white p-4 rounded-lg shadow-md mt-6">
        <h2 class="text-2xl font-semibold mb-4">Commentaires</h2>

        <!-- Comment form -->
        <form @submit.prevent="addComment" class="mb-4">
          <textarea
            v-model="newComment"
            class="w-full p-2 border rounded"
            placeholder="Ajoutez un commentaire..."
            required
          ></textarea>
          <button type="submit" class="bg-blue-500 text-white px-4 py-2 rounded mt-2">
            Commenter
          </button>
        </form>

        <!-- Comments list -->
        <div id="comments">
          <div
            v-for="comment in collection.comments"
            :key="comment.id"
            class="mb-4 p-3 bg-gray-50 rounded"
          >
            <!-- Comment block -->
            <div>
              <!-- Admin delete button -->
              <button
                v-if="collection.isAdmin"
                type="button"
                @click="confirmDeleteComment(comment.id)"
                class="bg-red-500 text-white rounded-full p-1 text-xs float-right"
              >
                X
              </button>

              <p class="font-bold">
                <span>{{ comment.username }}</span> •
                <span class="text-gray-500 text-sm">{{ timeAgo(comment.createdAt) }}</span>
              </p>
              <p>{{ comment.content }}</p>

              <div class="flex items-center space-x-2 mt-2">
                <!-- Vote buttons -->
                <button
                  @click="voteComment(comment.id, VoteType.UPVOTE)"
                  :class="[
                    'flex items-center',
                    collection.userVoteMap[comment.id] === VoteType.UPVOTE ? 'text-blue-600 font-bold' : 'text-gray-500 hover:text-blue-500'
                  ]"
                >
                  👍 <span :id="'upVotes-' + comment.id">{{ comment.upVotes }}</span>
                </button>

                <button
                  @click="voteComment(comment.id, VoteType.DOWNVOTE)"
                  :class="[
                    'flex items-center',
                    collection.userVoteMap[comment.id] === VoteType.DOWNVOTE ? 'text-red-600 font-bold' : 'text-gray-500 hover:text-red-500'
                  ]"
                >
                  👎 <span :id="'downVotes-' + comment.id">{{ comment.downVotes }}</span>
                </button>

                <!-- Reply button -->
                <button
                  @click="toggleReplyForm(comment.id)"
                  class="text-sm text-gray-500"
                >
                  Répondre
                </button>
              </div>

              <!-- Reply form -->
              <div
                v-if="showReplyForm[comment.id]"
                class="mt-2"
                :id="'reply-form-' + comment.id"
              >
                <form @submit.prevent="addReply(comment.id)">
                  <textarea
                    v-model="replyContent[comment.id]"
                    class="border p-2 w-full rounded"
                    placeholder="Écrire une réponse..."
                  ></textarea>
                  <button type="submit" class="bg-blue-500 text-white px-4 py-1 mt-2 rounded">
                    Envoyer
                  </button>
                  <button
                    type="button"
                    @click="toggleReplyForm(comment.id)"
                    class="text-gray-500 px-2"
                  >
                    Annuler
                  </button>
                </form>
              </div>

              <!-- Replies toggle button -->
              <button
                v-if="comment.replies && comment.replies.length > 0"
                @click="toggleReplies(comment.id)"
                class="text-blue-500 text-sm mt-2"
              >
                {{ comment.replies.length }} réponses
              </button>

              <!-- Replies list -->
              <div
                v-if="showingReplies.has(comment.id) && comment.replies"
                class="ml-6 mt-2"
                :id="'replies-' + comment.id"
              >
                <div
                  v-for="reply in comment.replies"
                  :key="reply.id"
                  class="mb-2 p-2 bg-gray-200 rounded"
                >
                  <!-- Reply block (similar structure to comment) -->
                  <button
                    v-if="collection.isAdmin"
                    type="button"
                    @click="confirmDeleteComment(reply.id)"
                    class="bg-red-500 text-white rounded-full p-1 text-xs float-right"
                  >
                    X
                  </button>

                  <p class="font-bold">
                    <span>{{ reply.username }}</span> •
                    <span class="text-gray-500 text-sm">{{ timeAgo(reply.createdAt) }}</span>
                  </p>
                  <p>{{ reply.content }}</p>

                  <div class="flex items-center space-x-2 mt-1">
                    <!-- Vote buttons for replies -->
                    <button
                      @click="voteComment(reply.id, VoteType.UPVOTE)"
                      :class="[
                        'flex items-center text-sm',
                        collection.userVoteMap[reply.id] === VoteType.UPVOTE ? 'text-blue-600 font-bold' : 'text-gray-500 hover:text-blue-500'
                      ]"
                    >
                      👍 <span :id="'upVotes-' + reply.id">{{ reply.upVotes }}</span>
                    </button>

                    <button
                      @click="voteComment(reply.id, VoteType.DOWNVOTE)"
                      :class="[
                        'flex items-center text-sm',
                        collection.userVoteMap[reply.id] === VoteType.DOWNVOTE ? 'text-red-600 font-bold' : 'text-gray-500 hover:text-red-500'
                      ]"
                    >
                      👎 <span :id="'downVotes-' + reply.id">{{ reply.downVotes }}</span>
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- Modale de confirmation -->
  <div v-if="showDeleteModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center">
    <div class="bg-white p-5 rounded-lg shadow-lg text-center">
      <p>Voulez-vous vraiment supprimer ce commentaire ?</p>
      <div class="mt-4 flex justify-center gap-4">
        <button @click="deleteComment" class="bg-red-500 text-white px-4 py-2 rounded">Oui</button>
        <button @click="showDeleteModal = false" class="bg-gray-300 px-4 py-2 rounded">Non</button>
      </div>
    </div>
  </div>
</template>