import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { getSuperDashboardStats } from "../api/superAdminApi";

const emptyStats = {
  totalHotels: 0,
  todayRevenue: 0,
  weeklyRevenue: 0,
  monthlyRevenue: 0,
};

function SuperDashboardPage() {
  const [stats, setStats] = useState(emptyStats);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const navigate = useNavigate();

  const currency = useMemo(
    () => new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 0 }),
    [],
  );

  useEffect(() => {
    async function loadStats() {
      try {
        setLoading(true);
        setError("");
        const data = await getSuperDashboardStats();
        setStats({ ...emptyStats, ...data });
      } catch (err) {
        setError(err.message || "Unable to load super admin dashboard.");
      } finally {
        setLoading(false);
      }
    }

    loadStats();
  }, []);

  return (
    <div className="container admin-dashboard-page">
      <div className="section-heading">
        <h1 className="section-title">Super Admin Dashboard</h1>
        <p className="section-copy">Platform-level metrics (platform fee revenue only).</p>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      <div className="admin-dashboard-grid">
        <div className="glass-card p-4 admin-card">
          <div className="admin-card-header">
            <h2>Hotels</h2>
            <p>Active hotels currently listed on the platform.</p>
          </div>
          <div className="admin-metric-row">
            <div>
              <span>Total active hotels</span>
              <strong>{Number(stats.totalHotels || 0)}</strong>
            </div>
            <div>
              <span>Manage inventory</span>
              <strong>
                <button
                  type="button"
                  className="btn hero-search-btn btn-sm"
                  onClick={() => navigate("/super/hotels")}
                >
                  Open hotels
                </button>
              </strong>
            </div>
          </div>
        </div>

        <div className="glass-card p-4 admin-card">
          <div className="admin-card-header">
            <h2>Platform Fee Revenue</h2>
            <p>Successful payments only.</p>
          </div>
          <div className="admin-revenue-metrics">
            <div>
              <span>Today</span>
              <strong>{loading ? "..." : currency.format(Number(stats.todayRevenue || 0))}</strong>
            </div>
            <div>
              <span>Last 7 days</span>
              <strong>{loading ? "..." : currency.format(Number(stats.weeklyRevenue || 0))}</strong>
            </div>
            <div>
              <span>Month-to-date</span>
              <strong>{loading ? "..." : currency.format(Number(stats.monthlyRevenue || 0))}</strong>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default SuperDashboardPage;
