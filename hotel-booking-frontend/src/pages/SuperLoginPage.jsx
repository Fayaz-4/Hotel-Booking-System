import { useState } from "react";
import { Link, useLocation, useNavigate, useSearchParams } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { superLogin } from "../api/superAuthApi";
import * as authStorage from "../auth/authStorage";
import loginImage from "../images/loginimage.jpg";

function SuperLoginPage() {
  const [credentials, setCredentials] = useState({ email: "", password: "" });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const { login, user, logout } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  function handleChange(event) {
    const { name, value } = event.target;
    setCredentials((prev) => ({ ...prev, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setLoading(true);
    try {
      const response = await superLogin(credentials);

      if (response?.token) {
        authStorage.saveToken(response.token);
        if (response.user) {
          authStorage.setUser(response.user);
        }
        login(response.token, response.user);
      }

      const userRole = response?.user?.role;
      if (userRole !== "SUPER_ADMIN") {
        authStorage.clearToken();
        authStorage.removeUser();
        login(null, null);
        setError("This account is not a super admin account.");
        return;
      }

      const redirectParam = searchParams.get("redirect");
      const safeRedirect = redirectParam && redirectParam.startsWith("/super/") ? redirectParam : null;
      navigate(safeRedirect || "/super/dashboard", { replace: true });
    } catch (err) {
      setError(err.message || "An error occurred during login.");
    } finally {
      setLoading(false);
    }
  }

  const loggedInAsNonSuper = Boolean(user?.role) && user?.role !== "SUPER_ADMIN";

  return (
    <div className="auth-page login-page">
      <div className="container">
        <div className="glass-card login-combined-card">
          <div className="login-image-panel">
            <img src={loginImage} alt="Hotel lobby and suites" />
          </div>
          <div className="login-form-panel p-4 p-md-5">
            <h2 className="text-center mb-2">Super Admin Login</h2>
            <p className="text-center auth-subtitle mb-4">
              Sign in with your super admin account to manage platform settings.
            </p>

            {loggedInAsNonSuper ? (
              <div className="alert alert-warning">
                You are currently signed in as <strong>{user?.role}</strong>. Logging in here will replace your session.
                <div className="mt-2 d-flex gap-2">
                  <button
                    type="button"
                    className="btn glass-button btn-sm"
                    onClick={() => {
                      logout();
                      navigate("/super/login", { replace: true, state: { from: location } });
                    }}
                  >
                    Logout current account
                  </button>
                  <Link className="btn btn-outline-light btn-sm" to="/">
                    Go to home
                  </Link>
                </div>
              </div>
            ) : null}

            <form onSubmit={handleSubmit}>
              {error && <div className="alert alert-danger">{error}</div>}
              <div className="mb-3">
                <label htmlFor="email" className="form-label">
                  Email address
                </label>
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
              <div className="mb-3">
                <label htmlFor="password" className="form-label">
                  Password
                </label>
                <input
                  type="password"
                  className="form-control custom-input"
                  id="password"
                  name="password"
                  placeholder="Enter your password"
                  value={credentials.password}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="d-grid">
                <button type="submit" className="btn hero-search-btn" disabled={loading}>
                  {loading ? "Logging in..." : "Login"}
                </button>
              </div>
            </form>

            <p className="text-center mt-3 mb-0">
              Need to create the one-time super admin account?{" "}
              <Link className="auth-link" to="/super/register">
                Register here
              </Link>
            </p>
            <p className="text-center mb-0">
              Back to user/admin login?{" "}
              <Link className="auth-link" to="/login">
                Go to login
              </Link>
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}

export default SuperLoginPage;

