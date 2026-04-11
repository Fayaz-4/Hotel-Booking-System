// src/api/bookingsApi.js
import client from "./client";

// Example functions, to be implemented
export const getMyBookings = () => client("/bookings/me");
export const getBookingById = (id) => client(`/bookings/${id}`);
export const cancelBooking = (id) => client(`/bookings/${id}/cancel`, { method: "POST" });
export const preCheckIn = (id) => client(`/bookings/${id}/pre-check-in`, { method: "POST" });
export const checkIn = (id) => client(`/bookings/${id}/check-in`, { method: "POST" });
export const checkOut = (id) => client(`/bookings/${id}/check-out`, { method: "POST" });
export const createBooking = (payload) => client("/bookings", { body: payload });
