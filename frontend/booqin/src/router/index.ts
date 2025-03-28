import { createRouter, createWebHistory } from 'vue-router'
import BookDetailsComponent from "@/components/book/BookDetailsComponent.vue";
import HomePageComponent from "@/components/HomePageComponent.vue";
import NotFound from "@/components/NotFound.vue";
import BookRegisterForm from "@/components/book/BookRegisterForm.vue";
import LoginComponent from "@/components/AuthAndRegister/LoginComponent.vue";
import RegisterComponent from "@/components/AuthAndRegister/RegisterComponent.vue";
import ValidateComponent from "@/components/AuthAndRegister/ValidateComponent.vue";
import AlreadyLoggedComponent from "@/components/AuthAndRegister/AlreadyLoggedComponent.vue";
import ProfileComponent from "@/components/User/ProfileComponent.vue";
import SmartCollectionComponent from "@/components/SmartCollectionComponent.vue";
import BorrowingRequestsComponent from "@/components/User/BorrowingRequestsComponent.vue";
import BorrowingsComponent from "@/components/User/BorrowingsComponent.vue";
import PaymentForm from "@/components/payment/PaymentForm.vue";
import PaymentStatus from "@/components/payment/PaymentStatus.vue";
import CartPage from "@/components/cart/CartPage.vue";
import ShippingLabelDetailsComponent from "@/components/User/ShippingLabelDetailsComponent.vue";
import BorrowingDetailsComponent from "@/components/User/BorrowingDetailsComponent.vue";
import SubscriptionComponent from "@/components/follow/SubscriptionComponent.vue";
import UserDetailsComponent from "@/components/User/UserDetailsComponent.vue";
import LoanableBookStatusComponent from "@/components/collection/LoanableBookStatusComponent.vue";
import MyCollectionsComponent from "@/components/collection/MyCollectionsComponent.vue";
import CollectionDetailsComponent from "@/components/collection/CollectionDetailsComponent.vue";

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/spa/home',  name: 'home',  component: HomePageComponent },
    { path: '/spa/register-book-form', name: 'register-book-form', component: BookRegisterForm },
    { path: '/spa/books/:id', component: BookDetailsComponent },
    { path: '/spa/login', name: 'login', component: LoginComponent },
    { path: '/spa/register', name: 'register', component: RegisterComponent },
    { path: '/spa/validate', name: 'validate', component: ValidateComponent },
    { path: '/spa/alreadyLogged', name: 'alreadyLogged', component: AlreadyLoggedComponent },
    { path: '/spa/profile', name: 'profile', component: ProfileComponent },
    { path: '/spa/smart-collection', name: 'smart-collection', component: SmartCollectionComponent},
    { path: '/spa/my-subscriptions', name: 'my-subscriptions', component: SubscriptionComponent},
    { path: '/spa/borrowing-requests', name: 'borrowing-requests', component: BorrowingRequestsComponent},
    { path: '/spa/borrowings', name: 'borrowings', component: BorrowingsComponent},
    { path: '/spa/my-collections', name: 'my-collections', component: MyCollectionsComponent },
    { path: '/spa/collection/:id', component: CollectionDetailsComponent },
    { path: '/spa/my-collections/to-lend', name: 'to-lend', component: LoanableBookStatusComponent },
    { path: '/spa/my-collections/borrowed', name: 'borrowed', component: LoanableBookStatusComponent },
    { path: '/spa/payment-form', name: 'payment-form', component: PaymentForm},
    { path: '/spa/payment-status', name: 'payment-status', component: PaymentStatus},
    { path: '/spa/cart', name: 'cart', component: CartPage},
    { path: '/spa/shipping-label/:id', component: ShippingLabelDetailsComponent },
    { path: '/spa/borrowings/:id', component: BorrowingDetailsComponent },
    { path: '/spa/users/:id', component: UserDetailsComponent },
    { path: '/:pathMatch(.*)*', name: 'NotFound', component: NotFound }
  ],
})

export default router
