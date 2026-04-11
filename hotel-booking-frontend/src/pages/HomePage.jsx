import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import FeaturedHotels from "../components/FeaturedHotels";
import HeroSection from "../components/HeroSection";
import ExploreByCategory from "../components/ExploreByCategory";
import { searchHotels } from "../api/hotelsApi";
import { useAuth } from "../auth/AuthContext";

function HomePage() {
  const { isAuthenticated } = useAuth();
  const navigate = useNavigate();
  const [hotelResults, setHotelResults] = useState([]);
  const [hotelSearchState, setHotelSearchState] = useState({
    hasSearched: false,
    loading: false,
    error: "",
    city: "",
  });

  useEffect(() => {
    if (!isAuthenticated) return;

    const raw = sessionStorage.getItem("pending_hotel_search");
    if (!raw) return;

    sessionStorage.removeItem("pending_hotel_search");

    try {
      const parsed = JSON.parse(raw);
      if (parsed && typeof parsed === "object") {
        handleHotelSearch(parsed);
      }
    } catch {
      // ignore
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isAuthenticated]);

  async function handleHotelSearch({ city, checkIn, checkOut }) {
    const trimmedCity = city.trim();

    if (!trimmedCity) {
      setHotelSearchState({
        hasSearched: true,
        loading: false,
        error: "Enter a city to search for hotels.",
        city: "",
      });
      setHotelResults([]);
      return;
    }

    if (!isAuthenticated) {
      sessionStorage.setItem(
        "pending_hotel_search",
        JSON.stringify({ city: trimmedCity, checkIn: checkIn || "", checkOut: checkOut || "" }),
      );
      navigate(`/login?redirect=${encodeURIComponent("/")}`, { replace: true });
      return;
    }

    if (checkIn && checkOut && checkOut <= checkIn) {
      setHotelSearchState({
        hasSearched: true,
        loading: false,
        error: "Check-out date must be after check-in date.",
        city: trimmedCity,
      });
      setHotelResults([]);
      return;
    }

    setHotelSearchState({ hasSearched: true, loading: true, error: "", city: trimmedCity });

    try {
      const params = { city: trimmedCity };
      if (checkIn) params.checkIn = checkIn;
      if (checkOut) params.checkOut = checkOut;

      const results = await searchHotels(params);
      setHotelResults(Array.isArray(results) ? results : []);
      setHotelSearchState((s) => ({ ...s, loading: false, error: "" }));

      // Let results render, then scroll to the hotels section.
      setTimeout(() => {
        document.getElementById("hotels")?.scrollIntoView({ behavior: "smooth", block: "start" });
      }, 0);
    } catch (error) {
      setHotelResults([]);
      setHotelSearchState((s) => ({
        ...s,
        loading: false,
        error: "Hotel search is unavailable right now. Make sure the backend is running.",
      }));
    }
  }

  return (
    <>
      <HeroSection onSearchHotels={handleHotelSearch} hotelSearchState={hotelSearchState} />
      <FeaturedHotels hotels={hotelResults} hotelSearchState={hotelSearchState} />
      <ExploreByCategory />
    </>
  );
}

export default HomePage;
