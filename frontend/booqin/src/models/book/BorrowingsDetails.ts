import type {UserDetails} from "@/models/user/UserDetails.ts";

export interface BorrowingsResponse {
    borrowings: BorrowingsDetails[]
}

export interface BorrowingsDetails {
    id: number,
    owner: UserDetails,
    bookName: string,
    paymentType: PaymentType,
    startDate: Date,
    endDate: Date
}

export enum PaymentType {
    CREDIT_CARD
}