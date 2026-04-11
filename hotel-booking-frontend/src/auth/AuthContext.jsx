import { createContext, useContext, useState, useEffect } from "react";
import { jwtDecode } from "jwt-decode";
import * as authStorage from "./authStorage";

const AuthContext = createContext(null);

export function useAuth() {
  return useContext(AuthContext);
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => authStorage.getUser());
  const [token, setToken] = useState(() => authStorage.getToken());
  const [avatarUrl, setAvatarUrl] = useState(() => authStorage.getAvatarForUser(authStorage.getUser()));

  useEffect(() => {
    if (token) {
      try {
        const decodedToken = jwtDecode(token);
        const isExpired = decodedToken.exp * 1000 < Date.now();
        if (isExpired) {
          logout();
        } else if (!user) {
          setUser({
            email: decodedToken.sub,
            role: decodedToken.role,
          });
        }
      } catch (error) {
        console.error("Invalid token:", error);
        logout();
      }
    }
  }, [token, user]);

  useEffect(() => {
    setAvatarUrl(authStorage.getAvatarForUser(user));
  }, [user]);

  function login(newToken, authenticatedUser) {
    if (!newToken) {
      return;
    }
    authStorage.saveToken(newToken);
    if (authenticatedUser) {
      authStorage.setUser(authenticatedUser);
    }
    setToken(newToken);
    setUser(authenticatedUser ?? null);
  }

  function syncUser(nextUser) {
    setUser(nextUser);
    authStorage.setUser(nextUser);
  }

  function updateAvatar(nextAvatarUrl) {
    authStorage.setAvatarForUser(user, nextAvatarUrl);
    setAvatarUrl(nextAvatarUrl || null);
  }

  function logout() {
    setUser(null);
    setToken(null);
    authStorage.clearToken();
    authStorage.removeUser();
  }

  const value = {
    user,
    token,
    avatarUrl,
    login,
    logout,
    syncUser,
    updateAvatar,
    isAuthenticated: !!token,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
