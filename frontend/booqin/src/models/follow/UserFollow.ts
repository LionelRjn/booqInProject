
import type {UserDetails} from "@/models/user/UserDetails.ts";

export interface UserFollow {
    user: UserDetails,          // Follower (User)
    entity: UserDetails,        // Followed User (Entity)
    followedAt: string,  // Timestamp when the follow action happened
}