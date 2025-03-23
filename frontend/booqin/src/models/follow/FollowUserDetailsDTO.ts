import type {UserFollow} from "@/models/follow/UserFollow.ts";

export interface FollowUserDetailsDTO {
    id: number;
    username: string;
    firstname: string;
    lastname: string;
    email: string;
    password?: string;
    followingUsers: UserFollow[];
}