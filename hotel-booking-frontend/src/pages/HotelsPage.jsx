import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import HotelList from "../components/HotelList";
import { getAllHotels, getHotelsByCategory, searchHotels } from "../api/hotelsApi";
import { subscribeHotelsChanged } from "../utils/hotelEvents";

function HotelsPage() {
  const [searchParams] = useSearchParams();
  const [hotels, setHotels] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [hasSearched, setHasSearched] = useState(false);
  const [refreshTick, setRefreshTick] = useState(0);

  useEffect(() => {
    return subscribeHotelsChanged(() => setRefreshTick((v) => v + 1));
  }, []);

  useEffect(() => {
    const city = searchParams.get("city") || "";
    const category = searchParams.get("category") || "";
    const searchForm = {
      city,
      checkIn: searchParams.get("checkIn") || "",
      checkOut: searchParams.get("checkOut") || "",
      guests: searchParams.get("guests") || "",
      minPrice: searchParams.get("minPrice") || "",
      maxPrice: searchParams.get("maxPrice") || "",
      roomType: searchParams.get("roomType") || "",
    };

    const isCitySearch = Boolean(searchForm.city.trim());
    const trimmedCategory = category.trim();
    const isCategorySearch = Boolean(trimmedCategory);

    async function fetchHotels() {
      try {
        setLoading(true);
        setError("");
        setHasSearched(true);
        const data = isCategorySearch
          ? await getHotelsByCategory({ category: trimmedCategory, city: searchForm.city.trim() || undefined })
          : isCitySearch
            ? await searchHotels(searchForm)
            : await getAllHotels();
        const normalized = Array.isArray(data) ? data : [];
        setHotels(normalized);
      } catch (err) {
        setError("Hotel data is unavailable right now. Please try again later.");
        setHotels([]);
      } finally {
        setLoading(false);
      }
    }

    fetchHotels();
  }, [searchParams, refreshTick]);

  const city = (searchParams.get("city") || "").trim();
  const isCitySearch = Boolean(city);
  const category = (searchParams.get("category") || "").trim();
  const isCategorySearch = Boolean(category);
  const heading = isCategorySearch && isCitySearch ? `${category.replaceAll("_", " ")} hotels in ${city}` : isCategorySearch ? `${category.replaceAll("_", " ")} hotels` : isCitySearch ? `Hotels in ${city}` : "Explore All Hotels";

  return (
    <div className="content-section">
      <div className="container">
        <div className="section-heading">
          <h1 className="section-title">{heading}</h1>
          <p className="section-copy">
            {isCategorySearch
              ? "Browse hotels curated under this category."
              : isCitySearch
                ? "Browse hotels available for your selected city and filters."
                : "Browse all hotels available right now."}
          </p>
        </div>

        {loading && <p className="text-center">Loading hotels...</p>}
        {error && <div className="alert alert-danger">{error}</div>}

        {!loading && !error && hotels.length > 0 ? <HotelList hotels={hotels} /> : null}

        {!loading && !error && hasSearched && hotels.length === 0 ? (
          <div className="glass-card hotel-empty-state text-center p-4">
            {isCitySearch ? "No hotels matched your filters." : "No hotels are available right now."}
          </div>
        ) : null}
      </div>
    </div>
  );
}
export default HotelsPage;



