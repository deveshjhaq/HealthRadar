import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Users, UserCheck, Calendar, Activity, TrendingUp, Clock, DollarSign, Sun, Moon, Bell, CheckCircle, XCircle, FileText, Eye, AlertCircle } from 'lucide-react';
import { LineChart, Line, BarChart, Bar, PieChart, Pie, Cell, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import { useTheme } from '@/contexts/ThemeContext';
import { toast } from 'sonner';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog';
import { Textarea } from '@/components/ui/textarea';
import { Label } from '@/components/ui/label';

const API = process.env.REACT_APP_API_URL || 'http://localhost:5000/api';

const AdminDashboard = () => {
  const navigate = useNavigate();
  const { theme, toggleTheme } = useTheme();
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [year, setYear] = useState(2025);
  const [pendingApprovals, setPendingApprovals] = useState([]);
  const [pendingArticles, setPendingArticles] = useState([]);
  const [auditLogs, setAuditLogs] = useState([]);
  const [showRejectDialog, setShowRejectDialog] = useState(false);
  const [showArticleRejectDialog, setShowArticleRejectDialog] = useState(false);
  const [rejectData, setRejectData] = useState({ providerId: '', reason: '' });
  const [articleRejectData, setArticleRejectData] = useState({ articleId: '', reason: '' });
  const [selectedArticle, setSelectedArticle] = useState(null);
  const [appointmentData, setAppointmentData] = useState([]);
  const [staffDistribution, setStaffDistribution] = useState([]);
  const [recentAppointments, setRecentAppointments] = useState([]);
  const [availableDoctors, setAvailableDoctors] = useState([]);

  useEffect(() => {
    fetchStats();
    fetchPendingData();
    fetchDashboardData();
  }, []);

  const fetchStats = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.get(`${API}/admin/stats`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      setStats(response.data);
    } catch (error) {
      console.error('Failed to fetch stats:', error);
    } finally {
      setLoading(false);
    }
  };

  const fetchPendingData = async () => {
    try {
      const token = localStorage.getItem('token');
      
      // Fetch pending approvals
      try {
        const approvalsRes = await axios.get(`${API}/admin/pending-approvals`, {
          headers: { Authorization: `Bearer ${token}` },
          params: { limit: 50 }
        });
        const data = approvalsRes.data;
        setPendingApprovals(Array.isArray(data.items) ? data.items : (Array.isArray(data) ? data : []));
      } catch (err) {
        console.error('Failed to fetch pending approvals:', err);
      }

      // Fetch pending articles
      try {
        const articlesRes = await axios.get(`${API}/admin/pending-articles`, {
          headers: { Authorization: `Bearer ${token}` }
        });
        setPendingArticles(articlesRes.data);
      } catch (err) {
        console.error('Failed to fetch pending articles:', err);
      }

      // Fetch audit logs
      try {
        const logsRes = await axios.get(`${API}/audit-logs`, {
          headers: { Authorization: `Bearer ${token}` }
        });
        setAuditLogs(logsRes.data);
      } catch (err) {
        console.error('Failed to fetch audit logs:', err);
      }
    } catch (error) {
      console.error('Failed to fetch pending data:', error);
    }
  };

  const fetchDashboardData = async () => {
    try {
      const token = localStorage.getItem('token');
      
      // Fetch appointment chart data
      try {
        const appointmentsRes = await axios.get(`${API}/admin/appointments/chart-data`, {
          headers: { Authorization: `Bearer ${token}` }
        });
        setAppointmentData(appointmentsRes.data || []);
      } catch (err) {
        console.error('Failed to fetch appointment data:', err);
      }

      // Fetch staff distribution
      try {
        const staffRes = await axios.get(`${API}/admin/staff/distribution`, {
          headers: { Authorization: `Bearer ${token}` }
        });
        setStaffDistribution(staffRes.data || []);
      } catch (err) {
        console.error('Failed to fetch staff distribution:', err);
      }

      // Fetch recent appointments
      try {
        const recentRes = await axios.get(`${API}/admin/appointments/recent`, {
          headers: { Authorization: `Bearer ${token}` }
        });
        setRecentAppointments(recentRes.data || []);
      } catch (err) {
        console.error('Failed to fetch recent appointments:', err);
      }

      // Fetch available doctors
      try {
        const doctorsRes = await axios.get(`${API}/admin/doctors/available`, {
          headers: { Authorization: `Bearer ${token}` }
        });
        setAvailableDoctors(doctorsRes.data || []);
      } catch (err) {
        console.error('Failed to fetch available doctors:', err);
      }
    } catch (error) {
      console.error('Failed to fetch dashboard data:', error);
    }
  };

  const handleApproveProvider = async (providerId) => {
    try {
      const token = localStorage.getItem('token');
      await axios.patch(`${API}/admin/providers/${providerId}/approve`, {}, {
        headers: { Authorization: `Bearer ${token}` }
      });
      toast.success('Provider approved successfully!');
      fetchPendingData();
    } catch (error) {
      toast.error('Failed to approve provider');
    }
  };

  const handleRejectProvider = async () => {
    if (!rejectData.reason || rejectData.reason.length < 10) {
      toast.error('Rejection reason must be at least 10 characters');
      return;
    }

    try {
      const token = localStorage.getItem('token');
      await axios.patch(
        `${API}/admin/providers/${rejectData.providerId}/reject?reason=${encodeURIComponent(rejectData.reason)}`,
        {},
        { headers: { Authorization: `Bearer ${token}` } }
      );
      toast.success('Provider rejected');
      setShowRejectDialog(false);
      setRejectData({ providerId: '', reason: '' });
      fetchPendingData();
    } catch (error) {
      toast.error('Failed to reject provider');
    }
  };

  const handleApproveArticle = async (articleId) => {
    try {
      const token = localStorage.getItem('token');
      await axios.patch(`${API}/admin/articles/${articleId}/approve`, {}, {
        headers: { Authorization: `Bearer ${token}` }
      });
      toast.success('Article approved successfully!');
      fetchPendingData();
    } catch (error) {
      toast.error('Failed to approve article');
    }
  };

  const handleRejectArticle = async () => {
    if (!articleRejectData.reason || articleRejectData.reason.length < 10) {
      toast.error('Rejection reason must be at least 10 characters');
      return;
    }

    try {
      const token = localStorage.getItem('token');
      await axios.patch(
        `${API}/admin/articles/${articleRejectData.articleId}/reject?reason=${encodeURIComponent(articleRejectData.reason)}`,
        {},
        { headers: { Authorization: `Bearer ${token}` } }
      );
      toast.success('Article rejected');
      setShowArticleRejectDialog(false);
      setArticleRejectData({ articleId: '', reason: '' });
      setSelectedArticle(null);
      fetchPendingData();
    } catch (error) {
      toast.error('Failed to reject article');
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-screen">
        <div className="animate-spin rounded-full h-16 w-16 border-t-2 border-b-2 border-blue-500"></div>
      </div>
    );
  }

  const getInitials = (name) => {
    return name.split(' ').map(n => n[0]).join('').toUpperCase();
  };

  const getStatusColor = (status) => {
    switch(status.toUpperCase()) {
      case 'SCHEDULED': return 'bg-green-500';
      case 'CONFIRMED': return 'bg-blue-500';
      case 'PENDING': return 'bg-yellow-500';
      case 'CANCELLED': return 'bg-red-500';
      default: return 'bg-gray-500';
    }
  };

  return (
    <div className={`min-h-screen p-6 ${theme === 'dark' ? 'bg-gradient-to-br from-gray-900 via-gray-800 to-gray-900 text-white' : 'bg-gradient-to-br from-gray-50 via-white to-gray-100 text-gray-900'}`}>
      {/* Header */}
      <div className="mb-8">
        <div className="flex items-center justify-between mb-2">
          <h1 className="text-3xl font-bold">Admin Dashboard</h1>
          <div className="flex items-center space-x-4">
            {/* Theme Toggle */}
            <Button
              variant="outline"
              size="icon"
              onClick={toggleTheme}
              className={theme === 'dark' ? 'border-gray-700 hover:bg-gray-800' : 'border-gray-300 hover:bg-gray-100'}
            >
              {theme === 'dark' ? <Sun className="w-5 h-5" /> : <Moon className="w-5 h-5" />}
            </Button>
            
            {/* Notification Bell */}
            <Button 
              variant="outline" 
              size="icon"
              className={`relative ${theme === 'dark' ? 'border-gray-700 hover:bg-gray-800' : 'border-gray-300 hover:bg-gray-100'}`}
            >
              <Bell className="w-5 h-5" />
              {(pendingApprovals.length + pendingArticles.length) > 0 && (
                <span className="absolute -top-1 -right-1 w-5 h-5 bg-red-500 text-white text-xs rounded-full flex items-center justify-center font-bold">
                  {pendingApprovals.length + pendingArticles.length}
                </span>
              )}
            </Button>

            {/* Year Selector */}
            <select 
              value={year} 
              onChange={(e) => setYear(e.target.value)}
              className={`rounded-lg px-4 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500 ${
                theme === 'dark' ? 'bg-gray-800 border-gray-700 text-white' : 'bg-white border-gray-300 text-gray-900'
              }`}
            >
              <option value="2023">2023</option>
              <option value="2024">2024</option>
              <option value="2025">2025</option>
            </select>
          </div>
        </div>
        <p className={theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}>Monitor your platform's performance and manage operations</p>
      </div>

      {/* Statistics Cards */}
      <div className="mb-8">
        <h2 className="text-xl font-semibold mb-4">Statistics</h2>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          {/* Patients Card */}
          <Card className={`border-none text-white hover:shadow-2xl transition-all ${
            theme === 'dark' ? 'bg-gradient-to-br from-blue-900 to-blue-800' : 'bg-gradient-to-br from-blue-500 to-blue-600'
          }`}>
            <CardContent className="p-6">
              <div className="flex items-center justify-between mb-2">
                <div className={`p-3 rounded-lg ${theme === 'dark' ? 'bg-blue-700' : 'bg-blue-400'}`}>
                  <Users className="w-8 h-8" />
                </div>
                <button className={`text-sm hover:text-white ${theme === 'dark' ? 'text-blue-300' : 'text-blue-100'}`}>
                  See Details
                </button>
              </div>
              <h3 className="text-4xl font-bold mb-1">{stats?.total_users || 0}</h3>
              <p className={theme === 'dark' ? 'text-blue-300' : 'text-blue-100'}>Total patients</p>
            </CardContent>
          </Card>

          {/* Doctors Card */}
          <Card className={`border-none text-white hover:shadow-2xl transition-all ${
            theme === 'dark' ? 'bg-gradient-to-br from-red-900 to-red-800' : 'bg-gradient-to-br from-red-500 to-red-600'
          }`}>
            <CardContent className="p-6">
              <div className="flex items-center justify-between mb-2">
                <div className={`p-3 rounded-lg ${theme === 'dark' ? 'bg-red-700' : 'bg-red-400'}`}>
                  <UserCheck className="w-8 h-8" />
                </div>
                <button className={`text-sm hover:text-white ${theme === 'dark' ? 'text-red-300' : 'text-red-100'}`}>
                  See Details
                </button>
              </div>
              <h3 className="text-4xl font-bold mb-1">{stats?.total_providers || 0}</h3>
              <p className={theme === 'dark' ? 'text-red-300' : 'text-red-100'}>Total doctors</p>
            </CardContent>
          </Card>

          {/* Appointments Card */}
          <Card className={`border-none text-white hover:shadow-2xl transition-all ${
            theme === 'dark' ? 'bg-gradient-to-br from-yellow-900 to-yellow-800' : 'bg-gradient-to-br from-yellow-500 to-yellow-600'
          }`}>
            <CardContent className="p-6">
              <div className="flex items-center justify-between mb-2">
                <div className={`p-3 rounded-lg ${theme === 'dark' ? 'bg-yellow-700' : 'bg-yellow-400'}`}>
                  <Calendar className="w-8 h-8" />
                </div>
                <button className={`text-sm hover:text-white ${theme === 'dark' ? 'text-yellow-300' : 'text-yellow-100'}`}>
                  See Details
                </button>
              </div>
              <h3 className="text-4xl font-bold mb-1">{stats?.total_appointments || 0}</h3>
              <p className={theme === 'dark' ? 'text-yellow-300' : 'text-yellow-100'}>Total appointments</p>
            </CardContent>
          </Card>

          {/* Consultation Card */}
          <Card className={`border-none text-white hover:shadow-2xl transition-all ${
            theme === 'dark' ? 'bg-gradient-to-br from-green-900 to-green-800' : 'bg-gradient-to-br from-green-500 to-green-600'
          }`}>
            <CardContent className="p-6">
              <div className="flex items-center justify-between mb-2">
                <div className={`p-3 rounded-lg ${theme === 'dark' ? 'bg-green-700' : 'bg-green-400'}`}>
                  <Activity className="w-8 h-8" />
                </div>
                <button className={`text-sm hover:text-white ${theme === 'dark' ? 'text-green-300' : 'text-green-100'}`}>
                  See Details
                </button>
              </div>
              <h3 className="text-4xl font-bold mb-1">{stats?.total_appointments || 0}</h3>
              <p className={theme === 'dark' ? 'text-green-300' : 'text-green-100'}>Total consultation</p>
            </CardContent>
          </Card>
        </div>
      </div>

      {/* Charts Section */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
        {/* Appointments Chart */}
        <Card className={`lg:col-span-2 ${theme === 'dark' ? 'bg-gray-800 border-gray-700 text-white' : 'bg-white border-gray-200'}`}>
          <CardHeader>
            <div className="flex items-center justify-between">
              <CardTitle>Appointments</CardTitle>
              <div className="flex items-center space-x-4 text-sm">
                <div className="flex items-center space-x-2">
                  <div className="w-3 h-3 bg-red-500 rounded-full"></div>
                  <span>Appointment</span>
                </div>
                <div className="flex items-center space-x-2">
                  <div className="w-3 h-3 bg-green-500 rounded-full"></div>
                  <span>Completed</span>
                </div>
              </div>
            </div>
          </CardHeader>
          <CardContent>
            {appointmentData.length === 0 ? (
              <div className="flex items-center justify-center h-[300px]">
                <p className={theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}>No appointment data available</p>
              </div>
            ) : (
              <ResponsiveContainer width="100%" height={300}>
                <BarChart data={appointmentData}>
                <CartesianGrid strokeDasharray="3 3" stroke={theme === 'dark' ? '#374151' : '#e5e7eb'} />
                <XAxis dataKey="month" stroke={theme === 'dark' ? '#9ca3af' : '#6b7280'} />
                <YAxis stroke={theme === 'dark' ? '#9ca3af' : '#6b7280'} />
                <Tooltip contentStyle={{ 
                  backgroundColor: theme === 'dark' ? '#1f2937' : '#ffffff', 
                  border: 'none', 
                  borderRadius: '8px',
                  color: theme === 'dark' ? '#ffffff' : '#000000'
                }} />
                <Bar dataKey="appointments" fill="#ef4444" radius={[8, 8, 0, 0]} />
                <Bar dataKey="completed" fill="#10b981" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
            )}
          </CardContent>
        </Card>

        {/* Summary Card */}
        <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700 text-white' : 'bg-white border-gray-200'}>
          <CardHeader>
            <CardTitle>Summary</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="flex items-center justify-center mb-6">
              <div className="relative w-48 h-48">
                <ResponsiveContainer>
                  <PieChart>
                    <Pie
                      data={[
                        { value: stats?.total_appointments || 0, color: '#3b82f6' },
                        { value: 0, color: '#10b981' }
                      ]}
                      cx="50%"
                      cy="50%"
                      innerRadius={60}
                      outerRadius={80}
                      dataKey="value"
                    >
                      <Cell fill="#3b82f6" />
                      <Cell fill="#10b981" />
                    </Pie>
                  </PieChart>
                </ResponsiveContainer>
                <div className="absolute inset-0 flex items-center justify-center">
                  <Activity className="w-12 h-12 text-blue-400" />
                </div>
              </div>
            </div>
            <div className="space-y-3">
              <div className={`flex items-center justify-between p-3 rounded-lg ${theme === 'dark' ? 'bg-gray-700' : 'bg-gray-100'}`}>
                <div className="flex items-center space-x-3">
                  <div className="w-3 h-3 bg-blue-500 rounded-full"></div>
                  <span className="text-sm">{stats?.total_appointments || 0} Appointments</span>
                </div>
                <span className="text-sm font-semibold">{stats?.total_appointments > 0 ? '100' : '0'}%</span>
              </div>
              <div className={`flex items-center justify-between p-3 rounded-lg ${theme === 'dark' ? 'bg-gray-700' : 'bg-gray-100'}`}>
                <div className="flex items-center space-x-3">
                  <div className="w-3 h-3 bg-green-500 rounded-full"></div>
                  <span className="text-sm">0 Completed</span>
                </div>
                <span className="text-sm font-semibold">0%</span>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Staff Distribution and Available Doctors */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
        {/* Staff Distribution */}
        <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700 text-white' : 'bg-white border-gray-200'}>
          <CardHeader>
            <CardTitle>Staff Distribution</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="flex items-center justify-center mb-4">
              <ResponsiveContainer width="100%" height={200}>
                <PieChart>
                  <Pie
                    data={staffDistribution}
                    cx="50%"
                    cy="50%"
                    innerRadius={50}
                    outerRadius={80}
                    dataKey="value"
                  >
                    {staffDistribution.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={entry.color} />
                    ))}
                  </Pie>
                </PieChart>
              </ResponsiveContainer>
            </div>
            <div className="text-center mb-4">
              <h3 className="text-3xl font-bold">{stats?.total_providers || 0}</h3>
              <p className={`text-sm ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>Staffs</p>
            </div>
            <div className="space-y-2">
              <div className="flex items-center justify-between text-sm">
                <span>Hospital Staff to Patient Ratio</span>
              </div>
              <div className={`flex items-center justify-between text-xs ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>
                <span>
                  {stats?.total_providers > 0 && stats?.total_users > 0
                    ? `1 Staff : ${Math.round(stats.total_users / stats.total_providers)} Patients`
                    : 'No data available'}
                </span>
              </div>
            </div>
          </CardContent>
        </Card>

        {/* Available Doctors */}
        <Card className={`lg:col-span-2 ${theme === 'dark' ? 'bg-gray-800 border-gray-700 text-white' : 'bg-white border-gray-200'}`}>
          <CardHeader>
            <div className="flex items-center justify-between">
              <CardTitle>Available Doctors</CardTitle>
              <button className="text-sm text-blue-400 hover:text-blue-300">View all</button>
            </div>
          </CardHeader>
          <CardContent>
            <div className="space-y-3">
              {availableDoctors.length === 0 ? (
                <div className="text-center py-8">
                  <p className={theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}>No doctors available</p>
                </div>
              ) : (
                availableDoctors.map((doctor, index) => (
                  <div key={doctor.id || index} className={`flex items-center space-x-4 p-4 rounded-lg hover:shadow-md transition-all cursor-pointer ${
                    theme === 'dark' ? 'bg-gray-700 hover:bg-gray-600' : 'bg-gray-50 hover:bg-gray-100'
                  }`}>
                    <div className={`w-12 h-12 bg-gradient-to-br ${
                      index % 3 === 0 ? 'from-blue-500 to-blue-600' : 
                      index % 3 === 1 ? 'from-purple-500 to-purple-600' : 
                      'from-green-500 to-green-600'
                    } rounded-full flex items-center justify-center text-white font-bold text-lg`}>
                      {getInitials(doctor.name || doctor.fullName || 'Dr')}
                    </div>
                    <div className="flex-1">
                      <h4 className="font-semibold">{doctor.name || doctor.fullName}</h4>
                      <p className={`text-sm ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>
                        {doctor.specialty || doctor.role}
                      </p>
                    </div>
                    <div className="text-right">
                      <p className={`text-xs ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>Available Time</p>
                      <p className="text-sm font-medium">{doctor.availableTime || '09:00 - 17:00'}</p>
                    </div>
                  </div>
                ))
              )}
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Recent Appointments Table */}
      <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700 text-white' : 'bg-white border-gray-200'}>
        <CardHeader>
          <div className="flex items-center justify-between">
            <CardTitle>Recent Appointments</CardTitle>
            <button className="text-sm text-blue-400 hover:text-blue-300">View all</button>
          </div>
        </CardHeader>
        <CardContent>
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className={`border-b ${theme === 'dark' ? 'border-gray-700' : 'border-gray-200'}`}>
                  <th className={`text-left py-3 px-4 text-sm font-semibold ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>INFO</th>
                  <th className={`text-left py-3 px-4 text-sm font-semibold ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>DATE</th>
                  <th className={`text-left py-3 px-4 text-sm font-semibold ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>TIME</th>
                  <th className={`text-left py-3 px-4 text-sm font-semibold ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>DOCTOR</th>
                  <th className={`text-left py-3 px-4 text-sm font-semibold ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>STATUS</th>
                  <th className={`text-left py-3 px-4 text-sm font-semibold ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>ACTIONS</th>
                </tr>
              </thead>
              <tbody>
                {recentAppointments.length === 0 ? (
                  <tr>
                    <td colSpan="6" className="py-8 text-center">
                      <p className={theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}>No recent appointments</p>
                    </td>
                  </tr>
                ) : (
                  recentAppointments.map((appointment) => (
                    <tr key={appointment.id} className={`border-b transition-colors ${
                      theme === 'dark' ? 'border-gray-700 hover:bg-gray-700' : 'border-gray-200 hover:bg-gray-50'
                    }`}>
                    <td className="py-4 px-4">
                      <div className="flex items-center space-x-3">
                        <div className="w-10 h-10 bg-gradient-to-br from-pink-500 to-pink-600 rounded-full flex items-center justify-center text-white font-bold">
                          {getInitials(appointment.patientName)}
                        </div>
                        <div>
                          <p className="font-semibold text-sm">{appointment.patientName}</p>
                          <p className={`text-xs ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>{appointment.gender}</p>
                        </div>
                      </div>
                    </td>
                    <td className="py-4 px-4 text-sm">{appointment.date}</td>
                    <td className="py-4 px-4 text-sm">{appointment.time}</td>
                    <td className="py-4 px-4">
                      <div className="flex items-center space-x-3">
                        <div className="w-10 h-10 bg-gradient-to-br from-orange-500 to-orange-600 rounded-full flex items-center justify-center text-white font-bold text-sm">
                          {getInitials(appointment.doctor)}
                        </div>
                        <div>
                          <p className="font-semibold text-sm">{appointment.doctor}</p>
                          <p className={`text-xs ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>{appointment.specialty}</p>
                        </div>
                      </div>
                    </td>
                    <td className="py-4 px-4">
                      <span className={`inline-flex items-center px-3 py-1 rounded-full text-xs font-semibold ${getStatusColor(appointment.status)} text-white`}>
                        {appointment.status}
                      </span>
                    </td>
                    <td className="py-4 px-4">
                      <div className="flex items-center space-x-2">
                        <button className="text-blue-400 hover:text-blue-300 text-sm font-medium">View</button>
                        <button className={`text-sm font-medium ${theme === 'dark' ? 'text-gray-400 hover:text-white' : 'text-gray-600 hover:text-gray-900'}`}>
                          See All
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
                )}
              </tbody>
            </table>
          </div>
        </CardContent>
      </Card>

      {/* Tabbed Sections for Pending Approvals, Articles & Audit Logs */}
      <Tabs defaultValue="overview" className="mt-8">
        <TabsList className={theme === 'dark' ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-300'}>
          <TabsTrigger value="overview">Overview</TabsTrigger>
          <TabsTrigger value="approvals">
            Pending Approvals {pendingApprovals.length > 0 && `(${pendingApprovals.length})`}
          </TabsTrigger>
          <TabsTrigger value="articles">
            Pending Articles {pendingArticles.length > 0 && `(${pendingArticles.length})`}
          </TabsTrigger>
          <TabsTrigger value="audit">Audit Logs</TabsTrigger>
        </TabsList>

        {/* Overview Tab - Remains visible */}
        <TabsContent value="overview">
          <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700 text-white' : 'bg-white border-gray-200'}>
            <CardHeader>
              <CardTitle>System Overview</CardTitle>
            </CardHeader>
            <CardContent>
              <p className={theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}>
                All systems operational. Use the tabs above to manage pending approvals, articles, and view audit logs.
              </p>
            </CardContent>
          </Card>
        </TabsContent>

        {/* Pending Approvals Tab */}
        <TabsContent value="approvals">
          <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700 text-white' : 'bg-white border-gray-200'}>
            <CardHeader>
              <CardTitle className="flex items-center">
                <Clock className="w-5 h-5 mr-2 text-yellow-600" />
                Pending Provider Approvals
              </CardTitle>
            </CardHeader>
            <CardContent>
              {pendingApprovals.length === 0 ? (
                <div className="text-center py-8">
                  <CheckCircle className={`w-12 h-12 mx-auto mb-4 ${theme === 'dark' ? 'text-gray-600' : 'text-gray-400'}`} />
                  <p className={theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}>No pending approvals</p>
                </div>
              ) : (
                <div className="space-y-6">
                  {pendingApprovals.map(({ provider, documents }) => (
                    <Card key={provider.id} className={`border-2 ${theme === 'dark' ? 'bg-gray-700 border-yellow-600' : 'bg-yellow-50 border-yellow-300'}`}>
                      <CardContent className="p-6">
                        <div className="space-y-4">
                          <div className="flex items-start justify-between">
                            <div className="flex-1">
                              <div className="flex items-center space-x-2 mb-2">
                                <h3 className="text-lg font-bold">{provider.name}</h3>
                                <Badge className="capitalize">{provider.service_type}</Badge>
                                <Badge variant="secondary">Pending</Badge>
                              </div>
                              <div className="grid grid-cols-2 gap-2 text-sm">
                                <p><strong>Location:</strong> {provider.location}</p>
                                <p><strong>Specialty:</strong> {provider.specialty || 'N/A'}</p>
                                <p><strong>Experience:</strong> {provider.experience_years || 'N/A'} years</p>
                                <p><strong>Fees:</strong> ₹{provider.fees || 'N/A'}</p>
                                <p className="col-span-2"><strong>Address:</strong> {provider.address}</p>
                              </div>
                            </div>
                          </div>

                          {/* Documents */}
                          {documents && documents.length > 0 && (
                            <div>
                              <h4 className="font-semibold mb-3 flex items-center">
                                <FileText className="w-4 h-4 mr-2" />
                                Documents ({documents.length})
                              </h4>
                              <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                                {documents.map((doc) => (
                                  <Card key={doc.id} className={theme === 'dark' ? 'bg-gray-600' : 'bg-gray-100'}>
                                    <CardContent className="p-3">
                                      <p className="font-medium text-sm capitalize">
                                        {doc.doc_type.replace(/_/g, ' ')}
                                      </p>
                                      <a
                                        href={doc.file_url}
                                        target="_blank"
                                        rel="noopener noreferrer"
                                        className="text-xs text-blue-500 hover:underline"
                                      >
                                        View Document →
                                      </a>
                                    </CardContent>
                                  </Card>
                                ))}
                              </div>
                            </div>
                          )}

                          {/* Action Buttons */}
                          <div className="flex items-center space-x-3 pt-4 border-t">
                            <Button
                              onClick={() => handleApproveProvider(provider.id)}
                              className="flex-1 bg-green-600 hover:bg-green-700"
                            >
                              <CheckCircle className="w-4 h-4 mr-2" />
                              Approve
                            </Button>
                            <Dialog open={showRejectDialog && rejectData.providerId === provider.id} onOpenChange={(open) => !open && setRejectData({ providerId: '', reason: '' })}>
                              <DialogTrigger asChild>
                                <Button
                                  variant="destructive"
                                  className="flex-1"
                                  onClick={() => {
                                    setRejectData({ providerId: provider.id, reason: '' });
                                    setShowRejectDialog(true);
                                  }}
                                >
                                  <XCircle className="w-4 h-4 mr-2" />
                                  Reject
                                </Button>
                              </DialogTrigger>
                              <DialogContent className={theme === 'dark' ? 'bg-gray-800 text-white border-gray-700' : 'bg-white'}>
                                <DialogHeader>
                                  <DialogTitle>Reject Provider</DialogTitle>
                                  <DialogDescription>
                                    Provide a detailed reason for rejection (minimum 10 characters)
                                  </DialogDescription>
                                </DialogHeader>
                                <div className="space-y-4">
                                  <div>
                                    <Label>Rejection Reason *</Label>
                                    <Textarea
                                      value={rejectData.reason}
                                      onChange={(e) => setRejectData({ ...rejectData, reason: e.target.value })}
                                      placeholder="e.g., Documents are unclear, license expired..."
                                      rows={4}
                                      className={theme === 'dark' ? 'bg-gray-700 border-gray-600' : ''}
                                    />
                                  </div>
                                  <Button
                                    onClick={handleRejectProvider}
                                    variant="destructive"
                                    className="w-full"
                                    disabled={rejectData.reason.length < 10}
                                  >
                                    Confirm Rejection
                                  </Button>
                                </div>
                              </DialogContent>
                            </Dialog>
                          </div>
                        </div>
                      </CardContent>
                    </Card>
                  ))}
                </div>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        {/* Pending Articles Tab */}
        <TabsContent value="articles">
          <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700 text-white' : 'bg-white border-gray-200'}>
            <CardHeader>
              <CardTitle className="flex items-center">
                <FileText className="w-5 h-5 mr-2 text-blue-600" />
                Pending Health Articles
              </CardTitle>
            </CardHeader>
            <CardContent>
              {pendingArticles.length === 0 ? (
                <div className="text-center py-8">
                  <CheckCircle className={`w-12 h-12 mx-auto mb-4 ${theme === 'dark' ? 'text-gray-600' : 'text-gray-400'}`} />
                  <p className={theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}>No pending articles</p>
                </div>
              ) : (
                <div className="space-y-6">
                  {pendingArticles.map((article) => (
                    <Card key={article.id} className={`border-2 ${theme === 'dark' ? 'bg-gray-700 border-blue-600' : 'bg-blue-50 border-blue-300'}`}>
                      <CardContent className="p-6">
                        <div className="space-y-4">
                          <div className="flex items-start justify-between">
                            <div className="flex-1">
                              <div className="flex items-center space-x-2 mb-2">
                                <h3 className="text-xl font-bold">{article.title}</h3>
                                <Badge className="capitalize">{article.category}</Badge>
                              </div>
                              <p className="mb-3">{article.summary}</p>
                              <div className="flex items-center space-x-4 text-sm">
                                <span><strong>Author:</strong> {article.author_name}</span>
                                <span><strong>Type:</strong> {article.author_type}</span>
                              </div>
                            </div>
                          </div>

                          <div className="border-t pt-4">
                            <Button
                              variant="outline"
                              size="sm"
                              onClick={() => setSelectedArticle(selectedArticle?.id === article.id ? null : article)}
                            >
                              <Eye className="w-4 h-4 mr-2" />
                              {selectedArticle?.id === article.id ? 'Hide' : 'View'} Content
                            </Button>
                            
                            {selectedArticle?.id === article.id && (
                              <div className={`mt-4 p-4 rounded-lg ${theme === 'dark' ? 'bg-gray-600' : 'bg-gray-100'}`}>
                                <div className="whitespace-pre-wrap">{article.content}</div>
                              </div>
                            )}
                          </div>

                          <div className="flex items-center space-x-3 pt-4 border-t">
                            <Button
                              onClick={() => handleApproveArticle(article.id)}
                              className="flex-1 bg-green-600 hover:bg-green-700"
                            >
                              <CheckCircle className="w-4 h-4 mr-2" />
                              Approve
                            </Button>
                            <Dialog open={showArticleRejectDialog && articleRejectData.articleId === article.id} onOpenChange={(open) => !open && setArticleRejectData({ articleId: '', reason: '' })}>
                              <DialogTrigger asChild>
                                <Button
                                  variant="destructive"
                                  className="flex-1"
                                  onClick={() => {
                                    setArticleRejectData({ articleId: article.id, reason: '' });
                                    setShowArticleRejectDialog(true);
                                  }}
                                >
                                  <XCircle className="w-4 h-4 mr-2" />
                                  Reject
                                </Button>
                              </DialogTrigger>
                              <DialogContent className={theme === 'dark' ? 'bg-gray-800 text-white border-gray-700' : 'bg-white'}>
                                <DialogHeader>
                                  <DialogTitle>Reject Article</DialogTitle>
                                  <DialogDescription>
                                    Provide reason for rejection (minimum 10 characters)
                                  </DialogDescription>
                                </DialogHeader>
                                <div className="space-y-4">
                                  <div>
                                    <Label>Rejection Reason *</Label>
                                    <Textarea
                                      value={articleRejectData.reason}
                                      onChange={(e) => setArticleRejectData({ ...articleRejectData, reason: e.target.value })}
                                      placeholder="e.g., Needs more references..."
                                      rows={4}
                                      className={theme === 'dark' ? 'bg-gray-700 border-gray-600' : ''}
                                    />
                                  </div>
                                  <Button
                                    onClick={handleRejectArticle}
                                    variant="destructive"
                                    className="w-full"
                                    disabled={articleRejectData.reason.length < 10}
                                  >
                                    Confirm Rejection
                                  </Button>
                                </div>
                              </DialogContent>
                            </Dialog>
                          </div>
                        </div>
                      </CardContent>
                    </Card>
                  ))}
                </div>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        {/* Audit Logs Tab */}
        <TabsContent value="audit">
          <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700 text-white' : 'bg-white border-gray-200'}>
            <CardHeader>
              <CardTitle className="flex items-center">
                <Activity className="w-5 h-5 mr-2 text-blue-600" />
                Audit Logs
              </CardTitle>
            </CardHeader>
            <CardContent>
              {auditLogs.length === 0 ? (
                <div className="text-center py-8">
                  <FileText className={`w-12 h-12 mx-auto mb-4 ${theme === 'dark' ? 'text-gray-600' : 'text-gray-400'}`} />
                  <p className={theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}>No audit logs available</p>
                </div>
              ) : (
                <div className="space-y-3">
                  {auditLogs.slice(0, 20).map((log) => (
                    <Card key={log.id} className={`border-l-4 border-l-blue-500 ${theme === 'dark' ? 'bg-gray-700' : 'bg-gray-50'}`}>
                      <CardContent className="p-4">
                        <div className="flex items-start justify-between">
                          <div className="space-y-1 flex-1">
                            <div className="flex items-center space-x-2">
                              <Badge variant="outline" className="capitalize">
                                {log.resource_type}
                              </Badge>
                              <span className="font-semibold text-sm">{log.action}</span>
                            </div>
                            <div className="text-xs">
                              <p><strong>User:</strong> {log.user_id}</p>
                              <p><strong>Resource:</strong> {log.resource_id}</p>
                              {log.ip_address && <p><strong>IP:</strong> {log.ip_address}</p>}
                            </div>
                          </div>
                          <div className="text-xs text-right ml-4">
                            {new Date(log.timestamp).toLocaleString()}
                          </div>
                        </div>
                      </CardContent>
                    </Card>
                  ))}
                </div>
              )}
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  );
};

export default AdminDashboard;
