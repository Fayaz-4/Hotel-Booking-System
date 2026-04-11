import { useEffect, useMemo, useState } from "react";
import {
  CartesianGrid,
  Cell,
  Line,
  LineChart,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import { getAdminDashboardStats } from "../api/adminApi";

const emptyStats = {
  totalRooms: 0,
  bookedRooms: 0,
  availableRooms: 0,
  revenueToday: 0,
  revenueLast7Days: 0,
  revenueLast30Days: 0,
  dailyRevenue: [],
};

const CHART_COLORS = {
  line: "#4a7fb1",
  lineAccent: "#6fd3ff",
  grid: "rgba(74, 95, 114, 0.18)",
  text: "rgba(38, 56, 75, 0.7)",
  pieBooked: "#4a7fb1",
  pieAvailable: "#8fb6d6",
};

function AdminDashboardPage() {
  const [stats, setStats] = useState(emptyStats);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const revenueFormatter = useMemo(
    () => new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 0 }),
    [],
  );

  useEffect(() => {
    async function loadStats() {
      try {
        setLoading(true);
        setError("");
        const data = await getAdminDashboardStats();
        setStats({ ...emptyStats, ...data });
      } catch (err) {
        setError(err.message || "Unable to load dashboard analytics.");
      } finally {
        setLoading(false);
      }
    }

    loadStats();
  }, []);

  const dailyRevenue = Array.isArray(stats.dailyRevenue) ? stats.dailyRevenue : [];
  const revenueSeries = dailyRevenue.map((point) => ({
    date: point?.date ? String(point.date).slice(5) : "",
    amount: Number(point?.amount ?? 0),
  }));
  const occupancyData = [
    { name: "Booked", value: Number(stats.bookedRooms || 0) },
    { name: "Available", value: Number(stats.availableRooms || 0) },
  ];

  return (
    <div className="container admin-dashboard-page">
      <div className="section-heading">
        <h1 className="section-title">Admin Dashboard</h1>
        <p className="section-copy">
          Track room availability and revenue for your assigned hotel.
        </p>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      <div className="admin-dashboard-grid">
        <div className="glass-card p-4 admin-card">
          <div className="admin-card-header">
            <h2>Rooms Overview</h2>
            <p>Live snapshot of occupancy and capacity.</p>
          </div>
          <div className="admin-metric-row">
            <div>
              <span>Total rooms</span>
              <strong>{stats.totalRooms}</strong>
            </div>
            <div>
              <span>Booked today</span>
              <strong>{stats.bookedRooms}</strong>
            </div>
            <div>
              <span>Available</span>
              <strong>{stats.availableRooms}</strong>
            </div>
          </div>
        </div>

        <div className="glass-card p-4 admin-card">
          <div className="admin-card-header">
            <h2>Earnings Summary</h2>
            <p>Admin payout totals (after platform fee), last 30 days.</p>
          </div>
          <div className="admin-revenue-metrics">
            <div>
              <span>Today</span>
              <strong>{revenueFormatter.format(Number(stats.revenueToday || 0))}</strong>
            </div>
            <div>
              <span>Last 7 days</span>
              <strong>{revenueFormatter.format(Number(stats.revenueLast7Days || 0))}</strong>
            </div>
            <div>
              <span>Last 30 days</span>
              <strong>{revenueFormatter.format(Number(stats.revenueLast30Days || 0))}</strong>
            </div>
          </div>
        </div>
      </div>

      <div className="admin-dashboard-charts">
        <div className="glass-card p-4 admin-card">
          <div className="admin-card-header">
            <h2>Daily Earnings</h2>
            <p>Admin payout, last 30 days.</p>
          </div>
          {loading ? <p>Loading chart...</p> : null}
          {!loading && revenueSeries.length === 0 ? (
            <p>No earnings recorded yet.</p>
          ) : null}
          {!loading && revenueSeries.length > 0 ? (
            <ResponsiveContainer width="100%" height={260}>
              <LineChart data={revenueSeries} margin={{ top: 10, right: 10, left: -10, bottom: 0 }}>
                <CartesianGrid stroke={CHART_COLORS.grid} vertical={false} />
                <XAxis dataKey="date" tick={{ fill: CHART_COLORS.text, fontSize: 12 }} />
                <YAxis tick={{ fill: CHART_COLORS.text, fontSize: 12 }} />
                <Tooltip
                  contentStyle={{
                    background: "rgba(255, 255, 255, 0.9)",
                    border: "1px solid rgba(144,163,180,0.3)",
                    color: "#26384b",
                  }}
                />
                <Line
                  type="monotone"
                  dataKey="amount"
                  stroke={CHART_COLORS.line}
                  strokeWidth={2}
                  dot={{ r: 2, stroke: CHART_COLORS.lineAccent, fill: CHART_COLORS.lineAccent }}
                  activeDot={{ r: 4 }}
                />
              </LineChart>
            </ResponsiveContainer>
          ) : null}
        </div>

        <div className="glass-card p-4 admin-card">
          <div className="admin-card-header">
            <h2>Today’s Occupancy</h2>
            <p>Booked vs available rooms.</p>
          </div>
          <div className="admin-pie-wrap">
            <ResponsiveContainer width="100%" height={240}>
              <PieChart>
                <Pie
                  data={occupancyData}
                  innerRadius={60}
                  outerRadius={90}
                  paddingAngle={4}
                  dataKey="value"
                >
                  <Cell fill={CHART_COLORS.pieBooked} />
                  <Cell fill={CHART_COLORS.pieAvailable} />
                </Pie>
                <Tooltip formatter={(value) => Number(value)} />
              </PieChart>
            </ResponsiveContainer>
          </div>
          <div className="admin-legend">
            <span>
              <i className="admin-dot admin-dot-booked" />
              Booked
            </span>
            <span>
              <i className="admin-dot admin-dot-available" />
              Available
            </span>
          </div>
        </div>
      </div>
    </div>
  );
}

export default AdminDashboardPage;
