import { Link, useLocation } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

function AdminSidebar() {
  const location = useLocation();
  const { user } = useAuth();
  const displayName = user?.name || user?.email || "fayaz";

  return (
    <div className="admin-sidebar">
      <div className="sidebar-header">
        <h4>Admin Console</h4>
        <div className="admin-profile">
          <div className="avatar">SV</div>
          <p>Signed in as</p>
          <strong>{displayName}</strong>
        </div>
      </div>

      <nav className="sidebar-nav">
        <Link
          to="/admin/dashboard"
          className={location.pathname.includes("dashboard") ? "active" : ""}
        >
          Dashboard
        </Link>
        <Link
          to="/admin/hotel-details"
          className={location.pathname.includes("hotel-details") ? "active" : ""}
        >
          Hotel Details
        </Link>
        <Link
          to="/admin/rooms"
          className={location.pathname.includes("rooms") ? "active" : ""}
        >
          Rooms
        </Link>
        <Link
          to="/admin/bookings"
          className={location.pathname.includes("bookings") ? "active" : ""}
        >
          Bookings
        </Link>
      </nav>
    </div>
  );
}

export default AdminSidebar;
