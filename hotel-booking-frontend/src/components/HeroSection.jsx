import { useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import bannerImage1 from "../images/bannerimage1.jpg";
import bannerImage2 from "../images/bannerimage2.jpg";
import bannerImage3 from "../images/bannerimage3.jpg";

const bannerImages = [bannerImage1, bannerImage2, bannerImage3];
const slidingImages = [...bannerImages, bannerImage1];

function HeroSection({ onSearchHotels, hotelSearchState }) {
  const { isAuthenticated } = useAuth();
  const [searchForm, setSearchForm] = useState({
    city: "",
    checkIn: "",
    checkOut: "",
  });

              

  function handleChange(event) {
    const { name, value } = event.target;
    setSearchForm((current) => ({
      ...current,
      [name]: value,
    }));
  }

  function handleSubmit(event) {
    event.preventDefault();
    onSearchHotels(searchForm);
  }

  return (
    <section id="home" className="hero-section">
      <div className="hero-panel">
        <div className="hero-background-slider" aria-hidden="true">
          <div className="hero-slider-track">
            {slidingImages.map((image, index) => (
              <div
                key={`${image}-${index}`}
                className="hero-slide"
                style={{ backgroundImage: `url(${image})` }}
              />
            ))}
          </div>
        </div>
        <div className="hero-surface" aria-hidden="true" />
        <div className="container">
          <div className="row align-items-center g-4 g-xl-5">
            <div className="col-lg-7">
              <div className="hero-copy-panel">
                <span className="eyebrow">Luxury stays. Effortless booking.</span>
                <h1 className="display-3 fw-semibold hero-title">
                  Find your next unforgettable stay in minutes.
                </h1>
                <p className="hero-copy">
                  Browse handpicked resorts, city escapes, and boutique hotels with a
                  modern booking experience designed for comfort, clarity, and trust.
                </p>
                <div className="d-flex flex-wrap gap-3 pt-2">
                  <Link to="/hotels" className="btn btn-lg hero-cutline-btn hero-cta-btn">
                    <span className="hero-cutline-text">Explore Hotels</span>
                  </Link>
                  <Link
                    to={isAuthenticated ? "/bookings" : "/login"}
                    className="btn btn-lg hero-cutline-btn hero-cta-btn"
                  >
                    <span className="hero-cutline-text">View Bookings</span>
                  </Link>
                </div>
              </div>
            </div>
            <div className="col-lg-5">
              <div className="search-card hero-search-card">
                <div className="mb-4">
                  <h2 className="h4 mb-2">Search hotels by city and dates</h2>
                </div>
                <form onSubmit={handleSubmit}>
                  <div className="mb-3">
                    <label htmlFor="city" className="form-label">City</label>
                    <div className="hero-codepen-field">
                      <input
                        type="text"
                        className="form-control custom-input hero-codepen-input"
                        id="city"
                        name="city"
                        value={searchForm.city}
                        onChange={handleChange}
                        placeholder="Enter city name"
                      />
                    </div>
                  </div>
                  <div className="row">
                    <div className="col-md-6 mb-3">
                      <label htmlFor="checkIn" className="form-label">Check-in date</label>
                      <div className="hero-codepen-field">
                        <input
                          type="date"
                          className="form-control custom-input hero-codepen-input"
                          id="checkIn"
                          name="checkIn"
                          value={searchForm.checkIn}
                          onChange={handleChange}
                        />
                      </div>
                    </div>
                    <div className="col-md-6 mb-3">
                      <label htmlFor="checkOut" className="form-label">Check-out date</label>
                      <div className="hero-codepen-field">
                        <input
                          type="date"
                          className="form-control custom-input hero-codepen-input"
                          id="checkOut"
                          name="checkOut"
                          value={searchForm.checkOut}
                          onChange={handleChange}
                        />
                      </div>
                    </div>
                  </div>
                  <div className="d-grid gap-2 pt-2">
                    <button type="submit" className="hero-search-codepen" disabled={hotelSearchState.loading}>
                      <span>{hotelSearchState.loading ? "Searching..." : "Search Hotels"}</span>
                    </button>
                  </div>
                  {hotelSearchState.error ? (
                    <p className="search-feedback search-feedback-error mb-0 mt-3">
                      {hotelSearchState.error}
                    </p>
                  ) : null}
                  {hotelSearchState.hasSearched && !hotelSearchState.loading && !hotelSearchState.error ? (
                    <p className="search-feedback mb-0 mt-3">
                      Showing hotels for <strong>{hotelSearchState.city}</strong>.
                    </p>
                  ) : null}
                </form>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}

export default HeroSection;
