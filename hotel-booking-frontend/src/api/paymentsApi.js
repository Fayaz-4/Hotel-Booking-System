// src/api/paymentsApi.js
import client from "./client";

export const createPaymentOrder = (bookingId) =>
  client("/payments/create-order", { body: { bookingId } });

export const verifyPayment = (payload) => client("/payments/verify", { body: payload });
