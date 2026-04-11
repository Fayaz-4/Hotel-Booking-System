import { useState } from "react";
import { aiSearch } from "../api/aiApi";
import HotelCard from "./HotelCard";

const hotelCardImages = [
    "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1200&q=80",
    "https://images.unsplash.com/photo-1522798514-97ceb8c4f1c8?auto=format&fit=crop&w=1200&q=80",
    "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=1200&q=80",
];

function AiSearch() {
  const [prompt, setPrompt] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [results, setResults] = useState([]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!prompt) return;
    setLoading(true);
    setError("");
    setResults([]);
    try {
      const data = await aiSearch({ query: prompt });
      setResults(Array.isArray(data) ? data : []);
    } catch (err) {
      setError("AI search failed. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const clearSearch = () => {
    setPrompt("");
    setResults([]);
    setError("");
  }

  return (
    <section id="ai-search" className="content-section">
      <div className="container">
        <div className="glass-panel search-card p-4">
          <div className="d-flex align-items-center justify-content-between mb-4">
            <div>
              <p className="small text-uppercase mb-1 search-label">AI hotel search</p>
              <h2 className="h4 mb-0">Describe the stay you want</h2>
            </div>
            <span className="search-badge">
              <i className="bi bi-stars"></i> New
            </span>
          </div>
          <form onSubmit={handleSubmit}>
            <div className="mb-3">
              <textarea
                className="form-control custom-input custom-textarea"
                rows="3"
                placeholder="Find me a quiet beach hotel with a deluxe room for 2 guests near the city center."
                value={prompt}
                onChange={(e) => setPrompt(e.target.value)}
              />
            </div>
            <div className="d-grid pt-2">
              <button type="submit" className="btn hero-primary-btn w-100 py-3" disabled={loading}>
                {loading ? "Thinking..." : <>Ask AI <i className="bi bi-magic"></i></>}
              </button>
            </div>
          </form>
        </div>

        {error && <div className="alert alert-danger mt-4">{error}</div>}
        
        {loading && <p className="text-center mt-4">AI is searching for the best hotels for you...</p>}

        {results.length > 0 && (
            <div className="mt-5">
                <div className="d-flex justify-content-between align-items-center mb-4">
                    <h3 className="h4">AI Search Results</h3>
                    <button className="btn btn-sm btn-outline-secondary" onClick={clearSearch}>Clear Results</button>
                </div>
                <div className="row g-4">
                    {results.map((hotel, index) => (
                        <div className="col-md-6 col-xl-4" key={hotel.id}>
                            <HotelCard hotel={hotel} imageUrl={hotelCardImages[index % hotelCardImages.length]} />
                        </div>
                    ))}
                </div>
          </div>
        )}
      </div>
    </section>
  );
}

export default AiSearch;
