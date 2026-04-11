import { useEffect, useMemo, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { getHotelDetails } from "../api/hotelsApi";
import { createBooking } from "../api/bookingsApi";
import { useAuth } from "../auth/AuthContext";
import { formatINR } from "../utils/formatCurrency";

function formatRoomType(roomType) {
  return String(roomType || "Room").replaceAll("_", " ");
}

function calculateNights(checkIn, checkOut) {
  if (!checkIn || !checkOut) return 0;
  const start = new Date(checkIn);
  const end = new Date(checkOut);
  if (Number.isNaN(start.getTime()) || Number.isNaN(end.getTime())) {
    return 0;
  }
  const diffMs = end - start;
  const nights = Math.ceil(diffMs / (1000 * 60 * 60 * 24));
  return nights > 0 ? nights : 0;
}

function RoomDetailsPage() {
  const { hotelId, roomId } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const [hotel, setHotel] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [formState, setFormState] = useState({
    checkIn: "",
    checkOut: "",
    guests: 1,
  });
  const [bookingLoading, setBookingLoading] = useState(false);
  const [bookingError, setBookingError] = useState("");
  const [bookingSuccess, setBookingSuccess] = useState("");
  const [bookingDetails, setBookingDetails] = useState(null);

  useEffect(() => {
    async function fetchHotel() {
      try {
        setLoading(true);
        setError("");
        const data = await getHotelDetails(hotelId);
        setHotel(data);
      } catch (err) {
        setError("Could not retrieve the room details. Please try again later.");
      } finally {
        setLoading(false);
      }
    }

    fetchHotel();
  }, [hotelId]);

  const room = useMemo(() => {
    if (!hotel || !Array.isArray(hotel.rooms)) {
      return null;
    }
    return hotel.rooms.find((item) => String(item.id) === String(roomId)) || null;
  }, [hotel, roomId]);

  const galleryImages = useMemo(() => {
    const roomImages = Array.isArray(room?.imageUrls) ? room.imageUrls.filter(Boolean) : [];
    if (roomImages.length > 0) {
      return roomImages;
    }
    if (hotel?.imageUrl) {
      return [hotel.imageUrl];
    }
    return [];
  }, [hotel?.imageUrl, room?.imageUrls]);

  const nights = calculateNights(formState.checkIn, formState.checkOut);
  const pricePerNight = Number(room?.pricePerNight);
  const guestsForEstimate = Number(formState.guests);
  const normalizedGuestsForEstimate =
    Number.isFinite(guestsForEstimate) && guestsForEstimate > 0 ? guestsForEstimate : 0;
  const totalEstimate =
    Number.isFinite(pricePerNight) && nights > 0 && normalizedGuestsForEstimate > 0
      ? pricePerNight * nights * normalizedGuestsForEstimate
      : null;

  async function handleBookingSubmit(event) {
    event.preventDefault();
    setBookingError("");
    setBookingSuccess("");
    setBookingDetails(null);

    if (!isAuthenticated) {
      setBookingError("Please log in to complete your booking.");
      return;
    }

    if (!formState.checkIn || !formState.checkOut) {
      setBookingError("Select both check-in and check-out dates.");
      return;
    }

    if (nights <= 0) {
      setBookingError("Check-out must be after check-in.");
      return;
    }

    const guestsValue = Number(formState.guests);
    if (!Number.isFinite(guestsValue) || guestsValue < 1) {
      setBookingError("Guests must be at least 1.");
      return;
    }

    try {
      setBookingLoading(true);
      const payload = {
        hotelId: Number(hotelId),
        roomId: Number(roomId),
        checkInDate: formState.checkIn,
        checkOutDate: formState.checkOut,
        guests: guestsValue,
      };
      const response = await createBooking(payload);
      if (!response?.id) {
        setBookingError("Booking created but no booking id was returned.");
        return;
      }
      setBookingDetails(response);
      setBookingSuccess("Booking created. Redirecting to payment...");
      navigate(`/payments/${response.id}`, { state: { booking: response } });
    } catch (err) {
      setBookingError(err.message || "Unable to complete booking. Please try again.");
    } finally {
      setBookingLoading(false);
    }
  }

  if (loading) {
    return <p className="container text-center mt-5">Loading room details...</p>;
  }

  if (error) {
    return <div className="container alert alert-danger mt-5">{error}</div>;
  }

  if (!hotel || !room) {
    return (
      <div className="container mt-5">
        <div className="alert alert-warning">Room details could not be found.</div>
        <Link to={`/hotels/${hotelId}`} className="btn hero-primary-btn">
          Back to hotel
        </Link>
      </div>
    );
  }

  const heroImage = galleryImages[0] || "";
  const roomTypeLabel = formatRoomType(room.roomType);
  const visibleGalleryImages = galleryImages.slice(0, 5);

  return (
    <div>
      <section
        className="room-hero"
        style={{
          ...(heroImage
            ? { backgroundImage: `url(${heroImage})` }
            : { background: "linear-gradient(135deg, #0f161e 0%, #1b2a38 45%, #0f161e 100%)" }),
        }}
      >
        <div className="room-hero-overlay">
          <div className="container">
            <Link to={`/hotels/${hotelId}`} className="room-hero-link">
              <i className="bi bi-arrow-left" /> Back to {hotel.name}
            </Link>
            <h1 className="display-5 mb-2">{roomTypeLabel}</h1>
            <p className="lead mb-0">
              {hotel.name} - {hotel.city}
            </p>
          </div>
        </div>
      </section>

      <div className="content-section">
        <div className="container">
          <div className="row g-5">
            <div className="col-lg-8">
              {visibleGalleryImages.length > 0 ? (
                <div className="room-gallery mb-4">
                  <div className="room-gallery-grid" aria-label="Room photos">
                    {visibleGalleryImages.map((imageUrl, index) => (
                      <img
                        key={`${imageUrl}-${index}`}
                        src={imageUrl}
                        alt={`${roomTypeLabel} photo ${index + 1}`}
                        className="room-gallery-thumb"
                        loading="lazy"
                      />
                    ))}
                  </div>
                </div>
              ) : null}

              <div className="glass-card p-4 mb-4">
                <div className="d-flex flex-column flex-md-row justify-content-between gap-3">
                  <div>
                    <h2 className="h4 mb-2">{roomTypeLabel}</h2>
                    <p className="text-secondary mb-2">
                      Sleeps up to {room.capacity} guest{room.capacity > 1 ? "s" : ""}.
                    </p>
                    {room.amenities ? <p className="text-secondary mb-0">{room.amenities}</p> : null}
                  </div>
                  <div className="text-md-end">
                    <div className="h3 fw-bold mb-1">{formatINR(room.pricePerNight) ?? "-"}</div>
                    <span className="text-secondary">per guest / night</span>
                    <div className="mt-2">
                      <span className="search-badge">Room #{room.id}</span>
                    </div>
                  </div>
                </div>
              </div>

              <div className="glass-card p-4">
                <h3 className="h5 mb-3">About the hotel</h3>
                {hotel.description ? (
                  <p className="text-secondary mb-3">{hotel.description}</p>
                ) : (
                  <p className="text-secondary mb-3">
                    Explore the property and enjoy curated hospitality from our team.
                  </p>
                )}
                <div className="d-flex flex-wrap gap-2">
                  {Array.isArray(hotel.categories) && hotel.categories.length > 0
                    ? hotel.categories.map((category) => (
                        <span key={category} className="tag-pill">
                          {String(category).replaceAll("_", " ")}
                        </span>
                      ))
                    : null}
                </div>
              </div>
            </div>

            <div className="col-lg-4">
              <div className="glass-card p-4 room-booking-panel">
                <h3 className="h5 mb-3">Book this room</h3>
                <div className="room-booking-meta">
                  <div>
                    <p className="mb-1 fw-semibold">Price per guest / night</p>
                    <p className="h4 fw-bold mb-0">{formatINR(room.pricePerNight) ?? "-"}</p>
                  </div>
                  <div>
                    <p className="mb-1 fw-semibold">Room type</p>
                    <p className="mb-0 text-secondary">{roomTypeLabel}</p>
                  </div>
                </div>

                <form onSubmit={handleBookingSubmit} className="mt-4">
                  <div className="mb-3">
                    <label className="form-label">Check-in</label>
                    <input
                      type="date"
                      className="custom-input"
                      value={formState.checkIn}
                      onChange={(event) =>
                        setFormState((prev) => ({ ...prev, checkIn: event.target.value }))
                      }
                      required
                    />
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Check-out</label>
                    <input
                      type="date"
                      className="custom-input"
                      value={formState.checkOut}
                      min={formState.checkIn || undefined}
                      onChange={(event) =>
                        setFormState((prev) => ({ ...prev, checkOut: event.target.value }))
                      }
                      required
                    />
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Guests</label>
                    <input
                      type="number"
                      className="custom-input"
                      min="1"
                      max={room.capacity}
                      value={formState.guests}
                      onChange={(event) =>
                        setFormState((prev) => ({ ...prev, guests: event.target.value }))
                      }
                      required
                    />
                  </div>

                  <div className="glass-card p-3 room-booking-summary">
                    <div className="d-flex justify-content-between">
                      <span>Nights</span>
                      <span>{nights || "-"}</span>
                    </div>
                    <div className="d-flex justify-content-between">
                      <span>Guests</span>
                      <span>{formState.guests || "-"}</span>
                    </div>
                    <div className="d-flex justify-content-between fw-semibold mt-2">
                      <span>Estimated total</span>
                      <span>
                        {totalEstimate !== null && nights > 0
                          ? formatINR(totalEstimate, { maximumFractionDigits: 2 })
                          : "-"}
                      </span>
                    </div>
                  </div>

                  {!isAuthenticated ? (
                    <div className="alert alert-warning mt-3 mb-0">
                      Please <Link to="/login">log in</Link> to complete your booking.
                    </div>
                  ) : null}

                  {bookingError ? <div className="alert alert-danger mt-3">{bookingError}</div> : null}
                  {bookingSuccess ? (
                    <div className="alert alert-success mt-3">{bookingSuccess}</div>
                  ) : null}

                  <button
                    type="submit"
                    className="btn hero-search-btn mt-3"
                    disabled={bookingLoading || !isAuthenticated}
                  >
                    {bookingLoading ? "Booking..." : "Confirm Booking"}
                  </button>
                </form>

                {bookingDetails ? (
                  <div className="room-booking-confirmation mt-4">
                    <h4 className="h6 mb-2">Booking summary</h4>
                    <p className="mb-1">
                      <strong>Booking ID:</strong> {bookingDetails.id}
                    </p>
                    <p className="mb-1">
                      <strong>Status:</strong> {bookingDetails.status}
                    </p>
                    <p className="mb-0">
                      <strong>Total:</strong>{" "}
                      {formatINR(bookingDetails.totalAmount, { maximumFractionDigits: 2 }) ?? "-"}
                    </p>
                  </div>
                ) : null}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default RoomDetailsPage;
