import { Link, NavLink, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

const baseNavLinks = [
  { label: "Home", path: "/" },
  { label: "Hotels", path: "/hotels" },
    { label: "About Us", path: "/about" },
];

function Navbar() {
  const { isAuthenticated, logout, user, avatarUrl } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const displayName = user?.name || user?.email || "Account";
  const isAdmin = ["ADMIN", "SUPER_ADMIN"].includes(user?.role);
  const initials = displayName
    .split(" ")
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0]?.toUpperCase())
    .join("");

  const handleLogout = () => {
    logout();
    navigate("/login", { replace: true });
  };

  const handleMenuNavigate = (path) => {
    navigate(path);
  };

  return (
    <nav className="navbar navbar-expand-lg sticky-top py-3 app-navbar">
      <div className="container">
        <Link className="navbar-brand d-flex align-items-center gap-2" to="/">
          <span className="brand-mark">SV</span>
          <span className="brand-text">StayVibe</span>
        </Link>
        <button
          className="navbar-toggler border-0 shadow-none"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#mainNav"
          aria-controls="mainNav"
          aria-expanded="false"
          aria-label="Toggle navigation"
        >
          <span className="navbar-toggler-icon" />
        </button>
        <div className="collapse navbar-collapse" id="mainNav">
          <ul className="navbar-nav mx-auto mb-3 mb-lg-0 gap-lg-3">
            {baseNavLinks.map((link) => (
              <li className="nav-item" key={link.label}>
                <NavLink
                  className={({ isActive }) => `nav-link${isActive ? " active" : ""}`}
                  to={link.path}
                  end={link.path === "/"}
                >
                  {link.label}
                </NavLink>
              </li>
            ))}
          </ul>
          <div className="d-flex flex-wrap align-items-center justify-content-lg-end gap-2">
            {isAuthenticated ? (
              <div className="dropdown">
                <button
                  className="profile-chip dropdown-toggle profile-chip-toggle"
                  type="button"
                  id="userMenu"
                  data-bs-toggle="dropdown"
                  aria-expanded="false"
                >
                  <span className="profile-initials" aria-hidden="true">
                    {avatarUrl ? (
                      <img className="profile-avatar-img" src={avatarUrl} alt="" />
                    ) : (
                      initials || "SV"
                    )}
                  </span>
                  <span className="profile-name">{displayName}</span>
                  <i className="bi bi-chevron-down profile-chevron" aria-hidden="true" />
                </button>
                <ul className="dropdown-menu dropdown-menu-end profile-dropdown-menu" aria-labelledby="userMenu">
                  {isAdmin ? (
                    <li>
                      <button
                        type="button"
                        className={`dropdown-item profile-dropdown-item${
                          location.pathname === "/admin/dashboard" ? " active" : ""
                        }`}
                        onClick={() => handleMenuNavigate("/admin/dashboard")}
                      >
                        <i className="bi bi-speedometer2" aria-hidden="true" />
                        <span>Admin Dashboard</span>
                      </button>
                    </li>
                  ) : null}
                  <li>
                    <button
                      type="button"
                      className={`dropdown-item profile-dropdown-item${
                        location.pathname === "/profile" ? " active" : ""
                      }`}
                      onClick={() => handleMenuNavigate("/profile")}
                    >
                      <i className="bi bi-person" aria-hidden="true" />
                      <span>Profile</span>
                    </button>
                  </li>
                  <li>
                    <button
                      type="button"
                      className={`dropdown-item profile-dropdown-item${
                        location.pathname === "/bookings" ? " active" : ""
                      }`}
                      onClick={() => handleMenuNavigate("/bookings")}
                    >
                      <i className="bi bi-calendar2-check" aria-hidden="true" />
                      <span>Bookings</span>
                    </button>
                  </li>
                  <li>
                    <hr className="dropdown-divider profile-dropdown-divider" />
                  </li>
                  <li>
                    <button type="button" className="dropdown-item profile-dropdown-item" onClick={handleLogout}>
                      <i className="bi bi-box-arrow-right" aria-hidden="true" />
                      <span>Logout</span>
                    </button>
                  </li>
                </ul>
              </div>
            ) : (
              <>
                <Link to="/login" className="btn glass-button px-4">
                  Login
                </Link>
                <Link to="/register" className="btn hero-primary-btn px-4">
                  Sign Up
                </Link>
              </>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
}

export default Navbar;




