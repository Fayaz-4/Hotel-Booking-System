import { useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

function AdminTopbar() {
  const navigate = useNavigate();
  const { logout } = useAuth();

  function handleLogout() {
    logout();
    navigate("/login");
  }

  return (
    <div className="admin-topbar">
      <div className="topbar-right">
        <button className="btn btn-outline-danger" onClick={handleLogout} type="button">
          Logout
        </button>
      </div>
    </div>
  );
}

export default AdminTopbar;
