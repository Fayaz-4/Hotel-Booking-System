import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import * as authStorage from "../auth/authStorage";
import { getSuperAdminStatus, superRegister } from "../api/superAuthApi";
import loginImage from "../images/loginimage.jpg";

function SuperRegisterPage() {
  const [userData, setUserData] = useState({
    fullName: "",
    email: "",
    phoneNumber: "",
    password: "",
    confirmPassword: "",
  });

  const [registered, setRegistered] = useState(null);
  const [loadingStatus, setLoadingStatus] = useState(true);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const { login } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    let active = true;
    async function fetchStatus() {
      try {
        setLoadingStatus(true);
        const res = await getSuperAdminStatus();
        if (active) {
          setRegistered(Boolean(res?.registered));
        }
      } catch {
        if (active) {
          setRegistered(null);
        }
      } finally {
        if (active) {
          setLoadingStatus(false);
        }
      }
    }
    fetchStatus();
    return () => {
      active = false;
    };
  }, []);

  function handleChange(event) {
    const { name, value } = event.target;
    setUserData((prev) => ({ ...prev, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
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

    try {
      setLoading(true);
      const payload = {
        fullName: userData.fullName,
        email: userData.email,
        phoneNumber: userData.phoneNumber,
        password: userData.password,
        confirmPassword: userData.confirmPassword,
      };

      const response = await superRegister(payload);

      if (response?.token) {
        authStorage.saveToken(response.token);
        if (response.user) {
          authStorage.setUser(response.user);
        }
        login(response.token, response.user);
        navigate("/super/dashboard", { replace: true });
        return;
      }

      setSuccess("Super admin registration successful. Please login to continue.");
      setUserData({
        fullName: "",
        email: "",
        phoneNumber: "",
        password: "",
        confirmPassword: "",
      });
    } catch (err) {
      setError(err.message || "An error occurred during registration.");
    } finally {
      setLoading(false);
    }
  }

  const registrationDisabled = registered === true;

  return (
    <div className="auth-page login-page">
      <div className="container">
        <div className="glass-card login-combined-card">
          <div className="login-image-panel">
            <img src={loginImage} alt="Hotel lobby and suites" />
          </div>
          <div className="login-form-panel register-form-panel p-4 p-md-5">
            <h2 className="text-center mb-2">Create Super Admin Account</h2>
            <p className="text-center auth-subtitle mb-4">
              This registration can be completed only once for the entire application.
            </p>

            {loadingStatus ? (
              <div className="alert alert-info">Checking registration status...</div>
            ) : registrationDisabled ? (
              <div className="alert alert-warning">
                A super admin account is already registered.{" "}
                <Link className="auth-link" to="/super/login">
                  Go to super admin login
                </Link>
                .
              </div>
            ) : null}

            <form onSubmit={handleSubmit}>
              {error && <div className="alert alert-danger">{error}</div>}
              {success && <div className="alert alert-success">{success}</div>}

              <div className="auth-grid-2">
                <div className="mb-3">
                  <label htmlFor="fullName" className="form-label">
                    Full Name
                  </label>
                  <input
                    type="text"
                    className="form-control custom-input"
                    id="fullName"
                    name="fullName"
                    value={userData.fullName}
                    onChange={handleChange}
                    required
                    disabled={registrationDisabled || loading}
                  />
                </div>
                <div className="mb-3">
                  <label htmlFor="phoneNumber" className="form-label">
                    Phone number
                  </label>
                  <input
                    type="text"
                    className="form-control custom-input"
                    id="phoneNumber"
                    name="phoneNumber"
                    value={userData.phoneNumber}
                    onChange={handleChange}
                    disabled={registrationDisabled || loading}
                  />
                </div>
              </div>

              <div className="mb-3">
                <label htmlFor="email" className="form-label">
                  Email address
                </label>
                <input
                  type="email"
                  className="form-control custom-input"
                  id="email"
                  name="email"
                  value={userData.email}
                  onChange={handleChange}
                  required
                  disabled={registrationDisabled || loading}
                />
              </div>

              <div className="auth-grid-2">
                <div className="mb-3">
                  <label htmlFor="password" className="form-label">
                    Password
                  </label>
                  <input
                    type="password"
                    className="form-control custom-input"
                    id="password"
                    name="password"
                    value={userData.password}
                    onChange={handleChange}
                    required
                    minLength="8"
                    disabled={registrationDisabled || loading}
                  />
                </div>
                <div className="mb-3">
                  <label htmlFor="confirmPassword" className="form-label">
                    Confirm Password
                  </label>
                  <input
                    type="password"
                    className="form-control custom-input"
                    id="confirmPassword"
                    name="confirmPassword"
                    value={userData.confirmPassword}
                    onChange={handleChange}
                    required
                    minLength="8"
                    disabled={registrationDisabled || loading}
                  />
                </div>
              </div>

              <div className="d-grid">
                <button
                  type="submit"
                  className="btn hero-search-btn"
                  disabled={registrationDisabled || loading}
                >
                  {loading ? "Creating Account..." : "Register"}
                </button>
              </div>
            </form>

            <p className="text-center mt-3 mb-0">
              Already have a super admin account?{" "}
              <Link className="auth-link" to="/super/login">
                Login here
              </Link>
            </p>
            <p className="text-center mb-0">
              Need a regular account?{" "}
              <Link className="auth-link" to="/register">
                Create user account
              </Link>
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}

export default SuperRegisterPage;
