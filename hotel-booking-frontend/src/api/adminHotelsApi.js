import client from "./client";

export const getAdminHotels = () => {
  return client("/admin/hotels");
};

export const createAdminHotel = (payload) => {
  return client("/admin/hotels", { body: payload });
};

export const updateAdminHotel = (hotelId, payload) => {
  return client(`/admin/hotels/${hotelId}`, { body: payload, method: "PUT" });
};
