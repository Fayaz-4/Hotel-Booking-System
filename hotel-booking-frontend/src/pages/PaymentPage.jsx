import { useEffect, useMemo, useState } from "react";
import { Link, useLocation, useParams } from "react-router-dom";
import { getBookingById } from "../api/bookingsApi";
import { createPaymentOrder, verifyPayment } from "../api/paymentsApi";
import { formatINR } from "../utils/formatCurrency";

const RAZORPAY_SRC = "https://checkout.razorpay.com/v1/checkout.js";

function loadRazorpayScript() {
  if (document.querySelector(`script[src="${RAZORPAY_SRC}"]`)) {
    return Promise.resolve(true);
  }

  return new Promise((resolve) => {
    const script = document.createElement("script");
    script.src = RAZORPAY_SRC;
    script.async = true;
    script.onload = () => resolve(true);
    script.onerror = () => resolve(false);
    document.body.appendChild(script);
  });
}

function formatDate(dateValue) {
  if (!dateValue) return "";
  const date = new Date(dateValue);
  if (Number.isNaN(date.getTime())) return "";
  return date.toLocaleDateString();
}

function PaymentPage() {
  const { bookingId } = useParams();
  const location = useLocation();
  const [booking, setBooking] = useState(() => location.state?.booking ?? null);
  const [loading, setLoading] = useState(!location.state?.booking);
  const [error, setError] = useState("");
  const [paymentError, setPaymentError] = useState("");
  const [paymentStatus, setPaymentStatus] = useState(null);
  const [payLoading, setPayLoading] = useState(false);
  const [order, setOrder] = useState(null);
  const [scriptReady, setScriptReady] = useState(false);

  useEffect(() => {
    let isMounted = true;

    async function fetchBooking() {
      if (!bookingId) return;
      try {
        if (!booking) {
          setLoading(true);
        }
        const data = await getBookingById(bookingId);
        if (isMounted) {
          setBooking(data);
        }
      } catch (err) {
        if (isMounted) {
          setError("Unable to load booking details.");
        }
      } finally {
        if (isMounted) {
          setLoading(false);
        }
      }
    }

    fetchBooking();

    return () => {
      isMounted = false;
    };
  }, [bookingId]);

  const bookingSummary = useMemo(() => {
    if (!booking) return null;
    return {
      hotelName: booking.hotelName || "Hotel booking",
      roomType: booking.roomType || "Room",
      checkIn: formatDate(booking.checkInDate),
      checkOut: formatDate(booking.checkOutDate),
      guests: booking.guests,
      totalAmount: booking.totalAmount,
      formattedTotalAmount: formatINR(booking.totalAmount, { maximumFractionDigits: 2 }),
    };
  }, [booking]);

  const paymentMethods = [
    { key: "card", label: "Card", description: "Visa, Mastercard, RuPay", icon: "bi-credit-card-2-front" },
    { key: "upi", label: "UPI", description: "Google Pay, PhonePe, Paytm", icon: "bi-phone" },
    { key: "netbanking", label: "Netbanking", description: "All major banks", icon: "bi-bank" },
  ];

  useEffect(() => {
    let active = true;
    loadRazorpayScript().then((ready) => {
      if (active) {
        setScriptReady(ready);
      }
    });
    return () => {
      active = false;
    };
  }, []);

  async function handlePayment() {
    setPaymentError("");
    setPaymentStatus(null);

    if (!bookingId) {
      setPaymentError("Missing booking information.");
      return;
    }

    if (!scriptReady || !window.Razorpay) {
      setPaymentError("Payment gateway is not ready. Please refresh and try again.");
      return;
    }

    try {
      setPayLoading(true);
      const createdOrder = await createPaymentOrder(Number(bookingId));
      setOrder(createdOrder);

      const options = {
        key: createdOrder.keyId,
        amount: createdOrder.amount,
        currency: createdOrder.currency || "INR",
        name: bookingSummary?.hotelName || "Hotel booking",
        description: `Booking #${createdOrder.bookingId}`,
        order_id: createdOrder.orderId,
        handler: async (response) => {
          try {
            const verification = await verifyPayment({
              bookingId: createdOrder.bookingId,
              orderId: response.razorpay_order_id,
              paymentId: response.razorpay_payment_id,
              signature: response.razorpay_signature,
            });
            setPaymentStatus(verification);
          } catch (err) {
            setPaymentError(err.message || "Payment verification failed.");
          }
        },
        theme: {
          color: "#ff8a7a",
        },
      };

      const gateway = new window.Razorpay(options);
      gateway.on("payment.failed", (response) => {
        setPaymentError(response?.error?.description || "Payment failed. Please try again.");
      });
      gateway.open();
    } catch (err) {
      setPaymentError(err.message || "Unable to start payment.");
    } finally {
      setPayLoading(false);
    }
  }

  if (loading) {
    return <p className="container text-center mt-5">Loading payment details...</p>;
  }

  if (error) {
    return <div className="container alert alert-danger mt-5">{error}</div>;
  }

  if (!bookingSummary) {
    return (
      <div className="container mt-5">
        <div className="alert alert-warning">Payment details are unavailable.</div>
        <Link to="/hotels" className="btn hero-primary-btn">
          Back to hotels
        </Link>
      </div>
    );
  }

  return (
    <div className="content-section payment-page">
      <div className="container">
        <div className="section-heading">
          <h1 className="section-title">Complete your payment</h1>
          <p className="section-copy">
            Secure payment is processed via Razorpay and connected to your booking.
          </p>
        </div>

        <div className="row g-4">
          <div className="col-lg-8 mx-auto">
            <div className="glass-card p-4 mb-4">
              <h2 className="h5 mb-3">Booking summary</h2>
              <div className="payment-summary-grid">
                <div>
                  <p className="text-secondary mb-1">Hotel</p>
                  <p className="fw-semibold mb-0">{bookingSummary.hotelName}</p>
                </div>
                <div>
                  <p className="text-secondary mb-1">Room type</p>
                  <p className="fw-semibold mb-0">{bookingSummary.roomType}</p>
                </div>
                <div>
                  <p className="text-secondary mb-1">Check-in</p>
                  <p className="fw-semibold mb-0">{bookingSummary.checkIn || "-"}</p>
                </div>
                <div>
                  <p className="text-secondary mb-1">Check-out</p>
                  <p className="fw-semibold mb-0">{bookingSummary.checkOut || "-"}</p>
                </div>
                <div>
                  <p className="text-secondary mb-1">Guests</p>
                  <p className="fw-semibold mb-0">{bookingSummary.guests}</p>
                </div>
                <div>
                  <p className="text-secondary mb-1">Total amount</p>
                  <p className="fw-semibold mb-0">{bookingSummary.formattedTotalAmount ?? "-"}</p>
                </div>
              </div>
            </div>

            <div className="glass-card p-4">
              <h3 className="h5 mb-2">Payment methods</h3>
              <p className="text-secondary mb-3">Select a method to proceed to payment.</p>

              {paymentStatus ? (
                <div className="payment-success-card">
                  <div className="alert alert-success mb-3">
                    {paymentStatus.message || "Payment verified successfully."}
                  </div>
                  <div className="payment-price">
                    <span>Paid via</span>
                    <strong>Razorpay</strong>
                  </div>
                  <div className="payment-price">
                    <span>Total paid</span>
                    <strong>{bookingSummary.formattedTotalAmount ?? "-"}</strong>
                  </div>
                  <p className="text-secondary mb-0">
                    Payment completed. You can manage the booking from My Bookings.
                  </p>
                  <Link to="/bookings" className="btn btn-link mt-3 payment-link">
                    View my bookings
                  </Link>
                </div>
              ) : (
                <div className="payment-method-list">
                  {paymentMethods.map((method) => (
                    <button
                      key={method.key}
                      type="button"
                      className="payment-method-item payment-method-button"
                      onClick={handlePayment}
                      disabled={payLoading}
                    >
                      <div className="payment-method-info">
                        <div className="payment-method-icon">
                          <i className={`bi ${method.icon}`} />
                        </div>
                        <div>
                          <p className="fw-semibold mb-1">{method.label}</p>
                          <p className="text-secondary mb-0">{method.description}</p>
                        </div>
                      </div>
                      <span className="search-badge">Razorpay</span>
                    </button>
                  ))}
                </div>
              )}

              {paymentError ? <div className="alert alert-danger mt-3">{paymentError}</div> : null}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default PaymentPage;
