const HOTELS_CHANGED_KEY = "hotels_changed_at";
const HOTELS_CHANGED_EVENT = "hotels:changed";

export function broadcastHotelsChanged() {
  try {
    localStorage.setItem(HOTELS_CHANGED_KEY, String(Date.now()));
  } catch {
    // ignore storage failures (private mode, disabled storage, etc.)
  }

  try {
    window.dispatchEvent(new Event(HOTELS_CHANGED_EVENT));
  } catch {
    // ignore
  }
}

export function subscribeHotelsChanged(callback) {
  if (typeof callback !== "function") return () => {};

  const handleEvent = () => callback();
  const handleStorage = (event) => {
    if (event?.key === HOTELS_CHANGED_KEY) {
      callback();
    }
  };

  window.addEventListener(HOTELS_CHANGED_EVENT, handleEvent);
  window.addEventListener("storage", handleStorage);

  return () => {
    window.removeEventListener(HOTELS_CHANGED_EVENT, handleEvent);
    window.removeEventListener("storage", handleStorage);
  };
}

