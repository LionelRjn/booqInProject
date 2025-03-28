<script setup lang="ts">
import {useRoute, useRouter} from "vue-router";
import {ref, watch} from "vue";
import type {BookResponseDTO} from "@/models/book/BookResponseDTO.ts";
import {
  API_ADD_TO_CART,
  API_ADMIN_REMOVE_BOOK,
  API_BOOK_DETAILS,
  API_SHIPPING_LABEL_DETAILS,
  API_SUBSCRIBE_BOOK,
  SPA_HOME
} from "@/url.ts";
import i18n from "@/i18n.ts";
import type {ShippingLabelDetails} from "@/models/book/ShippingLabelDetails.ts";

const route = useRoute();
const shippingLabelDetails = ref<ShippingLabelDetails | null>(null);
const router = useRouter()

const fetchShippingLabelDetails = (newId: string) => {
  fetch(API_SHIPPING_LABEL_DETAILS(newId), {
    method: "GET",
    headers: { "Content-Type": "application/json" },
  })
      .then((resp) => {
        if (resp.status == 401) {
          console.log("User not authorized => redirect to login page")
          router.push('/spa/login')
        }

        return resp.json()
      })
      .then((data) => {
        shippingLabelDetails.value = data;
      });
};

fetchShippingLabelDetails(route.params.id.toString());

watch(
    () => route.params.id,
    (newId) => {
      fetchShippingLabelDetails(newId.toString());
    }
);

const printShippingLabel = () => {
  if (!this) return;
  let w = window.open()
  const body = document.getElementById("shippingLabelBody");
  if (!body) return;
  w!.document.write(body.innerHTML)
  w!.document.close()
  w!.setTimeout(function () {
    w!.print()
  }, 1000)
}

</script>

<template>
  <div class="bg-gray-100 min-h-screen flex flex-col" id="shippingLabelBody">
    <div v-if="shippingLabelDetails === null" />
    <div v-else>
      <main class="flex justify-center items-center flex-grow mt-20" >

        <div class="bg-white shadow-lg rounded-lg p-6 w-96 border-2 border-gray-300">
          <!-- Expéditeur -->
          <div class="border-b pb-4 mb-4">
            <h2 class="text-lg font-bold" id="sender">{{ $t('shippingLabel.sender')}}</h2>
            <p class="text-gray-700" id="lenderUsername">{{shippingLabelDetails.lenderUsername}}</p>
            <p class="text-gray-700" id="lenderAddress">
              {{shippingLabelDetails.lenderAddress.streetNumber}} , {{shippingLabelDetails.lenderAddress.streetName}}
            </p>
            <p class="text-gray-700" id="lenderCity">
              {{shippingLabelDetails.lenderAddress.city}} , {{shippingLabelDetails.lenderAddress.zipCode}}
            </p>
            <p class="text-gray-700" id="lenderCountry">{{shippingLabelDetails.lenderAddress.country}}</p>
          </div>

          <!-- Destinataire -->
          <div>
            <h2 class="text-lg font-bold" id="recipient"> {{$t('shippingLabel.recipient')}}</h2>
            <p class="text-gray-700" id="recipientUsername">{{shippingLabelDetails.recipientUsername}}</p>
            <p class="text-gray-700" id="recipientAddress">
              {{shippingLabelDetails.recipientAddress.streetNumber}} , {{shippingLabelDetails.recipientAddress.streetName}}
            </p>
            <p class="text-gray-700" id="recipientCity">
              {{shippingLabelDetails.recipientAddress.city}} , {{shippingLabelDetails.recipientAddress.zipCode}}
            </p>
            <p class="text-gray-700" id="recipientCountry">{{shippingLabelDetails.recipientAddress.country}}</p>
          </div>

          <!-- Bouton d'impression -->
          <div class="mt-6 text-center no-print">
            <button onclick="window.print()" class="bg-blue-600 hover:bg-blue-700 text-white px-6 py-2 rounded">
              {{ $t('shippingLabel.print')}}
            </button>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>



<style module>
@media print {
  .no-print { display: none; }
  body { background: white; }
}
</style>
