import { useEffect, useState } from "react";
import { useAuth } from "../auth/AuthContext";
import { getMe, updateMe } from "../api/usersApi";

async function fileToSquareDataUrl(file, size = 240) {
  if (!(file instanceof File)) return null;

  const rawDataUrl = await new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result || ""));
    reader.onerror = () => reject(new Error("Could not read image file."));
    reader.readAsDataURL(file);
  });

  const image = await new Promise((resolve, reject) => {
    const img = new Image();
    img.onload = () => resolve(img);
    img.onerror = () => reject(new Error("Invalid image."));
    img.src = rawDataUrl;
  });

  const canvas = document.createElement("canvas");
  canvas.width = size;
  canvas.height = size;
  const ctx = canvas.getContext("2d");
  if (!ctx) return rawDataUrl;

  const minSide = Math.min(image.width, image.height);
  const sx = Math.floor((image.width - minSide) / 2);
  const sy = Math.floor((image.height - minSide) / 2);

  ctx.drawImage(image, sx, sy, minSide, minSide, 0, 0, size, size);
  return canvas.toDataURL("image/jpeg", 0.9);
}

function ProfilePage() {
  const { user, syncUser, avatarUrl, updateAvatar } = useAuth();
  const [isEditMode, setIsEditMode] = useState(false);
  const [profile, setProfile] = useState(null);
  const [formData, setFormData] = useState({ name: "", phone: "" });
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [avatarLoading, setAvatarLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  useEffect(() => {
    async function loadProfile() {
      try {
        setLoading(true);
        const data = await getMe();
        setProfile(data);
        setFormData({
          name: data?.name || "",
          phone: data?.phone || "",
        });
      } catch (err) {
        setError("Failed to load profile details.");
      } finally {
        setLoading(false);
      }
    }

    loadProfile();
  }, []);

  function handleInputChange(event) {
    setFormData((current) => ({ ...current, [event.target.name]: event.target.value }));
  }

  async function handleAvatarChange(event) {
    const file = event.target.files?.[0];
    if (!file) return;

    if (!file.type?.startsWith("image/")) {
      setError("Please select an image file.");
      return;
    }

    if (file.size > 2 * 1024 * 1024) {
      setError("Please choose an image under 2MB.");
      return;
    }

    try {
      setAvatarLoading(true);
      setError("");
      setSuccess("");
      const dataUrl = await fileToSquareDataUrl(file, 240);
      updateAvatar(dataUrl);
      setSuccess("Profile photo updated.");
    } catch (err) {
      setError(err?.message || "Could not update profile photo.");
    } finally {
      setAvatarLoading(false);
      event.target.value = "";
    }
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setSaving(true);
    setError("");
    setSuccess("");

    try {
      const updatedProfile = await updateMe(formData);
      setProfile(updatedProfile);
      syncUser(updatedProfile);
      setSuccess("Profile updated successfully.");
      setIsEditMode(false);
    } catch (err) {
      setError(err.message || "Failed to update profile. Please try again.");
    } finally {
      setSaving(false);
    }
  }

  if (loading) {
    return <p className="container mt-5">Loading profile...</p>;
  }

  const displayName = profile?.name || user?.name || user?.email || "Guest";
  const initials = String(displayName)
    .split(" ")
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0]?.toUpperCase())
    .join("");

  return (
    <div className="content-section">
      <div className="container">
        <div className="row justify-content-center">
          <div className="col-md-8">
            <div className="glass-card p-4 p-md-5">
              <h1 className="text-center mb-4">Profile</h1>
              {error ? <div className="alert alert-danger">{error}</div> : null}
              {success ? <div className="alert alert-success">{success}</div> : null}

              <div className="profile-photo-block mb-4">
                <div className="profile-photo">
                  {avatarUrl ? <img src={avatarUrl} alt="" className="profile-photo-img" /> : <span>{initials || "SV"}</span>}
                </div>
                <div>
                  <p className="mb-1 fw-semibold">{displayName}</p>
                  <p className="text-secondary small mb-2">Upload a profile photo. This is saved on this device only.</p>
                  <div className="d-flex flex-wrap gap-2">
                    <label className="btn glass-button mb-0">
                      {avatarLoading ? "Uploading..." : "Change photo"}
                      <input
                        type="file"
                        accept="image/*"
                        onChange={handleAvatarChange}
                        disabled={avatarLoading}
                        className="d-none"
                      />
                    </label>
                    {avatarUrl ? (
                      <button
                        type="button"
                        className="btn btn-outline-secondary"
                        onClick={() => {
                          updateAvatar(null);
                          setSuccess("Profile photo removed.");
                        }}
                        disabled={avatarLoading}
                      >
                        Remove
                      </button>
                    ) : null}
                  </div>
                </div>
              </div>

              {!isEditMode ? (
                <div>
                  <div className="text-center mb-4">
                    <h2>Welcome, {profile?.name || user?.name}!</h2>
                  </div>
                  <ul className="list-group">
                    <li className="list-group-item d-flex justify-content-between align-items-center">
                      <strong>Name:</strong>
                      <span>{profile?.name}</span>
                    </li>
                    <li className="list-group-item d-flex justify-content-between align-items-center">
                      <strong>Phone:</strong>
                      <span>{profile?.phone || "Not added"}</span>
                    </li>
                    <li className="list-group-item d-flex justify-content-between align-items-center">
                      <strong>Email:</strong>
                      <span>{profile?.email}</span>
                    </li>
                    <li className="list-group-item d-flex justify-content-between align-items-center">
                      <strong>Role:</strong>
                      <span className="badge bg-primary rounded-pill">{profile?.role}</span>
                    </li>
                  </ul>
                  <div className="text-center mt-4">
                    <button onClick={() => setIsEditMode(true)} className="btn hero-primary-btn">
                      Edit Profile
                    </button>
                  </div>
                </div>
              ) : (
                <form onSubmit={handleSubmit}>
                  <div className="mb-3">
                    <label htmlFor="name" className="form-label">Name</label>
                    <input
                      type="text"
                      className="form-control custom-input"
                      id="name"
                      name="name"
                      value={formData.name}
                      onChange={handleInputChange}
                    />
                  </div>
                  <div className="mb-3">
                    <label htmlFor="phone" className="form-label">Phone</label>
                    <input
                      type="tel"
                      className="form-control custom-input"
                      id="phone"
                      name="phone"
                      value={formData.phone}
                      onChange={handleInputChange}
                    />
                  </div>
                  <div className="d-flex justify-content-end gap-2">
                    <button
                      type="button"
                      onClick={() => setIsEditMode(false)}
                      className="btn btn-secondary"
                    >
                      Cancel
                    </button>
                    <button type="submit" className="btn hero-search-btn" disabled={saving}>
                      {saving ? "Saving..." : "Save Changes"}
                    </button>
                  </div>
                </form>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default ProfilePage;
