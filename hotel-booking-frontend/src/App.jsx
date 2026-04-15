import { Routes, Route, Navigate, useLocation, useNavigate } from "react-router-dom";
import { useEffect, useState } from "react";
import { AuthProvider } from "./auth/AuthContext";
import { useAuth } from "./auth/AuthContext";
import ProtectedRoute from "./routes/ProtectedRoute";
import AdminProtectedRoute from "./routes/AdminProtectedRoute";
import SuperProtectedRoute from "./routes/SuperProtectedRoute";
import Footer from "./components/Footer";
import Navbar from "./components/Navbar";
import FloatingAiButton from "./components/FloatingAiButton";
import SmartSearchPanel from "./components/SmartSearchPanel";
import HomePage from "./pages/HomePage";
import HotelsPage from "./pages/HotelsPage";
import HotelDetailsPage from "./pages/HotelDetailsPage";
import RoomDetailsPage from "./pages/RoomDetailsPage";
import PaymentPage from "./pages/PaymentPage";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import AdminRegisterPage from "./pages/AdminRegisterPage";
import AdminDashboardPage from "./pages/AdminDashboardPage";
import AdminHotelPage from "./pages/AdminHotelPage";
import AdminRoomsPage from "./pages/AdminRoomsPage";
import AdminBookingsPage from "./pages/AdminBookingsPage";
import SuperRegisterPage from "./pages/SuperRegisterPage";
import SuperDashboardPage from "./pages/SuperDashboardPage";
import SuperAdminApprovalsPage from "./pages/SuperAdminApprovalsPage";
import SuperHotelsPage from "./pages/SuperHotelsPage";
import SuperHotelCategoriesPage from "./pages/SuperHotelCategoriesPage";
import SuperLoginPage from "./pages/SuperLoginPage";
import ForgotPasswordPage from "./pages/ForgotPasswordPage";
import BookingsPage from "./pages/BookingsPage";
import ProfilePage from "./pages/ProfilePage";
import SmartSearchPage from "./pages/SmartSearchPage";
import AboutUsPage from "./pages/AboutUsPage";
import AdminLayout from "./layouts/AdminLayout";
import SuperLayout from "./layouts/SuperLayout";

function SmartSearchEntry({ showButton }) {
  const { isAuthenticated } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [isOpen, setIsOpen] = useState(false);

  useEffect(() => {
    if (location.pathname !== "/") {
      setIsOpen(false);
    }
  }, [location.pathname]);

  useEffect(() => {
    if (!isAuthenticated) return;
    const params = new URLSearchParams(location.search);
    if (params.get("openSmartSearch") !== "1") return;

    setIsOpen(true);
    params.delete("openSmartSearch");
    const nextSearch = params.toString();
    navigate(
      { pathname: location.pathname, search: nextSearch ? `?${nextSearch}` : "" },
      { replace: true },
    );
  }, [isAuthenticated, location.pathname, location.search, navigate]);

  function handleOpen() {
    if (!isAuthenticated) {
      const redirect = "/?openSmartSearch=1";
      navigate(`/login?redirect=${encodeURIComponent(redirect)}`);
      return;
    }
    setIsOpen(true);
  }

  return (
    <>
      {showButton ? <FloatingAiButton onClick={handleOpen} /> : null}
      <SmartSearchPanel isOpen={isOpen} onClose={() => setIsOpen(false)} />
    </>
  );
}

