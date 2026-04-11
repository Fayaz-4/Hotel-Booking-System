import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { cancelBooking, checkOut, checkIn, getMyBookings, preCheckIn } from "../api/bookingsApi";
import { formatINR } from "../utils/formatCurrency";
import defaultRoomImage1 from "../images/bannerimage1.jpg";
import defaultRoomImage2 from "../images/bannerimage2.jpg";

function getBookingImages(booking) {
  const primary =
    booking?.primaryImageUrl?.trim() ||
    booking?.secondaryImageUrl?.trim() ||
    booking?.hotelImageUrl?.trim() ||
    defaultRoomImage1;

  const secondary =
    booking?.secondaryImageUrl?.trim() ||
    (primary === defaultRoomImage1 ? defaultRoomImage2 : defaultRoomImage1);

  return { primary, secondary };
}

function BookingCard({
  booking,
  onAction,
  actionLoading,
  onDownload,
}) {
  const isConfirmed = booking.status === "CONFIRMED";
  const isCheckedIn = booking.status === "CHECKED_IN";
  const isCompleted = booking.status === "COMPLETED";
  const { primary: primaryImage, secondary: secondaryImage } = getBookingImages(booking);

  return (
    <div className="glass-card p-3 p-md-4 mb-3">
      <div className="row g-3">
        <div className="col-md-8">
          <div className="d-flex flex-column flex-lg-row gap-3">
            <div className="d-flex gap-2">
              <img
                src={primaryImage}
                alt={`${booking.hotelName || "Room"} photo`}
                className="rounded-4"
                style={{
                  width: "clamp(240px, 28vw, 420px)",
                  height: "clamp(160px, 18vw, 230px)",
                  objectFit: "cover",
                }}
                onError={(event) => {
                  event.currentTarget.src = defaultRoomImage1;
                }}
                loading="lazy"
              />
              <img
                src={secondaryImage}
                alt="Additional room view"
                className="rounded-4 d-none d-lg-block"
                style={{ width: 160, height: "clamp(160px, 18vw, 230px)", objectFit: "cover" }}
                onError={(event) => {
                  event.currentTarget.src = defaultRoomImage2;
                }}
                loading="lazy"
              />
            </div>

            <div className="flex-grow-1">
              <h3 className="h5 mb-1">{booking.hotelName}</h3>
              {booking.roomType ? (
                <p className="text-secondary mb-3">
                  <span className="search-badge">{booking.roomType}</span>
                </p>
              ) : null}
              <p>
                <span className="fw-bold">Check-in:</span>{" "}
                {new Date(booking.checkInDate).toLocaleDateString()}
              </p>
              <p className="mb-0">
                <span className="fw-bold">Check-out:</span>{" "}
                {new Date(booking.checkOutDate).toLocaleDateString()}
              </p>
            </div>
          </div>
        </div>
        <div className="col-md-4 text-md-end">
          <p className="mb-2">
            <span className="badge bg-primary me-2">{booking.status}</span>
          </p>
          <p className="h4 fw-bold mb-0">
            {formatINR(booking.totalAmount, { maximumFractionDigits: 2 }) ?? "-"}
          </p>
          <span className="text-secondary">Total Price</span>
          <div className="d-grid gap-2 mt-3">
            <button
              type="button"
              className="btn glass-button"
              onClick={() => onAction(booking.id, "cancel")}
              disabled={actionLoading || booking.status === "CANCELLED"}
            >
              Cancel
            </button>
            <button
              type="button"
              className="btn glass-button"
              onClick={() => onDownload(booking)}
            >
              Download invoice
            </button>
            {isConfirmed ? (
              <>
                <button
                  type="button"
                  className="btn hero-search-btn"
                  onClick={() => onAction(booking.id, "pre-check-in")}
                  disabled={actionLoading}
                >
                  Pre Check-In
                </button>
                <button
                  type="button"
                  className="btn hero-primary-btn"
                  onClick={() => onAction(booking.id, "check-in")}
                  disabled={actionLoading}
                >
                  Check In
                </button>
              </>
            ) : null}

            {isCheckedIn ? (
              <button
                type="button"
                className="btn hero-primary-btn"
                onClick={() => onAction(booking.id, "check-out")}
                disabled={actionLoading}
              >
                Check Out
              </button>
            ) : null}

            {isCompleted ? (
              <button type="button" className="btn hero-primary-btn" disabled>
                Checked Out
              </button>
            ) : null}

            {!isCheckedIn && !isCompleted ? (
              <>
                <button type="button" className="btn hero-primary-btn" disabled>
                  Check Out
                </button>
                <small className="text-secondary text-center">Checkout is available after check-in.</small>
              </>
            ) : null}
          </div>
        </div>
      </div>
    </div>
  );
}

