export interface LoanableBook {
    id: number,
    status: LoanableBookStatus,
    book: {
        id: number,
        title: string,
        cover: string | null,
    },
    owner: {
        username: string,
    },
    currentLoan?: {
        id: number,
        borrower: {
            username: string,
        },
    },
    nextStatus: LoanableBookStatus,
    canChangeStatus: boolean,
}

export enum LoanableBookStatus {
    LOANABLE = "LOANABLE",
    SHIPPING = "SHIPPING",
    LOANED = "LOANED",
    RETURNED_OR_NEED_TO_BE_RETURNED = "RETURNED_OR_NEED_TO_BE_RETURNED",
}
