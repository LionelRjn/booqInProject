export const API_URL = "http://localhost:8080/api/v1";
export const API_REGISTER_BOOK = `${API_URL}/books/register-book`;
export const API_BOOK_DETAILS = (id: string) => `${API_URL}/books/${id}`

export const SPA_URL = "/spa/";
export const SPA_BOOK_DETAILS = (id: string) => `/spa/books/${id}`