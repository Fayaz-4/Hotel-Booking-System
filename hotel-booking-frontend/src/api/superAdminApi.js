import client from "./client";

export const getSuperDashboardStats = () => client("/super/dashboard");

export const listSuperHotels = ({ includeInactive = false } = {}) =>
  client(`/super/hotels?includeInactive=${includeInactive ? "true" : "false"}`);

export const createSuperHotel = (payload) =>
  client("/super/hotels", { method: "POST", body: payload });

export const updateSuperHotel = (hotelId, payload) =>
  client(`/super/hotels/${hotelId}`, { method: "PUT", body: payload });

export const deleteSuperHotel = (hotelId) =>
  client(`/super/hotels/${hotelId}`, { method: "DELETE" });

export const listHotelCategories = () => client("/super/hotel-categories");

export const addHotelToCategory = (categoryKey, hotelId) =>
  client(`/super/hotel-categories/${encodeURIComponent(categoryKey)}/hotels/${hotelId}`, { method: "POST" });

export const removeHotelFromCategory = (categoryKey, hotelId) =>
  client(`/super/hotel-categories/${encodeURIComponent(categoryKey)}/hotels/${hotelId}`, { method: "DELETE" });
