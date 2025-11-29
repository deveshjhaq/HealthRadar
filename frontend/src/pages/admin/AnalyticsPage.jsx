import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { BarChart, Bar, LineChart, Line, PieChart, Pie, Cell, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import { TrendingUp, Users, Calendar, DollarSign } from 'lucide-react';
import { toast } from 'sonner';
import { useTheme } from '@/contexts/ThemeContext';

const API = process.env.REACT_APP_API_URL || 'http://localhost:8000/api';

const COLORS = ['#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6'];

export default function AnalyticsPage() {
  const { theme } = useTheme();
  const [analytics, setAnalytics] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchAnalytics();
  }, []);

  const fetchAnalytics = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.get(`${API}/admin/analytics/overview`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      setAnalytics(response.data);
    } catch (error) {
      toast.error('Failed to fetch analytics');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-screen">
        <div className="animate-spin rounded-full h-16 w-16 border-t-2 border-b-2 border-blue-500"></div>
      </div>
    );
  }

  const userGrowthData = analytics?.user_growth ? 
    Object.entries(analytics.user_growth).map(([month, count]) => ({
      month,
      users: count
    })) : [];

  const appointmentStatusData = analytics?.appointment_by_status ?
    Object.entries(analytics.appointment_by_status).map(([status, count]) => ({
      name: status,
      value: count
    })) : [];

  return (
    <div className={`min-h-screen p-6 ${theme === 'dark' ? 'bg-gray-900 text-white' : 'bg-gray-50'}`}>
      <div className="mb-6">
        <h1 className="text-3xl font-bold mb-2">Analytics Dashboard</h1>
        <p className={theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}>
          Platform performance metrics and insights
        </p>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-6">
        <Card className={theme === 'dark' ? 'bg-gradient-to-br from-blue-900 to-blue-800 border-none text-white' : 'bg-gradient-to-br from-blue-500 to-blue-600 border-none text-white'}>
          <CardContent className="p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-blue-100 text-sm">Total Users</p>
                <h3 className="text-3xl font-bold mt-1">
                  {userGrowthData.reduce((sum, d) => sum + d.users, 0)}
                </h3>
              </div>
              <Users className="w-12 h-12 opacity-50" />
            </div>
          </CardContent>
        </Card>

        <Card className={theme === 'dark' ? 'bg-gradient-to-br from-green-900 to-green-800 border-none text-white' : 'bg-gradient-to-br from-green-500 to-green-600 border-none text-white'}>
          <CardContent className="p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-green-100 text-sm">Total Appointments</p>
                <h3 className="text-3xl font-bold mt-1">
                  {appointmentStatusData.reduce((sum, d) => sum + d.value, 0)}
                </h3>
              </div>
              <Calendar className="w-12 h-12 opacity-50" />
            </div>
          </CardContent>
        </Card>

        <Card className={theme === 'dark' ? 'bg-gradient-to-br from-purple-900 to-purple-800 border-none text-white' : 'bg-gradient-to-br from-purple-500 to-purple-600 border-none text-white'}>
          <CardContent className="p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-purple-100 text-sm">Total Revenue</p>
                <h3 className="text-3xl font-bold mt-1">
                  ₹{analytics?.total_revenue?.toLocaleString() || 0}
                </h3>
              </div>
              <DollarSign className="w-12 h-12 opacity-50" />
            </div>
          </CardContent>
        </Card>

        <Card className={theme === 'dark' ? 'bg-gradient-to-br from-orange-900 to-orange-800 border-none text-white' : 'bg-gradient-to-br from-orange-500 to-orange-600 border-none text-white'}>
          <CardContent className="p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-orange-100 text-sm">Payments</p>
                <h3 className="text-3xl font-bold mt-1">
                  {analytics?.total_payments || 0}
                </h3>
              </div>
              <TrendingUp className="w-12 h-12 opacity-50" />
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* User Growth Chart */}
        <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700' : ''}>
          <CardHeader>
            <CardTitle>User Growth Over Time</CardTitle>
          </CardHeader>
          <CardContent>
            {userGrowthData.length === 0 ? (
              <div className="h-64 flex items-center justify-center text-gray-400">
                No data available
              </div>
            ) : (
              <ResponsiveContainer width="100%" height={300}>
                <LineChart data={userGrowthData}>
                  <CartesianGrid strokeDasharray="3 3" stroke={theme === 'dark' ? '#374151' : '#e5e7eb'} />
                  <XAxis dataKey="month" stroke={theme === 'dark' ? '#9ca3af' : '#6b7280'} />
                  <YAxis stroke={theme === 'dark' ? '#9ca3af' : '#6b7280'} />
                  <Tooltip contentStyle={{ backgroundColor: theme === 'dark' ? '#1f2937' : '#fff', border: 'none', borderRadius: '8px' }} />
                  <Legend />
                  <Line type="monotone" dataKey="users" stroke="#3b82f6" strokeWidth={2} />
                </LineChart>
              </ResponsiveContainer>
            )}
          </CardContent>
        </Card>

        {/* Appointment Status Distribution */}
        <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700' : ''}>
          <CardHeader>
            <CardTitle>Appointment Status Distribution</CardTitle>
          </CardHeader>
          <CardContent>
            {appointmentStatusData.length === 0 ? (
              <div className="h-64 flex items-center justify-center text-gray-400">
                No data available
              </div>
            ) : (
              <ResponsiveContainer width="100%" height={300}>
                <PieChart>
                  <Pie
                    data={appointmentStatusData}
                    cx="50%"
                    cy="50%"
                    labelLine={false}
                    label={({ name, percent }) => `${name}: ${(percent * 100).toFixed(0)}%`}
                    outerRadius={80}
                    fill="#8884d8"
                    dataKey="value"
                  >
                    {appointmentStatusData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
