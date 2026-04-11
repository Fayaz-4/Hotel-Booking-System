import jaipurImage from "../images/jaipur.jpg";
import udaipurImage from "../images/udaipur.avif";

export function resolveDestinationImage(destination) {
  const key = String(destination?.citySearchName || destination?.displayName || "")
    .trim()
    .toLowerCase();

  if (key === "jaipur") return jaipurImage;
  if (key === "udaipur") return udaipurImage;

  const raw = String(destination?.imageUrl || "").trim();
  return raw || "";
}

