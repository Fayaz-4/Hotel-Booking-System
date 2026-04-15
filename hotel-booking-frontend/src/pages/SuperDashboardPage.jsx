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

  const hotelMetrics = [
    {
      label: "Total active hotels",
      value: Number(stats.totalHotels || 0),
      icon: "bi-buildings",
      tone: "blue",
    },
    {
      label: "Manage inventory",
      value: "Open hotels",
      icon: "bi-box-arrow-up-right",
      tone: "sunset",
      action: () => navigate("/super/hotels"),
    },
  ];

  const revenueMetrics = [
    {
      label: "Today",
      value: loading ? "..." : currency.format(Number(stats.todayRevenue || 0)),
      icon: "bi-currency-rupee",
      tone: "orange",
    },
    {
      label: "Last 7 days",
      value: loading ? "..." : currency.format(Number(stats.weeklyRevenue || 0)),
      icon: "bi-graph-up-arrow",
      tone: "blue",
    },
    {
      label: "Month-to-date",
      value: loading ? "..." : currency.format(Number(stats.monthlyRevenue || 0)),
      icon: "bi-wallet2",
      tone: "violet",
    },
  ];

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
          <div className="admin-highlight-grid admin-highlight-grid-two">
            {hotelMetrics.map((metric) => (
              <button
                key={metric.label}
                type="button"
                className={`admin-highlight-card admin-highlight-${metric.tone} ${
                  metric.action ? "admin-highlight-action" : "admin-highlight-static"
                }`}
                onClick={metric.action}
                disabled={!metric.action}
              >
                <div className="admin-highlight-icon" aria-hidden="true">
                  <i className={`bi ${metric.icon}`} />
                </div>
                <strong>{metric.value}</strong>
                <span>{metric.label}</span>
              </button>
            ))}
          </div>
        </div>

        <div className="glass-card p-4 admin-card">
          <div className="admin-card-header">
            <h2>Platform Fee Revenue</h2>
            <p>Successful payments only.</p>
          </div>
          <div className="admin-highlight-grid">
            {revenueMetrics.map((metric) => (
              <div key={metric.label} className={`admin-highlight-card admin-highlight-${metric.tone}`}>
                <div className="admin-highlight-icon" aria-hidden="true">
                  <i className={`bi ${metric.icon}`} />
                </div>
                <strong>{metric.value}</strong>
                <span>{metric.label}</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}

export default SuperDashboardPage;
