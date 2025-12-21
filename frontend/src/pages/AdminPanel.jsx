import React, { useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { AuthContext, API } from '@/App';
import { toast } from 'sonner';
import { Users, UserCog, Building2, Calendar, Stethoscope, LogOut, Shield, Ban, FileText, CheckCircle, XCircle, Clock, Eye, Wallet, TrendingUp, TrendingDown, Bell, Search, AlertCircle, Activity } from 'lucide-react';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog';
import { Textarea } from '@/components/ui/textarea';
import { LineChart, Line, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip as RechartsTooltip, Legend, ResponsiveContainer } from 'recharts';

const AdminPanel = () => {
  const navigate = useNavigate();
  const { user, logout } = useContext(AuthContext);
  const [stats, setStats] = useState(null);
  const [users, setUsers] = useState([]);
  const [auditLogs, setAuditLogs] = useState([]);
  const [pendingApprovals, setPendingApprovals] = useState([]);
  const [pendingArticles, setPendingArticles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showRejectDialog, setShowRejectDialog] = useState(false);
  const [showArticleRejectDialog, setShowArticleRejectDialog] = useState(false);
  const [rejectData, setRejectData] = useState({ providerId: '', reason: '' });
  const [articleRejectData, setArticleRejectData] = useState({ articleId: '', reason: '' });
  const [selectedArticle, setSelectedArticle] = useState(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [revenueData, setRevenueData] = useState([]);
  const [userGrowthData, setUserGrowthData] = useState([]);
  const [dashboardStats, setDashboardStats] = useState(null);

  useEffect(() => {
    if (user && user.role === 'admin') {
      fetchAdminData();
      generateMockChartData();
    } else {
      navigate('/');
    }
  }, [user]);

  const generateMockChartData = () => {
    // Generate last 7 days revenue data
    const revenue = [];
    const userGrowth = [];
    const days = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
    
    for (let i = 0; i < 7; i++) {
      revenue.push({
        day: days[i],
        revenue: Math.floor(15000 + Math.random() * 10000)
      });
      
      userGrowth.push({
        day: days[i],
        doctors: Math.floor(5 + Math.random() * 10),
        patients: Math.floor(20 + Math.random() * 30)
      });
    }
    
    setRevenueData(revenue);
    setUserGrowthData(userGrowth);
  };

  const fetchAdminData = async () => {
    try {
      // Fetch dashboard stats
      try {
        const dashboardRes = await axios.get(`${API}/dashboard/admin`);
        setDashboardStats(dashboardRes.data);
      } catch (err) {
        console.error('Failed to fetch dashboard stats:', err);
      }

      const statsRes = await axios.get(`${API}/admin/stats`);
      setStats(statsRes.data);
      
      const usersRes = await axios.get(`${API}/admin/users`);
      setUsers(usersRes.data);
      
      // Fetch audit logs
      try {
        const logsRes = await axios.get(`${API}/audit-logs`);
        setAuditLogs(logsRes.data);
      } catch (err) {
        console.error('Failed to fetch audit logs:', err);
      }

      // Fetch pending approvals
      try {
        const approvalsRes = await axios.get(`${API}/admin/pending-approvals`, { params: { limit: 50 } });
        const data = approvalsRes.data;
        setPendingApprovals(Array.isArray(data.items) ? data.items : (Array.isArray(data) ? data : []));
      } catch (err) {
        console.error('Failed to fetch pending approvals:', err);
      }

      // Fetch pending articles
      try {
        const articlesRes = await axios.get(`${API}/admin/pending-articles`);
        setPendingArticles(articlesRes.data);
      } catch (err) {
        console.error('Failed to fetch pending articles:', err);
      }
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

  const handleApproveProvider = async (providerId) => {
    try {
      await axios.patch(`${API}/admin/providers/${providerId}/approve`);
      toast.success('Provider approved successfully!');
      fetchAdminData();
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
      await axios.patch(`${API}/admin/providers/${rejectData.providerId}/reject?reason=${encodeURIComponent(rejectData.reason)}`);
      toast.success('Provider rejected');
      setShowRejectDialog(false);
      setRejectData({ providerId: '', reason: '' });
      fetchAdminData();
    } catch (error) {
      toast.error('Failed to reject provider');
    }
  };

  const handleApproveArticle = async (articleId) => {
    try {
      await axios.patch(`${API}/admin/articles/${articleId}/approve`);
      toast.success('Article approved successfully!');
      fetchAdminData();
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
      await axios.patch(`${API}/admin/articles/${articleRejectData.articleId}/reject?reason=${encodeURIComponent(articleRejectData.reason)}`);
      toast.success('Article rejected');
      setShowArticleRejectDialog(false);
      setArticleRejectData({ articleId: '', reason: '' });
      setSelectedArticle(null);
      fetchAdminData();
    } catch (error) {
      toast.error('Failed to reject article');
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

  const getRecentActivity = () => {
    const activities = [];
    
    if (pendingApprovals.length > 0) {
      pendingApprovals.slice(0, 3).forEach(({ provider }) => {
        activities.push({
          id: `provider-${provider.id}`,
          text: `${provider.name} uploaded KYC document`,
          time: new Date(provider.created_at),
          type: 'provider'
        });
      });
    }
    
    if (pendingArticles.length > 0) {
      pendingArticles.slice(0, 2).forEach((article) => {
        activities.push({
          id: `article-${article.id}`,
          text: `${article.author_name} submitted article: ${article.title}`,
          time: new Date(article.created_at),
          type: 'article'
        });
      });
    }
    
    if (auditLogs.length > 0) {
      auditLogs.slice(0, 3).forEach((log) => {
        activities.push({
          id: `log-${log.id}`,
          text: `Admin ${log.action} ${log.resource_type}`,
          time: new Date(log.timestamp),
          type: 'audit'
        });
      });
    }
    
    return activities.sort((a, b) => b.time - a.time).slice(0, 8);
  };

  const getTimeAgo = (date) => {
    const seconds = Math.floor((new Date() - date) / 1000);
    
    if (seconds < 60) return `${seconds} seconds ago`;
    if (seconds < 3600) return `${Math.floor(seconds / 60)} mins ago`;
    if (seconds < 86400) return `${Math.floor(seconds / 3600)} hours ago`;
    return `${Math.floor(seconds / 86400)} days ago`;
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100">
      {/* Header with Search and Notifications */}
      <header className="bg-white border-b border-gray-200 sticky top-0 z-50 shadow-sm">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-3">
          <div className="flex items-center justify-between">
            {/* Logo */}
            <div className="flex items-center space-x-2 cursor-pointer" onClick={() => navigate('/')}>
              <div className="w-10 h-10 bg-gradient-to-br from-blue-500 to-blue-600 rounded-lg flex items-center justify-center shadow-lg">
                <Stethoscope className="w-6 h-6 text-white" />
              </div>
              <span className="text-2xl font-bold bg-gradient-to-r from-blue-600 to-blue-800 bg-clip-text text-transparent">HealthRadar</span>
            </div>

            {/* Search Bar */}
            <div className="flex-1 max-w-2xl mx-8">
              <div className="relative">
                <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
                <Input
                  type="text"
                  placeholder="Search providers, users, articles..."
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  className="pl-10 pr-4 w-full border-gray-300 focus:ring-2 focus:ring-blue-500"
                />
              </div>
            </div>

            {/* Right Section */}
            <div className="flex items-center space-x-4">
              <Button variant="ghost" size="icon" className="relative">
                <Bell className="w-5 h-5 text-gray-600" />
                {(pendingApprovals.length + pendingArticles.length) > 0 && (
                  <span className="absolute top-0 right-0 w-5 h-5 bg-red-500 text-white text-xs rounded-full flex items-center justify-center font-bold">
                    {pendingApprovals.length + pendingArticles.length}
                  </span>
                )}
              </Button>
              <div className="flex items-center space-x-2 px-3 py-2 bg-gray-100 rounded-lg">
                <Shield className="w-5 h-5 text-blue-600" />
                <span className="font-medium text-gray-700">{user?.name}</span>
                <Badge variant="destructive" className="ml-2">Admin</Badge>
              </div>
              <Button variant="outline" onClick={handleLogout} className="shadow-sm" data-testid="admin-logout-btn">
                <LogOut className="w-4 h-4 mr-2" />
                Logout
              </Button>
            </div>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Page Title */}
        <div className="mb-6">
          <h1 className="text-3xl font-bold text-gray-900 mb-2" data-testid="admin-panel-title">
            Dashboard Overview
          </h1>
          <p className="text-gray-600">Monitor your platform's performance and manage operations</p>
        </div>

        {/* Enhanced Stats Cards with Trends */}
        {(stats || dashboardStats) && (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
            {/* Total Revenue Card */}
            <Card className="bg-gradient-to-br from-blue-50 to-blue-100 border-blue-200 shadow-lg hover:shadow-xl transition-shadow" data-testid="total-revenue-card">
              <CardContent className="p-6">
                <div className="flex items-center justify-between">
                  <div className="flex-1">
                    <p className="text-sm text-blue-700 font-medium mb-1">Total Revenue</p>
                    <h3 className="text-3xl font-bold text-blue-900 mb-2">
                      ₹ {((stats?.total_appointments || 0) * 500).toLocaleString()}
                    </h3>
                    <div className="flex items-center space-x-1">
                      <TrendingUp className="w-4 h-4 text-green-600" />
                      <span className="text-xs text-green-700 bg-green-100 px-2 py-1 rounded-full font-medium">
                        +12.5% this month
                      </span>
                    </div>
                  </div>
                  <div className="p-3 bg-blue-200 rounded-full">
                    <Wallet className="w-8 h-8 text-blue-700" />
                  </div>
                </div>
              </CardContent>
            </Card>

            {/* Pending Approvals Card */}
            <Card className="bg-gradient-to-br from-orange-50 to-orange-100 border-orange-200 shadow-lg hover:shadow-xl transition-shadow" data-testid="pending-approvals-card">
              <CardContent className="p-6">
                <div className="flex items-center justify-between">
                  <div className="flex-1">
                    <p className="text-sm text-orange-700 font-medium mb-1">Pending Approvals</p>
                    <h3 className="text-3xl font-bold text-orange-900 mb-2">{pendingApprovals.length}</h3>
                    <div className="flex items-center space-x-1">
                      <AlertCircle className="w-4 h-4 text-orange-600" />
                      <span className="text-xs text-orange-700 bg-orange-100 px-2 py-1 rounded-full font-medium">
                        Needs attention
                      </span>
                    </div>
                  </div>
                  <div className="p-3 bg-orange-200 rounded-full">
                    <Clock className="w-8 h-8 text-orange-700" />
                  </div>
                </div>
              </CardContent>
            </Card>

            {/* Total Appointments Card */}
            <Card className="bg-gradient-to-br from-purple-50 to-purple-100 border-purple-200 shadow-lg hover:shadow-xl transition-shadow" data-testid="total-appointments-card">
              <CardContent className="p-6">
                <div className="flex items-center justify-between">
                  <div className="flex-1">
                    <p className="text-sm text-purple-700 font-medium mb-1">Total Appointments</p>
                    <h3 className="text-3xl font-bold text-purple-900 mb-2">
                      {(dashboardStats?.platform_statistics?.total_appointments || stats?.total_appointments || 0)}
                    </h3>
                    <div className="flex items-center space-x-1">
                      <TrendingUp className="w-4 h-4 text-green-600" />
                      <span className="text-xs text-green-700 bg-green-100 px-2 py-1 rounded-full font-medium">
                        +8% this week
                      </span>
                    </div>
                  </div>
                  <div className="p-3 bg-purple-200 rounded-full">
                    <Calendar className="w-8 h-8 text-purple-700" />
                  </div>
                </div>
              </CardContent>
            </Card>

            {/* Active Users Card */}
            <Card className="bg-gradient-to-br from-green-50 to-green-100 border-green-200 shadow-lg hover:shadow-xl transition-shadow" data-testid="total-users-card">
              <CardContent className="p-6">
                <div className="flex items-center justify-between">
                  <div className="flex-1">
                    <p className="text-sm text-green-700 font-medium mb-1">Active Users</p>
                    <h3 className="text-3xl font-bold text-green-900 mb-2">
                      {(dashboardStats?.platform_statistics?.total_users || stats?.total_users || 0)}
                    </h3>
                    <div className="flex items-center space-x-1">
                      <TrendingUp className="w-4 h-4 text-green-600" />
                      <span className="text-xs text-green-700 bg-green-100 px-2 py-1 rounded-full font-medium">
                        +15 today
                      </span>
                    </div>
                  </div>
                  <div className="p-3 bg-green-200 rounded-full">
                    <Users className="w-8 h-8 text-green-700" />
                  </div>
                </div>
              </CardContent>
            </Card>
          </div>
        )}

        {/* Charts and Quick Actions Row */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
          {/* Revenue Chart */}
          <Card className="lg:col-span-2 shadow-lg">
            <CardHeader>
              <CardTitle className="flex items-center">
                <TrendingUp className="w-5 h-5 mr-2 text-blue-600" />
                Revenue Overview (Last 7 Days)
              </CardTitle>
            </CardHeader>
            <CardContent>
              <ResponsiveContainer width="100%" height={250}>
                <LineChart data={revenueData}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="day" />
                  <YAxis />
                  <RechartsTooltip />
                  <Legend />
                  <Line type="monotone" dataKey="revenue" stroke="#3b82f6" strokeWidth={2} name="Revenue (₹)" />
                </LineChart>
              </ResponsiveContainer>
            </CardContent>
          </Card>

          {/* Quick Actions / Pending Providers */}
          <Card className="shadow-lg">
            <CardHeader>
              <CardTitle className="flex items-center text-base">
                <AlertCircle className="w-5 h-5 mr-2 text-orange-600" />
                Quick Actions
              </CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-3">
                {pendingApprovals.length === 0 ? (
                  <div className="text-center py-6">
                    <CheckCircle className="w-12 h-12 text-green-500 mx-auto mb-2" />
                    <p className="text-sm text-gray-600">All caught up!</p>
                  </div>
                ) : (
                  pendingApprovals.slice(0, 3).map(({ provider }) => (
                    <div key={provider.id} className="p-3 bg-orange-50 rounded-lg border border-orange-200">
                      <div className="flex items-center justify-between">
                        <div className="flex-1">
                          <p className="font-medium text-sm text-gray-900">{provider.name}</p>
                          <p className="text-xs text-gray-600 capitalize">{provider.service_type}</p>
                        </div>
                        <Badge variant="outline" className="text-orange-600 border-orange-600">Pending</Badge>
                      </div>
                      <div className="flex space-x-2 mt-2">
                        <Button size="sm" variant="default" className="flex-1 h-8 text-xs" onClick={() => handleApproveProvider(provider.id)}>
                          ✓ Approve
                        </Button>
                        <Button size="sm" variant="outline" className="flex-1 h-8 text-xs" onClick={() => setRejectData({ providerId: provider.id, reason: '' })}>
                          ✗ Reject
                        </Button>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </CardContent>
          </Card>
        </div>

        {/* User Growth Chart and Recent Activity */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
          {/* User Growth Chart */}
          <Card className="shadow-lg">
            <CardHeader>
              <CardTitle className="flex items-center">
                <Users className="w-5 h-5 mr-2 text-purple-600" />
                User Growth (Last 7 Days)
              </CardTitle>
            </CardHeader>
            <CardContent>
              <ResponsiveContainer width="100%" height={250}>
                <BarChart data={userGrowthData}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="day" />
                  <YAxis />
                  <RechartsTooltip />
                  <Legend />
                  <Bar dataKey="doctors" fill="#8b5cf6" name="Doctors" />
                  <Bar dataKey="patients" fill="#10b981" name="Patients" />
                </BarChart>
              </ResponsiveContainer>
            </CardContent>
          </Card>

          {/* Recent Activity */}
          <Card className="shadow-lg">
            <CardHeader>
              <CardTitle className="flex items-center">
                <Activity className="w-5 h-5 mr-2 text-blue-600" />
                Recent Activity
              </CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-3 max-h-64 overflow-y-auto">
                {getRecentActivity().length === 0 ? (
                  <div className="text-center py-6">
                    <Activity className="w-12 h-12 text-gray-400 mx-auto mb-2" />
                    <p className="text-sm text-gray-600">No recent activity</p>
                  </div>
                ) : (
                  getRecentActivity().map((activity) => (
                    <div key={activity.id} className="flex items-start space-x-3 p-3 bg-gray-50 rounded-lg border border-gray-200 hover:bg-gray-100 transition-colors">
                      <div className={`w-2 h-2 mt-2 rounded-full ${
                        activity.type === 'provider' ? 'bg-orange-500' :
                        activity.type === 'article' ? 'bg-blue-500' :
                        'bg-green-500'
                      }`} />
                      <div className="flex-1">
                        <p className="text-sm text-gray-900">{activity.text}</p>
                        <p className="text-xs text-gray-500 mt-1">{getTimeAgo(activity.time)}</p>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </CardContent>
          </Card>
        </div>

        {/* Tabs for Users, Pending Approvals, Articles and Audit Logs */}
        <Tabs defaultValue="approvals" className="space-y-6">
          <TabsList>
            <TabsTrigger value="approvals">Pending Approvals ({pendingApprovals.length})</TabsTrigger>
            <TabsTrigger value="articles">Pending Articles ({pendingArticles.length})</TabsTrigger>
            <TabsTrigger value="faqs">FAQs Management</TabsTrigger>
            <TabsTrigger value="users">User Management</TabsTrigger>
            <TabsTrigger value="audit">Audit Logs</TabsTrigger>
          </TabsList>

          {/* Pending Approvals Tab */}
          <TabsContent value="approvals">
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center">
                  <Clock className="w-5 h-5 mr-2 text-yellow-600" />
                  Pending Provider Approvals
                </CardTitle>
                <CardDescription>Review and approve/reject provider KYC documents</CardDescription>
              </CardHeader>
              <CardContent>
                {pendingApprovals.length === 0 ? (
                  <div className="text-center py-8">
                    <CheckCircle className="w-12 h-12 text-gray-400 mx-auto mb-4" />
                    <p className="text-gray-600">No pending approvals</p>
                  </div>
                ) : (
                  <div className="space-y-6">
                    {pendingApprovals.map(({ provider, documents }) => (
                      <Card key={provider.id} className="border-2 border-yellow-200">
                        <CardContent className="p-6">
                          <div className="space-y-4">
                            {/* Provider Info */}
                            <div className="flex items-start justify-between">
                              <div className="flex-1">
                                <div className="flex items-center space-x-2 mb-2">
                                  <h3 className="text-lg font-bold">{provider.name}</h3>
                                  <Badge className="capitalize">{provider.service_type}</Badge>
                                  <Badge variant="secondary">Pending</Badge>
                                </div>
                                <div className="grid grid-cols-2 gap-2 text-sm text-gray-600">
                                  <p><strong>Location:</strong> {provider.location}</p>
                                  <p><strong>Specialty:</strong> {provider.specialty || 'N/A'}</p>
                                  <p><strong>Experience:</strong> {provider.experience_years || 'N/A'} years</p>
                                  <p><strong>Fees:</strong> ₹{provider.fees || 'N/A'}</p>
                                  <p className="col-span-2"><strong>Address:</strong> {provider.address}</p>
                                  {provider.description && (
                                    <p className="col-span-2"><strong>Description:</strong> {provider.description}</p>
                                  )}
                                  <p className="col-span-2 text-xs text-gray-500">
                                    Registered: {new Date(provider.created_at).toLocaleString()}
                                  </p>
                                </div>
                              </div>
                            </div>

                            {/* Documents */}
                            <div>
                              <h4 className="font-semibold mb-3 flex items-center">
                                <FileText className="w-4 h-4 mr-2" />
                                Uploaded Documents ({documents.length})
                              </h4>
                              {documents.length === 0 ? (
                                <p className="text-sm text-gray-500">No documents uploaded yet</p>
                              ) : (
                                <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                                  {documents.map((doc) => (
                                    <Card key={doc.id} className="bg-gray-50">
                                      <CardContent className="p-3">
                                        <div className="space-y-1">
                                          <p className="font-medium text-sm capitalize">
                                            {doc.doc_type.replace(/_/g, ' ')}
                                          </p>
                                          <a
                                            href={doc.file_url}
                                            target="_blank"
                                            rel="noopener noreferrer"
                                            className="text-xs text-blue-600 hover:underline"
                                          >
                                            View Document →
                                          </a>
                                          <p className="text-xs text-gray-500">
                                            {new Date(doc.created_at).toLocaleDateString()}
                                          </p>
                                        </div>
                                      </CardContent>
                                    </Card>
                                  ))}
                                </div>
                              )}
                            </div>

                            {/* Action Buttons */}
                            <div className="flex items-center space-x-3 pt-4 border-t">
                              <Button
                                onClick={() => handleApproveProvider(provider.id)}
                                className="flex-1"
                              >
                                <CheckCircle className="w-4 h-4 mr-2" />
                                Approve Provider
                              </Button>
                              <Dialog open={showRejectDialog && rejectData.providerId === provider.id} onOpenChange={(open) => !open && setRejectData({ providerId: '', reason: '' })}>
                                <DialogTrigger asChild>
                                  <Button
                                    variant="destructive"
                                    className="flex-1"
                                    onClick={() => setRejectData({ providerId: provider.id, reason: '' })}
                                  >
                                    <XCircle className="w-4 h-4 mr-2" />
                                    Reject
                                  </Button>
                                </DialogTrigger>
                                <DialogContent>
                                  <DialogHeader>
                                    <DialogTitle>Reject Provider</DialogTitle>
                                    <DialogDescription>
                                      Please provide a reason for rejection (minimum 10 characters)
                                    </DialogDescription>
                                  </DialogHeader>
                                  <div className="space-y-4">
                                    <div>
                                      <Label>Rejection Reason *</Label>
                                      <Textarea
                                        value={rejectData.reason}
                                        onChange={(e) => setRejectData({ ...rejectData, reason: e.target.value })}
                                        placeholder="e.g., Documents are unclear, medical license is expired, etc."
                                        rows={4}
                                      />
                                      <p className="text-xs text-gray-500 mt-1">
                                        {rejectData.reason.length}/10 characters minimum
                                      </p>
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
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center">
                  <FileText className="w-5 h-5 mr-2 text-blue-600" />
                  Pending Health Articles
                </CardTitle>
                <CardDescription>Review and approve/reject health articles from providers</CardDescription>
              </CardHeader>
              <CardContent>
                {pendingArticles.length === 0 ? (
                  <div className="text-center py-8">
                    <CheckCircle className="w-12 h-12 text-gray-400 mx-auto mb-4" />
                    <p className="text-gray-600">No pending articles</p>
                  </div>
                ) : (
                  <div className="space-y-6">
                    {pendingArticles.map((article) => (
                      <Card key={article.id} className="border-2 border-blue-200">
                        <CardContent className="p-6">
                          <div className="space-y-4">
                            {/* Article Header */}
                            <div className="flex items-start justify-between">
                              <div className="flex-1">
                                <div className="flex items-center space-x-2 mb-2">
                                  <h3 className="text-xl font-bold">{article.title}</h3>
                                  <Badge className="capitalize">{article.category}</Badge>
                                  <Badge variant="secondary">Pending</Badge>
                                </div>
                                <p className="text-gray-700 mb-3">{article.summary}</p>
                                <div className="flex items-center space-x-4 text-sm text-gray-600">
                                  <span><strong>Author:</strong> {article.author_name}</span>
                                  <span className="capitalize"><strong>Type:</strong> {article.author_type}</span>
                                  {article.author_specialty && (
                                    <span><strong>Specialty:</strong> {article.author_specialty}</span>
                                  )}
                                  <span><strong>Submitted:</strong> {new Date(article.created_at).toLocaleDateString()}</span>
                                </div>
                              </div>
                            </div>

                            {/* Article Content Preview */}
                            <div className="border-t pt-4">
                              <div className="flex items-center justify-between mb-3">
                                <h4 className="font-semibold">Article Content</h4>
                                <Button
                                  variant="outline"
                                  size="sm"
                                  onClick={() => setSelectedArticle(selectedArticle?.id === article.id ? null : article)}
                                >
                                  <Eye className="w-4 h-4 mr-2" />
                                  {selectedArticle?.id === article.id ? 'Hide' : 'View Full'}
                                </Button>
                              </div>
                              
                              {selectedArticle?.id === article.id ? (
                                <div className="prose max-w-none bg-gray-50 p-4 rounded-lg">
                                  <div className="whitespace-pre-wrap font-serif">{article.content}</div>
                                  {article.image_url && (
                                    <img src={article.image_url} alt={article.title} className="mt-4 max-w-md rounded" />
                                  )}
                                  {article.tags && article.tags.length > 0 && (
                                    <div className="mt-4">
                                      <strong className="text-sm">Tags:</strong>
                                      <div className="flex flex-wrap gap-2 mt-2">
                                        {article.tags.map((tag, idx) => (
                                          <Badge key={idx} variant="outline">{tag}</Badge>
                                        ))}
                                      </div>
                                    </div>
                                  )}
                                </div>
                              ) : (
                                <p className="text-sm text-gray-600 line-clamp-3">{article.content}</p>
                              )}
                            </div>

                            {/* Action Buttons */}
                            <div className="flex items-center space-x-3 pt-4 border-t">
                              <Button
                                onClick={() => handleApproveArticle(article.id)}
                                className="flex-1 bg-green-600 hover:bg-green-700"
                              >
                                <CheckCircle className="w-4 h-4 mr-2" />
                                Approve Article
                              </Button>
                              <Dialog open={showArticleRejectDialog && articleRejectData.articleId === article.id} onOpenChange={(open) => !open && setArticleRejectData({ articleId: '', reason: '' })}>
                                <DialogTrigger asChild>
                                  <Button
                                    variant="destructive"
                                    className="flex-1"
                                    onClick={() => setArticleRejectData({ articleId: article.id, reason: '' })}
                                  >
                                    <XCircle className="w-4 h-4 mr-2" />
                                    Reject
                                  </Button>
                                </DialogTrigger>
                                <DialogContent>
                                  <DialogHeader>
                                    <DialogTitle>Reject Article</DialogTitle>
                                    <DialogDescription>
                                      Please provide a reason for rejection (minimum 10 characters)
                                    </DialogDescription>
                                  </DialogHeader>
                                  <div className="space-y-4">
                                    <div>
                                      <Label>Rejection Reason *</Label>
                                      <Textarea
                                        value={articleRejectData.reason}
                                        onChange={(e) => setArticleRejectData({ ...articleRejectData, reason: e.target.value })}
                                        placeholder="e.g., Content needs more medical references, factual errors found, etc."
                                        rows={4}
                                      />
                                      <p className="text-xs text-gray-500 mt-1">
                                        {articleRejectData.reason.length}/10 characters minimum
                                      </p>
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

          {/* User Management Tab */}
          <TabsContent value="users">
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
      </TabsContent>

      {/* Audit Logs Tab */}
      <TabsContent value="audit">
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center">
              <FileText className="w-5 h-5 mr-2 text-blue-600" />
              Audit Logs
            </CardTitle>
            <CardDescription>System activity and security logs</CardDescription>
          </CardHeader>
          <CardContent>
            {auditLogs.length === 0 ? (
              <div className="text-center py-8">
                <FileText className="w-12 h-12 text-gray-400 mx-auto mb-4" />
                <p className="text-gray-600">No audit logs available</p>
              </div>
            ) : (
              <div className="space-y-3">
                {auditLogs.map((log) => (
                  <Card key={log.id} className="border-l-4 border-l-blue-500">
                    <CardContent className="p-4">
                      <div className="flex items-start justify-between">
                        <div className="space-y-1 flex-1">
                          <div className="flex items-center space-x-2">
                            <Badge variant="outline" className="capitalize">
                              {log.resource_type}
                            </Badge>
                            <span className="font-semibold text-sm">{log.action}</span>
                          </div>
                          <div className="text-xs text-gray-600">
                            <p><strong>User:</strong> {log.user_id}</p>
                            <p><strong>Resource:</strong> {log.resource_id}</p>
                            {log.ip_address && <p><strong>IP:</strong> {log.ip_address}</p>}
                            {log.device_info && <p className="truncate max-w-md"><strong>Device:</strong> {log.device_info}</p>}
                          </div>
                          {log.details && Object.keys(log.details).length > 0 && (
                            <details className="text-xs text-gray-500 mt-1">
                              <summary className="cursor-pointer hover:text-gray-700">View Details</summary>
                              <pre className="mt-1 p-2 bg-gray-50 rounded overflow-auto max-w-2xl">
                                {JSON.stringify(log.details, null, 2)}
                              </pre>
                            </details>
                          )}
                        </div>
                        <div className="text-xs text-gray-500 text-right ml-4">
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
    </div>
  );
};

export default AdminPanel;