function App() {
  const location = useLocation();
  const isAdminRoute = location.pathname.startsWith("/admin");
  const isSuperRoute = location.pathname.startsWith("/super");
  const isBackOfficeRoute = isAdminRoute || isSuperRoute;
  const [showSmartSearchButton, setShowSmartSearchButton] = useState(false);
  const showFooter =
    !isBackOfficeRoute &&
    !["/login", "/register", "/register/admin", "/forgot-password"].includes(location.pathname);

  useEffect(() => {
    if (location.pathname !== "/") {
      setShowSmartSearchButton(false);
      return undefined;
    }

    let observer = null;
    let rafId = null;

    function attachObserver() {
      const target = document.getElementById("home");
      if (!target) {
        rafId = window.requestAnimationFrame(attachObserver);
        return;
      }

      observer = new IntersectionObserver(
        ([entry]) => {
          const visible = Boolean(entry?.isIntersecting) && (entry?.intersectionRatio ?? 0) > 0.05;
          setShowSmartSearchButton(visible);
        },
        { threshold: [0, 0.05, 0.2, 0.4, 0.6, 0.8, 1] },
      );

      observer.observe(target);
    }

    attachObserver();

    return () => {
      if (rafId) {
        window.cancelAnimationFrame(rafId);
      }
      if (observer) {
        observer.disconnect();
      }
    };
  }, [location.pathname]);

  return (
    <AuthProvider>
      <div className="app-shell">
        {!isBackOfficeRoute && (
          <>
            <div className="ambient ambient-one" />
            <div className="ambient ambient-two" />
            <div className="ambient ambient-three" />
          </>
        )}
        {!isBackOfficeRoute && <Navbar />}
        <main>
          <Routes>
            <Route path="/" element={<HomePage />} />
            <Route
              path="/hotels"
              element={
                <ProtectedRoute>
                  <HotelsPage />
                </ProtectedRoute>
              }
            />
            <Route path="/about" element={<AboutUsPage />} />
            <Route
              path="/hotels/:hotelId"
              element={
                <ProtectedRoute>
                  <HotelDetailsPage />
                </ProtectedRoute>
              }
            />
            <Route
              path="/hotels/:hotelId/rooms/:roomId"
              element={
                <ProtectedRoute>
                  <RoomDetailsPage />
                </ProtectedRoute>
              }
            />
            <Route
              path="/payments/:bookingId"
              element={
                <ProtectedRoute>
                  <PaymentPage />
                </ProtectedRoute>
              }
            />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route path="/register/admin" element={<AdminRegisterPage />} />
            <Route path="/register/super" element={<Navigate to="/super/register" replace />} />
            <Route path="/forgot-password" element={<ForgotPasswordPage />} />
            <Route path="/super/login" element={<SuperLoginPage />} />
            <Route path="/super/register" element={<SuperRegisterPage />} />
            <Route
              path="/assistant"
              element={
                <ProtectedRoute>
                  <SmartSearchPage />
                </ProtectedRoute>
              }
            />
            <Route
              path="/smart-search"
              element={
                <ProtectedRoute>
                  <SmartSearchPage />
                </ProtectedRoute>
              }
            />
            <Route
              path="/bookings"
              element={
                <ProtectedRoute>
                  <BookingsPage />
                </ProtectedRoute>
              }
            />
            <Route
              path="/profile"
              element={
                <ProtectedRoute>
                  <ProfilePage />
                </ProtectedRoute>
              }
            />
            <Route
              path="/admin/dashboard"
              element={
                <AdminProtectedRoute>
                  <AdminLayout>
                    <AdminDashboardPage />
                  </AdminLayout>
                </AdminProtectedRoute>
              }
            />
            <Route
              path="/admin/hotel-details"
              element={
                <AdminProtectedRoute>
                  <AdminLayout>
                    <AdminHotelPage />
                  </AdminLayout>
                </AdminProtectedRoute>
              }
            />
            <Route
              path="/admin/rooms"
              element={
                <AdminProtectedRoute>
                  <AdminLayout>
                    <AdminRoomsPage />
                  </AdminLayout>
                </AdminProtectedRoute>
              }
            />
            <Route
              path="/admin/bookings"
              element={
                <AdminProtectedRoute>
                  <AdminLayout>
                    <AdminBookingsPage />
                  </AdminLayout>
                </AdminProtectedRoute>
              }
            />
            <Route
              path="/super/dashboard"
              element={
                <SuperProtectedRoute>
                  <SuperLayout>
                    <SuperDashboardPage />
                  </SuperLayout>
                </SuperProtectedRoute>
              }
            />
            <Route
              path="/super/hotels"
              element={
                <SuperProtectedRoute>
                  <SuperLayout>
                    <SuperHotelsPage />
                  </SuperLayout>
                </SuperProtectedRoute>
              }
            />
            <Route
              path="/super/categories"
              element={
                <SuperProtectedRoute>
                  <SuperLayout>
                    <SuperHotelCategoriesPage />
                  </SuperLayout>
                </SuperProtectedRoute>
              }
            />
            <Route
              path="/super/admin-approvals"
              element={
                <SuperProtectedRoute>
                  <SuperLayout>
                    <SuperAdminApprovalsPage />
                  </SuperLayout>
                </SuperProtectedRoute>
              }
            />
          </Routes>
        </main>
        {showFooter && <Footer />}
        {!isBackOfficeRoute && <SmartSearchEntry showButton={showSmartSearchButton} />}
      </div>
    </AuthProvider>
  );
}

export default App;
