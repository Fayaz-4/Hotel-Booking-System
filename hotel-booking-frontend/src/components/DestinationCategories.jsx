
import React, { useState, useEffect } from "react";
import { getLandingDestinations } from "../api/destinationsApi";
import { sampleCategories } from "../data/sampleCategories";
import HotelCard from "./HotelCard";
import { resolveDestinationImage } from "../utils/destinationImages";
import "./DestinationCategories.css";

const DestinationCategories = () => {
  const [categories, setCategories] = useState([]);
  const [selectedCategoryKey, setSelectedCategoryKey] = useState(null);

  useEffect(() => {
    const fetchCategories = async () => {
      try {
        const response = await getLandingDestinations();
        if (response && response.length > 0) {
          setCategories(response);
          setSelectedCategoryKey(response[0].categoryKey);
        } else {
          setCategories(sampleCategories);
          setSelectedCategoryKey(sampleCategories[0].categoryKey);
        }
      } catch (error) {
        console.error("Error fetching landing categories, using sample data", error);
        setCategories(sampleCategories);
        setSelectedCategoryKey(sampleCategories[0].categoryKey);
      }
    };

    fetchCategories();
  }, []);

  const selectedCategory = categories.find(
    (c) => c.categoryKey === selectedCategoryKey
  );

  const toHotel = (destination) => ({
    id: destination.id,
    name: destination.displayName,
    city: destination.citySearchName,
    address: destination.shortDescription,
    rating: null, // Not available in DestinationDto
    imageUrl: resolveDestinationImage(destination),
    rooms: [], // Not available in DestinationDto
  });

  return (
    <section className="content-section">
      <div className="container">
        <div className="section-heading d-flex flex-column flex-lg-row justify-content-between gap-3 align-items-lg-end">
          <div>
            <span className="eyebrow">Top Destinations</span>
            <h2 className="section-title">Explore by Category</h2>
          </div>
        </div>

        <div className="category-pills-container">
          <div className="category-pills">
            {categories.map((category) => (
              <button
                key={category.categoryKey}
                className={`category-pill glass-button ${
                  selectedCategoryKey === category.categoryKey ? "active" : ""
                }`}
                onClick={() => setSelectedCategoryKey(category.categoryKey)}
              >
                {category.label}
              </button>
            ))}
          </div>
        </div>

        {selectedCategory && (
          <div className="row g-4 mt-1">
            {selectedCategory.destinations.map((destination) => (
              <div className="col-md-6 col-xl-4" key={destination.id}>
                <HotelCard hotel={toHotel(destination)} imageUrl={resolveDestinationImage(destination)} />
              </div>
            ))}
          </div>
        )}
      </div>
    </section>
  );
};

export default DestinationCategories;
