// src/api/aiApi.js
import client from "./client";

export const aiSearch = (searchData) => client("/search/ai", { body: searchData });
export const chat = (chatData) => client("/chat", { body: chatData });
