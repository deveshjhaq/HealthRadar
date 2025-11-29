import { useState, useEffect } from "react";
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import axios from "axios";
import { Toaster } from "@/components/ui/sonner";
import { toast } from "sonner";
import React from 'react';

import "@/App.css";
import LandingPage from "@/pages/LandingPage";
import AuthPage from "@/pages/AuthPage";
import PatientAuth from "@/pages/PatientAuth";
import BusinessAuth from "@/pages/BusinessAuth";
import Dashboard from "@/pages/Dashboard";
import ProviderProfile from "@/pages/ProviderProfile";
import BookingPage from "@/pages/BookingPage";
import LinkedServiceBooking from "@/pages/LinkedServiceBooking";
import SearchResults from "@/pages/SearchResults";
import ProviderDashboard from "@/pages/ProviderDashboard";
import HospitalDashboard from "@/pages/HospitalDashboard";
import AdminPanel from "@/pages/AdminPanel";
import AppointmentDetails from "@/pages/AppointmentDetails";
import ArticlesPage from "@/pages/ArticlesPage";
import ServicesPage from "@/pages/ServicesPage";
import PrivacyPolicy from "@/pages/PrivacyPolicy";
import TermsConditions from "@/pages/TermsConditions";
import RefundPolicy from "@/pages/RefundPolicy";
import AdminLayout from "@/pages/admin/AdminLayout";
import AdminDashboard from "@/pages/admin/AdminDashboard";
import ProvidersPending from "@/pages/admin/ProvidersPending";
import UsersManagement from "@/pages/admin/UsersManagement";
import FinanceRefunds from "@/pages/admin/FinanceRefunds";
import ContentManagement from "@/pages/admin/ContentManagement";
import SettingsPage from "@/pages/admin/SettingsPage";
import HospitalsManagement from "@/pages/admin/HospitalsManagement";
import AppointmentsManagement from "@/pages/admin/AppointmentsManagement";
import AnalyticsPage from "@/pages/admin/AnalyticsPage";
import FAQsManagement from "@/pages/admin/FAQsManagement";
import SupportTickets from "@/pages/admin/SupportTickets";
import PatientDashboard from "@/pages/PatientDashboard";
import HealthAlarmsPage from "@/pages/HealthAlarmsPage";
import BloodBankPage from "@/pages/BloodBankPage";
import ProfilePage from "@/pages/ProfilePage";
import { LanguageProvider } from "@/contexts/LanguageContext";
import { ThemeProvider } from "@/contexts/ThemeContext";

const BACKEND_URL = process.env.REACT_APP_BACKEND_URL;
export const API = `${BACKEND_URL}/api`;

// Axios interceptor for auth
axios.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export const AuthContext = React.createContext();

function App() {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    checkAuth();
  }, []);

  const checkAuth = async () => {
    const token = localStorage.getItem('token');
    if (!token) {
      setLoading(false);
      return;
    }

    try {
      const response = await axios.get(`${API}/auth/me`);
      setUser(response.data);
    } catch (error) {
      localStorage.removeItem('token');
      console.error('Auth check failed:', error);
    } finally {
      setLoading(false);
    }
  };

  const login = async (email, password) => {
    try {
      const response = await axios.post(`${API}/auth/login`, { email, password });
      localStorage.setItem('token', response.data.token);
      setUser(response.data.user);
      toast.success('Login successful!');
      return true;
    } catch (error) {
      const errorMsg = error.response?.data?.detail 
        ? (typeof error.response.data.detail === 'string' 
            ? error.response.data.detail 
            : 'Login failed')
        : 'Login failed';
      toast.error(errorMsg);
      console.error('Login error:', error.response?.data);
      return false;
    }
  };

  const register = async (userData) => {
    try {
      const response = await axios.post(`${API}/auth/register`, userData);
      localStorage.setItem('token', response.data.token);
      setUser(response.data.user);
      toast.success('Registration successful!');
      return true;
    } catch (error) {
      const errorMsg = error.response?.data?.detail 
        ? (typeof error.response.data.detail === 'string' 
            ? error.response.data.detail 
            : 'Registration failed')
        : 'Registration failed';
      toast.error(errorMsg);
      console.error('Registration error:', error.response?.data);
      return false;
    }
  };

  const logout = () => {
    localStorage.removeItem('token');
    setUser(null);
    toast.success('Logged out successfully');
  };

  // Dashboard routing based on role
  const getDashboardRoute = () => {
    if (!user) return <Navigate to="/auth" />;
    
    if (user.role === 'admin') {
      return <Navigate to="/admin" />;
    } else if (user.role === 'hospital') {
      return <HospitalDashboard />;
    } else if (['doctor', 'dentist', 'lab', 'ultrasound', 'other_service'].includes(user.role)) {
      return <ProviderDashboard />;
    } else if (user.role === 'end_user') {
      return <PatientDashboard />;
    } else {
      return <Dashboard />;
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  return (
    <ThemeProvider>
      <LanguageProvider>
        <AuthContext.Provider value={{ user, login, register, logout }}>
          <div className="App">
            <BrowserRouter>
              <Routes>
              <Route path="/" element={<LandingPage />} />
              <Route path="/auth" element={<AuthPage />} />
              <Route path="/auth/patient" element={<PatientAuth />} />
              <Route path="/auth/business" element={<BusinessAuth />} />
              <Route path="/search" element={<SearchResults />} />
              <Route path="/services" element={<ServicesPage />} />
              <Route path="/articles" element={<ArticlesPage />} />
              {/* Admin routes */}
              <Route path="/admin" element={<AdminLayout />}>
                <Route index element={<AdminDashboard />} />
                <Route path="providers/pending" element={<ProvidersPending />} />
                <Route path="users" element={<UsersManagement />} />
                <Route path="hospitals" element={<HospitalsManagement />} />
                <Route path="appointments" element={<AppointmentsManagement />} />
                <Route path="finance/refunds" element={<FinanceRefunds />} />
                <Route path="content" element={<ContentManagement />} />
                <Route path="analytics" element={<AnalyticsPage />} />
                {/* Backward compatibility alias */}
                <Route path="support" element={<Navigate to="support-tickets" replace />} />
                <Route path="faqs" element={<FAQsManagement />} />
                <Route path="support-tickets" element={<SupportTickets />} />
                <Route path="settings" element={<SettingsPage />} />
              </Route>
              <Route path="/articles/:id" element={<ArticlesPage />} />
              <Route path="/privacy" element={<PrivacyPolicy />} />
              <Route path="/terms" element={<TermsConditions />} />
              <Route path="/refund-policy" element={<RefundPolicy />} />
              <Route path="/health-alarms" element={user ? <HealthAlarmsPage /> : <Navigate to="/auth/patient" />} />
              <Route path="/blood-bank" element={<BloodBankPage />} />
              <Route path="/profile" element={user ? <ProfilePage /> : <Navigate to="/auth/patient" />} />
              <Route path="/provider/:id" element={<ProviderProfile />} />
              <Route path="/book/:providerId" element={user ? <BookingPage /> : <Navigate to="/auth/patient" />} />
              <Route path="/book-linked/:primaryProviderId" element={user ? <LinkedServiceBooking /> : <Navigate to="/auth/patient" />} />
              <Route path="/appointment/:appointmentId" element={user ? <AppointmentDetails /> : <Navigate to="/auth/patient" />} />
              <Route path="/dashboard" element={getDashboardRoute()} />
            </Routes>
          </BrowserRouter>
          <Toaster position="top-right" richColors />
        </div>
      </AuthContext.Provider>
    </LanguageProvider>
    </ThemeProvider>
  );
}

export default App;