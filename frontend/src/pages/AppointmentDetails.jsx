import React, { useState, useEffect, useContext } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { AuthContext, API } from '@/App';
import { toast } from 'sonner';
import { Calendar, Clock, MapPin, User, Stethoscope, ArrowLeft } from 'lucide-react';
import AppointmentChat from '@/components/AppointmentChat';

const AppointmentDetails = () => {
  const { appointmentId } = useParams();
  const navigate = useNavigate();
  const { user } = useContext(AuthContext);
  const [appointment, setAppointment] = useState(null);
  const [provider, setProvider] = useState(null);
  const [patient, setPatient] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchAppointmentDetails();
  }, [appointmentId]);

  const fetchAppointmentDetails = async () => {
    try {
      setLoading(true);
      
      // Fetch appointment
      const appointmentRes = await axios.get(`${API}/appointments/user`);
      const appt = appointmentRes.data.find(a => a.id === appointmentId);
      
      if (!appt) {
        toast.error('Appointment not found');
        navigate('/dashboard');
        return;
      }
      
      setAppointment(appt);

      // Fetch provider details
      try {
        const providerRes = await axios.get(`${API}/providers/${appt.provider_id}`);
        setProvider(providerRes.data);
      } catch (err) {
        console.error('Failed to fetch provider:', err);
      }

      // If current user is provider, fetch patient details
      if (user?.role !== 'end_user') {
        try {
          const usersRes = await axios.get(`${API}/admin/users`);
          const patientData = usersRes.data.find(u => u.id === appt.user_id);
          setPatient(patientData);
        } catch (err) {
          console.error('Failed to fetch patient:', err);
        }
      }
    } catch (error) {
      console.error('Failed to fetch appointment details:', error);
      toast.error('Failed to load appointment');
    } finally {
      setLoading(false);
    }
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

  if (!appointment) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <p className="text-gray-600">Appointment not found</p>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b border-gray-100 sticky top-0 z-50 shadow-sm">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center space-x-4">
              <Button variant="outline" onClick={() => navigate(-1)}>
                <ArrowLeft className="w-4 h-4 mr-2" />
                Back
              </Button>
              <div className="flex items-center space-x-2">
                <div className="w-10 h-10 bg-gradient-to-br from-blue-500 to-blue-600 rounded-lg flex items-center justify-center">
                  <Stethoscope className="w-6 h-6 text-white" />
                </div>
                <span className="text-2xl font-bold text-gray-900">HealthRadar</span>
              </div>
            </div>
            <div className="flex items-center space-x-2 text-gray-700">
              <User className="w-5 h-5" />
              <span className="font-medium">{user?.name}</span>
            </div>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">
            Appointment Details
          </h1>
          <p className="text-gray-600">View appointment information and chat with your provider/patient</p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          {/* Appointment Info */}
          <div className="space-y-6">
            <Card>
              <CardHeader>
                <CardTitle>Appointment Information</CardTitle>
                <CardDescription>Booking details and status</CardDescription>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="flex items-center justify-between">
                  <span className="text-gray-600">Status:</span>
                  <Badge className={getStatusColor(appointment.status)}>
                    {appointment.status}
                  </Badge>
                </div>

                <div className="border-t pt-4 space-y-3">
                  <div className="flex items-center space-x-2">
                    <Calendar className="w-4 h-4 text-gray-500" />
                    <span className="font-medium">Date:</span>
                    <span className="text-gray-700">{appointment.appointment_date}</span>
                  </div>
                  <div className="flex items-center space-x-2">
                    <Clock className="w-4 h-4 text-gray-500" />
                    <span className="font-medium">Time:</span>
                    <span className="text-gray-700">{appointment.appointment_time}</span>
                  </div>
                  {appointment.notes && (
                    <div className="pt-2">
                      <span className="font-medium block mb-1">Notes:</span>
                      <p className="text-sm text-gray-600 bg-gray-50 p-2 rounded">
                        {appointment.notes}
                      </p>
                    </div>
                  )}
                </div>

                <div className="border-t pt-4 text-xs text-gray-500">
                  Booked on: {new Date(appointment.created_at).toLocaleString()}
                </div>
              </CardContent>
            </Card>

            {/* Provider/Patient Info */}
            {user?.role === 'end_user' && provider && (
              <Card>
                <CardHeader>
                  <CardTitle>Provider Details</CardTitle>
                </CardHeader>
                <CardContent className="space-y-3">
                  <div>
                    <span className="font-medium">Name:</span>
                    <p className="text-gray-700">{provider.name}</p>
                  </div>
                  {provider.specialty && (
                    <div>
                      <span className="font-medium">Specialty:</span>
                      <p className="text-gray-700">{provider.specialty}</p>
                    </div>
                  )}
                  <div className="flex items-start space-x-2">
                    <MapPin className="w-4 h-4 text-gray-500 mt-1" />
                    <div>
                      <span className="font-medium">Location:</span>
                      <p className="text-sm text-gray-600">{provider.location}</p>
                      <p className="text-sm text-gray-600">{provider.address}</p>
                    </div>
                  </div>
                  {provider.fees && (
                    <div>
                      <span className="font-medium">Consultation Fee:</span>
                      <p className="text-gray-700">₹{provider.fees}</p>
                    </div>
                  )}
                </CardContent>
              </Card>
            )}

            {user?.role !== 'end_user' && patient && (
              <Card>
                <CardHeader>
                  <CardTitle>Patient Details</CardTitle>
                </CardHeader>
                <CardContent className="space-y-3">
                  <div>
                    <span className="font-medium">Name:</span>
                    <p className="text-gray-700">{patient.name}</p>
                  </div>
                  <div>
                    <span className="font-medium">Email:</span>
                    <p className="text-gray-700">{patient.email}</p>
                  </div>
                  <div>
                    <span className="font-medium">Phone:</span>
                    <p className="text-gray-700">{patient.phone}</p>
                  </div>
                </CardContent>
              </Card>
            )}
          </div>

          {/* Chat Section */}
          <div>
            <AppointmentChat 
              appointmentId={appointmentId} 
              appointmentStatus={appointment.status}
            />
          </div>
        </div>
      </div>
    </div>
  );
};

export default AppointmentDetails;
