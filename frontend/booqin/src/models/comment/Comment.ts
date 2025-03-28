import { VoteType } from '@/models/collection/Collection.ts';

export interface CommentRepliesDTO {
    replies: CommentDTO[];
    basePath: string;
    isAdmin: boolean;
    userVoteMap: Record<number, VoteType>;
}

export interface CommentDTO {
    id: number;
    content: string;
    createdAt: string;
    username: string;
    upVotes: number;
    downVotes: number;
    repliesCount: number;
}