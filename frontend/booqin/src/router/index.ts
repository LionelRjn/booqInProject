import { createRouter, createWebHistory } from 'vue-router'
import BookDetailsComponent from "@/components/BookDetailsComponent.vue";
import HomePageComponent from "@/components/HomePageComponent.vue";
import NotFound from "@/components/NotFound.vue";

const router = createRouter({
  history: createWebHistory(),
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
