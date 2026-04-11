import { useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

function SuperTopbar() {
  const navigate = useNavigate();
  const { user, logout } = useAuth();
  const displayName = user?.name || user?.email || "super-admin";

  function handleLogout() {
    logout();
    navigate("/super/login", { replace: true });
  }

  return (
    <div className="admin-topbar">
      <div className="topbar-right">
        <div className="admin-user">
          <div className="avatar">SA</div>
          <span>{displayName}</span>
        </div>
        <button className="btn btn-outline-danger" onClick={handleLogout} type="button">
          Logout
        </button>
      </div>
    </div>
  );
}

export default SuperTopbar;
