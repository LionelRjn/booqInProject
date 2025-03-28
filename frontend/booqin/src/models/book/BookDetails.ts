import type {Author} from "@/models/book/Author.ts";
import type {Category} from "@/models/book/Category.ts";

export interface BookDetails {
    id:number,
    author:Author,
    title:string,
    description:string,
    isbn10:string,
    isbn13:string,
    publisher:string,
    publishedYear:number,
    pagesCount:number,
    cover:string,
    categories:Category[],
    availableCopies: number,
    registeredWaitingList: boolean,
}