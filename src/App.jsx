import React, { lazy, Suspense } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import './App.css';

import { LanguageProvider } from './context/LanguageContext';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ThemeProvider } from './context/ThemeContext';
import ProtectedRoute from './components/ProtectedRoute';

const PageLoader = () => (
  <div className="flex items-center justify-center min-h-screen bg-[#f7f9fc]">
    <div className="flex flex-col items-center gap-4">
      <div className="w-12 h-12 border-4 border-emerald-500 border-t-transparent rounded-full animate-spin"></div>
      <p className="text-[10px] font-black uppercase tracking-widest text-slate-400">Loading Module...</p>
    </div>
  </div>
);

// Public & Auth Pages
const Home = lazy(() => import('./landing/Home'));
const About = lazy(() => import('./landing/About'));
const Contact = lazy(() => import('./landing/Contact'));
const ServiceDetail = lazy(() => import('./landing/ServiceDetail'));
const PrivacyPolicy = lazy(() => import('./pages/PrivacyPolicy'));
const TermsAndConditions = lazy(() => import('./pages/TermsAndConditions'));
const RefundPolicy = lazy(() => import('./pages/RefundPolicy'));
const Login = lazy(() => import('./auth/Login'));
const RegisterWizard = lazy(() => import('./auth/RegisterWizard'));

// User Panel (BBPS & History only)
const RetailerLayout = lazy(() => import('./retailer/components/RetailerLayout'));
const BharatConnect = lazy(() => import('./retailer/pages/BharatConnect'));
const BbpsHistory = lazy(() => import('./retailer/pages/BbpsHistory'));

function SmartFallback() {
  const { user, loading } = useAuth();
  if (loading) {
    return <PageLoader />;
  }
  if (!user) {
    return <Navigate to="/login" replace />;
  }
  return <Navigate to="/dashboard" replace />;
}

function App() {
  return (
    <ThemeProvider>
      <AuthProvider>
        <LanguageProvider>
          <Router>
            <Suspense fallback={<PageLoader />}>
                <Routes>
                  {/* Public Landing & Info Routes */}
                  <Route path="/" element={<Home />} />
                  <Route path="/about" element={<About />} />
                  <Route path="/contact" element={<Contact />} />
                  <Route path="/services/:slug" element={<ServiceDetail />} />
                  <Route path="/privacy-policy" element={<PrivacyPolicy />} />
                  <Route path="/privacy" element={<PrivacyPolicy />} />
                  <Route path="/terms-and-conditions" element={<TermsAndConditions />} />
                  <Route path="/terms" element={<TermsAndConditions />} />
                  <Route path="/terms-of-service" element={<TermsAndConditions />} />
                  <Route path="/refund-policy" element={<RefundPolicy />} />
                  <Route path="/refund" element={<RefundPolicy />} />

                  {/* Auth Routes */}
                  <Route path="/portal" element={<Login />} />
                  <Route path="/portal/*" element={<Navigate to="/login" replace />} />
                  <Route path="/login" element={<Login />} />
                  <Route path="/register" element={<RegisterWizard />} />

                  {/* Protected User Panel Routes */}
                  <Route element={<ProtectedRoute><RetailerLayout /></ProtectedRoute>}>
                    <Route path="/dashboard" element={<BharatConnect />} />
                    <Route path="/bharat-connect" element={<BharatConnect />} />
                    <Route path="/bharat-connect/:categoryId" element={<BharatConnect />} />
                    <Route path="/bbps-history" element={<BbpsHistory />} />
                    <Route path="/reports/bbps" element={<BbpsHistory />} />
                  </Route>

                  {/* Global Catch-all */}
                  <Route path="*" element={<SmartFallback />} />
                </Routes>
              </Suspense>
            </Router>
          </LanguageProvider>
      </AuthProvider>
    </ThemeProvider>
  );
}

export default App;
