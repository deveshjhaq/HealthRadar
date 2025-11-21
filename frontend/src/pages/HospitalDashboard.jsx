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
import { Hospital, User, Users, Plus, MapPin, Phone, Mail, Stethoscope, LogOut, Building } from 'lucide-react';

const HospitalDashboard = () => {
  const navigate = useNavigate();
  const { user, logout } = useContext(AuthContext);
  const [hospital, setHospital] = useState(null);
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showHospitalDialog, setShowHospitalDialog] = useState(false);
  const [showEmployeeDialog, setShowEmployeeDialog] = useState(false);

  const [hospitalData, setHospitalData] = useState({
    name: '',
    location: '',
    address: '',
    phone: '',
    email: '',
    description: '',
    facilities: []
  });

  const [employeeData, setEmployeeData] = useState({
    service_type: 'doctor',
    name: '',
    specialty: '',
    experience_years: '',
    fees: '',
    location: '',
    address: '',
    description: ''
  });

  useEffect(() => {
    if (user && user.role === 'hospital') {
      fetchHospitalData();
    }
  }, [user]);

  const fetchHospitalData = async () => {
    try {
      const hospitalsRes = await axios.get(`${API}/hospitals`);
      const myHospital = hospitalsRes.data.find(h => h.user_id === user.id);
      
      if (myHospital) {
        setHospital(myHospital);
        
        // Fetch employees
        const employeesRes = await axios.get(`${API}/hospitals/${myHospital.id}/providers`);
        setEmployees(employeesRes.data);
      }
    } catch (error) {
      console.error('Failed to fetch hospital data:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateHospital = async () => {
    try {
      const response = await axios.post(`${API}/hospitals`, hospitalData);
      setHospital(response.data);
      setShowHospitalDialog(false);
      toast.success('Hospital profile created successfully!');
      fetchHospitalData();
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to create hospital profile');
    }
  };

  const handleAddEmployee = async () => {
    if (!hospital) {
      toast.error('Please create your hospital profile first');
      return;
    }

    try {
      await axios.post(`${API}/providers`, {
        ...employeeData,
        parent_hospital_id: hospital.id,
        is_independent: false
      });
      setShowEmployeeDialog(false);
      toast.success('Employee added successfully!');
      setEmployeeData({
        service_type: 'doctor',
        name: '',
        specialty: '',
        experience_years: '',
        fees: '',
        location: hospital.location,
        address: hospital.address,
        description: ''
      });
      fetchHospitalData();
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to add employee');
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
                <User className="w-5 h-5" />
                <span className="font-medium">{user?.name}</span>
                <Badge variant="secondary" className="capitalize">Hospital Admin</Badge>
              </div>
              <Button variant="outline" onClick={handleLogout} data-testid="hospital-logout-btn">
                <LogOut className="w-4 h-4 mr-2" />
                Logout
              </Button>
            </div>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {!hospital ? (
          // Setup Hospital
          <Card className="max-w-2xl mx-auto" data-testid="setup-hospital-card">
            <CardHeader>
              <CardTitle>Setup Your Hospital Profile</CardTitle>
              <CardDescription>Create your hospital profile to manage staff and departments</CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div>
                <Label>Hospital Name</Label>
                <Input
                  placeholder="e.g., City General Hospital"
                  value={hospitalData.name}
                  onChange={(e) => setHospitalData({...hospitalData, name: e.target.value})}
                  data-testid="hospital-name"
                />
              </div>
              <div>
                <Label>City/Location</Label>
                <Input
                  placeholder="e.g., Mumbai, Delhi"
                  value={hospitalData.location}
                  onChange={(e) => setHospitalData({...hospitalData, location: e.target.value})}
                  data-testid="hospital-location"
                />
              </div>
              <div>
                <Label>Full Address</Label>
                <Textarea
                  placeholder="Complete address with pincode"
                  value={hospitalData.address}
                  onChange={(e) => setHospitalData({...hospitalData, address: e.target.value})}
                  data-testid="hospital-address"
                />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <Label>Phone</Label>
                  <Input
                    type="tel"
                    placeholder="+91 98765 43210"
                    value={hospitalData.phone}
                    onChange={(e) => setHospitalData({...hospitalData, phone: e.target.value})}
                    data-testid="hospital-phone"
                  />
                </div>
                <div>
                  <Label>Email</Label>
                  <Input
                    type="email"
                    placeholder="contact@hospital.com"
                    value={hospitalData.email}
                    onChange={(e) => setHospitalData({...hospitalData, email: e.target.value})}
                    data-testid="hospital-email"
                  />
                </div>
              </div>
              <div>
                <Label>Description</Label>
                <Textarea
                  placeholder="Brief description about your hospital"
                  value={hospitalData.description}
                  onChange={(e) => setHospitalData({...hospitalData, description: e.target.value})}
                  data-testid="hospital-description"
                />
              </div>
              <Button onClick={handleCreateHospital} className="w-full" data-testid="create-hospital-btn">
                Create Hospital Profile
              </Button>
            </CardContent>
          </Card>
        ) : (
          // Hospital Dashboard
          <>
            <div className="mb-8">
              <h1 className="text-3xl font-bold text-gray-900 mb-2" data-testid="hospital-dashboard-title">
                {hospital.name}
              </h1>
              <p className="text-gray-600">Manage your hospital staff and departments</p>
            </div>

            {/* Stats */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
              <Card data-testid="total-staff-card">
                <CardContent className="p-6">
                  <div className="flex items-center space-x-4">
                    <div className="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center">
                      <Users className="w-6 h-6 text-blue-600" />
                    </div>
                    <div>
                      <p className="text-sm text-gray-600">Total Staff</p>
                      <p className="text-2xl font-bold text-gray-900">{employees.length}</p>
                    </div>
                  </div>
                </CardContent>
              </Card>

              <Card data-testid="doctors-count-card">
                <CardContent className="p-6">
                  <div className="flex items-center space-x-4">
                    <div className="w-12 h-12 bg-green-100 rounded-lg flex items-center justify-center">
                      <Stethoscope className="w-6 h-6 text-green-600" />
                    </div>
                    <div>
                      <p className="text-sm text-gray-600">Doctors</p>
                      <p className="text-2xl font-bold text-green-600">
                        {employees.filter(e => e.service_type === 'doctor').length}
                      </p>
                    </div>
                  </div>
                </CardContent>
              </Card>

              <Card data-testid="departments-card">
                <CardContent className="p-6">
                  <div className="flex items-center space-x-4">
                    <div className="w-12 h-12 bg-purple-100 rounded-lg flex items-center justify-center">
                      <Building className="w-6 h-6 text-purple-600" />
                    </div>
                    <div>
                      <p className="text-sm text-gray-600">Departments</p>
                      <p className="text-2xl font-bold text-purple-600">
                        {new Set(employees.map(e => e.service_type)).size}
                      </p>
                    </div>
                  </div>
                </CardContent>
              </Card>
            </div>

            {/* Main Content */}
            <Tabs defaultValue="staff" className="space-y-6">
              <TabsList>
                <TabsTrigger value="staff" data-testid="staff-tab">Staff Management</TabsTrigger>
                <TabsTrigger value="profile" data-testid="hospital-profile-tab">Hospital Profile</TabsTrigger>
              </TabsList>

              {/* Staff Tab */}
              <TabsContent value="staff">
                <Card data-testid="staff-card">
                  <CardHeader>
                    <div className="flex items-center justify-between">
                      <div>
                        <CardTitle>Hospital Staff</CardTitle>
                        <CardDescription>Manage doctors, labs, and other staff members</CardDescription>
                      </div>
                      <Dialog open={showEmployeeDialog} onOpenChange={setShowEmployeeDialog}>
                        <DialogTrigger asChild>
                          <Button data-testid="add-employee-btn">
                            <Plus className="w-4 h-4 mr-2" />
                            Add Staff Member
                          </Button>
                        </DialogTrigger>
                        <DialogContent className="max-w-2xl" data-testid="add-employee-dialog">
                          <DialogHeader>
                            <DialogTitle>Add Staff Member</DialogTitle>
                            <DialogDescription>Add a new doctor, lab, or service to your hospital</DialogDescription>
                          </DialogHeader>
                          <div className="space-y-4">
                            <div>
                              <Label>Department/Type</Label>
                              <Select value={employeeData.service_type} onValueChange={(val) => setEmployeeData({...employeeData, service_type: val})}>
                                <SelectTrigger data-testid="employee-type">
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
                              <Label>Name</Label>
                              <Input
                                placeholder="e.g., Dr. Rajesh Kumar"
                                value={employeeData.name}
                                onChange={(e) => setEmployeeData({...employeeData, name: e.target.value})}
                                data-testid="employee-name"
                              />
                            </div>
                            <div>
                              <Label>Specialty</Label>
                              <Input
                                placeholder="e.g., Cardiology, Pathology"
                                value={employeeData.specialty}
                                onChange={(e) => setEmployeeData({...employeeData, specialty: e.target.value})}
                                data-testid="employee-specialty"
                              />
                            </div>
                            <div className="grid grid-cols-2 gap-4">
                              <div>
                                <Label>Experience (years)</Label>
                                <Input
                                  type="number"
                                  value={employeeData.experience_years}
                                  onChange={(e) => setEmployeeData({...employeeData, experience_years: e.target.value})}
                                  data-testid="employee-experience"
                                />
                              </div>
                              <div>
                                <Label>Consultation Fee (₹)</Label>
                                <Input
                                  type="number"
                                  value={employeeData.fees}
                                  onChange={(e) => setEmployeeData({...employeeData, fees: e.target.value})}
                                  data-testid="employee-fees"
                                />
                              </div>
                            </div>
                            <div>
                              <Label>Description</Label>
                              <Textarea
                                placeholder="Brief description"
                                value={employeeData.description}
                                onChange={(e) => setEmployeeData({...employeeData, description: e.target.value})}
                                data-testid="employee-description"
                              />
                            </div>
                            <Button onClick={handleAddEmployee} className="w-full" data-testid="save-employee-btn">
                              Add to Hospital
                            </Button>
                          </div>
                        </DialogContent>
                      </Dialog>
                    </div>
                  </CardHeader>
                  <CardContent>
                    {employees.length === 0 ? (
                      <div className="text-center py-8" data-testid="no-employees">
                        <Users className="w-12 h-12 text-gray-400 mx-auto mb-4" />
                        <p className="text-gray-600 mb-4">No staff members added yet</p>
                        <Button onClick={() => setShowEmployeeDialog(true)} data-testid="add-first-employee-btn">
                          Add Your First Staff Member
                        </Button>
                      </div>
                    ) : (
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                        {employees.map((employee) => (
                          <Card key={employee.id} className="card-hover" data-testid={`employee-${employee.id}`}>
                            <CardContent className="p-4">
                              <div className="flex items-start justify-between mb-3">
                                <div>
                                  <h3 className="font-semibold text-gray-900">{employee.name}</h3>
                                  <p className="text-sm text-gray-600">{employee.specialty}</p>
                                </div>
                                <Badge className="capitalize">{employee.service_type}</Badge>
                              </div>
                              <div className="space-y-2 text-sm">
                                {employee.experience_years && (
                                  <p className="text-gray-600">{employee.experience_years} years experience</p>
                                )}
                                {employee.fees && (
                                  <p className="font-medium text-gray-900">₹{employee.fees} consultation fee</p>
                                )}
                                {employee.description && (
                                  <p className="text-gray-600 line-clamp-2">{employee.description}</p>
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

              {/* Profile Tab */}
              <TabsContent value="profile">
                <Card data-testid="hospital-profile-card">
                  <CardHeader>
                    <CardTitle>Hospital Information</CardTitle>
                    <CardDescription>Your hospital profile details</CardDescription>
                  </CardHeader>
                  <CardContent className="space-y-4">
                    <div>
                      <Label className="text-gray-600">Hospital Name</Label>
                      <p className="font-medium text-lg">{hospital.name}</p>
                    </div>
                    <div>
                      <Label className="text-gray-600">Location</Label>
                      <div className="flex items-center space-x-2 mt-1">
                        <MapPin className="w-4 h-4 text-gray-500" />
                        <p className="font-medium">{hospital.location}</p>
                      </div>
                      <p className="text-sm text-gray-600 mt-1">{hospital.address}</p>
                    </div>
                    <div className="grid grid-cols-2 gap-4">
                      <div>
                        <Label className="text-gray-600">Phone</Label>
                        <div className="flex items-center space-x-2 mt-1">
                          <Phone className="w-4 h-4 text-gray-500" />
                          <p className="font-medium">{hospital.phone}</p>
                        </div>
                      </div>
                      <div>
                        <Label className="text-gray-600">Email</Label>
                        <div className="flex items-center space-x-2 mt-1">
                          <Mail className="w-4 h-4 text-gray-500" />
                          <p className="font-medium">{hospital.email}</p>
                        </div>
                      </div>
                    </div>
                    {hospital.description && (
                      <div>
                        <Label className="text-gray-600">Description</Label>
                        <p className="text-gray-700 mt-1">{hospital.description}</p>
                      </div>
                    )}
                    {hospital.facilities && hospital.facilities.length > 0 && (
                      <div>
                        <Label className="text-gray-600">Facilities</Label>
                        <div className="flex flex-wrap gap-2 mt-2">
                          {hospital.facilities.map((facility, index) => (
                            <Badge key={index} variant="outline">{facility}</Badge>
                          ))}
                        </div>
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

export default HospitalDashboard;