import client from "./client";

export const listPendingAdmins = () => client("/super/admin-approvals");

export const approveAdmin = (adminId) => client(`/super/admin-approvals/${adminId}/approve`, { method: "POST" });

export const rejectAdmin = (adminId) => client(`/super/admin-approvals/${adminId}/reject`, { method: "POST" });
