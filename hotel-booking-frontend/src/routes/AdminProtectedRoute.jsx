import { Link, Navigate, useLocation } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

function AdminProtectedRoute({ children }) {
  const { isAuthenticated, user } = useAuth();
  const location = useLocation();

  if (!isAuthenticated) {
    const redirectTo = `${location.pathname}${location.search}`;
    const redirectParam = encodeURIComponent(redirectTo);
    return <Navigate to={`/login?mode=admin&redirect=${redirectParam}`} replace />;
  }

  if (!["ADMIN", "SUPER_ADMIN"].includes(user?.role)) {
    return (
      <div className="auth-page login-page">
        <div className="container">
          <div className="glass-card login-combined-card">
            <div className="login-form-panel p-4 p-md-5">
              <h2 className="text-center mb-2">Not authorized</h2>
              <p className="text-center auth-subtitle mb-4">
                This area is restricted to admin accounts.
              </p>
              <div className="d-grid">
                <Link className="btn hero-search-btn" to="/login?mode=admin">
                  Go to admin login
                </Link>
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  }

  if (user?.role === "ADMIN" && user?.adminApprovalStatus !== "APPROVED") {
    return (
      <div className="auth-page login-page">
        <div className="container">
          <div className="glass-card login-combined-card">
            <div className="login-form-panel p-4 p-md-5">
              <h2 className="text-center mb-2">Access blocked</h2>
              <p className="text-center auth-subtitle mb-4">
                Your account must be approved by the Super Admin before you can enter the admin area.
              </p>
              <div className="d-grid">
                <Link className="btn hero-search-btn" to="/login?mode=admin">
                  Back to admin login
                </Link>
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  }

  return children;
}

export default AdminProtectedRoute;
