import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { forgotPassword } from "../api/authApi";
import loginImage from "../images/loginimage.jpg";

function ForgotPasswordPage() {
  const [form, setForm] = useState({
    email: "",
    password: "",
    confirmPassword: "",
  });
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const navigate = useNavigate();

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
    setForm((prev) => ({ ...prev, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setSuccess("");

    if (!form.email.trim() || !form.password) {
      setError("Please fill in all required fields.");
      return;
    }
    if (form.password.length < 8) {
      setError("Password must be at least 8 characters long.");
      return;
    }
    if (form.password !== form.confirmPassword) {
      setError("Passwords do not match.");
      return;
    }

    setLoading(true);

    try {
      await forgotPassword({
        email: form.email,
        password: form.password,
        confirmPassword: form.confirmPassword,
      });
      setSuccess("Your password has been updated. You can now log in with your new password.");
      setTimeout(() => navigate("/login"), 1500);
    } catch (err) {
      setError(err.message || "Unable to reset your password.");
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
              <h2 className="text-center mb-2">Reset your password</h2>
              <p className="text-center auth-subtitle mb-4">
                Enter your email and a new password to update your account.
              </p>
              <form onSubmit={handleSubmit}>
                {error && <div className="alert alert-danger">{error}</div>}
                {success && <div className="alert alert-success">{success}</div>}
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
                    value={form.email}
                    onChange={handleChange}
                    required
                  />
                </div>
                <div className="mb-3 password-field">
                  <label htmlFor="password" className="form-label">
                    New password
                  </label>
                  <input
                    type={showPassword ? "text" : "password"}
                    className="form-control custom-input"
                    id="password"
                    name="password"
                    placeholder="Create a new password"
                    value={form.password}
                    onChange={handleChange}
                    required
                    minLength={8}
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
                <div className="mb-3 password-field">
                  <label htmlFor="confirmPassword" className="form-label">
                    Confirm new password
                  </label>
                  <input
                    type={showConfirmPassword ? "text" : "password"}
                    className="form-control custom-input"
                    id="confirmPassword"
                    name="confirmPassword"
                    placeholder="Re-enter new password"
                    value={form.confirmPassword}
                    onChange={handleChange}
                    required
                    minLength={8}
                  />
                  <button
                    type="button"
                    className="password-toggle"
                    onClick={() => setShowConfirmPassword((prev) => !prev)}
                    aria-label={showConfirmPassword ? "Hide password" : "Show password"}
                  >
                    <PasswordToggleIcon visible={showConfirmPassword} />
                  </button>
                </div>
                <div className="d-grid">
                  <button type="submit" className="btn hero-search-btn" disabled={loading}>
                    {loading ? "Updating..." : "Update Password"}
                  </button>
                </div>
              </form>
                <p className="text-center mt-3">
                  Remembered your password? <Link className="auth-link" to="/login">Back to login</Link>
                </p>
              </div>
          </div>
        </div>
    </div>
  );
}

export default ForgotPasswordPage;
