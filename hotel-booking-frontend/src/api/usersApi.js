// src/api/usersApi.js
import client from "./client";

export const getMe = () => client("/users/me");
export const updateMe = (profileData) =>
  client("/users/me", { body: profileData, method: "PUT" });
