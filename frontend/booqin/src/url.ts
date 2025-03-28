export const API_URL = "http://localhost:8080/api/v1";

export const API_BOOK_DETAILS = (id: string) => `${API_URL}/books/${id}`
export const API_LOGIN = `${API_URL}/login`;
export const API_LOGOUT = `${API_URL}/logout`
export const API_REGISTER_BOOK = `${API_URL}/register-book-form`;
export const API_REGISTER_USER = `${API_URL}/register`;
export const API_VALIDATION = `${API_URL}/validation`;
export const API_SMART_COLLECTION = `${API_URL}/smart-collection`;
export const API_BORROWING_REQUESTS = `${API_URL}/borrowing-requests`;
export const API_BORROWINGS = `${API_URL}/borrowings`;
export const API_CREATE_INTENT = `${API_URL}/create-intent`;
export const API_CONFIRM_INTENT = (id:string) => `${API_URL}/confirm-intent/${id}`;
export const API_GET_CART = `${API_URL}/cart`;
export const API_REMOVE_FROM_CART = (id:string) => `${API_URL}/cart/remove/${id}`;
export const API_ADD_TO_CART = (id:string) => `${API_URL}/cart/add/${id}`;
export const API_ADMIN_REMOVE_BOOK = (id: string) => `${API_URL}/admin/remove-book/${id}`
export const API_SUBSCRIBE_BOOK = `${API_URL}/subscribeBook`;
export const API_SHIPPING_LABEL_DETAILS = (id: string) => `${API_URL}/shipping-label/${id}`
export const API_BORROWING_DETAILS = (id: string) => `${API_URL}/borrowings/${id}`
export const API_MY_SUBSCRIPTIONS = `${API_URL}/my-subscriptions`;
export const API_USER_DETAILS= (id: string) => `${API_URL}/users/${id}`
export const API_SUBSCRIBE_USER= `${API_URL}/subscribeUser`
export const API_COLLECTION_TO_LEND = (page: string, size: string) => `${API_URL}/my-collections/to-lend?page=${page}&size=${size}`
export const API_COLLECTION_BORROWED = (page: string, size: string) => `${API_URL}/my-collections/borrowed?page=${page}&size=${size}`
export const API_LOANS_DELETE = (id: string) => `${API_URL}/loans/delete/${id}`
export const API_LOANS_UPDATE_STATUS = (id: string) => `${API_URL}/loans/update-status/${id}`
export const API_LEND_BOOK = (id: string) => `${API_URL}/books/lend/${id}`
export const API_BOOK_NOTIFY = (id: string) => `${API_URL}/books/notify/toggle/${id}`
export const API_SUBSCRIBE_COLLECTION = `${API_URL}/subscribeCollection`;
// Collection endpoints
export const API_MY_COLLECTIONS = `${API_URL}/my-collections`;
export const API_CREATE_EMPTY_COLLECTION = `${API_URL}/create-empty-collection`;
export const API_EDIT_COLLECTION = (id: string) => `${API_URL}/edit-collection/${id}`;
export const API_UPDATE_COLLECTION = `${API_URL}/edit-collection`;
export const API_CREATE_COLLECTION_AND_ADD_BOOK = (bookId: string) => `${API_URL}/create-new-collection-and-add-a-book-to-it/${bookId}`;
export const API_DELETE_COLLECTION = (id: string) => `${API_URL}/delete-collection/${id}`;
export const API_GET_MY_COLLECTIONS_FOR_BOOK = (bookId: string) => `${API_URL}/get-my-collections/${bookId}`;
export const API_ADD_BOOK_TO_COLLECTION = (collectionId: string, bookId: string) => `${API_URL}/add-book-to-collection/${collectionId}/${bookId}`;
export const API_DELETE_BOOK_FROM_COLLECTION = (collectionId: string, bookId: string) => `${API_URL}/delete-book-from-collection/${collectionId}/${bookId}`;
export const API_GET_COLLECTION = (id: string) => `${API_URL}/collection/${id}`;
export const API_GET_FOLLOWED_COLLECTION = (id: string) => `${API_URL}/get-my-follow-collections/${id}`;
// Book Comment endpoints
export const API_ADD_BOOK_COMMENT = (bookId: string) => `${API_URL}/books/${bookId}/comment`;
export const API_GET_COMMENT_REPLIES = (commentId: string) => `${API_URL}/books/comments/${commentId}/replies`;
export const API_ADMIN_REMOVE_BOOK_COMMENT = (bookId: string, commentId: string) => `${API_URL}/books/admin/remove-comment/${bookId}/${commentId}`;
// Book Collection Comment endpoints
export const API_ADD_COLLECTION_COMMENT = (collectionId: string) => `${API_URL}/collections/${collectionId}/comment`;
export const API_GET_COLLECTION_COMMENT_REPLIES = (commentId: string) => `${API_URL}/collections/comments/${commentId}/replies`;
export const API_ADMIN_REMOVE_COLLECTION_COMMENT = (collectionId: string, commentId: string) => `${API_URL}/collections/admin/remove-comment/${collectionId}/${commentId}`;
// Book Vote endpoints
export const API_VOTE_BOOK = (bookId: string) => `${API_URL}/books/vote-book/${bookId}`;
// Book Comment Vote endpoints
export const API_VOTE_BOOK_COMMENT = (commentId: string) => `${API_URL}/books/vote-comment/${commentId}`;
// Book Collection Vote endpoints
export const API_VOTE_COLLECTION = (collectionId: string) => `${API_URL}/collections/vote-collection/${collectionId}`;
// Book Collection Comment Vote endpoints
export const API_VOTE_COLLECTION_COMMENT = (commentId: string) => `${API_URL}/collections/vote-comment/${commentId}`;

export const SPA_URL = "/spa";

export const SPA_BOOK_DETAILS = (id: string) => `${SPA_URL}/books/${id}`
export const SPA_HOME = `${SPA_URL}/home`
export const SPA_LOGIN = `${SPA_URL}/login`
export const SPA_VALIDATE = `${SPA_URL}/validate`
export const SPA_COLLECTION_DETAILS = (id: string) => `${SPA_URL}/collection/${id}`
export const SPA_SHIPPING_LABEL_DETAILS = (id: string) => `${SPA_URL}/shipping-label/${id}`
export const SPA_BORROWING_DETAILS = (id: string) => `${SPA_URL}/borrowings/${id}`
export const SPA_MY_SUBSCRIPTIONS = `${SPA_URL}/my-subscriptions`
export const SPA_USER_DETAILS= (id: string) => `${SPA_URL}/users/${id}`
export const SPA_COLLECTION_TO_LEND = `${SPA_URL}/my-collections/to-lend`
export const SPA_COLLECTION_BORROWED = `${SPA_URL}/my-collections/borrowed`
export const SPA_MY_COLLECTIONS = `${SPA_URL}/my-collections`;
export const SPA_GET_COLLECTION = (id: string) => `${SPA_URL}/collection/${id}`;