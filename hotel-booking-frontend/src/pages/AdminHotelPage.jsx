import { useEffect, useState } from "react";
import { getAdminHotel, updateAdminHotel, uploadAdminHotelImage } from "../api/adminHotelApi";

const emptyHotel = {
  name: "",
  city: "",
  address: "",
  description: "",
  basePrice: "",
  amenities: "",
  imageUrl: "",
  isActive: true,
};

const MAX_IMAGE_BYTES = 50 * 1024 * 1024;

function AdminHotelPage() {
  const [form, setForm] = useState(emptyHotel);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [imageFile, setImageFile] = useState(null);
  const [imagePreview, setImagePreview] = useState("");
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  useEffect(() => {
    async function loadHotel() {
      try {
        setLoading(true);
        setError("");
        const data = await getAdminHotel();
        setForm({
          name: data?.name || "",
          city: data?.city || "",
          address: data?.address || "",
          description: data?.description || "",
          basePrice: data?.basePrice ?? "",
          amenities: data?.amenities || "",
          imageUrl: data?.imageUrl || "",
          isActive: Boolean(data?.isActive),
        });
      } catch (err) {
        setError(err.message || "Unable to load hotel details.");
      } finally {
        setLoading(false);
      }
    }

    loadHotel();
  }, []);

  useEffect(() => {
    return () => {
      if (imagePreview && imagePreview.startsWith("blob:")) {
        URL.revokeObjectURL(imagePreview);
      }
    };
  }, [imagePreview]);

  function handleChange(event) {
    const { name, value, type, checked } = event.target;
    setForm((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : value,
    }));
  }

  function handleFileChange(event) {
    const file = event.target.files?.[0] || null;
    setError("");
    if (file && file.size > MAX_IMAGE_BYTES) {
      setError("Image is too large. Max 50MB.");
      setImageFile(null);
      setImagePreview("");
      return;
    }

    setImageFile(file);

    if (imagePreview && imagePreview.startsWith("blob:")) {
      URL.revokeObjectURL(imagePreview);
    }

    if (file) {
      setImagePreview(URL.createObjectURL(file));
    } else {
      setImagePreview("");
    }
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setSuccess("");
    setSaving(true);
    try {
      let imageUrl = form.imageUrl;

      if (imageFile) {
        setUploading(true);
        const uploadResult = await uploadAdminHotelImage(imageFile);
        imageUrl = uploadResult?.imageUrl || imageUrl;
        setForm((prev) => ({
          ...prev,
          imageUrl,
        }));
        setImageFile(null);
      }

      const payload = {
        name: form.name,
        city: form.city,
        address: form.address,
        description: form.description,
        basePrice: form.basePrice === "" ? null : Number(form.basePrice),
        amenities: form.amenities,
        imageUrl,
        isActive: form.isActive,
      };
      await updateAdminHotel(payload);
      setSuccess("Hotel details saved successfully.");
    } catch (err) {
      setError(err.message || "Unable to save hotel details.");
    } finally {
      setUploading(false);
      setSaving(false);
    }
  }

  if (loading) {
    return <p>Loading hotel details...</p>;
  }

  return (
    <div className="admin-hotel-page">
      <div className="section-heading">
        <h1 className="section-title">Hotel Details</h1>
        <p className="section-copy">
          Update your property details and keep listings accurate for guests.
        </p>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="glass-card p-4">
        <form onSubmit={handleSubmit} className="admin-form-grid">
          <input
            className="form-control custom-input"
            name="name"
            placeholder="Hotel name"
            value={form.name}
            onChange={handleChange}
            required
          />
          <input
            className="form-control custom-input"
            name="city"
            placeholder="City"
            value={form.city}
            onChange={handleChange}
            required
          />
          <input
            className="form-control custom-input"
            name="address"
            placeholder="Address"
            value={form.address}
            onChange={handleChange}
            required
          />
          <input
            className="form-control custom-input"
            type="number"
            name="basePrice"
            placeholder="Base price"
            value={form.basePrice}
            onChange={handleChange}
          />
          <div className="admin-image-field">
            <label className="form-label">Hotel image</label>
            <input
              className="form-control custom-input"
              type="file"
              accept="image/*"
              onChange={handleFileChange}
            />
            {(imagePreview || form.imageUrl) && (
              <img
                className="admin-image-preview"
                src={imagePreview || form.imageUrl}
                alt="Hotel preview"
              />
            )}
          </div>
          <textarea
            className="form-control custom-input"
            name="description"
            placeholder="Description"
            rows={3}
            value={form.description}
            onChange={handleChange}
          />
          <textarea
            className="form-control custom-input"
            name="amenities"
            placeholder="Amenities (comma-separated)"
            rows={3}
            value={form.amenities}
            onChange={handleChange}
          />
          <div className="form-check">
            <input
              className="form-check-input"
              type="checkbox"
              id="hotelActive"
              name="isActive"
              checked={form.isActive}
              onChange={handleChange}
            />
            <label className="form-check-label" htmlFor="hotelActive">
              Active listing
            </label>
          </div>
          <button className="btn hero-search-btn" type="submit" disabled={saving}>
            {uploading ? "Uploading..." : saving ? "Saving..." : "Save changes"}
          </button>
        </form>
      </div>
    </div>
  );
}

export default AdminHotelPage;
