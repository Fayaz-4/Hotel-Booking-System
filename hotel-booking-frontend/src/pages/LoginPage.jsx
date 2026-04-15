import { useEffect, useMemo, useState } from "react";
import { Link, useLocation, useNavigate, useSearchParams } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { login as loginRequest } from "../api/authApi";
import * as authStorage from "../auth/authStorage";
import loginImage from "../images/loginimage.jpg";

function LoginPage() {
  const [credentials, setCredentials] = useState({ email: "", password: "" });
  const [showPassword, setShowPassword] = useState(false);
  const [rememberMe, setRememberMe] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const { login } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  useEffect(() => {
    const mode = (searchParams.get("mode") || "").toLowerCase();
    if (mode !== "super") return;
    const redirectParam = searchParams.get("redirect");
    const safeRedirect = redirectParam && redirectParam.startsWith("/") ? redirectParam : null;
    const next = safeRedirect ? `/super/login?redirect=${encodeURIComponent(safeRedirect)}` : "/super/login";
    navigate(next, { replace: true });
  }, [navigate, searchParams]);

  const loginMode = useMemo(() => {
    const mode = (searchParams.get("mode") || "user").toLowerCase();
    if (mode === "admin") return "admin";
    return "user";
  }, [searchParams]);

  const PasswordToggleIcon = ({ visible }) => (
    <svg
      viewBox="0 0 24 24"
      aria-hidden="true"
      focusable="false"
    >
      <path
        d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7-10-7-10-7z"
        fill="none"
        stroke="currentColor"
        strokeWidth="1.6"
      />
      <circle
        cx="12"
        cy="12"
        r="3.5"
        fill="none"
        stroke="currentColor"
        strokeWidth="1.6"
      />
      {visible ? null : (
        <path
          d="M4 4l16 16"
          fill="none"
          stroke="currentColor"
          strokeWidth="1.6"
        />
      )}
    </svg>
  );

  function handleChange(event) {
    const { name, value } = event.target;
    setCredentials((prev) => ({ ...prev, [name]: value }));
  }

  function handleRememberMe(event) {
    setRememberMe(event.target.checked);
  }

  function handleLoginModeChange(nextMode) {
    if (nextMode !== "admin" && nextMode !== "user") return;
    const params = new URLSearchParams(searchParams);
    params.set("mode", nextMode);
    const nextSearch = params.toString();
    navigate(
      { pathname: location.pathname, search: nextSearch ? `?${nextSearch}` : "" },
      { replace: true },
    );
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setLoading(true);
    try {
      const response = await loginRequest(credentials);
      if (response?.token) {
        authStorage.saveToken(response.token);
        if (response.user) {
          authStorage.setUser(response.user);
        }
        login(response.token, response.user);
      }
      const userRole = response?.user?.role;
      const adminApprovalStatus = response?.user?.adminApprovalStatus;
      if (loginMode === "user" && userRole !== "USER") {
        authStorage.clearToken();
        authStorage.removeUser();
        login(null, null);
        setError("This account is not a user account.");
        return;
      }
      if (loginMode === "admin" && userRole !== "ADMIN") {
        authStorage.clearToken();
        authStorage.removeUser();
        login(null, null);
        setError("This account is not an admin account.");
        return;
      }
      if (loginMode === "admin" && adminApprovalStatus === "WAITING") {
        authStorage.clearToken();
        authStorage.removeUser();
        login(null, null);
        setError("Your account is waiting for approval.");
        return;
      }
      if (loginMode === "admin" && adminApprovalStatus === "REJECTED") {
        authStorage.clearToken();
        authStorage.removeUser();
        login(null, null);
        setError("Your account has been rejected.");
        return;
      }

      if (loginMode === "admin") {
        navigate("/admin/dashboard", { replace: true });
        return;
      }

      const redirectParam = searchParams.get("redirect");
      const safeRedirect = redirectParam && redirectParam.startsWith("/") ? redirectParam : null;
      navigate(safeRedirect || location.state?.from?.pathname || "/bookings", { replace: true });
    } catch (err) {
      if (loginMode === "admin" && err?.message) {
        window.alert(err.message);
      }
      setError(err.message || "An error occurred during login.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-page login-page">
      <div className="container">
        <div className="glass-card login-combined-card">
          <div className="login-image-panel">
            <img src={loginImage} alt="Hotel lobby and suites" />
          </div>
          <div className="login-form-panel p-4 p-md-5">
            <h2 className="text-center mb-2">Welcome back</h2>
            <p className="text-center auth-subtitle mb-4">
              Sign in to manage bookings, favorites, and your profile.
            </p>
            <div className="auth-mode-toggle mb-4" role="tablist" aria-label="Login mode">
              <button
                type="button"
                className={`btn glass-button auth-mode-btn${loginMode === "user" ? " active" : ""}`}
                onClick={() => handleLoginModeChange("user")}
                aria-pressed={loginMode === "user"}
              >
                User Login
              </button>
              <button
                type="button"
                className={`btn glass-button auth-mode-btn${loginMode === "admin" ? " active" : ""}`}
                onClick={() => handleLoginModeChange("admin")}
                aria-pressed={loginMode === "admin"}
              >
                Admin Login
              </button>
              <Link className="btn glass-button auth-mode-btn" to="/super/login">
                Super Admin
              </Link>
            </div>
            <form onSubmit={handleSubmit}>
                {error && <div className="alert alert-danger">{error}</div>}
                <div className="mb-3">
                  <label htmlFor="email" className="form-label">Email address</label>
                  <input
                    type="email"
                    className="form-control custom-input"
                    id="email"
                    name="email"
                    placeholder="you@example.com"
                    value={credentials.email}
                    onChange={handleChange}
                    required
                  />
                </div>
                <div className="auth-row mb-3">
                  <label className="remember-me">
                    <input
                      type="checkbox"
                      checked={rememberMe}
                      onChange={handleRememberMe}
                    />
                    Remember me
                  </label>
                  <Link className="auth-link" to="/forgot-password">Forgot your password?</Link>
                </div>
                <div className="mb-3 password-field">
                  <label htmlFor="password" className="form-label">Password</label>
                  <input
                    type={showPassword ? "text" : "password"}
                    className="form-control custom-input"
                    id="password"
                    name="password"
                    placeholder="Enter your password"
                    value={credentials.password}
                    onChange={handleChange}
                    required
                  />
                  <button
                    type="button"
                    className="password-toggle"
                    onClick={() => setShowPassword((prev) => !prev)}
                    aria-label={showPassword ? "Hide password" : "Show password"}
                  >
                    <PasswordToggleIcon visible={showPassword} />
                  </button>
                </div>
                <div className="d-grid">
                  <button type="submit" className="btn hero-search-btn" disabled={loading}>
                    {loading ? "Logging in..." : "Login"}
                  </button>
                </div>
              </form>
            <p className="text-center mt-3 mb-1">
              Don't have an account? <Link className="auth-link" to="/register">Register here</Link>
            </p>
            <p className="text-center mb-0">
              Admin access? <Link className="auth-link" to="/register/admin">Create an admin account</Link>
            </p>
            <p className="text-center mb-0">
              Super admin? <Link className="auth-link" to="/super/register">Create super admin account</Link>
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}

export default LoginPage;
