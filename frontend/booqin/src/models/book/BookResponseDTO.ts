import type {BookDetails} from "@/models/book/BookDetails.ts";

export interface BookResponseDTO {
    book: BookDetails
    isFollowing: boolean;
    followText: string;
}