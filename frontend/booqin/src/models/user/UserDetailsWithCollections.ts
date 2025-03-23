import type {CollectionDTO} from "@/models/collection/CollectionDTO.ts";

export interface UserDetailsWithCollections {
    id: number;
    username: string;
    bookCollections: CollectionDTO[];
}
