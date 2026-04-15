import { useEffect, useState } from "react";
import { approveAdmin, listPendingAdmins, rejectAdmin } from "../api/adminApprovalApi";

function SuperAdminApprovalsPage() {
  const [admins, setAdmins] = useState([]);
  const [loading, setLoading] = useState(true);
  const [busyId, setBusyId] = useState(null);
  const [error, setError] = useState("");

  async function refresh() {
    try {
      setLoading(true);
      setError("");
      const data = await listPendingAdmins();
      setAdmins(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.message || "Unable to load pending admins.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    refresh();
  }, []);

  async function handleAction(adminId, action) {
    try {
      setBusyId(adminId);
      setError("");
      if (action === "approve") {
        await approveAdmin(adminId);
        window.alert("Admin approved successfully.");
      } else {
        await rejectAdmin(adminId);
        window.alert("Admin rejected successfully.");
      }
      setAdmins((prev) => prev.filter((admin) => admin.id !== adminId));
    } catch (err) {
      const message = err.message || "Unable to update admin approval.";
      setError(message);
      window.alert(message);
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="container py-4 super-admin-approvals-page">
      <div className="section-heading">
        <h1 className="section-title">Admin Approvals</h1>
        <p className="section-copy admin-bookings-copy">
          Review new hotel admin requests and decide whether they can access the system.
        </p>
      </div>

      {error ? <div className="alert alert-danger">{error}</div> : null}

      <div className="glass-card p-4">
        {loading ? <p className="mb-0">Loading pending admins...</p> : null}
        {!loading && admins.length === 0 ? <p className="mb-0">No admin requests are waiting for approval.</p> : null}

        {!loading && admins.length > 0 ? (
          <div className="table-responsive">
            <table className="table align-middle mb-0">
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Hotel Name</th>
                  <th>City</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {admins.map((admin) => (
                  <tr key={admin.id}>
                    <td>{admin.name}</td>
                    <td>{admin.email}</td>
                    <td>{admin.hotelName}</td>
                    <td>{admin.city}</td>
                    <td>
                      <div className="d-flex gap-2">
                        <button
                          type="button"
                          className="btn btn-success btn-sm"
                          disabled={busyId === admin.id}
                          onClick={() => handleAction(admin.id, "approve")}
                        >
                          Approve
                        </button>
                        <button
                          type="button"
                          className="btn btn-outline-danger btn-sm"
                          disabled={busyId === admin.id}
                          onClick={() => handleAction(admin.id, "reject")}
                        >
                          Reject
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : null}
      </div>
    </div>
  );
}

export default SuperAdminApprovalsPage;
