
import type {UserDetails} from "@/models/user/UserDetails.ts";

export interface UserFollow {
    user: UserDetails,
    entity: UserDetails,
    followedAt: string,
}