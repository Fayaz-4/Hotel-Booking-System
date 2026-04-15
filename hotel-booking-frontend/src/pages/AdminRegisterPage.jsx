import { useState } from "react";
import { Link } from "react-router-dom";
import { register as registerRequest } from "../api/authApi";
import loginImage from "../images/loginimage.jpg";

function AdminRegisterPage() {
  const [userData, setUserData] = useState({
    fullName: "",
    email: "",
    phoneNumber: "",
    role: "ADMIN",
    password: "",
    confirmPassword: "",
    hotelName: "",
    hotelCity: "",
  });

  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const PasswordToggleIcon = ({ visible }) => (
    <svg viewBox="0 0 24 24">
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
      {!visible && (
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
    setUserData((prev) => ({ ...prev, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();

    setSuccess("");

    if (!userData.fullName.trim() || !userData.email.trim() || !userData.password) {
      setError("Please complete all required fields.");
      return;
    }

    if (userData.password.length < 8) {
      setError("Password must be at least 8 characters long.");
      return;
    }

    if (userData.password !== userData.confirmPassword) {
      setError("Passwords do not match.");
      return;
    }

    setError("");
    setLoading(true);

    try {
      const payload = {
        fullName: userData.fullName,
        email: userData.email,
        phoneNumber: userData.phoneNumber,
        role: userData.role,
        password: userData.password,
        confirmPassword: userData.confirmPassword,
        hotelName: userData.hotelName,
        hotelCity: userData.hotelCity,
      };

      await registerRequest(payload);

      window.alert("Registration successful. Waiting for Super Admin approval.");

      setUserData({
        fullName: "",
        email: "",
        phoneNumber: "",
        role: "ADMIN",
        password: "",
        confirmPassword: "",
        hotelName: "",
        hotelCity: "",
      });

    } catch (err) {
      setError(err.message || "An error occurred during registration.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-page login-page">
      <div className="container">
        <div className="glass-card login-combined-card">

          {/* Image Section */}
          <div className="login-image-panel">
            <img src={loginImage} alt="Hotel lobby and suites" />
          </div>

          {/* Form Section */}
          <div className="login-form-panel register-form-panel p-4 p-md-5">

            <h2 className="text-center mb-2">Create Admin Account</h2>

            <p className="text-center auth-subtitle mb-4">
              Create an administrator account for StayVibe.
            </p>

            <form onSubmit={handleSubmit}>

              {error && <div className="alert alert-danger">{error}</div>}
              {success && <div className="alert alert-success">{success}</div>}

              {/* Row 1 */}
              <div className="auth-grid-2">
                <div className="mb-3">
                  <label htmlFor="fullName" className="form-label">Full Name</label>
                  <input
                    type="text"
                    className="form-control custom-input"
                    id="fullName"
                    name="fullName"
                    placeholder="Your full name"
                    value={userData.fullName}
                    onChange={handleChange}
                    required
                  />
                </div>

                <div className="mb-3">
                  <label htmlFor="email" className="form-label">Email address</label>
                  <input
                    type="email"
                    className="form-control custom-input"
                    id="email"
                    name="email"
                    placeholder="you@example.com"
                    value={userData.email}
                    onChange={handleChange}
                    required
                  />
                </div>
              </div>

                            {/* Row 2 */}

                            <div className="auth-grid-1">

                              <div className="mb-3">

                                <label htmlFor="phoneNumber" className="form-label">Phone Number</label>

                                <input

                                  type="tel"

                                  className="form-control custom-input"

                                  id="phoneNumber"

                                  name="phoneNumber"

                                  placeholder="Optional"

                                  value={userData.phoneNumber}

                                  onChange={handleChange}

                                />

                              </div>

                            </div>

              {/* Hotel fields */}
              <div className="auth-grid-2">
                <div className="mb-3">
                  <label htmlFor="hotelName" className="form-label">Hotel Name</label>
                  <input
                    type="text"
                    className="form-control custom-input"
                    id="hotelName"
                    name="hotelName"
                    placeholder="e.g., Grand Hyatt"
                    value={userData.hotelName}
                    onChange={handleChange}
                    required
                  />
                </div>
                <div className="mb-3">
                  <label htmlFor="hotelCity" className="form-label">City</label>
                  <input
                    type="text"
                    className="form-control custom-input"
                    id="hotelCity"
                    name="hotelCity"
                    placeholder="e.g., New York"
                    value={userData.hotelCity}
                    onChange={handleChange}
                    required
                  />
                </div>
              </div>

              {/* Row 3 */}
              <div className="auth-grid-2">
                <div className="mb-3 password-field">
                  <label htmlFor="password" className="form-label">Password</label>
                  <input
                    type={showPassword ? "text" : "password"}
                    className="form-control custom-input"
                    id="password"
                    name="password"
                    placeholder="Create a password"
                    value={userData.password}
                    onChange={handleChange}
                    required
                    minLength="8"
                  />

                  <button
                    type="button"
                    className="password-toggle"
                    onClick={() => setShowPassword((prev) => !prev)}
                  >
                    <PasswordToggleIcon visible={showPassword} />
                  </button>
                </div>

                <div className="mb-3 password-field">
                  <label htmlFor="confirmPassword" className="form-label">
                    Confirm Password
                  </label>

                  <input
                    type={showConfirmPassword ? "text" : "password"}
                    className="form-control custom-input"
                    id="confirmPassword"
                    name="confirmPassword"
                    placeholder="Re-enter your password"
                    value={userData.confirmPassword}
                    onChange={handleChange}
                    required
                    minLength="8"
                  />

                  <button
                    type="button"
                    className="password-toggle"
                    onClick={() =>
                      setShowConfirmPassword((prev) => !prev)
                    }
                  >
                    <PasswordToggleIcon visible={showConfirmPassword} />
                  </button>
                </div>
              </div>

              {/* Register Button */}
              <div className="d-grid">
                <button
                  type="submit"
                  className="btn hero-search-btn"
                  disabled={loading}
                >
                  {loading ? "Creating Account..." : "Register"}
                </button>
              </div>

            </form>

            <p className="text-center mt-3">
              Already have an account?
              <Link className="auth-link" to="/login"> Login here</Link>
            </p>
            <p className="text-center mb-0">
              Need a regular account? <Link className="auth-link" to="/register">Create user account</Link>
            </p>

          </div>
        </div>
      </div>
    </div>
  );
}

export default AdminRegisterPage;
