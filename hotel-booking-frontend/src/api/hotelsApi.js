// src/api/hotelsApi.js
import client from "./client";

export const searchHotels = (params) => {
  const queryString = new URLSearchParams(
    Object.entries(params).reduce((accumulator, [key, value]) => {
      if (value !== "" && value !== null && value !== undefined) {
        accumulator[key] = value;
      }

      return accumulator;
    }, {}),
  ).toString();
  return client(`/hotels/search?${queryString}`);
};

export const getAllHotels = () => {
  return client("/hotels");
};

export const getLandingCategories = () => {
  return client("/hotels/landing-categories");
};

export const getHotelsByCategory = ({ category, city } = {}) => {
  const params = new URLSearchParams();
  if (category) params.set("category", category);
  if (city) params.set("city", city);
  const queryString = params.toString();
  return client(`/hotels/by-category${queryString ? `?${queryString}` : ""}`);
};

export const getHotelDetails = (hotelId) => {
  return client(`/hotels/${hotelId}`);
};
