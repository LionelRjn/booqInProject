<script setup lang="ts">
import { ref } from 'vue';
import CommentItem from './CommentItem.vue';
import type { CommentDTO } from '@/models/comment/Comment.ts';
import { VoteType } from '@/models/collection/Collection.ts';

const props = defineProps<{
  entityId: number;
  basePath: string;
  comments: CommentDTO[];
  isAdmin: boolean;
  userVoteMap: Record<number, VoteType>;
}>();

const emit = defineEmits(['vote', 'delete', 'add-comment', 'add-reply']);

const newComment = ref('');

const submitComment = () => {
  if (newComment.value.trim()) {
    emit('add-comment', newComment.value);
    newComment.value = '';
  }
};
</script>

<template>
  <div class="max-w-2xl mx-auto bg-white p-4 rounded-lg shadow-md">
    <h2 class="text-2xl font-semibold mb-4">Commentaires</h2>

    <!-- Comment form -->
    <form @submit.prevent="submitComment" class="mb-4">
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
    <div class="space-y-4">
      <CommentItem
        v-for="comment in comments"
        :key="comment.id"
        :comment="comment"
        :base-path="basePath"
        :entity-id="entityId"
        :is-admin="isAdmin"
        :user-vote-map="userVoteMap"
        @vote="emit('vote', $event[0], $event[1])"
        @delete="emit('delete', $event)"
        @reply="emit('add-reply', $event[0], $event[1])"
      >
        <template #replies>
          <CommentReplies
            :comment-id="comment.id"
            :base-path="basePath"
            :entity-id="entityId"
            :is-admin="isAdmin"
            :user-vote-map="userVoteMap"
            @vote="emit('vote', $event[0], $event[1])"
            @delete="emit('delete', $event)"
            @reply="emit('add-reply', $event[0], $event[1])"
          />
        </template>
      </CommentItem>
    </div>
  </div>
</template>