import { useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

function AdminTopbar() {
  const navigate = useNavigate();
  const { user, logout } = useAuth();
  const displayName = user?.name || user?.email || "fayaz";

  function handleLogout() {
    logout();
    navigate("/login");
  }

  return (
    <div className="admin-topbar">
      <div className="topbar-right">
        <div className="admin-user">
          <div className="avatar">SV</div>
          <span>{displayName}</span>
        </div>
        <button className="btn btn-outline-danger" onClick={handleLogout} type="button">
          Logout
        </button>
      </div>
    </div>
  );
}

export default AdminTopbar;
