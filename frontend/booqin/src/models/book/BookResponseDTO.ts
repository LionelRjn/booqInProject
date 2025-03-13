export interface BookResponseDTO {
    book: {
        id: number;
        title: string;
        isbn: string;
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