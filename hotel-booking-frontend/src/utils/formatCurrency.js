export function formatINR(amount, options = {}) {
  const numeric = typeof amount === "string" ? Number(amount) : amount;
  if (!Number.isFinite(numeric)) return null;

  const { maximumFractionDigits = 0, minimumFractionDigits = 0 } = options;

  return new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    maximumFractionDigits,
    minimumFractionDigits,
  }).format(numeric);
}

