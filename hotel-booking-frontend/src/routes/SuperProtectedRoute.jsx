import { Navigate, useLocation } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

function SuperProtectedRoute({ children }) {
  const { isAuthenticated, user } = useAuth();
  const location = useLocation();

  if (!isAuthenticated) {
    const redirectTo = `${location.pathname}${location.search}`;
    const redirectParam = encodeURIComponent(redirectTo);
    return <Navigate to={`/super/login?redirect=${redirectParam}`} replace />;
  }

  if (user?.role !== "SUPER_ADMIN") {
    const redirectTo = `${location.pathname}${location.search}`;
    const redirectParam = encodeURIComponent(redirectTo);
    return <Navigate to={`/super/login?redirect=${redirectParam}`} replace />;
  }

  return children;
}

export default SuperProtectedRoute;
