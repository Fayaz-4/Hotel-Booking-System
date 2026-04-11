import HotelCard from "./HotelCard";

function HotelList({ hotels, columnClassName = "col-md-6 col-xl-4" }) {
  if (!Array.isArray(hotels) || hotels.length === 0) {
    return null;
  }

  return (
    <div className="row g-4 mt-1">
      {hotels.map((hotel, index) => {
        const imageUrl = hotel.imageUrl || "";
        return (
          <div className={columnClassName} key={hotel.id ?? `${hotel.name}-${index}`}>
            <HotelCard hotel={hotel} imageUrl={imageUrl} />
          </div>
        );
      })}
    </div>
  );
}

export default HotelList;
