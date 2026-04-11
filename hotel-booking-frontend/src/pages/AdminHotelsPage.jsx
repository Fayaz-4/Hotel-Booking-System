import { useEffect, useState } from "react";
import { createAdminHotel, getAdminHotels, updateAdminHotel } from "../api/adminHotelsApi";

const emptyHotelForm = {
  name: "",
  city: "",
  address: "",
  description: "",
  rating: "",
  basePrice: "",
  imageUrl: "",
  amenities: "",
  isActive: true,
};

function AdminHotelsPage() {
  const [hotels, setHotels] = useState([]);
  const [drafts, setDrafts] = useState({});
  const [newHotel, setNewHotel] = useState(emptyHotelForm);
  const [loading, setLoading] = useState(true);
  const [savingId, setSavingId] = useState(null);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  useEffect(() => {
    async function loadHotels() {
      try {
        setLoading(true);
        setError("");
        const data = await getAdminHotels();
        const list = Array.isArray(data) ? data : [];
        setHotels(list);
        const seededDrafts = {};
        list.forEach((hotel) => {
          seededDrafts[hotel.id] = {
            name: hotel.name || "",
            city: hotel.city || "",
            address: hotel.address || "",
            description: hotel.description || "",
            rating: hotel.rating ?? "",
            basePrice: hotel.basePrice ?? "",
            imageUrl: hotel.imageUrl || "",
            amenities: hotel.amenities || "",
            isActive: Boolean(hotel.isActive),
          };
        });
        setDrafts(seededDrafts);
      } catch (err) {
        setError("Unable to load admin hotels right now.");
      } finally {
        setLoading(false);
      }
    }

    loadHotels();
  }, []);

  function updateDraft(id, field, value) {
    setDrafts((prev) => ({
      ...prev,
      [id]: {
        ...prev[id],
        [field]: value,
      },
    }));
  }

  async function handleSave(id) {
    const payload = drafts[id];
    if (!payload) return;
    try {
      setSavingId(id);
      setError("");
      setSuccess("");
      const updated = await updateAdminHotel(id, payload);
      setHotels((prev) => prev.map((hotel) => (hotel.id === id ? updated : hotel)));
      setSuccess("Hotel saved successfully.");
    } catch (err) {
      setError(err.message || "Unable to save this hotel.");
    } finally {
      setSavingId(null);
    }
  }

  async function handleCreate(event) {
    event.preventDefault();
    setError("");
    setSuccess("");

    if (!newHotel.name.trim() || !newHotel.city.trim() || !newHotel.address.trim()) {
      setError("Name, city, and address are required.");
      return;
    }

    try {
      const created = await createAdminHotel({
        ...newHotel,
        rating: newHotel.rating === "" ? null : Number(newHotel.rating),
        basePrice: newHotel.basePrice === "" ? null : Number(newHotel.basePrice),
      });
      setHotels((prev) => [created, ...prev]);
      setDrafts((prev) => ({
        ...prev,
        [created.id]: {
          name: created.name || "",
          city: created.city || "",
          address: created.address || "",
          description: created.description || "",
          rating: created.rating ?? "",
          basePrice: created.basePrice ?? "",
          imageUrl: created.imageUrl || "",
          amenities: created.amenities || "",
          isActive: Boolean(created.isActive),
        },
      }));
      setNewHotel(emptyHotelForm);
      setSuccess("Hotel created. Add rooms to make it visible to users.");
    } catch (err) {
      setError(err.message || "Unable to create hotel.");
    }
  }

  return (
    <div className="container admin-hotels-page">
      <div className="section-heading">
        <h1 className="section-title">Manage Hotels</h1>
        <p className="section-copy">
          Update hotel details assigned to you. Changes will reflect on the user side once rooms are active.
        </p>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="glass-card p-4 mb-4">
        <h2 className="h5 mb-3">Create a new hotel</h2>
        <form onSubmit={handleCreate} className="admin-form-grid">
          <input
            className="form-control custom-input"
            placeholder="Hotel name"
            value={newHotel.name}
            onChange={(e) => setNewHotel((prev) => ({ ...prev, name: e.target.value }))}
          />
          <input
            className="form-control custom-input"
            placeholder="City"
            value={newHotel.city}
            onChange={(e) => setNewHotel((prev) => ({ ...prev, city: e.target.value }))}
          />
          <input
            className="form-control custom-input"
            placeholder="Address"
            value={newHotel.address}
            onChange={(e) => setNewHotel((prev) => ({ ...prev, address: e.target.value }))}
          />
          <input
            className="form-control custom-input"
            placeholder="Base price"
            type="number"
            value={newHotel.basePrice}
            onChange={(e) => setNewHotel((prev) => ({ ...prev, basePrice: e.target.value }))}
          />
          <input
            className="form-control custom-input"
            placeholder="Rating"
            type="number"
            step="0.1"
            value={newHotel.rating}
            onChange={(e) => setNewHotel((prev) => ({ ...prev, rating: e.target.value }))}
          />
          <input
            className="form-control custom-input"
            placeholder="Image URL"
            value={newHotel.imageUrl}
            onChange={(e) => setNewHotel((prev) => ({ ...prev, imageUrl: e.target.value }))}
          />
          <textarea
            className="form-control custom-input"
            placeholder="Description"
            rows={2}
            value={newHotel.description}
            onChange={(e) => setNewHotel((prev) => ({ ...prev, description: e.target.value }))}
          />
          <textarea
            className="form-control custom-input"
            placeholder="Amenities"
            rows={2}
            value={newHotel.amenities}
            onChange={(e) => setNewHotel((prev) => ({ ...prev, amenities: e.target.value }))}
          />
          <div className="form-check">
            <input
              className="form-check-input"
              type="checkbox"
              id="newHotelActive"
              checked={newHotel.isActive}
              onChange={(e) => setNewHotel((prev) => ({ ...prev, isActive: e.target.checked }))}
            />
            <label className="form-check-label" htmlFor="newHotelActive">
              Active
            </label>
          </div>
          <button className="btn hero-search-btn" type="submit">
            Create hotel
          </button>
        </form>
      </div>

      {loading ? <p>Loading hotels...</p> : null}

      {!loading && hotels.length === 0 ? (
        <div className="glass-card p-4 text-center">No hotels assigned yet.</div>
      ) : null}

      <div className="admin-hotel-grid">
        {hotels.map((hotel) => {
          const draft = drafts[hotel.id] || emptyHotelForm;
          return (
            <div key={hotel.id} className="glass-card p-4 admin-hotel-card">
              <div className="admin-hotel-header">
                <h3 className="h5">{hotel.name}</h3>
                <span className="badge text-bg-light">
                  {hotel.adminUserId ? "Assigned to you" : "Unassigned"}
                </span>
              </div>
              <div className="admin-form-grid">
                <input
                  className="form-control custom-input"
                  value={draft.name}
                  onChange={(e) => updateDraft(hotel.id, "name", e.target.value)}
                />
                <input
                  className="form-control custom-input"
                  value={draft.city}
                  onChange={(e) => updateDraft(hotel.id, "city", e.target.value)}
                />
                <input
                  className="form-control custom-input"
                  value={draft.address}
                  onChange={(e) => updateDraft(hotel.id, "address", e.target.value)}
                />
                <input
                  className="form-control custom-input"
                  type="number"
                  value={draft.basePrice}
                  onChange={(e) => updateDraft(hotel.id, "basePrice", e.target.value)}
                />
                <input
                  className="form-control custom-input"
                  type="number"
                  step="0.1"
                  value={draft.rating}
                  onChange={(e) => updateDraft(hotel.id, "rating", e.target.value)}
                />
                <input
                  className="form-control custom-input"
                  value={draft.imageUrl}
                  onChange={(e) => updateDraft(hotel.id, "imageUrl", e.target.value)}
                />
                <textarea
                  className="form-control custom-input"
                  rows={2}
                  value={draft.description}
                  onChange={(e) => updateDraft(hotel.id, "description", e.target.value)}
                />
                <textarea
                  className="form-control custom-input"
                  rows={2}
                  value={draft.amenities}
                  onChange={(e) => updateDraft(hotel.id, "amenities", e.target.value)}
                />
                <div className="form-check">
                  <input
                    className="form-check-input"
                    type="checkbox"
                    id={`active-${hotel.id}`}
                    checked={draft.isActive}
                    onChange={(e) => updateDraft(hotel.id, "isActive", e.target.checked)}
                  />
                  <label className="form-check-label" htmlFor={`active-${hotel.id}`}>
                    Active
                  </label>
                </div>
                <button
                  className="btn hero-search-btn"
                  type="button"
                  onClick={() => handleSave(hotel.id)}
                  disabled={savingId === hotel.id}
                >
                  {savingId === hotel.id ? "Saving..." : "Save changes"}
                </button>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}

export default AdminHotelsPage;
