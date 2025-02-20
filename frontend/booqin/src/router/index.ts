import { createRouter, createWebHistory } from 'vue-router'
import BookDetailsComponent from "@/components/BookDetailsComponent.vue";
import HomePageComponent from "@/components/HomePageComponent.vue";
import NotFound from "@/components/NotFound.vue";

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/spa/home',
      name: 'home',
      component: HomePageComponent,
    },
    {
      path: '/spa/books/:id', component: BookDetailsComponent
    },
    { path: '/:pathMatch(.*)*', name: 'NotFound', component: NotFound }
  ],
})

export default router
