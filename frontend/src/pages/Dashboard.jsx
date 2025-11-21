import React, { useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { AuthContext, API } from '@/App';
import { Calendar, Clock, MapPin, User, LogOut, Stethoscope, FileText, Upload, Share2, Plus } from 'lucide-react';
import { toast } from 'sonner';

const Dashboard = () => {
  const navigate = useNavigate();
  const { user, logout } = useContext(AuthContext);
  const [appointments, setAppointments] = useState([]);
  const [medicalRecords, setMedicalRecords] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showRecordDialog, setShowRecordDialog] = useState(false);
  const [shareRecordId, setShareRecordId] = useState(null);
  const [shareProviders, setShareProviders] = useState([]);
  const [selectedProvider, setSelectedProvider] = useState('');
  
  const [recordData, setRecordData] = useState({
    diagnosis: '',
    prescription: '',
    notes: '',
    appointment_id: ''
  });

  useEffect(() => {
    if (user) {
      fetchData();
    }
  }, [user]);

  const fetchData = async () => {
    try {
      const [apptRes, recordsRes] = await Promise.all([
        axios.get(`${API}/appointments/user`),
        axios.get(`${API}/medical-records/patient/${user.id}`)
      ]);
      setAppointments(apptRes.data);
      setMedicalRecords(recordsRes.data);
    } catch (error) {
      console.error('Failed to fetch data:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateRecord = async () => {
    try {
      await axios.post(`${API}/medical-records`, {
        ...recordData,
        patient_id: user.id
      });
      toast.success('Medical record created successfully!');
      setShowRecordDialog(false);
      setRecordData({ diagnosis: '', prescription: '', notes: '', appointment_id: '' });
      fetchData();
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to create record');
    }
  };

  const handleShareRecord = async () => {
    if (!selectedProvider) {
      toast.error('Please select a provider');
      return;
    }
    
    try {
      await axios.post(`${API}/medical-records/${shareRecordId}/share`, {
        provider_ids: [selectedProvider]
      });
      toast.success('Record shared successfully!');
      setShareRecordId(null);
      setSelectedProvider('');
      fetchData();
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to share record');
    }
  };

  useEffect(() => {
    if (shareRecordId) {
      // Fetch providers for sharing
      axios.get(`${API}/providers`).then(res => {
        setShareProviders(res.data);
      }).catch(err => console.error('Failed to fetch providers:', err));
    }
  }, [shareRecordId]);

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

  const upcomingAppointments = appointments.filter(a => ['pending', 'confirmed'].includes(a.status));
  const pastAppointments = appointments.filter(a => ['completed', 'cancelled'].includes(a.status));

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
              </div>
              <Button variant="outline" onClick={handleLogout} data-testid="logout-btn">
                <LogOut className="w-4 h-4 mr-2" />
                Logout
              </Button>
            </div>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Welcome Section */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2" data-testid="dashboard-title">Welcome back, {user?.name}!</h1>
          <p className="text-gray-600">Manage your appointments and healthcare services</p>
        </div>

        {/* Quick Actions */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
          <Card className="card-hover cursor-pointer" onClick={() => navigate('/search')} data-testid="book-appointment-card">
            <CardContent className="p-6">
              <div className="flex items-center space-x-4">
                <div className="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center">
                  <Calendar className="w-6 h-6 text-blue-600" />
                </div>
                <div>
                  <h3 className="font-semibold text-gray-900">Book Appointment</h3>
                  <p className="text-sm text-gray-600">Find and book providers</p>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card data-testid="upcoming-count-card">
            <CardContent className="p-6">
              <div className="flex items-center space-x-4">
                <div className="w-12 h-12 bg-green-100 rounded-lg flex items-center justify-center">
                  <Clock className="w-6 h-6 text-green-600" />
                </div>
                <div>
                  <h3 className="font-semibold text-gray-900">Upcoming</h3>
                  <p className="text-2xl font-bold text-green-600">{upcomingAppointments.length}</p>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card data-testid="past-count-card">
            <CardContent className="p-6">
              <div className="flex items-center space-x-4">
                <div className="w-12 h-12 bg-purple-100 rounded-lg flex items-center justify-center">
                  <Calendar className="w-6 h-6 text-purple-600" />
                </div>
                <div>
                  <h3 className="font-semibold text-gray-900">Past Visits</h3>
                  <p className="text-2xl font-bold text-purple-600">{pastAppointments.length}</p>
                </div>
              </div>
            </CardContent>
          </Card>
        </div>

        {/* Main Tabs */}
        <Tabs defaultValue="appointments" className="w-full">
          <TabsList className="mb-6">
            <TabsTrigger value="appointments">Appointments</TabsTrigger>
            <TabsTrigger value="records">Medical Records</TabsTrigger>
          </TabsList>

          {/* Appointments Tab */}
          <TabsContent value="appointments">
            <Card data-testid="appointments-card">
              <CardHeader>
                <CardTitle>Your Appointments</CardTitle>
                <CardDescription>View and manage your healthcare appointments</CardDescription>
              </CardHeader>
              <CardContent>
            {loading ? (
              <div className="text-center py-8">
                <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto"></div>
              </div>
            ) : appointments.length === 0 ? (
              <div className="text-center py-8" data-testid="no-appointments">
                <Calendar className="w-12 h-12 text-gray-400 mx-auto mb-4" />
                <p className="text-gray-600 mb-4">No appointments yet</p>
                <Button onClick={() => navigate('/search')} data-testid="book-first-appointment-btn">
                  Book Your First Appointment
                </Button>
              </div>
            ) : (
              <Tabs defaultValue="upcoming" className="w-full">
                <TabsList>
                  <TabsTrigger value="upcoming" data-testid="upcoming-tab">Upcoming ({upcomingAppointments.length})</TabsTrigger>
                  <TabsTrigger value="past" data-testid="past-tab">Past ({pastAppointments.length})</TabsTrigger>
                </TabsList>

                <TabsContent value="upcoming" className="space-y-4 mt-4">
                  {upcomingAppointments.length === 0 ? (
                    <p className="text-center text-gray-600 py-4" data-testid="no-upcoming">No upcoming appointments</p>
                  ) : (
                    upcomingAppointments.map((appointment) => (
                      <Card key={appointment.id} className="card-hover cursor-pointer" data-testid={`appointment-${appointment.id}`} onClick={() => navigate(`/appointment/${appointment.id}`)}>
                        <CardContent className="p-4">
                          <div className="flex items-center justify-between">
                            <div className="space-y-2 flex-1">
                              <div className="flex items-center space-x-2">
                                <Calendar className="w-4 h-4 text-gray-500" />
                                <span className="font-medium">{appointment.appointment_date}</span>
                                <Clock className="w-4 h-4 text-gray-500 ml-4" />
                                <span>{appointment.appointment_time}</span>
                              </div>
                              <div className="flex items-center space-x-2">
                                <MapPin className="w-4 h-4 text-gray-500" />
                                <span className="text-sm text-gray-600">Provider ID: {appointment.provider_id}</span>
                              </div>
                              {appointment.notes && (
                                <p className="text-sm text-gray-600">Notes: {appointment.notes}</p>
                              )}
                            </div>
                            <div className="flex items-center space-x-2">
                              <Badge className={getStatusColor(appointment.status)} data-testid={`status-${appointment.status}`}>
                                {appointment.status}
                              </Badge>
                              <Button variant="outline" size="sm" onClick={(e) => { e.stopPropagation(); navigate(`/appointment/${appointment.id}`); }}>
                                View Details
                              </Button>
                            </div>
                          </div>
                        </CardContent>
                      </Card>
                    ))
                  )}
                </TabsContent>

                <TabsContent value="past" className="space-y-4 mt-4">
                  {pastAppointments.length === 0 ? (
                    <p className="text-center text-gray-600 py-4" data-testid="no-past">No past appointments</p>
                  ) : (
                    pastAppointments.map((appointment) => (
                      <Card key={appointment.id} className="opacity-75 cursor-pointer hover:opacity-100" data-testid={`appointment-${appointment.id}`} onClick={() => navigate(`/appointment/${appointment.id}`)}>
                        <CardContent className="p-4">
                          <div className="flex items-center justify-between">
                            <div className="space-y-2 flex-1">
                              <div className="flex items-center space-x-2">
                                <Calendar className="w-4 h-4 text-gray-500" />
                                <span className="font-medium">{appointment.appointment_date}</span>
                                <Clock className="w-4 h-4 text-gray-500 ml-4" />
                                <span>{appointment.appointment_time}</span>
                              </div>
                              <div className="flex items-center space-x-2">
                                <MapPin className="w-4 h-4 text-gray-500" />
                                <span className="text-sm text-gray-600">Provider ID: {appointment.provider_id}</span>
                              </div>
                            </div>
                            <div className="flex items-center space-x-2">
                              <Badge className={getStatusColor(appointment.status)}>
                                {appointment.status}
                              </Badge>
                              <Button variant="outline" size="sm" onClick={(e) => { e.stopPropagation(); navigate(`/appointment/${appointment.id}`); }}>
                                View Details
                              </Button>
                            </div>
                          </div>
                        </CardContent>
                      </Card>
                    ))
                  )}
                </TabsContent>
              </Tabs>
            )}
          </CardContent>
        </Card>
      </TabsContent>

      {/* Medical Records Tab */}
      <TabsContent value="records">
        <Card>
          <CardHeader>
            <div className="flex items-center justify-between">
              <div>
                <CardTitle>Medical Records</CardTitle>
                <CardDescription>View and share your medical records</CardDescription>
              </div>
              <Dialog open={showRecordDialog} onOpenChange={setShowRecordDialog}>
                <DialogTrigger asChild>
                  <Button>
                    <Plus className="w-4 h-4 mr-2" />
                    Add Record
                  </Button>
                </DialogTrigger>
                <DialogContent>
                  <DialogHeader>
                    <DialogTitle>Create Medical Record</DialogTitle>
                    <DialogDescription>Add a new medical record to your profile</DialogDescription>
                  </DialogHeader>
                  <div className="space-y-4">
                    <div>
                      <Label htmlFor="diagnosis">Diagnosis</Label>
                      <Input
                        id="diagnosis"
                        value={recordData.diagnosis}
                        onChange={(e) => setRecordData({...recordData, diagnosis: e.target.value})}
                        placeholder="Enter diagnosis"
                      />
                    </div>
                    <div>
                      <Label htmlFor="prescription">Prescription</Label>
                      <Textarea
                        id="prescription"
                        value={recordData.prescription}
                        onChange={(e) => setRecordData({...recordData, prescription: e.target.value})}
                        placeholder="Enter prescription details"
                      />
                    </div>
                    <div>
                      <Label htmlFor="notes">Notes</Label>
                      <Textarea
                        id="notes"
                        value={recordData.notes}
                        onChange={(e) => setRecordData({...recordData, notes: e.target.value})}
                        placeholder="Additional notes"
                      />
                    </div>
                    <div>
                      <Label htmlFor="appointment">Link to Appointment (Optional)</Label>
                      <Select 
                        value={recordData.appointment_id}
                        onValueChange={(val) => setRecordData({...recordData, appointment_id: val})}
                      >
                        <SelectTrigger>
                          <SelectValue placeholder="Select appointment" />
                        </SelectTrigger>
                        <SelectContent>
                          {appointments.map(apt => (
                            <SelectItem key={apt.id} value={apt.id}>
                              {apt.appointment_date} - {apt.appointment_time}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                    </div>
                    <Button onClick={handleCreateRecord} className="w-full">Create Record</Button>
                  </div>
                </DialogContent>
              </Dialog>
            </div>
          </CardHeader>
          <CardContent>
            {medicalRecords.length === 0 ? (
              <div className="text-center py-8">
                <FileText className="w-12 h-12 text-gray-400 mx-auto mb-4" />
                <p className="text-gray-600 mb-4">No medical records yet</p>
                <Button onClick={() => setShowRecordDialog(true)}>
                  <Plus className="w-4 h-4 mr-2" />
                  Add Your First Record
                </Button>
              </div>
            ) : (
              <div className="space-y-4">
                {medicalRecords.map(record => (
                  <Card key={record.id} className="border-l-4 border-l-blue-500">
                    <CardContent className="p-4">
                      <div className="flex items-start justify-between">
                        <div className="space-y-2 flex-1">
                          <div className="flex items-center space-x-2">
                            <FileText className="w-5 h-5 text-blue-600" />
                            <span className="font-semibold">Medical Record</span>
                            <Badge variant={record.is_shared ? "success" : "secondary"}>
                              {record.is_shared ? 'Shared' : 'Private'}
                            </Badge>
                          </div>
                          {record.diagnosis && (
                            <div>
                              <span className="text-sm font-medium text-gray-700">Diagnosis: </span>
                              <span className="text-sm text-gray-600">{record.diagnosis}</span>
                            </div>
                          )}
                          {record.prescription && (
                            <div>
                              <span className="text-sm font-medium text-gray-700">Prescription: </span>
                              <span className="text-sm text-gray-600">{record.prescription}</span>
                            </div>
                          )}
                          {record.notes && (
                            <div>
                              <span className="text-sm font-medium text-gray-700">Notes: </span>
                              <span className="text-sm text-gray-600">{record.notes}</span>
                            </div>
                          )}
                          <div className="text-xs text-gray-500">
                            Created: {new Date(record.created_at).toLocaleDateString()}
                          </div>
                          {record.shared_with && record.shared_with.length > 0 && (
                            <div className="text-xs text-gray-500">
                              Shared with {record.shared_with.length} provider(s)
                            </div>
                          )}
                        </div>
                        <Dialog open={shareRecordId === record.id} onOpenChange={(open) => !open && setShareRecordId(null)}>
                          <DialogTrigger asChild>
                            <Button variant="outline" size="sm" onClick={() => setShareRecordId(record.id)}>
                              <Share2 className="w-4 h-4 mr-2" />
                              Share
                            </Button>
                          </DialogTrigger>
                          <DialogContent>
                            <DialogHeader>
                              <DialogTitle>Share Medical Record</DialogTitle>
                              <DialogDescription>Select a provider to share this record with</DialogDescription>
                            </DialogHeader>
                            <div className="space-y-4">
                              <div>
                                <Label>Select Provider</Label>
                                <Select value={selectedProvider} onValueChange={setSelectedProvider}>
                                  <SelectTrigger>
                                    <SelectValue placeholder="Choose provider" />
                                  </SelectTrigger>
                                  <SelectContent>
                                    {shareProviders.map(provider => (
                                      <SelectItem key={provider.id} value={provider.id}>
                                        {provider.name} - {provider.specialty || provider.service_type}
                                      </SelectItem>
                                    ))}
                                  </SelectContent>
                                </Select>
                              </div>
                              <Button onClick={handleShareRecord} className="w-full">
                                Share Record
                              </Button>
                            </div>
                          </DialogContent>
                        </Dialog>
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

export default Dashboard;