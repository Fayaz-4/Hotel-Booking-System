import { useEffect, useMemo, useState } from "react";
import {
  addHotelToCategory,
  listHotelCategories,
  listSuperHotels,
  removeHotelFromCategory,
} from "../api/superAdminApi";
import { broadcastHotelsChanged } from "../utils/hotelEvents";
import "../components/DestinationCategories.css";

function SuperHotelCategoriesPage() {
  const [categories, setCategories] = useState([]);
  const [activeCategoryKey, setActiveCategoryKey] = useState("");
  const [hotels, setHotels] = useState([]);
  const [includeInactive, setIncludeInactive] = useState(false);
  const [query, setQuery] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [busyHotelId, setBusyHotelId] = useState(null);

  async function refresh() {
    try {
      setLoading(true);
      setError("");
      const [categoryData, hotelData] = await Promise.all([
        listHotelCategories(),
        listSuperHotels({ includeInactive }),
      ]);
      const normalizedCategories = Array.isArray(categoryData) ? categoryData : [];
      const normalizedHotels = Array.isArray(hotelData) ? hotelData : [];
      setCategories(normalizedCategories);
      setHotels(normalizedHotels);
      setActiveCategoryKey((prev) => prev || normalizedCategories[0]?.categoryKey || "");
    } catch (err) {
      setError(err?.message || "Unable to load categories.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    refresh();
  }, [includeInactive]);

  const filteredHotels = useMemo(() => {
    const needle = query.trim().toLowerCase();
    const normalized = Array.isArray(hotels) ? hotels : [];
    const filtered = needle
      ? normalized.filter((hotel) => {
          const name = String(hotel?.name ?? "").toLowerCase();
          const city = String(hotel?.city ?? "").toLowerCase();
          const id = String(hotel?.id ?? "").toLowerCase();
          return name.includes(needle) || city.includes(needle) || id.includes(needle);
        })
      : normalized;

    return filtered.slice().sort((a, b) => String(a?.name ?? "").localeCompare(String(b?.name ?? "")));
  }, [hotels, query]);

  function isHotelInActiveCategory(hotel) {
    if (!activeCategoryKey) return false;
    const hotelCategories = hotel?.categories;
    return Array.isArray(hotelCategories) && hotelCategories.includes(activeCategoryKey);
  }

  async function toggleHotel(hotel) {
    if (!activeCategoryKey || !hotel?.id) return;
    const currentlyIn = isHotelInActiveCategory(hotel);
    try {
      setBusyHotelId(hotel.id);
      setError("");
      const updated = currentlyIn
        ? await removeHotelFromCategory(activeCategoryKey, hotel.id)
        : await addHotelToCategory(activeCategoryKey, hotel.id);

      broadcastHotelsChanged();

      setHotels((prev) =>
        prev.map((item) => (item?.id === hotel.id ? { ...item, categories: updated?.categories ?? item.categories } : item)),
      );
    } catch (err) {
      setError(err?.message || "Unable to update the hotel category.");
    } finally {
      setBusyHotelId(null);
    }
  }

  return (
    <div className="super-categories-page">
      <div className="d-flex flex-column flex-lg-row justify-content-between align-items-lg-end gap-3 mb-4 super-categories-header">
        <div>
          <h1 className="h3 mb-1">Hotel categories</h1>
          <p className="text-secondary mb-0">Choose a category and assign hotels to control what users see on the home page.</p>
        </div>
        <div className="d-flex gap-3 align-items-center flex-wrap super-categories-controls">
          <div className="form-check super-categories-filter">
            <input
              id="include-inactive"
              type="checkbox"
              className="form-check-input"
              checked={includeInactive}
              onChange={(e) => setIncludeInactive(e.target.checked)}
            />
            <label className="form-check-label" htmlFor="include-inactive">
              Include inactive hotels
            </label>
          </div>
          <input
            className="form-control super-categories-search"
            placeholder="Search hotels..."
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
        </div>
      </div>

      {error ? <div className="alert alert-danger">{error}</div> : null}

      <div className="glass-card p-4 super-categories-card">
        <div className="mb-3">
          <div className="category-pills-container mb-0">
            <div className="category-pills super-categories-pills">
              {categories.map((category) => (
                <button
                  key={category.categoryKey}
                  type="button"
                  className={`category-pill glass-button ${
                    activeCategoryKey === category.categoryKey ? "active" : ""
                  }`}
                  onClick={() => setActiveCategoryKey(category.categoryKey)}
                >
                  {category.label}
                </button>
              ))}
            </div>
          </div>
        </div>

        {loading ? <p className="text-center mb-0">Loading...</p> : null}

        {!loading && categories.length === 0 ? (
          <p className="text-center mb-0 text-secondary">No categories found.</p>
        ) : null}

        {!loading && categories.length > 0 ? (
          <div className="table-responsive super-categories-table-wrap">
            <table className="table align-middle super-categories-table">
              <thead>
                <tr>
                  <th style={{ width: 90 }}>In</th>
                  <th>Hotel</th>
                  <th>City</th>
                  <th style={{ width: 120 }}>Active</th>
                  <th>Current categories</th>
                </tr>
              </thead>
              <tbody>
                {filteredHotels.map((hotel) => {
                  const checked = isHotelInActiveCategory(hotel);
                  return (
                    <tr key={hotel.id}>
                      <td>
                        <input
                          type="checkbox"
                          className="form-check-input super-categories-checkbox"
                          checked={checked}
                          disabled={busyHotelId === hotel.id}
                          onChange={() => toggleHotel(hotel)}
                          aria-label={`Toggle ${hotel?.name ?? "hotel"} in ${activeCategoryKey}`}
                        />
                      </td>
                      <td>
                        <div className="fw-semibold super-categories-hotel-name">{hotel.name}</div>
                        <div className="text-secondary small">#{hotel.id}</div>
                      </td>
                      <td>{hotel.city}</td>
                      <td>{hotel.isActive ? "Yes" : "No"}</td>
                      <td className="text-secondary small super-categories-listing">{(hotel.categories || []).join(", ") || "-"}</td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        ) : null}
      </div>
    </div>
  );
}

export default SuperHotelCategoriesPage;
