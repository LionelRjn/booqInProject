export const API_URL = "http://localhost:8080/api/v1";

export const API_BOOK_DETAILS = (id: string) => `${API_URL}/books/${id}`
export const API_LOGIN = `${API_URL}/login`;
export const API_LOGOUT = `${API_URL}/logout`
export const API_REGISTER_BOOK = `${API_URL}/books/register-book`;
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

export const SPA_URL = "/spa";

export const SPA_BOOK_DETAILS = (id: string) => `${SPA_URL}/books/${id}`
export const SPA_HOME = `${SPA_URL}/home`
export const SPA_LOGIN = `${SPA_URL}/login`
export const SPA_VALIDATE = `${SPA_URL}/validate`
export const SPA_COLLECTION_DETAILS = (id: string) => `${SPA_URL}/collections/${id}`
export const SPA_SHIPPING_LABEL_DETAILS = (id: string) => `${SPA_URL}/shipping-label/${id}`
export const SPA_BORROWING_DETAILS = (id: string) => `${SPA_URL}/borrowings/${id}`
export const SPA_MY_SUBSCRIPTIONS = `${SPA_URL}/my-subscriptions`
export const SPA_USER_DETAILS= (id: string) => `${SPA_URL}/users/${id}`