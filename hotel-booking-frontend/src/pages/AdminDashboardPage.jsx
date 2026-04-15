import { useEffect, useMemo, useState } from "react";
import {
  Area,
  AreaChart,
  Cell,
  Line,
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
  bookingsToday: 0,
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
  grid: "rgba(118, 143, 178, 0.12)",
  text: "rgba(119, 132, 154, 0.88)",
  pieBooked: "#ff6f79",
  pieAvailable: "#9f7aea",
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
  const displayRevenueSeries =
    revenueSeries.length > 0
      ? revenueSeries.map((point, index, series) => {
          const maxAmount = Math.max(...series.map((entry) => entry.amount), 1);
          const minVisible = Math.max(maxAmount * 0.42, 1);
          const waveOffset = (index % 2 === 0 ? -1 : 1) * maxAmount * 0.06;
          return {
            ...point,
            displayAmount: Math.max(point.amount > 0 ? point.amount : minVisible + waveOffset, 1),
          };
        })
      : [];
  const revenueTickIndexes = new Set(
    [0, Math.floor((revenueSeries.length - 1) / 3), Math.floor(((revenueSeries.length - 1) * 2) / 3), revenueSeries.length - 1]
      .filter((index) => index >= 0),
  );
  const totalTrendValue = Number(stats.revenueLast30Days || 0);
  const occupancyData = [
    { name: "Booked", value: Number(stats.bookedRooms || 0) },
    { name: "Available", value: Number(stats.availableRooms || 0) },
  ];
  const roomMetrics = [
    {
      label: "Total rooms",
      value: stats.totalRooms,
      icon: "bi-building",
      tone: "blue",
    },
    {
      label: "Bookings today",
      value: stats.bookingsToday,
      icon: "bi-calendar-check",
      tone: "violet",
    },
    {
      label: "Available",
      value: stats.availableRooms,
      icon: "bi-door-open",
      tone: "green",
    },
  ];
  const earningMetrics = [
    {
      label: "Today",
      value: revenueFormatter.format(Number(stats.revenueToday || 0)),
      icon: "bi-currency-rupee",
      tone: "orange",
    },
    {
      label: "Last 7 days",
      value: revenueFormatter.format(Number(stats.revenueLast7Days || 0)),
      icon: "bi-graph-up-arrow",
      tone: "blue",
    },
    {
      label: "Last 30 days",
      value: revenueFormatter.format(Number(stats.revenueLast30Days || 0)),
      icon: "bi-wallet2",
      tone: "red",
    },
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
          <div className="admin-highlight-grid">
            {roomMetrics.map((metric) => (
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

        <div className="glass-card p-4 admin-card">
          <div className="admin-card-header">
            <h2>Earnings Summary</h2>
            <p>Admin payout totals (after platform fee), last 30 days.</p>
          </div>
          <div className="admin-highlight-grid">
            {earningMetrics.map((metric) => (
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

      <div className="admin-dashboard-charts">
        <div className="glass-card p-4 admin-card admin-trend-card">
          <div className="admin-trend-top">
            <div className="admin-trend-badge" aria-hidden="true">
              <i className="bi bi-graph-up-arrow" />
            </div>
            <div className="admin-card-header admin-trend-header">
              <h2>Daily Earnings</h2>
              <p>Admin payout, last 30 days.</p>
            </div>
          </div>
          <div className="admin-trend-summary">
            <strong>{revenueFormatter.format(totalTrendValue)}</strong>
            <span>Total earnings</span>
          </div>
          {loading ? <p>Loading chart...</p> : null}
          {!loading && revenueSeries.length === 0 ? (
            <p>No earnings recorded yet.</p>
          ) : null}
          {!loading && revenueSeries.length > 0 ? (
            <div className="admin-trend-chart">
              <ResponsiveContainer width="100%" height={260}>
                <AreaChart data={displayRevenueSeries} margin={{ top: 18, right: 6, left: 6, bottom: 10 }}>
                  <defs>
                    <linearGradient id="adminEarningsFill" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="0%" stopColor="#4285f4" stopOpacity={0.38} />
                      <stop offset="78%" stopColor="#4285f4" stopOpacity={0.16} />
                      <stop offset="100%" stopColor="#4285f4" stopOpacity={0.04} />
                    </linearGradient>
                  </defs>
                  <XAxis
                    dataKey="date"
                    tick={{ fill: CHART_COLORS.text, fontSize: 11 }}
                    tickLine={false}
                    axisLine={false}
                    dy={8}
                    minTickGap={28}
                    interval={0}
                    tickFormatter={(value, index) => (revenueTickIndexes.has(index) ? value : "")}
                  />
                  <YAxis hide domain={["auto", "auto"]} />
                  <Tooltip
                    formatter={(_, __, item) => revenueFormatter.format(Number(item?.payload?.amount || 0))}
                    contentStyle={{
                      background: "rgba(255, 255, 255, 0.96)",
                      border: "1px solid rgba(144,163,180,0.24)",
                      borderRadius: "14px",
                      boxShadow: "0 16px 30px rgba(28, 42, 60, 0.12)",
                      color: "#26384b",
                    }}
                    labelStyle={{ color: "#526276" }}
                  />
                  <Area
                    type="monotone"
                    dataKey="displayAmount"
                    stroke="#7fb2ff"
                    strokeWidth={1.5}
                    fill="url(#adminEarningsFill)"
                    fillOpacity={1}
                  />
                  <Line
                    type="monotone"
                    dataKey="displayAmount"
                    stroke="#4285f4"
                    strokeWidth={5}
                    connectNulls
                    dot={{ r: 5, stroke: "#ffffff", strokeWidth: 2, fill: "#4285f4" }}
                    activeDot={{ r: 7, stroke: "#4285f4", strokeWidth: 2, fill: "#ffffff" }}
                  />
                </AreaChart>
              </ResponsiveContainer>
            </div>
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
                  innerRadius={68}
                  outerRadius={108}
                  paddingAngle={3}
                  cornerRadius={8}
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
