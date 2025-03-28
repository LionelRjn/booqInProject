import type { CommentDTO } from '@/models/comment/Comment.ts';

export interface UserDetailsInCollectionDTO {
    id: number;
    username: string;
}

export interface MyCollectionsResponseDTO {
    userFollowedCollections: CollectionDetailsInMyCollectionsDTO[];
    collections: CollectionDetailsInMyCollectionsDTO[];
    likedCollection: CollectionDetailsInMyCollectionsDTO | null;
}

export interface CollectionsForBookResponseDTO {
    collections: CollectionForBookDTO[];
}

export interface CollectionInputDTO {
    title: string;
    description: string;
    visible: boolean;
}

export interface CollectionForBookDTO {
    id: number;
    title: string;
    containsBook: boolean;
}

export interface CollectionDetailsResponseDTO {
    id: number;
    title: string;
    description: string;
    visible: boolean;
    upVotes: number;
    downVotes: number;
    user: UserDetailsInCollectionDTO | null;
    books: BookInCollectionDTO[];
    editable: boolean;
    isAdmin: boolean;
    isCollectionDeletable: boolean;
    comments: CommentDTO[];
    isFollowing: boolean;
    followText: string;
    userVote: VoteType | null;
    userVoteMap: Record<number, VoteType>;
}

export interface CollectionDetailsInMyCollectionsDTO {
    id: number;
    title: string;
    visible: boolean;
    description: string;
    user: UserDetailsInCollectionDTO;
}

export interface BookInCollectionDTO {
    id: number;
    title: string;
    coverImage: string;
}

export enum VoteType {
    UPVOTE = 'UPVOTE',
    DOWNVOTE = 'DOWNVOTE'
}