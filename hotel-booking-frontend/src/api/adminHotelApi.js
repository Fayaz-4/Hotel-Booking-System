import client from "./client";
import { getToken } from "../auth/authStorage";

export const getAdminHotel = () => {
  return client("/admin/hotel");
};

export const updateAdminHotel = (payload) => {
  return client("/admin/hotel", { body: payload, method: "PUT" });
};

export const uploadAdminHotelImage = async (file) => {
  const token = getToken();
  const formData = new FormData();
  formData.append("file", file);

  const response = await fetch("/api/admin/hotel/image", {
    method: "POST",
    headers: token ? { Authorization: `Bearer ${token}` } : undefined,
    body: formData,
  });

  if (response.status === 204) {
    return null;
  }

  const contentType = response.headers.get("content-type") || "";
  const data = contentType.includes("application/json") ? await response.json() : await response.text();

  if (response.ok) {
    return data;
  }

  const message = typeof data === "string" ? data : data?.message || data?.error || response.statusText;
  throw new Error(message);
};
