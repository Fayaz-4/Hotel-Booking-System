import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { getLandingCategories } from "../api/hotelsApi";
import { sampleCategories } from "../data/sampleCategories";
import HotelCard from "./HotelCard";
import "./DestinationCategories.css";

const DEFAULT_CATEGORY_KEY = "POPULAR";

const ExploreByCategory = () => {
  const navigate = useNavigate();
  const [sections, setSections] = useState([]);
  const [activeCategoryKey, setActiveCategoryKey] = useState(DEFAULT_CATEGORY_KEY);
  const [usingFallback, setUsingFallback] = useState(false);

  useEffect(() => {
    let isMounted = true;

    const fetchLandingSections = async () => {
      try {
        const response = await getLandingCategories();
        const normalized = Array.isArray(response) ? response : [];
        if (!isMounted) return;
        const next = normalized.length > 0 ? normalized : sampleCategories;
        setSections(next);
        setActiveCategoryKey(next[0]?.categoryKey || DEFAULT_CATEGORY_KEY);
        setUsingFallback(normalized.length === 0);
      } catch (error) {
        if (!isMounted) return;
        console.error("Error fetching landing categories", error);
        setSections(sampleCategories);
        setActiveCategoryKey(sampleCategories[0]?.categoryKey || DEFAULT_CATEGORY_KEY);
        setUsingFallback(true);
      }
    };

    fetchLandingSections();

    return () => {
      isMounted = false;
    };
  }, []);

  const activeSection = useMemo(
    () => sections.find((section) => section.categoryKey === activeCategoryKey) || sections[0],
    [sections, activeCategoryKey],
  );

  const activeHotels = activeSection?.hotels ?? [];

  return (
    <section className="content-section" id="explore-category">
      <div className="container">
        <div className="section-heading d-flex flex-column flex-lg-row justify-content-between gap-3 align-items-lg-end">
          <div>
            <span className="eyebrow">Top stays</span>
            <h2 className="section-title">Explore by Category</h2>
            {activeSection?.description ? <p className="section-copy mb-0">{activeSection.description}</p> : null}
          </div>
          {activeCategoryKey ? (
            <button
              type="button"
              className="btn glass-button"
              onClick={() => navigate(`/hotels?category=${encodeURIComponent(activeCategoryKey)}`)}
            >
              View all
            </button>
          ) : null}
        </div>

        {usingFallback ? (
          <p className="text-secondary small mb-3">Showing sample categories while live data loads.</p>
        ) : null}

        <div className="category-pills-container">
          <div className="category-pills">
            {sections.map((section) => (
              <button
                key={section.categoryKey}
                type="button"
                className={`category-pill glass-button ${activeCategoryKey === section.categoryKey ? "active" : ""}`}
                onClick={() => setActiveCategoryKey(section.categoryKey)}
              >
                {section.label}
              </button>
            ))}
          </div>
        </div>

        {activeHotels.length > 0 ? (
          <div className="row g-4 mt-1">
            {activeHotels.map((hotel) => (
              <div className="col-12 col-md-6 col-lg-6 col-xl-4" key={hotel.id}>
                <HotelCard hotel={hotel} imageUrl={hotel.imageUrl} />
              </div>
            ))}
          </div>
        ) : (
          <div className="glass-card p-4 text-center text-secondary">No hotels are assigned to this category yet.</div>
        )}
      </div>
    </section>
  );
};

export default ExploreByCategory;
