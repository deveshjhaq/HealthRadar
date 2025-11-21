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
import { Calendar, Clock, User, Settings, Plus, MapPin, DollarSign, Stethoscope, LogOut, CheckCircle, XCircle } from 'lucide-react';
import BranchManagement from '@/pages/BranchManagement';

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
            <Tabs defaultValue="appointments" className="space-y-6">
              <TabsList>
                <TabsTrigger value="appointments" data-testid="appointments-tab">Appointments</TabsTrigger>
                <TabsTrigger value="services" data-testid="services-tab">Services</TabsTrigger>
                <TabsTrigger value="branches" data-testid="branches-tab">Branches</TabsTrigger>
                <TabsTrigger value="profile" data-testid="profile-tab">Profile</TabsTrigger>
              </TabsList>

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

              {/* Branches Tab */}
              <TabsContent value="branches">
                {profile && <BranchManagement providerId={profile.id} />}
              </TabsContent>

              {/* Profile Tab */}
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