import type {UserDetails} from "@/models/user/UserDetails.ts";

export interface BorrowingRequestsResponse {
    borrowingRequests: BorrowingRequestsDetails[]
}

export interface BorrowingRequestsDetails {
    id: number,
    borrower: UserDetails,
    bookName: string,
    loanStatus: LoanStatus,
    paymentType: PaymentType,
    startDate: Date,
    endDate: Date
}

export enum LoanStatus {
    LOANABLE, SHIPPING, LOANED, RETURNED_OR_NEED_TO_BE_RETURNED
}

export enum PaymentType {
    CREDIT_CARD
}