import { Link } from "react-router-dom";
import "./Footer.css";

function Footer() {
  return (
    <footer className="site-footer">
      <div className="container">
        <div className="footer-panel">
          <div>
            <Link className="navbar-brand d-flex align-items-center gap-2" to="/">
              <span className="brand-mark">SV</span>
              <span className="brand-text">StayVibe</span>
            </Link>
          </div>
          <div className="footer-links">
            <Link to="/">Home</Link>
            <Link to="/about">About Us</Link>
            <Link to="/hotels">Hotels</Link>
            <Link to="/bookings">Bookings</Link>
            <Link to="/profile">Profile</Link>
          </div>
          <p className="mb-0 text-secondary">(c) 2026 StayVibe. All rights reserved.</p>
        </div>
      </div>
    </footer>
  );
}

export default Footer;
