import client from "./client";

export const getAdminDashboardStats = () => {
  return client("/admin/dashboard");
};
