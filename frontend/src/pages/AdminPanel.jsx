import React, { useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { AuthContext, API } from '@/App';
import { toast } from 'sonner';
import { Users, UserCog, Building2, Calendar, Stethoscope, LogOut, Shield, Ban } from 'lucide-react';

const AdminPanel = () => {
  const navigate = useNavigate();
  const { user, logout } = useContext(AuthContext);
  const [stats, setStats] = useState(null);
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (user && user.role === 'admin') {
      fetchAdminData();
    } else {
      navigate('/');
    }
  }, [user]);

  const fetchAdminData = async () => {
    try {
      const statsRes = await axios.get(`${API}/admin/stats`);
      setStats(statsRes.data);
      
      const usersRes = await axios.get(`${API}/admin/users`);
      setUsers(usersRes.data);
    } catch (error) {
      console.error('Failed to fetch admin data:', error);
      toast.error('Failed to load admin data');
    } finally {
      setLoading(false);
    }
  };

  const handleSuspendUser = async (userId) => {
    try {
      await axios.patch(`${API}/admin/users/${userId}/suspend`);
      toast.success('User suspended successfully');
      fetchAdminData();
    } catch (error) {
      toast.error('Failed to suspend user');
    }
  };

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b border-gray-100 sticky top-0 z-50 shadow-sm">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center space-x-2 cursor-pointer" onClick={() => navigate('/')}>
              <div className="w-10 h-10 bg-gradient-to-br from-blue-500 to-blue-600 rounded-lg flex items-center justify-center">
                <Stethoscope className="w-6 h-6 text-white" />
              </div>
              <span className="text-2xl font-bold text-gray-900">HealthRadar</span>
            </div>
            <div className="flex items-center space-x-4">
              <div className="flex items-center space-x-2 text-gray-700">
                <Shield className="w-5 h-5 text-blue-600" />
                <span className="font-medium">{user?.name}</span>
                <Badge variant="destructive">Admin</Badge>
              </div>
              <Button variant="outline" onClick={handleLogout} data-testid="admin-logout-btn">
                <LogOut className="w-4 h-4 mr-2" />
                Logout
              </Button>
            </div>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2" data-testid="admin-panel-title">
            Admin Panel
          </h1>
          <p className="text-gray-600">Manage platform users, providers, and system settings</p>
        </div>

        {/* Stats */}
        {stats && (
          <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
            <Card data-testid="total-users-card">
              <CardContent className="p-6">
                <div className="flex items-center space-x-4">
                  <div className="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center">
                    <Users className="w-6 h-6 text-blue-600" />
                  </div>
                  <div>
                    <p className="text-sm text-gray-600">Total Users</p>
                    <p className="text-2xl font-bold text-gray-900">{stats.total_users}</p>
                  </div>
                </div>
              </CardContent>
            </Card>

            <Card data-testid="total-providers-card">
              <CardContent className="p-6">
                <div className="flex items-center space-x-4">
                  <div className="w-12 h-12 bg-green-100 rounded-lg flex items-center justify-center">
                    <UserCog className="w-6 h-6 text-green-600" />
                  </div>
                  <div>
                    <p className="text-sm text-gray-600">Providers</p>
                    <p className="text-2xl font-bold text-green-600">{stats.total_providers}</p>
                  </div>
                </div>
              </CardContent>
            </Card>

            <Card data-testid="total-hospitals-card">
              <CardContent className="p-6">
                <div className="flex items-center space-x-4">
                  <div className="w-12 h-12 bg-purple-100 rounded-lg flex items-center justify-center">
                    <Building2 className="w-6 h-6 text-purple-600" />
                  </div>
                  <div>
                    <p className="text-sm text-gray-600">Hospitals</p>
                    <p className="text-2xl font-bold text-purple-600">{stats.total_hospitals}</p>
                  </div>
                </div>
              </CardContent>
            </Card>

            <Card data-testid="total-appointments-card">
              <CardContent className="p-6">
                <div className="flex items-center space-x-4">
                  <div className="w-12 h-12 bg-orange-100 rounded-lg flex items-center justify-center">
                    <Calendar className="w-6 h-6 text-orange-600" />
                  </div>
                  <div>
                    <p className="text-sm text-gray-600">Appointments</p>
                    <p className="text-2xl font-bold text-orange-600">{stats.total_appointments}</p>
                  </div>
                </div>
              </CardContent>
            </Card>
          </div>
        )}

        {/* User Management */}
        <Card data-testid="users-management-card">
          <CardHeader>
            <CardTitle>User Management</CardTitle>
            <CardDescription>View and manage all platform users</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="space-y-4">
              {users.map((u) => (
                <Card key={u.id} className="card-hover" data-testid={`user-${u.id}`}>
                  <CardContent className="p-4">
                    <div className="flex items-center justify-between">
                      <div className="space-y-1">
                        <div className="flex items-center space-x-3">
                          <h3 className="font-semibold text-gray-900">{u.name}</h3>
                          <Badge className="capitalize" variant={u.role === 'admin' ? 'destructive' : 'secondary'}>
                            {u.role.replace('_', ' ')}
                          </Badge>
                          {u.suspended && (
                            <Badge variant="outline" className="text-red-600 border-red-600">
                              Suspended
                            </Badge>
                          )}
                        </div>
                        <p className="text-sm text-gray-600">{u.email}</p>
                        <p className="text-sm text-gray-600">{u.phone}</p>
                      </div>
                      <div className="flex items-center space-x-2">
                        {!u.suspended && u.role !== 'admin' && (
                          <Button
                            size="sm"
                            variant="destructive"
                            onClick={() => handleSuspendUser(u.id)}
                            data-testid={`suspend-${u.id}`}
                          >
                            <Ban className="w-4 h-4 mr-1" />
                            Suspend
                          </Button>
                        )}
                      </div>
                    </div>
                  </CardContent>
                </Card>
              ))}
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  );
};

export default AdminPanel;