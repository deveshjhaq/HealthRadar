import React, { useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Badge } from '@/components/ui/badge';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { AuthContext, API } from '@/App';
import { toast } from 'sonner';
import { Calendar, Clock, User, Settings, Plus, MapPin, DollarSign, Stethoscope, LogOut, CheckCircle, XCircle, TrendingUp, RefreshCcw, Tag, Image as ImageIcon, Wallet, MessageCircle, FileText } from 'lucide-react';
import BranchManagement from '@/pages/BranchManagement';
import KYCUpload from '@/components/KYCUpload';
import ProviderChats from '@/components/ProviderChats';
import ArticlePublisher from '@/components/ArticlePublisher';

const ProviderDashboard = () => {
  const navigate = useNavigate();
  const { user, logout } = useContext(AuthContext);
  const [profile, setProfile] = useState(null);
  const [appointments, setAppointments] = useState([]);
  const [services, setServices] = useState([]);
  const [availability, setAvailability] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showProfileDialog, setShowProfileDialog] = useState(false);
  const [showServiceDialog, setShowServiceDialog] = useState(false);
  
  // New state for Phase 2 features
  const [revenue, setRevenue] = useState(null);
  const [refunds, setRefunds] = useState([]);
  const [offers, setOffers] = useState([]);
  const [banners, setBanners] = useState([]);
  const [payoutAccounts, setPayoutAccounts] = useState([]);
  const [showOfferDialog, setShowOfferDialog] = useState(false);
  const [showBannerDialog, setShowBannerDialog] = useState(false);
  const [showPayoutDialog, setShowPayoutDialog] = useState(false);
  
  const [offerData, setOfferData] = useState({
    title: '',
    description: '',
    discount_type: 'percentage',
    discount_value: '',
    code: '',
    min_amount: 0,
    max_discount: '',
    valid_from: '',
    valid_until: '',
    usage_limit: ''
  });

  const [bannerData, setBannerData] = useState({
    title: '',
    image_url: '',
    link_url: '',
    display_order: 0
  });

  const [payoutData, setPayoutData] = useState({
    account_type: 'upi',
    upi_id: '',
    account_number: '',
    ifsc_code: '',
    account_holder_name: '',
    is_primary: false
  });

  const [profileData, setProfileData] = useState({
    service_type: user?.role || 'doctor',
    name: '',
    specialty: '',
    experience_years: '',
    fees: '',
    location: '',
    address: '',
    description: ''
  });

  const [serviceData, setServiceData] = useState({
    name: '',
    description: '',
    price: '',
    duration_minutes: 30
  });

  useEffect(() => {
    if (user && ['doctor', 'dentist', 'lab', 'ultrasound', 'other_service'].includes(user.role)) {
      fetchProviderData();
    }
  }, [user]);

  const fetchProviderData = async () => {
    try {
      // Fetch provider profile
      const providersRes = await axios.get(`${API}/providers`);
      const myProfile = providersRes.data.find(p => p.user_id === user.id);
      
      if (myProfile) {
        setProfile(myProfile);
        
        // Fetch appointments
        const apptRes = await axios.get(`${API}/appointments/provider/${myProfile.id}`);
        setAppointments(apptRes.data);
        
        // Fetch services
        const servicesRes = await axios.get(`${API}/services/provider/${myProfile.id}`);
        setServices(servicesRes.data);
        
        // Fetch revenue analytics
        try {
          const revenueRes = await axios.get(`${API}/analytics/revenue`);
          setRevenue(revenueRes.data);
        } catch (err) {
          console.error('Failed to fetch revenue:', err);
        }
        
        // Fetch refunds
        try {
          const refundsRes = await axios.get(`${API}/refunds/provider`);
          setRefunds(refundsRes.data);
        } catch (err) {
          console.error('Failed to fetch refunds:', err);
        }
        
        // Fetch offers
        try {
          const offersRes = await axios.get(`${API}/offers`);
          const myOffers = offersRes.data.filter(o => o.provider_id === myProfile.id || o.provider_id === null);
          setOffers(myOffers);
        } catch (err) {
          console.error('Failed to fetch offers:', err);
        }
        
        // Fetch banners
        try {
          const bannersRes = await axios.get(`${API}/banners`);
          const myBanners = bannersRes.data.filter(b => b.provider_id === myProfile.id || b.provider_id === null);
          setBanners(myBanners);
        } catch (err) {
          console.error('Failed to fetch banners:', err);
        }
        
        // Fetch payout accounts
        try {
          const payoutRes = await axios.get(`${API}/payout-accounts`);
          setPayoutAccounts(payoutRes.data);
        } catch (err) {
          console.error('Failed to fetch payout accounts:', err);
        }
      }
    } catch (error) {
      console.error('Failed to fetch provider data:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateProfile = async () => {
    try {
      const response = await axios.post(`${API}/providers`, profileData);
      setProfile(response.data);
      setShowProfileDialog(false);
      toast.success('Profile created successfully!');
      fetchProviderData();
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to create profile');
    }
  };

  const handleAddService = async () => {
    if (!profile) {
      toast.error('Please create your profile first');
      return;
    }

    try {
      await axios.post(`${API}/services`, {
        ...serviceData,
        provider_id: profile.id
      });
      setShowServiceDialog(false);
      toast.success('Service added successfully!');
      setServiceData({ name: '', description: '', price: '', duration_minutes: 30 });
      fetchProviderData();
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to add service');
    }
  };

  const handleCreateOffer = async () => {
    if (!profile) {
      toast.error('Please create your profile first');
      return;
    }

    try {
      await axios.post(`${API}/offers`, {
        ...offerData,
        provider_id: profile.id,
        created_by: user.id
      });
      setShowOfferDialog(false);
      setOfferData({
        title: '', description: '', discount_type: 'percentage', discount_value: '',
        code: '', min_amount: 0, max_discount: '', valid_from: '', valid_until: '', usage_limit: ''
      });
      toast.success('Offer created successfully!');
      fetchProviderData();
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to create offer');
    }
  };

  const handleDeleteOffer = async (offerId) => {
    try {
      await axios.delete(`${API}/offers/${offerId}`);
      toast.success('Offer deleted successfully!');
      fetchProviderData();
    } catch (error) {
      toast.error('Failed to delete offer');
    }
  };

  const handleCreateBanner = async () => {
    if (!profile) {
      toast.error('Please create your profile first');
      return;
    }

    try {
      await axios.post(`${API}/banners`, {
        ...bannerData,
        provider_id: profile.id
      });
      setShowBannerDialog(false);
      setBannerData({ title: '', image_url: '', link_url: '', display_order: 0 });
      toast.success('Banner created successfully!');
      fetchProviderData();
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to create banner');
    }
  };

  const handleCreatePayoutAccount = async () => {
    if (!profile) {
      toast.error('Please create your profile first');
      return;
    }

    try {
      await axios.post(`${API}/payout-accounts`, payoutData);
      setShowPayoutDialog(false);
      setPayoutData({
        account_type: 'upi', upi_id: '', account_number: '',
        ifsc_code: '', account_holder_name: '', is_primary: false
      });
      toast.success('Payout account added successfully!');
      fetchProviderData();
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to add payout account');
    }
  };

  const handleApproveRefund = async (refundId) => {
    try {
      await axios.patch(`${API}/refunds/${refundId}/approve`);
      toast.success('Refund approved successfully!');
      fetchProviderData();
    } catch (error) {
      toast.error('Failed to approve refund');
    }
  };

  const handleUpdateAppointmentStatus = async (appointmentId, status) => {
    try {
      await axios.patch(`${API}/appointments/${appointmentId}/status?status=${status}`);
      toast.success(`Appointment ${status}`);
      fetchProviderData();
    } catch (error) {
      toast.error('Failed to update appointment status');
    }
  };

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'confirmed': return 'bg-green-100 text-green-800';
      case 'pending': return 'bg-yellow-100 text-yellow-800';
      case 'cancelled': return 'bg-red-100 text-red-800';
      case 'completed': return 'bg-blue-100 text-blue-800';
      default: return 'bg-gray-100 text-gray-800';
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
                <User className="w-5 h-5" />
                <span className="font-medium">{user?.name}</span>
                <Badge variant="secondary" className="capitalize">{user?.role}</Badge>
              </div>
              <Button variant="outline" onClick={handleLogout} data-testid="provider-logout-btn">
                <LogOut className="w-4 h-4 mr-2" />
                Logout
              </Button>
            </div>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {!profile ? (
          // Setup Profile
          <Card className="max-w-2xl mx-auto" data-testid="setup-profile-card">
            <CardHeader>
              <CardTitle>Setup Your Provider Profile</CardTitle>
              <CardDescription>Create your profile to start receiving appointment bookings</CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div>
                <Label>Service Type</Label>
                <Select value={profileData.service_type} onValueChange={(val) => setProfileData({...profileData, service_type: val})}>
                  <SelectTrigger data-testid="profile-service-type">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="doctor">Doctor</SelectItem>
                    <SelectItem value="dentist">Dentist</SelectItem>
                    <SelectItem value="lab">Lab</SelectItem>
                    <SelectItem value="ultrasound">Ultrasound</SelectItem>
                    <SelectItem value="other">Other Service</SelectItem>
                  </SelectContent>
                </Select>
              </div>
              <div>
                <Label>Practice/Business Name</Label>
                <Input
                  placeholder="e.g., Dr. Sharma's Clinic"
                  value={profileData.name}
                  onChange={(e) => setProfileData({...profileData, name: e.target.value})}
                  data-testid="profile-name"
                />
              </div>
              <div>
                <Label>Specialty</Label>
                <Input
                  placeholder="e.g., Cardiology, Orthodontics"
                  value={profileData.specialty}
                  onChange={(e) => setProfileData({...profileData, specialty: e.target.value})}
                  data-testid="profile-specialty"
                />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <Label>Experience (years)</Label>
                  <Input
                    type="number"
                    value={profileData.experience_years}
                    onChange={(e) => setProfileData({...profileData, experience_years: e.target.value})}
                    data-testid="profile-experience"
                  />
                </div>
                <div>
                  <Label>Consultation Fee (₹)</Label>
                  <Input
                    type="number"
                    value={profileData.fees}
                    onChange={(e) => setProfileData({...profileData, fees: e.target.value})}
                    data-testid="profile-fees"
                  />
                </div>
              </div>
              <div>
                <Label>City/Location</Label>
                <Input
                  placeholder="e.g., Mumbai, Delhi"
                  value={profileData.location}
                  onChange={(e) => setProfileData({...profileData, location: e.target.value})}
                  data-testid="profile-location"
                />
              </div>
              <div>
                <Label>Full Address</Label>
                <Textarea
                  placeholder="Complete address with pincode"
                  value={profileData.address}
                  onChange={(e) => setProfileData({...profileData, address: e.target.value})}
                  data-testid="profile-address"
                />
              </div>
              <div>
                <Label>Description</Label>
                <Textarea
                  placeholder="Brief description about your practice"
                  value={profileData.description}
                  onChange={(e) => setProfileData({...profileData, description: e.target.value})}
                  data-testid="profile-description"
                />
              </div>
              <Button onClick={handleCreateProfile} className="w-full" data-testid="create-profile-btn">
                Create Profile
              </Button>
            </CardContent>
          </Card>
        ) : (
          // Provider Dashboard
          <>
            <div className="mb-8">
              <h1 className="text-3xl font-bold text-gray-900 mb-2" data-testid="provider-dashboard-title">
                Welcome, {profile.name}!
              </h1>
              <p className="text-gray-600">Manage your appointments, services, and availability</p>
            </div>

            {/* Stats */}
            <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
              <Card data-testid="total-appointments-card">
                <CardContent className="p-6">
                  <div className="flex items-center space-x-4">
                    <div className="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center">
                      <Calendar className="w-6 h-6 text-blue-600" />
                    </div>
                    <div>
                      <p className="text-sm text-gray-600">Total</p>
                      <p className="text-2xl font-bold text-gray-900">{appointments.length}</p>
                    </div>
                  </div>
                </CardContent>
              </Card>

              <Card data-testid="pending-appointments-card">
                <CardContent className="p-6">
                  <div className="flex items-center space-x-4">
                    <div className="w-12 h-12 bg-yellow-100 rounded-lg flex items-center justify-center">
                      <Clock className="w-6 h-6 text-yellow-600" />
                    </div>
                    <div>
                      <p className="text-sm text-gray-600">Pending</p>
                      <p className="text-2xl font-bold text-yellow-600">
                        {appointments.filter(a => a.status === 'pending').length}
                      </p>
                    </div>
                  </div>
                </CardContent>
              </Card>

              <Card data-testid="confirmed-appointments-card">
                <CardContent className="p-6">
                  <div className="flex items-center space-x-4">
                    <div className="w-12 h-12 bg-green-100 rounded-lg flex items-center justify-center">
                      <CheckCircle className="w-6 h-6 text-green-600" />
                    </div>
                    <div>
                      <p className="text-sm text-gray-600">Confirmed</p>
                      <p className="text-2xl font-bold text-green-600">
                        {appointments.filter(a => a.status === 'confirmed').length}
                      </p>
                    </div>
                  </div>
                </CardContent>
              </Card>

              <Card data-testid="services-count-card">
                <CardContent className="p-6">
                  <div className="flex items-center space-x-4">
                    <div className="w-12 h-12 bg-purple-100 rounded-lg flex items-center justify-center">
                      <Settings className="w-6 h-6 text-purple-600" />
                    </div>
                    <div>
                      <p className="text-sm text-gray-600">Services</p>
                      <p className="text-2xl font-bold text-purple-600">{services.length}</p>
                    </div>
                  </div>
                </CardContent>
              </Card>
            </div>

            {/* Main Content */}
            <Tabs defaultValue="kyc" className="space-y-6">
              <TabsList className="grid grid-cols-3 lg:grid-cols-11 gap-2">
                <TabsTrigger value="kyc" data-testid="kyc-tab">KYC/Verify</TabsTrigger>
                <TabsTrigger value="chats" data-testid="chats-tab">
                  <MessageCircle className="w-4 h-4 mr-1" />
                  Chats
                </TabsTrigger>
                <TabsTrigger value="articles" data-testid="articles-tab">
                  <FileText className="w-4 h-4 mr-1" />
                  Articles
                </TabsTrigger>
                <TabsTrigger value="appointments" data-testid="appointments-tab">Appointments</TabsTrigger>
                <TabsTrigger value="services" data-testid="services-tab">Services</TabsTrigger>
                <TabsTrigger value="revenue" data-testid="revenue-tab">Revenue</TabsTrigger>
                <TabsTrigger value="refunds" data-testid="refunds-tab">Refunds</TabsTrigger>
                <TabsTrigger value="offers" data-testid="offers-tab">Offers</TabsTrigger>
                <TabsTrigger value="banners" data-testid="banners-tab">Banners</TabsTrigger>
                <TabsTrigger value="payout" data-testid="payout-tab">Payout</TabsTrigger>
                <TabsTrigger value="branches" data-testid="branches-tab">Branches</TabsTrigger>
              </TabsList>

              {/* KYC Tab */}
              <TabsContent value="kyc">
                <KYCUpload 
                  providerId={profile?.id}
                  serviceType={profile?.service_type}
                  status={profile?.status}
                  rejectionReason={profile?.rejection_reason}
                />
              </TabsContent>

              {/* Patient Chats Tab */}
              <TabsContent value="chats">
                <ProviderChats />
              </TabsContent>

              {/* Articles Tab */}
              <TabsContent value="articles">
                <ArticlePublisher />
              </TabsContent>

              {/* Appointments Tab */}
              <TabsContent value="appointments">
                <Card data-testid="appointments-list-card">
                  <CardHeader>
                    <CardTitle>Appointment Requests</CardTitle>
                    <CardDescription>Manage your upcoming and past appointments</CardDescription>
                  </CardHeader>
                  <CardContent>
                    {appointments.length === 0 ? (
                      <div className="text-center py-8" data-testid="no-appointments">
                        <Calendar className="w-12 h-12 text-gray-400 mx-auto mb-4" />
                        <p className="text-gray-600">No appointments yet</p>
                      </div>
                    ) : (
                      <div className="space-y-4">
                        {appointments.map((appointment) => (
                          <Card key={appointment.id} className="card-hover" data-testid={`appointment-${appointment.id}`}>
                            <CardContent className="p-4">
                              <div className="flex items-center justify-between">
                                <div className="space-y-2">
                                  <div className="flex items-center space-x-2">
                                    <Calendar className="w-4 h-4 text-gray-500" />
                                    <span className="font-medium">{appointment.appointment_date}</span>
                                    <Clock className="w-4 h-4 text-gray-500 ml-4" />
                                    <span>{appointment.appointment_time}</span>
                                  </div>
                                  <div className="flex items-center space-x-2">
                                    <User className="w-4 h-4 text-gray-500" />
                                    <span className="text-sm text-gray-600">Patient ID: {appointment.user_id}</span>
                                  </div>
                                  {appointment.notes && (
                                    <p className="text-sm text-gray-600">Notes: {appointment.notes}</p>
                                  )}
                                </div>
                                <div className="flex items-center space-x-2">
                                  <Badge className={getStatusColor(appointment.status)}>
                                    {appointment.status}
                                  </Badge>
                                  {appointment.status === 'pending' && (
                                    <div className="flex space-x-2">
                                      <Button
                                        size="sm"
                                        onClick={() => handleUpdateAppointmentStatus(appointment.id, 'confirmed')}
                                        data-testid={`confirm-${appointment.id}`}
                                      >
                                        <CheckCircle className="w-4 h-4 mr-1" />
                                        Confirm
                                      </Button>
                                      <Button
                                        size="sm"
                                        variant="destructive"
                                        onClick={() => handleUpdateAppointmentStatus(appointment.id, 'cancelled')}
                                        data-testid={`cancel-${appointment.id}`}
                                      >
                                        <XCircle className="w-4 h-4 mr-1" />
                                        Reject
                                      </Button>
                                    </div>
                                  )}
                                  {appointment.status === 'confirmed' && (
                                    <Button
                                      size="sm"
                                      variant="outline"
                                      onClick={() => handleUpdateAppointmentStatus(appointment.id, 'completed')}
                                      data-testid={`complete-${appointment.id}`}
                                    >
                                      Mark Complete
                                    </Button>
                                  )}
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

              {/* Services Tab */}
              <TabsContent value="services">
                <Card data-testid="services-card">
                  <CardHeader>
                    <div className="flex items-center justify-between">
                      <div>
                        <CardTitle>Your Services</CardTitle>
                        <CardDescription>Manage services you offer</CardDescription>
                      </div>
                      <Dialog open={showServiceDialog} onOpenChange={setShowServiceDialog}>
                        <DialogTrigger asChild>
                          <Button data-testid="add-service-btn">
                            <Plus className="w-4 h-4 mr-2" />
                            Add Service
                          </Button>
                        </DialogTrigger>
                        <DialogContent data-testid="add-service-dialog">
                          <DialogHeader>
                            <DialogTitle>Add New Service</DialogTitle>
                            <DialogDescription>Add a new service to your offerings</DialogDescription>
                          </DialogHeader>
                          <div className="space-y-4">
                            <div>
                              <Label>Service Name</Label>
                              <Input
                                placeholder="e.g., Consultation, X-Ray"
                                value={serviceData.name}
                                onChange={(e) => setServiceData({...serviceData, name: e.target.value})}
                                data-testid="service-name-input"
                              />
                            </div>
                            <div>
                              <Label>Description</Label>
                              <Textarea
                                placeholder="Brief description"
                                value={serviceData.description}
                                onChange={(e) => setServiceData({...serviceData, description: e.target.value})}
                                data-testid="service-description-input"
                              />
                            </div>
                            <div className="grid grid-cols-2 gap-4">
                              <div>
                                <Label>Price (₹)</Label>
                                <Input
                                  type="number"
                                  value={serviceData.price}
                                  onChange={(e) => setServiceData({...serviceData, price: e.target.value})}
                                  data-testid="service-price-input"
                                />
                              </div>
                              <div>
                                <Label>Duration (min)</Label>
                                <Input
                                  type="number"
                                  value={serviceData.duration_minutes}
                                  onChange={(e) => setServiceData({...serviceData, duration_minutes: e.target.value})}
                                  data-testid="service-duration-input"
                                />
                              </div>
                            </div>
                            <Button onClick={handleAddService} className="w-full" data-testid="save-service-btn">
                              Save Service
                            </Button>
                          </div>
                        </DialogContent>
                      </Dialog>
                    </div>
                  </CardHeader>
                  <CardContent>
                    {services.length === 0 ? (
                      <div className="text-center py-8" data-testid="no-services">
                        <Settings className="w-12 h-12 text-gray-400 mx-auto mb-4" />
                        <p className="text-gray-600 mb-4">No services added yet</p>
                        <Button onClick={() => setShowServiceDialog(true)} data-testid="add-first-service-btn">
                          Add Your First Service
                        </Button>
                      </div>
                    ) : (
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                        {services.map((service) => (
                          <Card key={service.id} data-testid={`service-${service.id}`}>
                            <CardContent className="p-4">
                              <h3 className="font-semibold text-gray-900 mb-2">{service.name}</h3>
                              {service.description && (
                                <p className="text-sm text-gray-600 mb-3">{service.description}</p>
                              )}
                              <div className="flex items-center justify-between">
                                <div className="flex items-center space-x-4 text-sm">
                                  <div className="flex items-center space-x-1">
                                    <DollarSign className="w-4 h-4 text-gray-500" />
                                    <span className="font-semibold">₹{service.price}</span>
                                  </div>
                                  <div className="flex items-center space-x-1">
                                    <Clock className="w-4 h-4 text-gray-500" />
                                    <span>{service.duration_minutes} min</span>
                                  </div>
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

              {/* Revenue Tab */}
              <TabsContent value="revenue">
                <Card>
                  <CardHeader>
                    <CardTitle className="flex items-center">
                      <TrendingUp className="w-5 h-5 mr-2 text-green-600" />
                      Revenue Analytics
                    </CardTitle>
                    <CardDescription>Track your earnings and financial performance</CardDescription>
                  </CardHeader>
                  <CardContent>
                    {revenue ? (
                      <div className="space-y-6">
                        {/* Summary Cards */}
                        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                          <Card>
                            <CardContent className="p-4">
                              <p className="text-sm text-gray-600">Total Revenue</p>
                              <p className="text-2xl font-bold text-green-600">₹{revenue.total_revenue?.toFixed(2) || 0}</p>
                            </CardContent>
                          </Card>
                          <Card>
                            <CardContent className="p-4">
                              <p className="text-sm text-gray-600">Net Profit</p>
                              <p className="text-2xl font-bold text-blue-600">₹{revenue.net_profit?.toFixed(2) || 0}</p>
                            </CardContent>
                          </Card>
                          <Card>
                            <CardContent className="p-4">
                              <p className="text-sm text-gray-600">Total Bookings</p>
                              <p className="text-2xl font-bold text-purple-600">{revenue.total_bookings || 0}</p>
                            </CardContent>
                          </Card>
                        </div>
                        
                        {/* Period Breakdown */}
                        <div>
                          <h3 className="font-semibold text-lg mb-3">Period Breakdown</h3>
                          <div className="space-y-2">
                            {revenue.by_period && Object.keys(revenue.by_period).length > 0 ? (
                              Object.entries(revenue.by_period).map(([period, data]) => (
                                <Card key={period}>
                                  <CardContent className="p-4">
                                    <div className="flex justify-between items-center">
                                      <span className="font-medium capitalize">{period}</span>
                                      <div className="text-right">
                                        <p className="text-green-600 font-semibold">₹{data.revenue?.toFixed(2) || 0}</p>
                                        <p className="text-xs text-gray-500">{data.bookings || 0} bookings</p>
                                      </div>
                                    </div>
                                  </CardContent>
                                </Card>
                              ))
                            ) : (
                              <p className="text-gray-600">No revenue data available</p>
                            )}
                          </div>
                        </div>
                      </div>
                    ) : (
                      <div className="text-center py-8">
                        <DollarSign className="w-12 h-12 text-gray-400 mx-auto mb-4" />
                        <p className="text-gray-600">No revenue data available</p>
                      </div>
                    )}
                  </CardContent>
                </Card>
              </TabsContent>

              {/* Refunds Tab */}
              <TabsContent value="refunds">
                <Card>
                  <CardHeader>
                    <CardTitle className="flex items-center">
                      <RefreshCcw className="w-5 h-5 mr-2 text-orange-600" />
                      Refund Requests
                    </CardTitle>
                    <CardDescription>Manage customer refund requests</CardDescription>
                  </CardHeader>
                  <CardContent>
                    {refunds.length === 0 ? (
                      <div className="text-center py-8">
                        <RefreshCcw className="w-12 h-12 text-gray-400 mx-auto mb-4" />
                        <p className="text-gray-600">No refund requests</p>
                      </div>
                    ) : (
                      <div className="space-y-4">
                        {refunds.map(refund => (
                          <Card key={refund.id} className="border-l-4 border-l-orange-500">
                            <CardContent className="p-4">
                              <div className="flex items-start justify-between">
                                <div className="space-y-2 flex-1">
                                  <div className="flex items-center space-x-2">
                                    <Badge variant={
                                      refund.status === 'completed' ? 'success' :
                                      refund.status === 'approved' ? 'default' :
                                      refund.status === 'rejected' ? 'destructive' : 'secondary'
                                    }>
                                      {refund.status}
                                    </Badge>
                                    <span className="font-semibold text-lg">₹{refund.amount}</span>
                                  </div>
                                  <div className="text-sm text-gray-600">
                                    <p><strong>Reason:</strong> {refund.reason}</p>
                                    <p><strong>Payment ID:</strong> {refund.payment_id}</p>
                                    <p><strong>Appointment:</strong> {refund.appointment_id}</p>
                                  </div>
                                  <div className="text-xs text-gray-500">
                                    Requested: {new Date(refund.created_at).toLocaleString()}
                                  </div>
                                </div>
                                {refund.status === 'pending' && (
                                  <Button 
                                    onClick={() => handleApproveRefund(refund.id)}
                                    size="sm"
                                    className="ml-4"
                                  >
                                    Approve
                                  </Button>
                                )}
                              </div>
                            </CardContent>
                          </Card>
                        ))}
                      </div>
                    )}
                  </CardContent>
                </Card>
              </TabsContent>

              {/* Offers Tab */}
              <TabsContent value="offers">
                <Card>
                  <CardHeader>
                    <div className="flex items-center justify-between">
                      <div>
                        <CardTitle className="flex items-center">
                          <Tag className="w-5 h-5 mr-2 text-pink-600" />
                          Offers & Coupons
                        </CardTitle>
                        <CardDescription>Create and manage promotional offers</CardDescription>
                      </div>
                      <Dialog open={showOfferDialog} onOpenChange={setShowOfferDialog}>
                        <DialogTrigger asChild>
                          <Button><Plus className="w-4 h-4 mr-2" />Create Offer</Button>
                        </DialogTrigger>
                        <DialogContent className="max-w-2xl max-h-[90vh] overflow-y-auto">
                          <DialogHeader>
                            <DialogTitle>Create New Offer</DialogTitle>
                            <DialogDescription>Set up a promotional offer for your services</DialogDescription>
                          </DialogHeader>
                          <div className="space-y-4">
                            <div>
                              <Label>Title</Label>
                              <Input value={offerData.title} onChange={(e) => setOfferData({...offerData, title: e.target.value})} placeholder="e.g., Summer Special" />
                            </div>
                            <div>
                              <Label>Description</Label>
                              <Textarea value={offerData.description} onChange={(e) => setOfferData({...offerData, description: e.target.value})} placeholder="Offer details" />
                            </div>
                            <div className="grid grid-cols-2 gap-4">
                              <div>
                                <Label>Discount Type</Label>
                                <Select value={offerData.discount_type} onValueChange={(val) => setOfferData({...offerData, discount_type: val})}>
                                  <SelectTrigger><SelectValue /></SelectTrigger>
                                  <SelectContent>
                                    <SelectItem value="percentage">Percentage</SelectItem>
                                    <SelectItem value="flat">Flat Amount</SelectItem>
                                  </SelectContent>
                                </Select>
                              </div>
                              <div>
                                <Label>Discount Value</Label>
                                <Input type="number" value={offerData.discount_value} onChange={(e) => setOfferData({...offerData, discount_value: e.target.value})} placeholder="e.g., 20" />
                              </div>
                            </div>
                            <div>
                              <Label>Coupon Code (Optional)</Label>
                              <Input value={offerData.code} onChange={(e) => setOfferData({...offerData, code: e.target.value})} placeholder="e.g., SUMMER20" />
                            </div>
                            <div className="grid grid-cols-2 gap-4">
                              <div>
                                <Label>Min Amount (₹)</Label>
                                <Input type="number" value={offerData.min_amount} onChange={(e) => setOfferData({...offerData, min_amount: e.target.value})} />
                              </div>
                              <div>
                                <Label>Max Discount (₹)</Label>
                                <Input type="number" value={offerData.max_discount} onChange={(e) => setOfferData({...offerData, max_discount: e.target.value})} placeholder="Optional" />
                              </div>
                            </div>
                            <div className="grid grid-cols-2 gap-4">
                              <div>
                                <Label>Valid From</Label>
                                <Input type="date" value={offerData.valid_from} onChange={(e) => setOfferData({...offerData, valid_from: e.target.value})} />
                              </div>
                              <div>
                                <Label>Valid Until</Label>
                                <Input type="date" value={offerData.valid_until} onChange={(e) => setOfferData({...offerData, valid_until: e.target.value})} />
                              </div>
                            </div>
                            <div>
                              <Label>Usage Limit (Optional)</Label>
                              <Input type="number" value={offerData.usage_limit} onChange={(e) => setOfferData({...offerData, usage_limit: e.target.value})} placeholder="Leave empty for unlimited" />
                            </div>
                            <Button onClick={handleCreateOffer} className="w-full">Create Offer</Button>
                          </div>
                        </DialogContent>
                      </Dialog>
                    </div>
                  </CardHeader>
                  <CardContent>
                    {offers.length === 0 ? (
                      <div className="text-center py-8">
                        <Tag className="w-12 h-12 text-gray-400 mx-auto mb-4" />
                        <p className="text-gray-600 mb-4">No offers yet</p>
                        <Button onClick={() => setShowOfferDialog(true)}>Create Your First Offer</Button>
                      </div>
                    ) : (
                      <div className="space-y-4">
                        {offers.map(offer => (
                          <Card key={offer.id} className="border-l-4 border-l-pink-500">
                            <CardContent className="p-4">
                              <div className="flex items-start justify-between">
                                <div className="space-y-2 flex-1">
                                  <div className="flex items-center space-x-2">
                                    <h3 className="font-semibold text-lg">{offer.title}</h3>
                                    <Badge variant={offer.is_active ? 'success' : 'secondary'}>
                                      {offer.is_active ? 'Active' : 'Inactive'}
                                    </Badge>
                                  </div>
                                  <p className="text-sm text-gray-600">{offer.description}</p>
                                  <div className="flex items-center space-x-4 text-sm">
                                    <span className="font-medium text-pink-600">
                                      {offer.discount_type === 'percentage' ? `${offer.discount_value}% OFF` : `₹${offer.discount_value} OFF`}
                                    </span>
                                    {offer.code && <Badge variant="outline">Code: {offer.code}</Badge>}
                                  </div>
                                  <div className="text-xs text-gray-500">
                                    Valid: {offer.valid_from} to {offer.valid_until}
                                    {offer.usage_limit && ` | Used: ${offer.used_count}/${offer.usage_limit}`}
                                  </div>
                                </div>
                                <Button 
                                  variant="destructive" 
                                  size="sm" 
                                  onClick={() => handleDeleteOffer(offer.id)}
                                  className="ml-4"
                                >
                                  Delete
                                </Button>
                              </div>
                            </CardContent>
                          </Card>
                        ))}
                      </div>
                    )}
                  </CardContent>
                </Card>
              </TabsContent>

              {/* Banners Tab */}
              <TabsContent value="banners">
                <Card>
                  <CardHeader>
                    <div className="flex items-center justify-between">
                      <div>
                        <CardTitle className="flex items-center">
                          <ImageIcon className="w-5 h-5 mr-2 text-indigo-600" />
                          Marketing Banners
                        </CardTitle>
                        <CardDescription>Create promotional banners for your profile</CardDescription>
                      </div>
                      <Dialog open={showBannerDialog} onOpenChange={setShowBannerDialog}>
                        <DialogTrigger asChild>
                          <Button><Plus className="w-4 h-4 mr-2" />Add Banner</Button>
                        </DialogTrigger>
                        <DialogContent>
                          <DialogHeader>
                            <DialogTitle>Create Banner</DialogTitle>
                            <DialogDescription>Add a promotional banner</DialogDescription>
                          </DialogHeader>
                          <div className="space-y-4">
                            <div>
                              <Label>Title</Label>
                              <Input value={bannerData.title} onChange={(e) => setBannerData({...bannerData, title: e.target.value})} placeholder="Banner title" />
                            </div>
                            <div>
                              <Label>Image URL</Label>
                              <Input value={bannerData.image_url} onChange={(e) => setBannerData({...bannerData, image_url: e.target.value})} placeholder="https://example.com/image.jpg" />
                            </div>
                            <div>
                              <Label>Link URL (Optional)</Label>
                              <Input value={bannerData.link_url} onChange={(e) => setBannerData({...bannerData, link_url: e.target.value})} placeholder="https://example.com" />
                            </div>
                            <div>
                              <Label>Display Order</Label>
                              <Input type="number" value={bannerData.display_order} onChange={(e) => setBannerData({...bannerData, display_order: e.target.value})} />
                            </div>
                            <Button onClick={handleCreateBanner} className="w-full">Create Banner</Button>
                          </div>
                        </DialogContent>
                      </Dialog>
                    </div>
                  </CardHeader>
                  <CardContent>
                    {banners.length === 0 ? (
                      <div className="text-center py-8">
                        <ImageIcon className="w-12 h-12 text-gray-400 mx-auto mb-4" />
                        <p className="text-gray-600 mb-4">No banners yet</p>
                        <Button onClick={() => setShowBannerDialog(true)}>Add Your First Banner</Button>
                      </div>
                    ) : (
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                        {banners.map(banner => (
                          <Card key={banner.id}>
                            <CardContent className="p-4">
                              <div className="space-y-2">
                                <img src={banner.image_url} alt={banner.title} className="w-full h-32 object-cover rounded" />
                                <h3 className="font-semibold">{banner.title}</h3>
                                <div className="flex items-center justify-between text-sm">
                                  <Badge variant={banner.is_active ? 'success' : 'secondary'}>
                                    {banner.is_active ? 'Active' : 'Inactive'}
                                  </Badge>
                                  <span className="text-gray-500">Order: {banner.display_order}</span>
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

              {/* Payout Accounts Tab */}
              <TabsContent value="payout">
                <Card>
                  <CardHeader>
                    <div className="flex items-center justify-between">
                      <div>
                        <CardTitle className="flex items-center">
                          <Wallet className="w-5 h-5 mr-2 text-emerald-600" />
                          Payout Accounts
                        </CardTitle>
                        <CardDescription>Manage your payment receiving accounts</CardDescription>
                      </div>
                      <Dialog open={showPayoutDialog} onOpenChange={setShowPayoutDialog}>
                        <DialogTrigger asChild>
                          <Button><Plus className="w-4 h-4 mr-2" />Add Account</Button>
                        </DialogTrigger>
                        <DialogContent>
                          <DialogHeader>
                            <DialogTitle>Add Payout Account</DialogTitle>
                            <DialogDescription>Add a new account to receive payments</DialogDescription>
                          </DialogHeader>
                          <div className="space-y-4">
                            <div>
                              <Label>Account Type</Label>
                              <Select value={payoutData.account_type} onValueChange={(val) => setPayoutData({...payoutData, account_type: val})}>
                                <SelectTrigger><SelectValue /></SelectTrigger>
                                <SelectContent>
                                  <SelectItem value="upi">UPI</SelectItem>
                                  <SelectItem value="bank">Bank Account</SelectItem>
                                  <SelectItem value="wallet">Wallet</SelectItem>
                                </SelectContent>
                              </Select>
                            </div>
                            {payoutData.account_type === 'upi' && (
                              <div>
                                <Label>UPI ID</Label>
                                <Input value={payoutData.upi_id} onChange={(e) => setPayoutData({...payoutData, upi_id: e.target.value})} placeholder="your@upi" />
                              </div>
                            )}
                            {payoutData.account_type === 'bank' && (
                              <>
                                <div>
                                  <Label>Account Number</Label>
                                  <Input value={payoutData.account_number} onChange={(e) => setPayoutData({...payoutData, account_number: e.target.value})} placeholder="1234567890" />
                                </div>
                                <div>
                                  <Label>IFSC Code</Label>
                                  <Input value={payoutData.ifsc_code} onChange={(e) => setPayoutData({...payoutData, ifsc_code: e.target.value})} placeholder="ABCD0123456" />
                                </div>
                              </>
                            )}
                            <div>
                              <Label>Account Holder Name</Label>
                              <Input value={payoutData.account_holder_name} onChange={(e) => setPayoutData({...payoutData, account_holder_name: e.target.value})} placeholder="Full name" />
                            </div>
                            <div className="flex items-center space-x-2">
                              <input 
                                type="checkbox" 
                                id="is_primary"
                                checked={payoutData.is_primary}
                                onChange={(e) => setPayoutData({...payoutData, is_primary: e.target.checked})}
                              />
                              <Label htmlFor="is_primary">Set as primary account</Label>
                            </div>
                            <Button onClick={handleCreatePayoutAccount} className="w-full">Add Account</Button>
                          </div>
                        </DialogContent>
                      </Dialog>
                    </div>
                  </CardHeader>
                  <CardContent>
                    {payoutAccounts.length === 0 ? (
                      <div className="text-center py-8">
                        <Wallet className="w-12 h-12 text-gray-400 mx-auto mb-4" />
                        <p className="text-gray-600 mb-4">No payout accounts yet</p>
                        <Button onClick={() => setShowPayoutDialog(true)}>Add Your First Account</Button>
                      </div>
                    ) : (
                      <div className="space-y-4">
                        {payoutAccounts.map(account => (
                          <Card key={account.id} className="border-l-4 border-l-emerald-500">
                            <CardContent className="p-4">
                              <div className="flex items-start justify-between">
                                <div className="space-y-2 flex-1">
                                  <div className="flex items-center space-x-2">
                                    <Badge className="capitalize">{account.account_type}</Badge>
                                    {account.is_primary && <Badge variant="success">Primary</Badge>}
                                    {account.is_verified && <Badge variant="outline">✓ Verified</Badge>}
                                  </div>
                                  <p className="font-medium">{account.account_holder_name}</p>
                                  {account.upi_id && <p className="text-sm text-gray-600">UPI: {account.upi_id}</p>}
                                  {account.account_number && (
                                    <p className="text-sm text-gray-600">
                                      Account: ****{account.account_number.slice(-4)}
                                      {account.ifsc_code && ` | IFSC: ${account.ifsc_code}`}
                                    </p>
                                  )}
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

              {/* Branches Tab */}
              <TabsContent value="branches">
                {profile && <BranchManagement providerId={profile.id} />}
              </TabsContent>

              {/* Profile Tab (removing old placement) */}
              <TabsContent value="profile">
                <Card data-testid="profile-details-card">
                  <CardHeader>
                    <CardTitle>Profile Information</CardTitle>
                    <CardDescription>Your provider profile details</CardDescription>
                  </CardHeader>
                  <CardContent className="space-y-4">
                    <div className="grid grid-cols-2 gap-4">
                      <div>
                        <Label className="text-gray-600">Name</Label>
                        <p className="font-medium">{profile.name}</p>
                      </div>
                      <div>
                        <Label className="text-gray-600">Service Type</Label>
                        <Badge className="capitalize">{profile.service_type}</Badge>
                      </div>
                    </div>
                    {profile.specialty && (
                      <div>
                        <Label className="text-gray-600">Specialty</Label>
                        <p className="font-medium">{profile.specialty}</p>
                      </div>
                    )}
                    <div className="grid grid-cols-2 gap-4">
                      {profile.experience_years && (
                        <div>
                          <Label className="text-gray-600">Experience</Label>
                          <p className="font-medium">{profile.experience_years} years</p>
                        </div>
                      )}
                      {profile.fees && (
                        <div>
                          <Label className="text-gray-600">Consultation Fee</Label>
                          <p className="font-medium">₹{profile.fees}</p>
                        </div>
                      )}
                    </div>
                    <div>
                      <Label className="text-gray-600">Location</Label>
                      <div className="flex items-center space-x-2 mt-1">
                        <MapPin className="w-4 h-4 text-gray-500" />
                        <p className="font-medium">{profile.location}</p>
                      </div>
                      <p className="text-sm text-gray-600 mt-1">{profile.address}</p>
                    </div>
                    {profile.description && (
                      <div>
                        <Label className="text-gray-600">Description</Label>
                        <p className="text-gray-700">{profile.description}</p>
                      </div>
                    )}
                  </CardContent>
                </Card>
              </TabsContent>
            </Tabs>
          </>
        )}
      </div>
    </div>
  );
};

export default ProviderDashboard;