function BookingsPage() {
  const { user } = useAuth();
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [actionLoadingId, setActionLoadingId] = useState(null);

  async function fetchBookings() {
    try {
      setLoading(true);
      const data = await getMyBookings();
      setBookings(Array.isArray(data) ? data : []);
    } catch (err) {
      setError("Could not retrieve your bookings. Please try again later.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    fetchBookings();
  }, []);

  async function handleBookingAction(bookingId, action) {
    setActionLoadingId(bookingId);
    setError("");
    setSuccess("");

    try {
      if (action === "cancel") {
        await cancelBooking(bookingId);
        setSuccess("Booking cancelled successfully.");
      }

      if (action === "pre-check-in") {
        await preCheckIn(bookingId);
        setSuccess("Pre check-in completed successfully.");
      }

      if (action === "check-in") {
        await checkIn(bookingId);
        setSuccess("Check-in completed successfully.");
      }

      if (action === "check-out") {
        await checkOut(bookingId);
        setSuccess("Checkout completed successfully.");
      }

      await fetchBookings();
    } catch (err) {
      setError(err.message || "The booking action could not be completed.");
    } finally {
      setActionLoadingId(null);
    }
  }

  function handleDownloadInvoice(booking) {
    if (!booking) {
      return;
    }
    const lines = [
      "Booking Invoice (Demo)",
      `Booking ID: ${booking.id}`,
      `Hotel: ${booking.hotelName}`,
      `Room Type: ${booking.roomType || "Room"}`,
      `Check-in: ${new Date(booking.checkInDate).toLocaleDateString()}`,
      `Check-out: ${new Date(booking.checkOutDate).toLocaleDateString()}`,
      `Guests: ${booking.guests}`,
      `Total Amount: ${formatINR(booking.totalAmount, { maximumFractionDigits: 2 }) ?? booking.totalAmount}`,
      `Status: ${booking.status}`,
    ];
    const blob = new Blob([lines.join("\n")], { type: "text/plain" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = `booking-${booking.id}-invoice.txt`;
    document.body.appendChild(link);
    link.click();
    link.remove();
    URL.revokeObjectURL(url);
  }

  return (
    <div className="content-section">
      <div className="container">
        <div className="section-heading text-center">
          <h1 className="section-title">My Bookings</h1>
          <p className="section-copy">
            Welcome, {user?.name}. Here you can manage your current hotel bookings.
          </p>
        </div>

        {loading ? <p className="text-center">Loading your bookings...</p> : null}
        {error ? <div className="alert alert-danger">{error}</div> : null}
        {success ? <div className="alert alert-success">{success}</div> : null}

        {!loading && bookings.length > 0
          ? bookings.map((booking) => (
              <BookingCard
                key={booking.id}
                booking={booking}
                onAction={handleBookingAction}
                actionLoading={actionLoadingId === booking.id}
                onDownload={handleDownloadInvoice}
              />
            ))
          : null}

        {!loading && bookings.length === 0 ? (
          <div className="glass-card text-center p-5 mt-4">
            <p className="mb-0">You do not have any bookings yet.</p>
            <Link to="/hotels" className="btn hero-primary-btn mt-3">
              Explore Hotels
            </Link>
          </div>
        ) : null}
      </div>
    </div>
  );
}

export default BookingsPage;
