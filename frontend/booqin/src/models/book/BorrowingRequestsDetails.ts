import type {UserDetails} from "@/models/user/UserDetails.ts";

export interface BorrowingRequestsResponse {
    borrowingRequests: BorrowingRequestsDetails[]
}

export interface BorrowingRequestsDetails {
    id: number,
    borrower: UserDetails,
    bookName: string,
    paymentType: PaymentType,
    startDate: Date,
    endDate: Date,
    shippingLabelId: number
}

export enum PaymentType {
    CREDIT_CARD
}