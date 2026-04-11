const TOKEN_KEY = "token";
const USER_KEY = "auth_user";
const AVATAR_PREFIX = "profile_avatar:";

function getAvatarKey(identifier) {
  const safeId = String(identifier || "").trim();
  if (!safeId) return null;
  return `${AVATAR_PREFIX}${safeId}`;
}

export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token);
}

export function saveToken(token) {
  setToken(token);
}

export function getUser() {
  const rawUser = localStorage.getItem(USER_KEY);

  if (!rawUser) {
    return null;
  }

  try {
    return JSON.parse(rawUser);
  } catch (error) {
    console.error("Failed to parse stored user", error);
    localStorage.removeItem(USER_KEY);
    return null;
  }
}

export function setUser(user) {
  localStorage.setItem(USER_KEY, JSON.stringify(user));
}

export function removeToken() {
  localStorage.removeItem(TOKEN_KEY);
}

export function clearToken() {
  removeToken();
}

export function removeUser() {
  localStorage.removeItem(USER_KEY);
}

export function getAvatar(identifier) {
  const key = getAvatarKey(identifier);
  if (!key) return null;
  return localStorage.getItem(key);
}

export function setAvatar(identifier, dataUrl) {
  const key = getAvatarKey(identifier);
  if (!key) return;

  if (!dataUrl) {
    localStorage.removeItem(key);
    return;
  }

  localStorage.setItem(key, dataUrl);
}

export function removeAvatar(identifier) {
  const key = getAvatarKey(identifier);
  if (!key) return;
  localStorage.removeItem(key);
}

export function getAvatarForUser(user) {
  const identifier = user?.id ?? user?.email ?? user?.name ?? null;
  return getAvatar(identifier);
}

export function setAvatarForUser(user, dataUrl) {
  const identifier = user?.id ?? user?.email ?? user?.name ?? null;
  setAvatar(identifier, dataUrl);
}
