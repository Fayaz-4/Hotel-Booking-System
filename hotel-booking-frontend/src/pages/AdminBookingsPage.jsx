import { useEffect, useMemo, useState } from "react";
import { getAdminBookings } from "../api/adminApi";
import { formatINR } from "../utils/formatCurrency";

function formatDate(value) {
  if (!value) {
    return "-";
  }
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return String(value);
  }
  return date.toLocaleDateString("en-IN", {
    day: "2-digit",
    month: "short",
    year: "numeric",
  });
}

function formatDateTime(value) {
  if (!value) {
    return "-";
  }
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return String(value);
  }
  return date.toLocaleString("en-IN", {
    day: "2-digit",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

function downloadReceipt(booking) {
  const lines = [
    "StayVibe Booking Receipt",
    "------------------------",
    `Booking ID: ${booking.id ?? "-"}`,
    `Guest Name: ${booking.guestName || "-"}`,
    `Guest Email: ${booking.guestEmail || "-"}`,
    `Hotel: ${booking.hotelName || "-"}`,
    `Room Type: ${booking.roomType || "-"}`,
    `Room Number: ${booking.roomNumber || "-"}`,
    `Check-in: ${formatDate(booking.checkInDate)}`,
    `Check-out: ${formatDate(booking.checkOutDate)}`,
    `Guests: ${booking.guests ?? "-"}`,
    `Booking Status: ${booking.bookingStatus || "-"}`,
    `Payment Status: ${booking.paymentStatus || "-"}`,
    `Order ID: ${booking.paymentOrderId || "-"}`,
    `Payment ID: ${booking.paymentId || "-"}`,
    `Total Amount: ${formatINR(booking.totalAmount, { maximumFractionDigits: 2 }) ?? booking.totalAmount ?? "-"}`,
    `Booked At: ${formatDateTime(booking.bookedAt)}`,
  ];

  const blob = new Blob([lines.join("\n")], { type: "text/plain;charset=utf-8" });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = `booking-${booking.id}-receipt.txt`;
  document.body.appendChild(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(url);
}

function AdminBookingsPage() {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadBookings() {
      try {
        setLoading(true);
        setError("");
        const data = await getAdminBookings();
        setBookings(Array.isArray(data) ? data : []);
      } catch (err) {
        setError(err.message || "Unable to load bookings.");
      } finally {
        setLoading(false);
      }
    }

    loadBookings();
  }, []);

  const bookingCountLabel = useMemo(() => {
    if (bookings.length === 1) {
      return "1 booking";
    }
    return `${bookings.length} bookings`;
  }, [bookings.length]);

  return (
    <div className="admin-bookings-page">
      <div className="section-heading">
        <h1 className="section-title">Bookings</h1>
        <p className="section-copy admin-bookings-copy">
          Review guest details, stay dates, and receipt downloads for your hotel.
        </p>
      </div>

      {error ? <div className="alert alert-danger">{error}</div> : null}

      <div className="glass-card p-4 admin-card">
        <div className="admin-card-header">
          <h2>Recent Reservations</h2>
          <p>{loading ? "Loading bookings..." : bookingCountLabel}</p>
        </div>

        {loading ? <p className="mb-0">Loading bookings...</p> : null}

        {!loading && bookings.length === 0 ? (
          <p className="mb-0">No bookings have been created for this hotel yet.</p>
        ) : null}

        {!loading && bookings.length > 0 ? (
          <div className="admin-bookings-table-wrap">
            <table className="table admin-bookings-table align-middle mb-0">
              <thead>
                <tr>
                  <th scope="col">Guest</th>
                  <th scope="col">Email</th>
                  <th scope="col">Stay</th>
                  <th scope="col">Room</th>
                  <th scope="col">Amount</th>
                  <th scope="col">Status</th>
                  <th scope="col">Receipt</th>
                </tr>
              </thead>
              <tbody>
                {bookings.map((booking) => (
                  <tr key={booking.id}>
                    <td>
                      <strong>{booking.guestName || "Guest"}</strong>
                      <div className="admin-booking-meta">#{booking.id}</div>
                    </td>
                    <td>{booking.guestEmail || "-"}</td>
                    <td>
                      <div>{formatDate(booking.checkInDate)}</div>
                      <div className="admin-booking-meta">to {formatDate(booking.checkOutDate)}</div>
                    </td>
                    <td>
                      <div>{booking.roomType || "-"}</div>
                      <div className="admin-booking-meta">{booking.roomNumber || "Room not assigned"}</div>
                    </td>
                    <td>{formatINR(booking.totalAmount, { maximumFractionDigits: 2 }) ?? "-"}</td>
                    <td>
                      <span className="badge bg-primary me-2">{booking.bookingStatus || "-"}</span>
                      <span className="badge text-bg-light">{booking.paymentStatus || "-"}</span>
                    </td>
                    <td>
                      <button
                        type="button"
                        className="btn hero-search-btn admin-receipt-button"
                        onClick={() => downloadReceipt(booking)}
                      >
                        Download
                      </button>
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

export default AdminBookingsPage;
