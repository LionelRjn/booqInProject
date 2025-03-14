export interface BookResponseDTO {
    book: {
        id: number;
        title: string;
        isbn10:string,
        isbn13:string,
        publisher: string;
        publishedYear: number;
        pagesCount: number;
        description: string;
        author: { id: number; name: string };
        categories: { name: string }[];
    };
    coverImage: string | null;
    isFollowing: boolean;
    followText: string;
}