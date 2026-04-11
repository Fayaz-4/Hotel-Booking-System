import client from "./client";
import { getToken } from "../auth/authStorage";

export const getAdminRooms = () => {
  return client("/admin/rooms");
};

export const createAdminRoom = (payload) => {
  return client("/admin/rooms", { body: payload });
};

export const updateAdminRoom = (roomId, payload) => {
  return client(`/admin/rooms/${roomId}`, { body: payload, method: "PUT" });
};

export const deleteAdminRoom = (roomId) => {
  return client(`/admin/rooms/${roomId}`, { method: "DELETE" });
};

export const uploadAdminRoomImages = async (roomId, files) => {
  const token = getToken();
  const formData = new FormData();
  files.forEach((file) => formData.append("files", file));

  const response = await fetch(`/api/admin/rooms/${roomId}/images`, {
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

export const removeAdminRoomImage = (roomId, imageUrl) => {
  const encoded = encodeURIComponent(imageUrl || "");
  return client(`/admin/rooms/${roomId}/images?imageUrl=${encoded}`, { method: "DELETE" });
};
