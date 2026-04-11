// src/api/authApi.js
import client from "./client";

export const login = (credentials) => {
  return client("/auth/login", { body: credentials });
};

export const register = (userData) => {
  return client("/auth/register", { body: userData });
};

export const forgotPassword = (payload) => {
  return client("/auth/forgot-password", { body: payload });
};
