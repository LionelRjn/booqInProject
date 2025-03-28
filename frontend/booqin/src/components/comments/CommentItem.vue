<script setup lang="ts">
import { ref } from 'vue';
import type { CommentDTO } from '@/models/comment/Comment.ts';
import { VoteType } from '@/models/collection/Collection.ts';

const props = defineProps<{
  comment: CommentDTO;
  basePath: string;
  entityId: number;
  isAdmin: boolean;
  userVoteMap: Record<number, VoteType>;
}>();

const emit = defineEmits(['vote', 'delete', 'reply']);

const showReplyForm = ref(false);
const replyContent = ref('');
const showingReplies = ref(false);

const submitReply = () => {
  if (replyContent.value.trim()) {
    emit('reply', props.comment.id, replyContent.value);
    replyContent.value = '';
    showReplyForm.value = false;
  }
};

const voteComment = (voteType: VoteType) => {
  emit('vote', props.comment.id, voteType)
}

const deleteComment = () => {
  emit('delete', props.comment.id)
}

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
</script>

<template>
  <div class="comment-container">
    <div class="p-3 bg-gray-50 rounded">
      <!-- Admin delete button -->
      <button
        v-if="isAdmin"
        @click="deleteComment"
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
          @click="voteComment(VoteType.UPVOTE)"
          :class="[
            'flex items-center',
            userVoteMap[comment.id] === VoteType.UPVOTE ? 'text-blue-600 font-bold' : 'text-gray-500 hover:text-blue-500'
          ]"
        >
          👍 <span>{{ comment.upVotes }}</span>
        </button>

        <button
          @click="voteComment(VoteType.DOWNVOTE)"
          :class="[
            'flex items-center',
            userVoteMap[comment.id] === VoteType.DOWNVOTE ? 'text-red-600 font-bold' : 'text-gray-500 hover:text-red-500'
          ]"
        >
          👎 <span>{{ comment.downVotes }}</span>
        </button>

        <!-- Reply button -->
        <button
          @click="showReplyForm = !showReplyForm"
          class="text-sm text-gray-500"
        >
          Répondre
        </button>
      </div>

      <!-- Reply form -->
      <div v-if="showReplyForm" class="mt-2">
        <form @submit.prevent="submitReply">
          <textarea
            v-model="replyContent"
            class="border p-2 w-full rounded"
            placeholder="Écrire une réponse..."
            required
          ></textarea>
          <button type="submit" class="bg-blue-500 text-white px-4 py-1 mt-2 rounded">
            Envoyer
          </button>
          <button
            type="button"
            @click="showReplyForm = false"
            class="text-gray-500 px-2"
          >
            Annuler
          </button>
        </form>
      </div>

      <!-- Replies toggle button -->
      <button
        v-if="comment.repliesCount > 0"
        @click="showingReplies = !showingReplies"
        class="text-blue-500 text-sm mt-2"
      >
        {{ comment.repliesCount }} réponse(s)
      </button>

      <!-- Slot for replies -->
      <div v-if="showingReplies" class="replies-container mt-2">
        <slot name="replies"></slot>
      </div>
    </div>
  </div>
</template>

<style scoped>
.comment-container {
  transition: all 0.3s ease;
}

.replies-container {
  border-left: 2px solid #e5e7eb;
  padding-left: 1rem;
}
</style>