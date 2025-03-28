<script setup lang="ts">
import { ref } from 'vue';
import CommentItem from './CommentItem.vue';
import type { CommentDTO, CommentRepliesDTO } from '@/models/comment/Comment.ts';
import { VoteType } from '@/models/collection/Collection.ts';

const props = defineProps<{
  commentId: number;
  basePath: string;
  entityId: number;
  isAdmin: boolean;
  userVoteMap: Record<number, VoteType>;
}>();

const emit = defineEmits(['vote', 'delete', 'reply']);

const replies = ref<CommentDTO[]>([]);
const loading = ref(false);

const loadReplies = async () => {
  if (replies.value.length > 0) return;

  loading.value = true;
  try {
    const response = await fetch(`/${props.basePath}/comments/${props.commentId}/replies`);
    const data: CommentRepliesDTO = await response.json();
    replies.value = data.replies;
  } catch (error) {
    console.error("Failed to fetch replies", error);
  } finally {
    loading.value = false;
  }
};
</script>

<template>
  <div v-if="loading" class="p-2 text-gray-500">Chargement...</div>
  <div v-else class="space-y-2">
    <CommentItem
      v-for="reply in replies"
      :key="reply.id"
      :comment="reply"
      :base-path="basePath"
      :entity-id="entityId"
      :is-admin="isAdmin"
      :user-vote-map="userVoteMap"
      @vote="emit('vote', $event[0], $event[1])"
      @delete="emit('delete', $event)"
      @reply="emit('reply', $event[0], $event[1])"
    >
      <template #replies>
        <CommentReplies
          :comment-id="reply.id"
          :base-path="basePath"
          :entity-id="entityId"
          :is-admin="isAdmin"
          :user-vote-map="userVoteMap"
          @vote="emit('vote', $event[0], $event[1])"
          @delete="emit('delete', $event)"
          @reply="emit('reply', $event[0], $event[1])"
        />
      </template>
    </CommentItem>
  </div>
</template>