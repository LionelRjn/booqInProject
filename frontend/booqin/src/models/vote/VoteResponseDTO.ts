import { VoteType } from '@/models/collection/Collection.ts';

export type VoteResponseDTO = {
    newUpVotes: number;
    newDownVotes: number;
    currentUserVote: VoteType | null;
};