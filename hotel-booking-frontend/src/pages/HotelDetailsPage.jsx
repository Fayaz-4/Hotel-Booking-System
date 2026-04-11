import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { getHotelDetails } from "../api/hotelsApi";
import { useAuth } from "../auth/AuthContext";
import { formatINR } from "../utils/formatCurrency";
import { subscribeHotelsChanged } from "../utils/hotelEvents";

function RoomCard({ room, hotelId }) {
  const roomImageUrl = Array.isArray(room.imageUrls) ? room.imageUrls[0] : null;
  return (
    <div className="glass-card p-3 p-md-4 mb-3">
      {roomImageUrl ? (
        <div className="mb-3">
          <img
            src={roomImageUrl}
            alt={`${String(room.roomType).replaceAll("_", " ")} room`}
            className="w-100 rounded-4"
            style={{ maxHeight: "220px", objectFit: "cover" }}
            loading="lazy"
          />
        </div>
      ) : null}
      <div className="d-flex flex-column flex-md-row justify-content-between gap-3">
        <div>
          <h3 className="h5 mb-1">{String(room.roomType).replaceAll("_", " ")}</h3>
          <p className="text-secondary mb-2">
            Capacity for {room.capacity} guest{room.capacity > 1 ? "s" : ""}.
          </p>
          {room.amenities ? <p className="text-secondary mb-0">{room.amenities}</p> : null}
        </div>
        <div className="d-flex flex-column align-items-md-end justify-content-center">
          <div className="mb-2">
            <span className="h4 fw-bold">{formatINR(room.pricePerNight) ?? "-"}</span>
            <span className="text-secondary">/guest/night</span>
          </div>
          <span className="search-badge">Room #{room.id}</span>
          <Link
            to={`/hotels/${hotelId}/rooms/${room.id}`}
            className="btn hero-search-btn mt-3"
          >
            View room
          </Link>
        </div>
      </div>
    </div>
  );
}

function HotelDetailsPage() {
  const { hotelId } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const [hotel, setHotel] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [refreshTick, setRefreshTick] = useState(0);

  useEffect(() => {
    return subscribeHotelsChanged(() => setRefreshTick((v) => v + 1));
  }, []);

  useEffect(() => {
    async function fetchData() {
      try {
        setLoading(true);
        const data = await getHotelDetails(hotelId);
        setHotel(data);
      } catch (err) {
        const message = err?.message || "";
        if (message.toLowerCase().includes("hotel not found")) {
          navigate("/hotels", { replace: true });
          return;
        }
        setError("Could not retrieve hotel details. Please try again later.");
      } finally {
        setLoading(false);
      }
    }

    fetchData();
  }, [hotelId, navigate, refreshTick]);

  if (loading) {
    return <p className="container text-center mt-5">Loading hotel details...</p>;
  }

  if (error) {
    return <div className="container alert alert-danger mt-5">{error}</div>;
  }

  if (!hotel) {
    return null;
  }

  const bannerImage = hotel.imageUrl || "";

  return (
    <div>
      <div
        className="p-5 text-center bg-image"
        style={{
          ...(bannerImage
            ? { backgroundImage: `url(${bannerImage})` }
            : { background: "linear-gradient(135deg, #0f161e 0%, #1b2a38 45%, #0f161e 100%)" }),
          height: "400px",
          backgroundSize: "cover",
          backgroundPosition: "center",
        }}
      >
        <div className="mask" style={{ backgroundColor: "rgba(0, 0, 0, 0.6)" }}>
          <div className="d-flex justify-content-center align-items-center h-100">
            <div className="text-white">
              <h1 className="display-4">{hotel.name}</h1>
              <p className="lead">{hotel.city}</p>
            </div>
          </div>
        </div>
      </div>

      <div className="container content-section">
        <div className="row g-5">
          <div className="col-lg-8">
            <h2 className="section-title">Available Rooms</h2>
            {!isAuthenticated ? (
              <div className="glass-card p-4 mt-3">
                <div className="d-flex align-items-start gap-3">
                  <div className="detail-info-icon" aria-hidden="true">
                    <i className="bi bi-lock" />
                  </div>
                  <div className="flex-grow-1">
                    <p className="fw-semibold mb-1">Log in to view rooms</p>
                    <p className="text-secondary mb-3">
                      Room availability, pricing, and booking are available only for logged-in users.
                    </p>
                    <Link to="/login" className="btn hero-primary-btn">
                      Login to Continue
                    </Link>
                  </div>
                </div>
              </div>
            ) : hotel.rooms && hotel.rooms.length > 0 ? (
              hotel.rooms.map((room) => <RoomCard key={room.id} room={room} hotelId={hotelId} />)
            ) : (
              <p>No rooms are available for this hotel at the moment.</p>
            )}
          </div>

          <div className="col-lg-4">
            <div className="glass-card p-4">
              <h3 className="h5">Hotel Information</h3>
              <hr />
              {hotel.description ? <p className="text-secondary">{hotel.description}</p> : null}
              <p>
                <strong>Rating:</strong> {hotel.rating ?? "New"}
                <i className="bi bi-star-fill ms-2 text-warning"></i>
              </p>
              <p>
                <strong>Address:</strong> {hotel.address}
              </p>
              <p>
                <strong>City:</strong> {hotel.city}
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
export default HotelDetailsPage;
