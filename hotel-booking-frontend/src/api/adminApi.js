import client from "./client";

export const getAdminDashboardStats = () => {
  return client("/admin/dashboard");
};

export const getAdminBookings = () => {
  return client("/admin/bookings");
};
