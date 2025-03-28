<script setup lang="ts">
import { ref } from 'vue';
import CommentItem from './CommentItem.vue';
import type { CommentDTO } from '@/models/comment/Comment.ts';
import { VoteType } from '@/models/collection/Collection.ts';
import CommentReplies from "@/components/comments/CommentReplies.vue";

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

const voteComment = (commentId: number, voteType: VoteType) => {
  emit('vote', commentId, voteType)
}

const deleteComment = (commentId: number) => {
  emit('delete', commentId)
}

const replyComment = (parentCommentId: number, content: string) => {
  emit('add-reply', parentCommentId, content)
}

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
        @vote="voteComment"
        @delete="deleteComment"
        @reply="replyComment"
      >
        <template #replies>
          <CommentReplies
            :comment-id="comment.id"
            :base-path="basePath"
            :entity-id="entityId"
            :is-admin="isAdmin"
            :user-vote-map="userVoteMap"
            @vote="voteComment"
            @delete="deleteComment"
            @reply="replyComment"
          />
        </template>
      </CommentItem>
    </div>
  </div>
</template>