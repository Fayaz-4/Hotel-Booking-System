import HotelList from "./HotelList";

function FeaturedHotels({ hotels, hotelSearchState }) {
  const hasHotels = hotels.length > 0;
  const showEmptyState =
    hotelSearchState.hasSearched &&
    !hotelSearchState.loading &&
    !hotelSearchState.error &&
    !hasHotels;

  return (
    <section id="hotels" className="content-section">
      <div className="container">
        <div className="section-heading d-flex flex-column flex-lg-row justify-content-between gap-3 align-items-lg-end">
          <div>
            <h2 className="section-title">
              {hotelSearchState.hasSearched ? "Hotels that match your search" : "Destinations guests keep coming back to"}
            </h2>
          </div>
        </div>

        {showEmptyState ? (
          <div className="glass-card hotel-empty-state p-4 mt-4">
            No hotels were found for <strong>{hotelSearchState.city}</strong>.
          </div>
        ) : null}

        <HotelList hotels={hotels} />
      </div>
    </section>
  );
}

export default FeaturedHotels;
