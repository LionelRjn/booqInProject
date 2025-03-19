import type {BookSearchInfos} from "@/models/search/BookSearchInfos.ts";
import type {UserDetails} from "@/models/user/UserDetails.ts";

export interface BorrowingDetails {
    id:number,
    borrower: UserDetails,
    lender: UserDetails,
    startDate:Date,
    endDate:Date,
    book: BookBorrowingInfos
}

export interface BookBorrowingInfos {
    id:number,
    title:string,
    isbn10:string,
    isbn13:string,
    authorName:string,
    cover:string // base 64 encoded string
}