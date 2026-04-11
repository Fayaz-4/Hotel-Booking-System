import { Link } from "react-router-dom";
import { formatINR } from "../utils/formatCurrency";

function formatPrice(rooms, basePrice) {
  if (!Array.isArray(rooms) || rooms.length === 0) {
    const fallback = Number(basePrice);
    return Number.isFinite(fallback) ? fallback : null;
  }

  const numericPrices = rooms
    .map((room) => Number(room.pricePerNight))
    .filter((price) => Number.isFinite(price));

  if (numericPrices.length === 0) {
    return null;
  }

  return Math.min(...numericPrices);
}

function HotelCard({ hotel, imageUrl }) {
  const roomSummaries = hotel.rooms ?? hotel.roomSummaries ?? [];
  const basePricePerNight = formatPrice(roomSummaries, hotel.basePrice ?? hotel.basePricePerNight);
  const firstRoom = roomSummaries[0];
  const resolvedImageUrl = imageUrl || hotel.imageUrl || "";
  const formattedBasePricePerNight = basePricePerNight !== null ? formatINR(basePricePerNight) : null;
  const imageStyle = resolvedImageUrl
    ? { backgroundImage: `url('${resolvedImageUrl}')` }
    : { background: "linear-gradient(135deg, rgba(255, 138, 122, 0.25), rgba(111, 211, 255, 0.22))" };

  return (
    <article className="glass-card hotel-card h-100">
      <div className="hotel-card-image-wrapper">
        <div className="hotel-card-image" style={imageStyle}></div>
      </div>
      <div className="p-4 d-flex flex-column">
        <div className="d-flex justify-content-between align-items-start gap-3">
          <div>
            <h3 className="h4 mb-1">{hotel.name}</h3>
            <p className="text-secondary mb-0">{hotel.city}</p>
          </div>
          <span className="rating-pill">
            <i className="bi bi-star-fill" /> {hotel.rating ?? "New"}
          </span>
        </div>
        <p className="mt-3 mb-4 text-secondary flex-grow-1">
          {hotel.address || "Address details are available for this hotel."}
        </p>
        {firstRoom ? (
          <p className="hotel-card-meta text-secondary mb-3">
            {String(firstRoom.roomType || firstRoom.type).replaceAll("_", " ")} for up to{" "}
            {firstRoom.capacity} guest{firstRoom.capacity > 1 ? "s" : ""}
          </p>
        ) : null}
        <div className="d-flex justify-content-between align-items-center">
          <div>
            {formattedBasePricePerNight ? (
              <>
                <span className="font-weight-bold">From {formattedBasePricePerNight}</span>
                <span className="text-secondary"> / guest / night</span>
              </>
            ) : (
              <span className="text-secondary">Price available on request</span>
            )}
          </div>
          <Link to={`/hotels/${hotel.id}`} className="stretched-link text-decoration-none">
            <span className="hotel-link">
              View Details <i className="bi bi-arrow-up-right" />
            </span>
          </Link>
        </div>
      </div>
    </article>
  );
}
export default HotelCard;
