<script setup lang="ts">
import {loadStripe} from '@stripe/stripe-js';
import {onMounted, ref} from "vue";
import {API_CREATE_INTENT} from "@/url.ts";
import {useRouter} from "vue-router";

export interface PaymentCreation {
  clientSecret: string
}
const stripe = ref<any>(null);
const elements = ref<any>(null);
const isLoading = ref(false);
const router = useRouter()

const initializeStripe = async () => {
  const response = await fetch(API_CREATE_INTENT, {
    method: "GET",
    headers: {"Content-Type": "application/json" }
  });
  if (response.status == 401) {
    console.log("User not authorized => redirect to login page")
    await router.push('/spa/login')
  }
  const resp: PaymentCreation = await response.json();
  const client_secret = resp.clientSecret;
  const stripe_public = import.meta.env.VITE_API_STRIPE_PUBLIC_KEY
  const stripeInstance = await loadStripe(stripe_public);
  if (stripeInstance) {
    stripe.value = stripeInstance;
    elements.value = stripeInstance.elements({
      clientSecret: client_secret,
      appearance: {
        theme: "stripe",
      },
    });

    const paymentElement = elements.value.create("payment");
    paymentElement.mount("#payment-element");
  }
};
const handleSubmit = async () => {
  if (!stripe.value || !elements.value) return;
  isLoading.value = true;

  const { error } = await stripe.value.confirmPayment({
    elements: elements.value,
    confirmParams: {
      return_url: "http://localhost:8080/spa/payment-status",
    },
  });

  if (error) {
    const messageContainer = document.querySelector("#error-message");
    if (messageContainer) {
      messageContainer.textContent = error.message;
    }
  }

  isLoading.value = false;
};
onMounted(() => initializeStripe())
</script>

<template>

  <div style="display: flex">
    <form id="payment-form"  @submit.prevent="handleSubmit" style="margin: 0 auto; padding-top: 150px; width: 30%">
      <div style="padding-bottom: 20px" id="payment-element">
        <!-- Elements will create form elements here -->
      </div>
      <button type="submit" id="submit" :disabled="isLoading" class="text-white bg-blue-700 hover:bg-blue-800 focus:outline-none focus:ring-4 focus:ring-blue-300 font-medium rounded-lg text-sm px-5 py-2.5 text-center me-2 mb-2 dark:bg-blue-600 dark:hover:bg-blue-700 dark:focus:ring-blue-800">
        {{ isLoading ? "Processing..." : "Pay" }}
      </button>
      <div id="error-message">
        <!-- Display error message to your customers here -->
      </div>
    </form>
  </div>

</template>

<style scoped>

</style>