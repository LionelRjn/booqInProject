<script setup lang="ts">
import {onMounted, ref} from "vue";
import {loadStripe} from "@stripe/stripe-js";
import {useRoute, useRouter} from "vue-router";
import {API_CONFIRM_INTENT} from "@/url.ts";

const route = useRoute();
const paymentStatus = ref<string | null>(null);
const totalAmount = ref<number>(0)
const router = useRouter()

const checkPaymentStatus = async () => {
  const clientSecret = route.query.payment_intent_client_secret as string;
  const paymentIntentId = route.query.payment_intent as string;

  if (!clientSecret) {
    console.error("No Client Secret in URL.");
    return;
  }
  const stripe_public = import.meta.env.VITE_API_STRIPE_PUBLIC_KEY
  const stripe = await loadStripe(stripe_public);
  const { paymentIntent } = await stripe!.retrievePaymentIntent(clientSecret);

  if (paymentIntent) {
    // Notify the backend that the payment intent has been processed so that he can perform his actions on payment completion
    fetch(API_CONFIRM_INTENT(paymentIntentId), {
      method: "POST",
      headers: {"Content-Type": "application/json" }
    })
        .then(resp => {
          if (resp.status == 401) {
            console.log("User not authorized => redirect to login page")
            router.push('/spa/login')
          }
          if (resp.status != 200) {
            paymentStatus.value = "error"
            console.log("Error when notifiying backend : " + resp.status + " : " + resp.body);
          } else {
            paymentStatus.value = paymentIntent.status;
            totalAmount.value = paymentIntent.amount / 100.0;
          }
        })
  } else {
    console.error("Couldn't retrieve payment intent.");
  }
};

onMounted(() => {
  checkPaymentStatus();
});
</script>

<template>
  <body class="bg-gray-100">

  <div v-if="paymentStatus === null"/>
  <div v-else>
    <div class="max-w-3xl mx-auto bg-white shadow-lg rounded-lg p-6 mt-10 text-center" v-if="paymentStatus === 'succeeded'">

      <!-- Icône de validation -->
      <div class="flex justify-center mb-4">
        <svg class="w-16 h-16 text-green-500" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"></path>
        </svg>
      </div>

      <!-- Titre -->
      <h1 class="text-2xl font-semibold text-gray-800 mb-2">{{$t('payment.success.title')}}</h1>
      <p class="text-gray-600">{{$t('payment.success')}}</p>

      <!-- Détails de la commande -->
      <div class="mt-6 p-4 border rounded-lg bg-gray-50 text-left">
        <p class="text-gray-800 font-semibold mt-4">{{$t('payment.totalpaid')}} <span class="text-green-600">{{totalAmount}}€</span></p>
      </div>
    </div>

    <div v-else class="max-w-3xl mx-auto bg-white shadow-lg rounded-lg p-6 mt-10 text-center">

      <!-- Icône d'erreur -->
      <div class="flex justify-center mb-4">
        <svg class="w-16 h-16 text-red-500" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12"></path>
        </svg>
      </div>

      <!-- Titre -->
      <h1 class="text-2xl font-semibold text-gray-800 mb-2">{{$t('payment.error')}}</h1>
      <p class="text-gray-600">{{$t('payment.error.text')}}</p>
    </div>
  </div>

  </body>
</template>

<style scoped>

</style>