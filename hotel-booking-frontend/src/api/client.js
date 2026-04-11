// src/api/client.js
import { getToken } from "../auth/authStorage";

async function client(endpoint, { body, ...customConfig } = {}) {
  const token = getToken();
  const headers = {};

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  if (body) {
    headers["Content-Type"] = "application/json";
  }

  const config = {
    method: body ? "POST" : "GET",
    ...customConfig,
    headers: {
      ...headers,
      ...customConfig.headers,
    },
  };

  if (body) {
    config.body = JSON.stringify(body);
  }

  let data = null;
  try {
    const response = await fetch(`/api${endpoint}`, config);

    if (response.status === 204) {
      return null;
    }

    const contentType = response.headers.get("content-type") || "";
    data = contentType.includes("application/json")
      ? await response.json()
      : await response.text();

    if (response.ok) {
      return data;
    }
    const message =
      typeof data === "string"
        ? data
        : formatErrorMessage(data) || data?.message || data?.error || response.statusText;
    throw new Error(message);
  } catch (err) {
    return Promise.reject(err instanceof Error ? err : new Error(String(err?.message ?? err)));
  }
}

function formatErrorMessage(data) {
  if (!data || typeof data !== "object") return null;
  const msg = data.message;
  const errors = data.errors;
  if (errors && typeof errors === "object") {
    const parts = Object.entries(errors).map(([k, v]) => (v ? `${k}: ${v}` : ""));
    const joined = parts.filter(Boolean).join("; ");
    if (joined) return msg ? `${msg}. ${joined}` : joined;
  }
  return msg;
}

export default client;
