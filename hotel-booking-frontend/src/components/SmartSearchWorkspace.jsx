import { useEffect, useMemo, useRef, useState } from "react";
import { aiSearch } from "../api/aiApi";
import HotelCard from "./HotelCard";

const hotelCardImages = [
  "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1200&q=80",
  "https://images.unsplash.com/photo-1522798514-97ceb8c4f1c8?auto=format&fit=crop&w=1200&q=80",
  "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=1200&q=80",
];

function SmartSearchWorkspace({ embedded = false, autoFocus = false }) {
  const [query, setQuery] = useState("");
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [hasSearched, setHasSearched] = useState(false);
  const inputRef = useRef(null);

  const panelClassName = useMemo(
    () =>
      `glass-card p-4 smart-search-workspace ${embedded ? "smart-search-workspace-embedded" : ""}`.trim(),
    [embedded],
  );

  const resultsTitle = useMemo(() => {
    if (!hasSearched) return "Related hotels";
    if (loading) return "Searching...";
    return results.length > 0
      ? `Found ${results.length} hotel${results.length === 1 ? "" : "s"}`
      : "No results";
  }, [hasSearched, loading, results.length]);

  useEffect(() => {
    if (autoFocus) {
      inputRef.current?.focus();
    }
  }, [autoFocus]);

  async function handleSubmit(event) {
    event.preventDefault();
    const trimmed = query.trim();

    if (!trimmed) {
      setError('Type what you want (example: "Goa family room for 4 under \u20B912000 check-in 2026-04-10 check-out 2026-04-12").');
      inputRef.current?.focus();
      return;
    }

    setHasSearched(true);
    setLoading(true);
    setError("");

    try {
      const response = await aiSearch({ query: trimmed });
      setResults(Array.isArray(response) ? response : []);
    } catch (err) {
      setResults([]);
      setError(err?.message || "Smart search is unavailable right now. Make sure the backend is running.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className={panelClassName}>
      <form onSubmit={handleSubmit}>
        <label htmlFor="smart-search-query" className="form-label">
          Smart Search
        </label>
        <textarea
          ref={inputRef}
          id="smart-search-query"
          className="form-control custom-input custom-textarea"
          rows="4"
          placeholder="Example: Goa family room for 4 under \u20B912000 check-in 2026-04-10 check-out 2026-04-12"
          value={query}
          onChange={(event) => setQuery(event.target.value)}
        />

        <div className="d-grid d-sm-flex gap-2 pt-3">
          <button type="submit" className="btn hero-primary-btn assistant-action-btn" disabled={loading}>
            {loading ? "Searching..." : "Search"}
          </button>
          <button
            type="button"
            className="btn glass-button assistant-action-btn"
            onClick={() => {
              setQuery("");
              setResults([]);
              setError("");
              setHasSearched(false);
              inputRef.current?.focus();
            }}
            disabled={loading}
          >
            Clear
          </button>
        </div>
      </form>

      {error ? <div className="alert alert-danger mt-3 mb-0">{error}</div> : null}

      <div className="d-flex align-items-center justify-content-between gap-3 mt-4">
        <h3 className="h6 mb-0">{resultsTitle}</h3>
        {hasSearched && !loading ? (
          <button type="button" className="btn glass-button btn-sm" onClick={() => setHasSearched(false)}>
            Hide
          </button>
        ) : null}
      </div>

      {loading ? (
        <div className="mt-3">Searching your backend for the best matches...</div>
      ) : hasSearched && results.length > 0 ? (
        <div className="row g-4 mt-1">
          {results.map((hotel, index) => (
            <div className="col-12 col-md-6" key={hotel.id ?? `${hotel.name}-${index}`}>
              <HotelCard hotel={hotel} imageUrl={hotelCardImages[index % hotelCardImages.length]} />
            </div>
          ))}
        </div>
      ) : hasSearched ? (
        <div className="mt-3">No hotels matched that query. Try changing city, budget, or dates.</div>
      ) : (
        <div className="mt-3">
          Type a request and press Search. Example: <strong>"Goa family room for 4 under \u20B912000 check-in 2026-04-10 check-out 2026-04-12"</strong>.
        </div>
      )}
    </section>
  );
}

export default SmartSearchWorkspace;
