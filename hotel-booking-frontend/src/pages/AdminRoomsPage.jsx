import { useEffect, useMemo, useState } from "react";
import {
  createAdminRoom,
  deleteAdminRoom,
  getAdminRooms,
  removeAdminRoomImage,
  uploadAdminRoomImages,
  updateAdminRoom,
} from "../api/adminRoomsApi";

const ROOM_TYPES = ["SINGLE", "DOUBLE", "FAMILY", "SUITE"];

const MAX_IMAGE_BYTES = 50 * 1024 * 1024;
const MAX_ROOM_IMAGES = 5;

const emptyRoom = {
  roomType: "SINGLE",
  capacity: 1,
  pricePerNight: "",
  roomNumber: "",
  amenities: "",
  isActive: true,
};

function AdminRoomsPage() {
  const [rooms, setRooms] = useState([]);
  const [drafts, setDrafts] = useState({});
  const [newRoom, setNewRoom] = useState(emptyRoom);
  const [newRoomImages, setNewRoomImages] = useState([]);
  const [newRoomPreviews, setNewRoomPreviews] = useState([]);
  const [roomImageFiles, setRoomImageFiles] = useState({});
  const [roomImagePreviews, setRoomImagePreviews] = useState({});
  const [loading, setLoading] = useState(true);
  const [savingId, setSavingId] = useState(null);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  useEffect(() => {
    async function loadRooms() {
      try {
        setLoading(true);
        setError("");
        const data = await getAdminRooms();
        const list = Array.isArray(data) ? data : [];
        setRooms(list);
        const seeded = {};
        list.forEach((room) => {
          seeded[room.id] = {
            roomType: room.roomType || "SINGLE",
            capacity: room.capacity ?? 1,
            pricePerNight: room.pricePerNight ?? "",
            roomNumber: room.roomNumber || "",
            amenities: room.amenities || "",
            isActive: Boolean(room.isActive),
          };
        });
        setDrafts(seeded);
      } catch (err) {
        setError("Unable to load rooms right now.");
      } finally {
        setLoading(false);
      }
    }

    loadRooms();
  }, []);

  useEffect(() => {
    return () => {
      newRoomPreviews.forEach((url) => URL.revokeObjectURL(url));
      Object.values(roomImagePreviews).forEach((urls) => urls.forEach((url) => URL.revokeObjectURL(url)));
    };
  }, [newRoomPreviews, roomImagePreviews]);

  const totalNewImageBytes = useMemo(
    () => newRoomImages.reduce((sum, file) => sum + (file?.size || 0), 0),
    [newRoomImages],
  );

  function updateDraft(id, field, value) {
    setDrafts((prev) => ({
      ...prev,
      [id]: {
        ...prev[id],
        [field]: value,
      },
    }));
  }

  function buildRoomPayload(source) {
    return {
      roomType: source.roomType,
      capacity: Number(source.capacity),
      pricePerNight: source.pricePerNight === "" ? 0 : Number(source.pricePerNight),
      roomNumber: source.roomNumber,
      amenities: source.amenities,
      isActive: source.isActive,
    };
  }

  function handleNewImagesChange(event) {
    const incoming = Array.from(event.target.files || []);
    setError("");

    if (incoming.length === 0) return;

    let files = [...newRoomImages, ...incoming];
    if (files.length > MAX_ROOM_IMAGES) {
      setError(`You can upload up to ${MAX_ROOM_IMAGES} images per room.`);
      files = files.slice(0, MAX_ROOM_IMAGES);
    }

    const totalSize = files.reduce((sum, file) => sum + (file?.size || 0), 0);
    if (totalSize > MAX_IMAGE_BYTES) {
      setError("Total image size is too large. Max 50MB.");
      return;
    }

    if (files.some((file) => file.size > MAX_IMAGE_BYTES)) {
      setError("One of the images is too large. Max 50MB each.");
      return;
    }

    newRoomPreviews.forEach((url) => URL.revokeObjectURL(url));
    setNewRoomImages(files);
    setNewRoomPreviews(files.map((file) => URL.createObjectURL(file)));
    event.target.value = "";
  }

  function handleRoomImagesChange(roomId, existingCount, event) {
    const incoming = Array.from(event.target.files || []);
    setError("");

    const currentCount = Number(existingCount) || 0;
    const alreadySelected = roomImageFiles[roomId]?.length || 0;
    const remaining = Math.max(0, MAX_ROOM_IMAGES - currentCount - alreadySelected);
    if (remaining <= 0) {
      setError(`This room already has ${MAX_ROOM_IMAGES} images. Remove one before adding another.`);
      return;
    }

    if (incoming.length === 0) return;

    let nextIncoming = incoming;
    if (nextIncoming.length > remaining) {
      setError(`You can add only ${remaining} more image${remaining === 1 ? "" : "s"} for this room.`);
      nextIncoming = nextIncoming.slice(0, remaining);
    }

    const files = [...(roomImageFiles[roomId] || []), ...nextIncoming];
    const totalSize = files.reduce((sum, file) => sum + (file?.size || 0), 0);
    if (totalSize > MAX_IMAGE_BYTES) {
      setError("Total image size is too large. Max 50MB.");
      return;
    }

    if (files.some((file) => file.size > MAX_IMAGE_BYTES)) {
      setError("One of the images is too large. Max 50MB each.");
      return;
    }

    roomImagePreviews[roomId]?.forEach((url) => URL.revokeObjectURL(url));
    setRoomImageFiles((prev) => ({ ...prev, [roomId]: files }));
    setRoomImagePreviews((prev) => ({
      ...prev,
      [roomId]: files.map((file) => URL.createObjectURL(file)),
    }));
    event.target.value = "";
  }

  async function handleCreate(event) {
    event.preventDefault();
    setError("");
    setSuccess("");
    try {
      const payload = buildRoomPayload(newRoom);
      let created = await createAdminRoom(payload);
      if (newRoomImages.length) {
        created = await uploadAdminRoomImages(created.id, newRoomImages);
      }
      setRooms((prev) => [created, ...prev]);
      setDrafts((prev) => ({
        ...prev,
        [created.id]: {
          roomType: created.roomType || "SINGLE",
          capacity: created.capacity ?? 1,
          pricePerNight: created.pricePerNight ?? "",
          roomNumber: created.roomNumber || "",
          amenities: created.amenities || "",
          isActive: Boolean(created.isActive),
        },
      }));
      setNewRoom(emptyRoom);
      setNewRoomImages([]);
      setNewRoomPreviews([]);
      setSuccess("Room created successfully.");
    } catch (err) {
      setError(err.message || "Unable to create room.");
    }
  }

  async function handleSave(id) {
    const draft = drafts[id];
    if (!draft) return;
    setSavingId(id);
    setError("");
    setSuccess("");
    try {
      let updated = await updateAdminRoom(id, buildRoomPayload(draft));
      if (roomImageFiles[id]?.length) {
        updated = await uploadAdminRoomImages(id, roomImageFiles[id]);
        roomImagePreviews[id]?.forEach((url) => URL.revokeObjectURL(url));
        setRoomImageFiles((prev) => ({ ...prev, [id]: [] }));
        setRoomImagePreviews((prev) => ({ ...prev, [id]: [] }));
      }
      setRooms((prev) => prev.map((room) => (room.id === id ? updated : room)));
      setSuccess("Room updated successfully.");
    } catch (err) {
      setError(err.message || "Unable to update room.");
    } finally {
      setSavingId(null);
    }
  }

  async function handleDelete(id) {
    setError("");
    setSuccess("");
    try {
      await deleteAdminRoom(id);
      setRooms((prev) => prev.filter((room) => room.id !== id));
      setSuccess("Room removed.");
    } catch (err) {
      setError(err.message || "Unable to delete room.");
    }
  }

  async function handleRemoveImage(roomId, imageUrl) {
    setError("");
    setSuccess("");
    try {
      const updated = await removeAdminRoomImage(roomId, imageUrl);
      setRooms((prev) => prev.map((room) => (room.id === roomId ? updated : room)));
      setSuccess("Room image removed.");
    } catch (err) {
      setError(err.message || "Unable to remove room image.");
    }
  }

  return (
    <div className="admin-rooms-page">
      <div className="section-heading">
        <h1 className="section-title">Rooms Management</h1>
        <p className="section-copy">
          Add rooms, adjust pricing, and keep amenities up to date.
        </p>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="glass-card p-4 mb-4">
        <h2 className="h5 mb-3">Add a new room</h2>
        <form onSubmit={handleCreate} className="admin-form-grid">
          <select
            className="form-select custom-input"
            value={newRoom.roomType}
            onChange={(e) => setNewRoom((prev) => ({ ...prev, roomType: e.target.value }))}
          >
            {ROOM_TYPES.map((type) => (
              <option key={type} value={type}>
                {type}
              </option>
            ))}
          </select>
          <input
            className="form-control custom-input"
            type="number"
            min="1"
            placeholder="Capacity"
            value={newRoom.capacity}
            onChange={(e) => setNewRoom((prev) => ({ ...prev, capacity: e.target.value }))}
            required
          />
          <input
            className="form-control custom-input"
            type="number"
            min="0"
            placeholder="Price per night"
            value={newRoom.pricePerNight}
            onChange={(e) => setNewRoom((prev) => ({ ...prev, pricePerNight: e.target.value }))}
            required
          />
          <input
            className="form-control custom-input"
            placeholder="Room number"
            value={newRoom.roomNumber}
            onChange={(e) => setNewRoom((prev) => ({ ...prev, roomNumber: e.target.value }))}
          />
          <div className="admin-image-field">
            <label className="form-label">Room images</label>
            <small className="text-secondary d-block mb-2">Up to {MAX_ROOM_IMAGES} photos per room.</small>
            <input
              className="form-control custom-input"
              type="file"
              accept="image/*"
              multiple
              onChange={handleNewImagesChange}
            />
            {newRoomPreviews.length ? (
              <div className="admin-room-images">
                {newRoomPreviews.map((src) => (
                  <img key={src} src={src} alt="Room preview" className="admin-room-thumb" />
                ))}
              </div>
            ) : null}
            {totalNewImageBytes > MAX_IMAGE_BYTES ? (
              <small className="text-danger">Total images size is too large.</small>
            ) : null}
          </div>
          <textarea
            className="form-control custom-input"
            placeholder="Amenities"
            rows={2}
            value={newRoom.amenities}
            onChange={(e) => setNewRoom((prev) => ({ ...prev, amenities: e.target.value }))}
          />
          <div className="form-check">
            <input
              className="form-check-input"
              type="checkbox"
              id="newRoomActive"
              checked={newRoom.isActive}
              onChange={(e) => setNewRoom((prev) => ({ ...prev, isActive: e.target.checked }))}
            />
            <label className="form-check-label" htmlFor="newRoomActive">
              Active
            </label>
          </div>
          <button className="btn hero-search-btn" type="submit">
            Create room
          </button>
        </form>
      </div>

      {loading ? <p>Loading rooms...</p> : null}
      {!loading && rooms.length === 0 ? (
        <div className="glass-card p-4 text-center">No rooms yet.</div>
      ) : null}

      <div className="admin-room-grid">
        {rooms.map((room) => {
          const draft = drafts[room.id] || emptyRoom;
          return (
            <div key={room.id} className="glass-card p-4 admin-room-card">
              <div className="admin-room-header">
                <div>
                  <h3 className="h6 mb-1">Room {room.roomNumber || room.id}</h3>
                  <span className="badge text-bg-light">{room.roomType}</span>
                </div>
                <button
                  type="button"
                  className="btn btn-outline-danger btn-sm"
                  onClick={() => handleDelete(room.id)}
                >
                  Delete
                </button>
              </div>
              <div className="admin-form-grid">
                <select
                  className="form-select custom-input"
                  value={draft.roomType}
                  onChange={(e) => updateDraft(room.id, "roomType", e.target.value)}
                >
                  {ROOM_TYPES.map((type) => (
                    <option key={type} value={type}>
                      {type}
                    </option>
                  ))}
                </select>
                <input
                  className="form-control custom-input"
                  type="number"
                  min="1"
                  value={draft.capacity}
                  onChange={(e) => updateDraft(room.id, "capacity", e.target.value)}
                />
                <input
                  className="form-control custom-input"
                  type="number"
                  min="0"
                  value={draft.pricePerNight}
                  onChange={(e) => updateDraft(room.id, "pricePerNight", e.target.value)}
                />
                <input
                  className="form-control custom-input"
                  value={draft.roomNumber}
                  onChange={(e) => updateDraft(room.id, "roomNumber", e.target.value)}
                />
                <div className="admin-image-field">
                  <label className="form-label">Room images</label>
                  <small className="text-secondary d-block mb-2">Up to {MAX_ROOM_IMAGES} photos per room.</small>
                  <input
                    className="form-control custom-input"
                    type="file"
                    accept="image/*"
                    multiple
                    onChange={(e) => handleRoomImagesChange(room.id, room.imageUrls?.length || 0, e)}
                  />
                  {room.imageUrls?.length ? (
                    <div className="admin-room-images">
                      {room.imageUrls.map((src) => (
                        <div key={src} className="admin-room-thumb-wrap">
                          <img src={src} alt="Room" className="admin-room-thumb" />
                          <button
                            type="button"
                            className="btn btn-danger btn-sm admin-room-thumb-remove"
                            onClick={() => handleRemoveImage(room.id, src)}
                          >
                            <i className="bi bi-x" aria-hidden="true" />
                            <span className="visually-hidden">Remove image</span>
                          </button>
                        </div>
                      ))}
                    </div>
                  ) : null}
                  {roomImagePreviews[room.id]?.length ? (
                    <div className="admin-room-images">
                      {roomImagePreviews[room.id].map((src) => (
                        <img key={src} src={src} alt="New room preview" className="admin-room-thumb" />
                      ))}
                    </div>
                  ) : null}
                </div>
                <textarea
                  className="form-control custom-input"
                  rows={2}
                  value={draft.amenities}
                  onChange={(e) => updateDraft(room.id, "amenities", e.target.value)}
                />
                <div className="form-check">
                  <input
                    className="form-check-input"
                    type="checkbox"
                    id={`room-active-${room.id}`}
                    checked={draft.isActive}
                    onChange={(e) => updateDraft(room.id, "isActive", e.target.checked)}
                  />
                  <label className="form-check-label" htmlFor={`room-active-${room.id}`}>
                    Active
                  </label>
                </div>
                <button
                  className="btn hero-search-btn"
                  type="button"
                  onClick={() => handleSave(room.id)}
                  disabled={savingId === room.id}
                >
                  {savingId === room.id ? "Saving..." : "Save changes"}
                </button>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}

export default AdminRoomsPage;
