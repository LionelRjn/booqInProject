<script setup lang="ts">
import {onMounted, ref} from "vue";
import {loadStripe} from "@stripe/stripe-js";
import {useRoute} from "vue-router";
import {API_CONFIRM_INTENT} from "@/url.ts";

const route = useRoute();
const paymentStatus = ref<string | null>(null);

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
    paymentStatus.value = paymentIntent.status;
    // Notify the backend that the payment intent has been processed so that he can perform his actions on payment completion
    fetch(API_CONFIRM_INTENT(paymentIntentId), {
      method: "POST",
      headers: {"Content-Type": "application/json" }
    })
        .then(resp => {
          if (resp.status != 201) {
            console.log("Error when notifiying backend : " + resp.statusText);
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
  <div v-if="paymentStatus === null"/>
  <div style="width: 100%; display: flex; justify-content: center; padding-top: 100px" v-else>
    <a href="#" v-if="paymentStatus === 'succeeded'" class="block max-w-sm p-6 bg-white border border-gray-200 rounded-lg shadow-sm hover:bg-gray-100 dark:bg-gray-800 dark:border-gray-700 dark:hover:bg-gray-700 justify-items-center">
      <h5 class="mb-2 text-2xl font-bold tracking-tight text-gray-900 dark:text-white">TODO Validate icon</h5>
      <p class="font-normal text-gray-700 dark:text-gray-400" th:text="#{payment.success}">Payment success</p>
    </a>

    <a href="#" v-else class="block self-center max-w-sm p-6 bg-white border border-gray-200 rounded-lg shadow-sm hover:bg-gray-100 dark:bg-gray-800 dark:border-gray-700 dark:hover:bg-gray-700 justify-items-center">
      <h5 class="mb-2 text-2xl font-bold tracking-tight text-gray-900 dark:text-white">TODO Error icon</h5>
      <p class="font-normal text-gray-700 dark:text-gray-400" th:text="#{payment.error}">Payment error</p>
    </a>
  </div>
</template>

<style scoped>

</style>