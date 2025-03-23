import type {UserDetailsWithCollections} from "@/models/user/UserDetailsWithCollections.ts";

export interface UserDetailsReponse {
    user: UserDetailsWithCollections
    isFollowing: boolean;
    followText: string;
}