import SuperSidebar from "../components/SuperSidebar";
import SuperTopbar from "../components/SuperTopbar";

function SuperLayout({ children }) {
  return (
    <div className="admin-layout">
      <SuperSidebar />
      <div className="admin-main">
        <SuperTopbar />
        <div className="admin-content">{children}</div>
      </div>
    </div>
  );
}

export default SuperLayout;
