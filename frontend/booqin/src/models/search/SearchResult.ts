import type {BookSearchInfos} from "@/models/search/BookSearchInfos.ts";
import type {BookCollectionSearchInfos} from "@/models/search/BookCollectionSearchInfos.ts";
import type {UserSearchInfos} from "@/models/search/UserSearchInfos.ts";

export interface SearchResult {
    books: BookSearchInfos[],
    collections: BookCollectionSearchInfos[],
    users: UserSearchInfos[]
}