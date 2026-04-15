import { Link, useLocation } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

function SuperSidebar() {
  const location = useLocation();
  const { user } = useAuth();
  const displayName = user?.name || user?.email || "super-admin";

  return (
    <div className="admin-sidebar">
      <div className="sidebar-header">
        <h4>Super Console</h4>
        <div className="admin-profile">
          <div className="avatar">SA</div>
          <p>Signed in as</p>
          <strong>{displayName}</strong>
        </div>
      </div>

      <nav className="sidebar-nav">
        <Link to="/super/dashboard" className={location.pathname.includes("/super/dashboard") ? "active" : ""}>
          Dashboard
        </Link>
        <Link to="/super/hotels" className={location.pathname.includes("/super/hotels") ? "active" : ""}>
          Hotels
        </Link>
        <Link to="/super/categories" className={location.pathname.includes("/super/categories") ? "active" : ""}>
          Categories
        </Link>
        <Link to="/super/admin-approvals" className={location.pathname.includes("/super/admin-approvals") ? "active" : ""}>
          Approvals
        </Link>
      </nav>
    </div>
  );
}

export default SuperSidebar;
