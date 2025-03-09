import type {Author} from "@/models/book/Author.ts";
import type {Category} from "@/models/book/Category.ts";

export interface BookDetails {
    id:number,
    author:Author,
    title:string,
    description:string,
    isbn:string,
    publisher:string,
    publishedYear:number,
    pagesCount:number,
    cover:string,
    categories:Category[],
    status: Status
}

export enum Status {
    NOT_FOR_LOAN, LOANABLE, SHIPPING, LOANED, RETURNED_OR_NEED_TO_BE_RETURNED
}