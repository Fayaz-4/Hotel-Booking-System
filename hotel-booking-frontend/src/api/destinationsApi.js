// src/api/destinationsApi.js
import client from "./client";

export const getLandingDestinations = () => {
  return client("/destinations/landing");
};

export const getDestinationsByCategory = (categoryKey) => {
  return client(`/destinations/by-category?category=${categoryKey}`);
};
