import client from "./client";

export const getSuperAdminStatus = () => client("/super/auth/status");

export const superRegister = (payload) => client("/super/auth/register", { body: payload });

export const superLogin = (credentials) => client("/super/auth/login", { body: credentials });

