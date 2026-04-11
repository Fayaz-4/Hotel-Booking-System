import { useEffect, useMemo, useState } from "react";
import {
  createSuperHotel,
  deleteSuperHotel,
  listSuperHotels,
  updateSuperHotel,
} from "../api/superAdminApi";
import { broadcastHotelsChanged } from "../utils/hotelEvents";

const emptyForm = {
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

function normalizeNumber(value) {
  if (value === "" || value === null || value === undefined) return null;
  const num = Number(value);
  return Number.isFinite(num) ? num : null;
}

function SuperHotelsPage() {
  const [hotels, setHotels] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [busyId, setBusyId] = useState(null);
  const [createForm, setCreateForm] = useState(emptyForm);
  const [editingHotelId, setEditingHotelId] = useState(null);
  const [editForm, setEditForm] = useState(emptyForm);
  const [includeInactive, setIncludeInactive] = useState(false);

  const currency = useMemo(
    () => new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 0 }),
    [],
  );

  async function refresh() {
    try {
      setLoading(true);
      setError("");
      const data = await listSuperHotels({ includeInactive });
      setHotels(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.message || "Unable to load hotels.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    refresh();
  }, [includeInactive]);

  function toPayload(form) {
    return {
      name: form.name?.trim() || "",
      city: form.city?.trim() || "",
      address: form.address?.trim() || "",
      description: form.description || null,
      rating: normalizeNumber(form.rating),
      basePrice: normalizeNumber(form.basePrice),
      imageUrl: form.imageUrl || null,
      amenities: form.amenities || null,
      isActive: Boolean(form.isActive),
    };
  }

  async function handleCreate(e) {
    e.preventDefault();
    try {
      setBusyId("create");
      setError("");
      await createSuperHotel(toPayload(createForm));
      broadcastHotelsChanged();
      setCreateForm(emptyForm);
      await refresh();
    } catch (err) {
      setError(err.message || "Unable to create hotel.");
    } finally {
      setBusyId(null);
    }
  }

  function startEdit(hotel) {
    setEditingHotelId(hotel?.id ?? null);
    setEditForm({
      name: hotel?.name ?? "",
      city: hotel?.city ?? "",
      address: hotel?.address ?? "",
      description: hotel?.description ?? "",
      rating: hotel?.rating ?? "",
      basePrice: hotel?.basePrice ?? "",
      imageUrl: hotel?.imageUrl ?? "",
      amenities: hotel?.amenities ?? "",
      isActive: Boolean(hotel?.isActive ?? true),
    });
  }

  async function handleUpdate(e) {
    e.preventDefault();
    if (!editingHotelId) return;
    try {
      setBusyId(editingHotelId);
      setError("");
      await updateSuperHotel(editingHotelId, toPayload(editForm));
      broadcastHotelsChanged();
      setEditingHotelId(null);
      await refresh();
    } catch (err) {
      setError(err.message || "Unable to update hotel.");
    } finally {
      setBusyId(null);
    }
  }

  async function handleDelete(hotelId) {
    const confirmed = window.confirm("Delete this hotel permanently from the database?");
    if (!confirmed) return;

    try {
      setBusyId(hotelId);
      setError("");
      await deleteSuperHotel(hotelId);
      broadcastHotelsChanged();
      setHotels((prev) => prev.filter((hotel) => hotel?.id !== hotelId));
      if (editingHotelId === hotelId) {
        setEditingHotelId(null);
      }
      await refresh();
    } catch (err) {
      const message = err?.message || "Unable to delete hotel.";
      const lower = String(message).toLowerCase();
      const maybeHasBookings = lower.includes("booking") || lower.includes("cannot delete");
      if (maybeHasBookings) {
        const fallback = window.confirm(`${message}\n\nDo you want to deactivate this hotel instead?`);
        if (fallback) {
          try {
            setBusyId(hotelId);
            await updateSuperHotel(hotelId, { isActive: false });
            broadcastHotelsChanged();
            setHotels((prev) => prev.filter((hotel) => hotel?.id !== hotelId));
            if (editingHotelId === hotelId) {
              setEditingHotelId(null);
            }
            await refresh();
            return;
          } catch (fallbackErr) {
            const fallbackMessage = fallbackErr?.message || "Unable to deactivate hotel.";
            setError(fallbackMessage);
            window.alert(fallbackMessage);
            return;
          }
        }
      }
      setError(message);
      window.alert(message);
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="container py-4">
      <div className="section-heading">
        <h1 className="section-title">Manage Hotels</h1>
        <p className="section-copy">Create, update, and delete hotels across the platform.</p>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      <div className="glass-card p-4 mb-4">
        <h2 className="h5 mb-3">Create Hotel</h2>
        <form onSubmit={handleCreate} className="row g-3">
          <div className="col-md-4">
            <label className="form-label">Name *</label>
            <input
              className="form-control"
              value={createForm.name}
              onChange={(e) => setCreateForm((s) => ({ ...s, name: e.target.value }))}
              required
            />
          </div>
          <div className="col-md-3">
            <label className="form-label">City *</label>
            <input
              className="form-control"
              value={createForm.city}
              onChange={(e) => setCreateForm((s) => ({ ...s, city: e.target.value }))}
              required
            />
          </div>
          <div className="col-md-5">
            <label className="form-label">Address *</label>
            <input
              className="form-control"
              value={createForm.address}
              onChange={(e) => setCreateForm((s) => ({ ...s, address: e.target.value }))}
              required
            />
          </div>
          <div className="col-md-4">
            <label className="form-label">Base price</label>
            <input
              type="number"
              className="form-control"
              value={createForm.basePrice}
              onChange={(e) => setCreateForm((s) => ({ ...s, basePrice: e.target.value }))}
              min="0"
              step="1"
            />
          </div>
          <div className="col-md-4">
            <label className="form-label">Rating</label>
            <input
              type="number"
              className="form-control"
              value={createForm.rating}
              onChange={(e) => setCreateForm((s) => ({ ...s, rating: e.target.value }))}
              min="0"
              max="5"
              step="0.1"
            />
          </div>
          <div className="col-md-4 d-flex align-items-end">
            <div className="form-check">
              <input
                id="create-active"
                type="checkbox"
                className="form-check-input"
                checked={Boolean(createForm.isActive)}
                onChange={(e) => setCreateForm((s) => ({ ...s, isActive: e.target.checked }))}
              />
              <label className="form-check-label" htmlFor="create-active">
                Active
              </label>
            </div>
          </div>
          <div className="col-12">
            <button className="btn hero-search-btn" type="submit" disabled={busyId === "create"}>
              {busyId === "create" ? "Creating..." : "Create"}
            </button>
          </div>
        </form>
      </div>

      <div className="glass-card p-4">
        <div className="d-flex justify-content-between align-items-center mb-3">
          <h2 className="h5 mb-0">All Hotels</h2>
          <div className="d-flex align-items-center gap-3">
            <label className="form-check mb-0">
              <input
                type="checkbox"
                className="form-check-input"
                checked={includeInactive}
                onChange={(e) => setIncludeInactive(e.target.checked)}
              />
              <span className="form-check-label text-secondary">Include inactive</span>
            </label>
            <button className="btn glass-button btn-sm" type="button" onClick={refresh} disabled={loading}>
              Refresh
            </button>
          </div>
        </div>

        {loading ? <p className="mb-0">Loading...</p> : null}
        {!loading && hotels.length === 0 ? <p className="mb-0">No hotels found.</p> : null}

        {!loading && hotels.length > 0 ? (
          <div className="table-responsive">
            <table className="table table-dark table-striped align-middle">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Name</th>
                  <th>City</th>
                  <th>Active</th>
                  <th>Base price</th>
                  <th>Admin</th>
                  <th style={{ width: 220 }}>Actions</th>
                </tr>
              </thead>
              <tbody>
                {hotels.map((hotel) => (
                  <tr key={hotel.id}>
                    <td>{hotel.id}</td>
                    <td>{hotel.name}</td>
                    <td>{hotel.city}</td>
                    <td>{hotel.isActive ? "Yes" : "No"}</td>
                    <td>{hotel.basePrice != null ? currency.format(Number(hotel.basePrice)) : "-"}</td>
                    <td>{hotel.adminId ?? "-"}</td>
                    <td>
                      <div className="d-flex gap-2">
                        <button
                          type="button"
                          className="btn glass-button btn-sm"
                          onClick={() => startEdit(hotel)}
                        >
                          Edit
                        </button>
                        <button
                          type="button"
                          className="btn btn-outline-danger btn-sm"
                          disabled={busyId === hotel.id}
                          onClick={() => handleDelete(hotel.id)}
                        >
                          {busyId === hotel.id ? "Working..." : "Delete"}
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : null}
      </div>

      {editingHotelId ? (
        <div className="glass-card p-4 mt-4">
          <div className="d-flex justify-content-between align-items-center mb-3">
            <h2 className="h5 mb-0">Edit Hotel #{editingHotelId}</h2>
            <button className="btn glass-button btn-sm" type="button" onClick={() => setEditingHotelId(null)}>
              Close
            </button>
          </div>
          <form onSubmit={handleUpdate} className="row g-3">
            <div className="col-md-4">
              <label className="form-label">Name</label>
              <input
                className="form-control"
                value={editForm.name}
                onChange={(e) => setEditForm((s) => ({ ...s, name: e.target.value }))}
              />
            </div>
            <div className="col-md-3">
              <label className="form-label">City</label>
              <input
                className="form-control"
                value={editForm.city}
                onChange={(e) => setEditForm((s) => ({ ...s, city: e.target.value }))}
              />
            </div>
            <div className="col-md-5">
              <label className="form-label">Address</label>
              <input
                className="form-control"
                value={editForm.address}
                onChange={(e) => setEditForm((s) => ({ ...s, address: e.target.value }))}
              />
            </div>
            <div className="col-md-4">
              <label className="form-label">Base price</label>
              <input
                type="number"
                className="form-control"
                value={editForm.basePrice}
                onChange={(e) => setEditForm((s) => ({ ...s, basePrice: e.target.value }))}
                min="0"
                step="1"
              />
            </div>
            <div className="col-md-4">
              <label className="form-label">Rating</label>
              <input
                type="number"
                className="form-control"
                value={editForm.rating}
                onChange={(e) => setEditForm((s) => ({ ...s, rating: e.target.value }))}
                min="0"
                max="5"
                step="0.1"
              />
            </div>
            <div className="col-md-4 d-flex align-items-end">
              <div className="form-check">
                <input
                  id="edit-active"
                  type="checkbox"
                  className="form-check-input"
                  checked={Boolean(editForm.isActive)}
                  onChange={(e) => setEditForm((s) => ({ ...s, isActive: e.target.checked }))}
                />
                <label className="form-check-label" htmlFor="edit-active">
                  Active
                </label>
              </div>
            </div>
            <div className="col-12">
              <button className="btn hero-search-btn" type="submit" disabled={busyId === editingHotelId}>
                {busyId === editingHotelId ? "Saving..." : "Save changes"}
              </button>
            </div>
          </form>
        </div>
      ) : null}
    </div>
  );
}

export default SuperHotelsPage;
