import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/card";
import { Button } from "../components/ui/button";
import { Input } from "../components/ui/input";
import { Label } from "../components/ui/label";
import { Textarea } from "../components/ui/textarea";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "../components/ui/select";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "../components/ui/tabs";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "../components/ui/dialog";
import { Droplet, Search, Plus, MapPin, Phone } from 'lucide-react';
import { Badge } from "../components/ui/badge";
import PatientHeader from "../components/PatientHeader";

const BloodBankPage = () => {
  const [bloodBanks, setBloodBanks] = useState([]);
  const [bloodRequests, setBloodRequests] = useState([]);
  const [searchCity, setSearchCity] = useState('');
  const [searchBloodGroup, setSearchBloodGroup] = useState('');
  const [loading, setLoading] = useState(false);
  const [requestDialogOpen, setRequestDialogOpen] = useState(false);
  const [donorDialogOpen, setDonorDialogOpen] = useState(false);
  const [requestForm, setRequestForm] = useState({
    blood_group: 'A+',
    units: 1,
    required_by: '',
    hospital_name: '',
    city: '',
    contact_number: '',
    urgency: 'medium',
    notes: ''
  });

  useEffect(() => {
    fetchBloodRequests();
  }, []);

  const fetchBloodBanks = async () => {
    setLoading(true);
    try {
      const params = new URLSearchParams();
      if (searchCity) params.append('city', searchCity);
      if (searchBloodGroup && searchBloodGroup !== 'all') params.append('blood_group', searchBloodGroup);

      const response = await axios.get(
        `${process.env.REACT_APP_API_URL}/blood-banks?${params.toString()}`
      );
      setBloodBanks(response.data.blood_banks || []);
    } catch (error) {
      console.error('Error fetching blood banks:', error);
    } finally {
      setLoading(false);
    }
  };

  const fetchBloodRequests = async () => {
    try {
      const response = await axios.get(
        `${process.env.REACT_APP_API_URL}/blood-requests`
      );
      setBloodRequests(response.data.requests || []);
    } catch (error) {
      console.error('Error fetching blood requests:', error);
    }
  };

  const handleCreateRequest = async (e) => {
    e.preventDefault();
    try {
      const token = localStorage.getItem('token');
      await axios.post(
        `${process.env.REACT_APP_API_URL}/blood-requests`,
        requestForm,
        { headers: { Authorization: `Bearer ${token}` } }
      );
      alert('Blood request created successfully!');
      setRequestDialogOpen(false);
      fetchBloodRequests();
    } catch (error) {
      console.error('Error creating blood request:', error);
      alert('Failed to create request');
    }
  };

  const handleRegisterDonor = async (e) => {
    e.preventDefault();
    const formData = new FormData(e.target);
    
    try {
      const token = localStorage.getItem('token');
      await axios.post(
        `${process.env.REACT_APP_API_URL}/blood-donors`,
        {
          blood_group: formData.get('blood_group'),
          city: formData.get('city'),
          contact_number: formData.get('contact_number'),
          last_donation_date: formData.get('last_donation_date')
        },
        { headers: { Authorization: `Bearer ${token}` } }
      );
      alert('Registered as blood donor successfully!');
      setDonorDialogOpen(false);
    } catch (error) {
      console.error('Error registering donor:', error);
      alert('Failed to register');
    }
  };

  const bloodGroups = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];

  return (
    <div className="min-h-screen bg-gray-50">
      <PatientHeader />
      
      <div className="container mx-auto px-4 py-8 max-w-7xl">
        <div className="flex justify-between items-center mb-6">
          <div>
            <h1 className="text-3xl font-bold text-gray-900 flex items-center">
              <Droplet className="h-8 w-8 text-red-600 mr-3" />
              Blood Bank
            </h1>
            <p className="text-gray-600 mt-1">Search blood banks, request blood, or donate</p>
          </div>
          <div className="flex space-x-3">
            <Button onClick={() => setRequestDialogOpen(true)} variant="destructive">
              <Plus className="h-4 w-4 mr-2" />
              Request Blood
            </Button>
            <Button onClick={() => setDonorDialogOpen(true)}>
              <Droplet className="h-4 w-4 mr-2" />
              Become Donor
            </Button>
          </div>
        </div>

        <Tabs defaultValue="search" className="space-y-6">
          <TabsList>
            <TabsTrigger value="search">Search Blood Banks</TabsTrigger>
            <TabsTrigger value="requests">Blood Requests</TabsTrigger>
          </TabsList>

          <TabsContent value="search" className="space-y-6">
            {/* Search Filters */}
            <Card>
              <CardHeader>
                <CardTitle>Search Blood Banks</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="flex flex-wrap gap-4">
                  <div className="flex-1 min-w-[200px]">
                    <Label>City</Label>
                    <Input
                      placeholder="Enter city name"
                      value={searchCity}
                      onChange={(e) => setSearchCity(e.target.value)}
                    />
                  </div>
                  <div className="w-40">
                    <Label>Blood Group</Label>
                    <Select value={searchBloodGroup} onValueChange={setSearchBloodGroup}>
                      <SelectTrigger>
                        <SelectValue placeholder="All Groups" />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="all">All</SelectItem>
                        {bloodGroups.map(group => (
                          <SelectItem key={group} value={group}>{group}</SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                  </div>
                  <div className="self-end">
                    <Button onClick={fetchBloodBanks}>
                      <Search className="h-4 w-4 mr-2" />
                      Search
                    </Button>
                  </div>
                </div>
              </CardContent>
            </Card>

            {/* Blood Banks List */}
            {loading ? (
              <div className="grid gap-4">
                {[1, 2, 3].map(i => (
                  <div key={i} className="h-32 bg-gray-200 rounded-lg animate-pulse" />
                ))}
              </div>
            ) : bloodBanks.length === 0 ? (
              <Card>
                <CardContent className="py-12 text-center text-gray-500">
                  Click "Search" to find blood banks
                </CardContent>
              </Card>
            ) : (
              <div className="grid gap-4">
                {bloodBanks.map((bank) => (
                  <Card key={bank.id}>
                    <CardContent className="pt-6">
                      <div className="flex justify-between items-start">
                        <div>
                          <h3 className="font-semibold text-lg text-gray-900">{bank.name}</h3>
                          <div className="mt-2 space-y-1 text-sm text-gray-600">
                            <p className="flex items-center">
                              <MapPin className="h-4 w-4 mr-2" />
                              {bank.address}, {bank.city}
                            </p>
                            <p className="flex items-center">
                              <Phone className="h-4 w-4 mr-2" />
                              {bank.phone}
                            </p>
                          </div>
                          <div className="flex flex-wrap gap-2 mt-3">
                            {bank.available_blood_groups?.map(group => (
                              <Badge key={group} variant="outline">{group}</Badge>
                            ))}
                          </div>
                        </div>
                      </div>
                    </CardContent>
                  </Card>
                ))}
              </div>
            )}
          </TabsContent>

          <TabsContent value="requests" className="space-y-4">
            {bloodRequests.length === 0 ? (
              <Card>
                <CardContent className="py-12 text-center text-gray-500">
                  No active blood requests
                </CardContent>
              </Card>
            ) : (
              bloodRequests.map((request) => (
                <Card key={request.id} className="border-l-4 border-l-red-500">
                  <CardContent className="pt-6">
                    <div className="flex justify-between items-start">
                      <div className="flex-1">
                        <div className="flex items-center space-x-3 mb-2">
                          <Badge variant="destructive" className="text-lg px-3 py-1">
                            {request.blood_group}
                          </Badge>
                          <Badge className={
                            request.urgency === 'critical' ? 'bg-red-600' :
                            request.urgency === 'high' ? 'bg-orange-500' :
                            'bg-yellow-500'
                          }>
                            {request.urgency} urgency
                          </Badge>
                        </div>
                        <h3 className="font-semibold text-gray-900">
                          {request.user_name} needs {request.units} unit(s)
                        </h3>
                        <div className="mt-2 space-y-1 text-sm text-gray-600">
                          <p>🏥 {request.hospital_name}</p>
                          <p>📍 {request.city}</p>
                          <p>📅 Required by: {new Date(request.required_by).toLocaleDateString()}</p>
                          <p>📞 Contact: {request.contact_number}</p>
                          {request.notes && <p className="text-gray-700">📝 {request.notes}</p>}
                        </div>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              ))
            )}
          </TabsContent>
        </Tabs>

        {/* Create Request Dialog */}
        <Dialog open={requestDialogOpen} onOpenChange={setRequestDialogOpen}>
          <DialogContent className="max-w-md">
            <DialogHeader>
              <DialogTitle>Request Blood</DialogTitle>
              <DialogDescription>Submit a blood requirement request</DialogDescription>
            </DialogHeader>
            <form onSubmit={handleCreateRequest}>
              <div className="space-y-4 py-4">
                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <Label>Blood Group *</Label>
                    <Select
                      value={requestForm.blood_group}
                      onValueChange={(value) => setRequestForm({...requestForm, blood_group: value})}
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        {bloodGroups.map(group => (
                          <SelectItem key={group} value={group}>{group}</SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                  </div>
                  <div>
                    <Label>Units *</Label>
                    <Input
                      type="number"
                      min="1"
                      value={requestForm.units}
                      onChange={(e) => setRequestForm({...requestForm, units: parseInt(e.target.value)})}
                      required
                    />
                  </div>
                </div>
                <div>
                  <Label>Hospital Name *</Label>
                  <Input
                    value={requestForm.hospital_name}
                    onChange={(e) => setRequestForm({...requestForm, hospital_name: e.target.value})}
                    required
                  />
                </div>
                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <Label>City *</Label>
                    <Input
                      value={requestForm.city}
                      onChange={(e) => setRequestForm({...requestForm, city: e.target.value})}
                      required
                    />
                  </div>
                  <div>
                    <Label>Required By *</Label>
                    <Input
                      type="date"
                      value={requestForm.required_by}
                      onChange={(e) => setRequestForm({...requestForm, required_by: e.target.value})}
                      required
                    />
                  </div>
                </div>
                <div>
                  <Label>Contact Number *</Label>
                  <Input
                    type="tel"
                    value={requestForm.contact_number}
                    onChange={(e) => setRequestForm({...requestForm, contact_number: e.target.value})}
                    required
                  />
                </div>
                <div>
                  <Label>Urgency *</Label>
                  <Select
                    value={requestForm.urgency}
                    onValueChange={(value) => setRequestForm({...requestForm, urgency: value})}
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="low">Low</SelectItem>
                      <SelectItem value="medium">Medium</SelectItem>
                      <SelectItem value="high">High</SelectItem>
                      <SelectItem value="critical">Critical</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
                <div>
                  <Label>Additional Notes</Label>
                  <Textarea
                    value={requestForm.notes}
                    onChange={(e) => setRequestForm({...requestForm, notes: e.target.value})}
                    rows={3}
                  />
                </div>
              </div>
              <DialogFooter>
                <Button type="button" variant="outline" onClick={() => setRequestDialogOpen(false)}>
                  Cancel
                </Button>
                <Button type="submit" variant="destructive">Submit Request</Button>
              </DialogFooter>
            </form>
          </DialogContent>
        </Dialog>

        {/* Register Donor Dialog */}
        <Dialog open={donorDialogOpen} onOpenChange={setDonorDialogOpen}>
          <DialogContent>
            <DialogHeader>
              <DialogTitle>Register as Blood Donor</DialogTitle>
              <DialogDescription>Help save lives by becoming a blood donor</DialogDescription>
            </DialogHeader>
            <form onSubmit={handleRegisterDonor}>
              <div className="space-y-4 py-4">
                <div>
                  <Label>Blood Group *</Label>
                  <Select name="blood_group" required>
                    <SelectTrigger>
                      <SelectValue placeholder="Select your blood group" />
                    </SelectTrigger>
                    <SelectContent>
                      {bloodGroups.map(group => (
                        <SelectItem key={group} value={group}>{group}</SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>
                <div>
                  <Label>City *</Label>
                  <Input name="city" required />
                </div>
                <div>
                  <Label>Contact Number *</Label>
                  <Input name="contact_number" type="tel" required />
                </div>
                <div>
                  <Label>Last Donation Date (if applicable)</Label>
                  <Input name="last_donation_date" type="date" />
                </div>
              </div>
              <DialogFooter>
                <Button type="button" variant="outline" onClick={() => setDonorDialogOpen(false)}>
                  Cancel
                </Button>
                <Button type="submit">Register as Donor</Button>
              </DialogFooter>
            </form>
          </DialogContent>
        </Dialog>
      </div>
    </div>
  );
};

export default BloodBankPage;
