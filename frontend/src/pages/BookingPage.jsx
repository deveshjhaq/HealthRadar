import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Calendar } from '@/components/ui/calendar';
import { Textarea } from '@/components/ui/textarea';
import { Label } from '@/components/ui/label';
import { Badge } from '@/components/ui/badge';
import { API } from '@/App';
import { toast } from 'sonner';
import { Stethoscope, Clock, Video, MapPin, CheckCircle } from 'lucide-react';
import PaymentGateway from '@/components/PaymentGateway';

const BookingPage = () => {
  const { providerId } = useParams();
  const navigate = useNavigate();
  const [provider, setProvider] = useState(null);
  const [date, setDate] = useState(new Date());
  const [selectedTime, setSelectedTime] = useState('');
  const [consultationType, setConsultationType] = useState('in-person'); // 'in-person' or 'video'
  const [notes, setNotes] = useState('');
  const [loading, setLoading] = useState(false);
  const [showPayment, setShowPayment] = useState(false);
  const [appointmentId, setAppointmentId] = useState(null);

  const timeSlots = [
    '09:00', '09:30', '10:00', '10:30', '11:00', '11:30',
    '14:00', '14:30', '15:00', '15:30', '16:00', '16:30', '17:00'
  ];

  useEffect(() => {
    fetchProvider();
  }, [providerId]);

  const fetchProvider = async () => {
    try {
      const response = await axios.get(`${API}/providers/${providerId}`);
      setProvider(response.data);
    } catch (error) {
      console.error('Failed to fetch provider:', error);
      toast.error('Failed to load provider details');
    }
  };

  const handleBooking = async () => {
    if (!selectedTime) {
      toast.error('Please select a time slot');
      return;
    }

    setLoading(true);
    try {
      const formattedDate = date.toISOString().split('T')[0];
      const response = await axios.post(`${API}/appointments`, {
        provider_id: providerId,
        appointment_date: formattedDate,
        appointment_time: selectedTime,
        consultation_type: consultationType,
        notes: notes || null
      });

      setAppointmentId(response.data.id);
      
      // Show payment if provider has fees
      if (provider.fees && provider.fees > 0) {
        setShowPayment(true);
        toast.success('Appointment created! Please complete payment.');
      } else {
        toast.success('Appointment booked successfully!');
        navigate('/dashboard');
      }
    } catch (error) {
      console.error('Booking failed:', error);
      toast.error(error.response?.data?.detail || 'Failed to book appointment');
    } finally {
      setLoading(false);
    }
  };

  const handlePaymentSuccess = () => {
    toast.success('Payment successful! Appointment confirmed.');
    navigate('/dashboard');
  };

  if (!provider) {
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
            <Button variant="outline" onClick={() => navigate(`/provider/${providerId}`)} data-testid="back-provider-btn">
              Back to Profile
            </Button>
          </div>
        </div>
      </header>

      <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-6">
          <h1 className="text-3xl font-bold text-gray-900 mb-2" data-testid="booking-title">Book Appointment</h1>
          <p className="text-gray-600">with {provider.name}</p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          {/* Calendar */}
          <Card data-testid="calendar-card">
            <CardHeader>
              <CardTitle>Select Date</CardTitle>
            </CardHeader>
            <CardContent className="flex justify-center">
              <Calendar
                mode="single"
                selected={date}
                onSelect={setDate}
                disabled={(date) => date < new Date()}
                className="rounded-md border"
              />
            </CardContent>
          </Card>

          {/* Consultation Type & Time Slots */}
          <div className="space-y-6">
            {/* Consultation Type */}
            <Card>
              <CardHeader>
                <CardTitle>Consultation Type</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="grid grid-cols-2 gap-4">
                  {/* In-Person */}
                  <div
                    className={`relative p-4 border-2 rounded-lg cursor-pointer transition-all ${
                      consultationType === 'in-person'
                        ? 'border-blue-600 bg-blue-50'
                        : 'border-gray-200 hover:border-gray-300'
                    }`}
                    onClick={() => setConsultationType('in-person')}
                  >
                    {consultationType === 'in-person' && (
                      <div className="absolute top-2 right-2">
                        <CheckCircle className="w-5 h-5 text-blue-600" />
                      </div>
                    )}
                    <div className="flex flex-col items-center text-center space-y-2">
                      <div className={`w-12 h-12 rounded-full flex items-center justify-center ${
                        consultationType === 'in-person' ? 'bg-blue-600' : 'bg-gray-200'
                      }`}>
                        <MapPin className={`w-6 h-6 ${
                          consultationType === 'in-person' ? 'text-white' : 'text-gray-600'
                        }`} />
                      </div>
                      <div>
                        <p className="font-semibold text-gray-900">In-Person Visit</p>
                        <p className="text-xs text-gray-600">Visit clinic physically</p>
                      </div>
                    </div>
                  </div>

                  {/* Video Consultation */}
                  <div
                    className={`relative p-4 border-2 rounded-lg cursor-pointer transition-all ${
                      consultationType === 'video'
                        ? 'border-blue-600 bg-blue-50'
                        : 'border-gray-200 hover:border-gray-300'
                    }`}
                    onClick={() => setConsultationType('video')}
                  >
                    {consultationType === 'video' && (
                      <div className="absolute top-2 right-2">
                        <CheckCircle className="w-5 h-5 text-blue-600" />
                      </div>
                    )}
                    <div className="flex flex-col items-center text-center space-y-2">
                      <div className={`w-12 h-12 rounded-full flex items-center justify-center ${
                        consultationType === 'video' ? 'bg-blue-600' : 'bg-gray-200'
                      }`}>
                        <Video className={`w-6 h-6 ${
                          consultationType === 'video' ? 'text-white' : 'text-gray-600'
                        }`} />
                      </div>
                      <div>
                        <p className="font-semibold text-gray-900">Video Consultation</p>
                        <p className="text-xs text-gray-600">Online video call</p>
                      </div>
                    </div>
                  </div>
                </div>
                
                {consultationType === 'video' && (
                  <div className="mt-4 p-3 bg-blue-50 border border-blue-200 rounded-lg">
                    <p className="text-sm text-blue-800">
                      <strong>Note:</strong> You'll receive a video call link after booking confirmation.
                    </p>
                  </div>
                )}
              </CardContent>
            </Card>

            <Card data-testid="time-slots-card">
              <CardHeader>
                <CardTitle>Select Time</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="grid grid-cols-3 gap-2">
                  {timeSlots.map((time) => (
                    <Button
                      key={time}
                      variant={selectedTime === time ? 'default' : 'outline'}
                      onClick={() => setSelectedTime(time)}
                      data-testid={`time-slot-${time}`}
                      className="w-full"
                    >
                      <Clock className="w-4 h-4 mr-1" />
                      {time}
                    </Button>
                  ))}
                </div>
              </CardContent>
            </Card>

            <Card data-testid="notes-card">
              <CardHeader>
                <CardTitle>Additional Notes</CardTitle>
              </CardHeader>
              <CardContent>
                <Label htmlFor="notes" className="text-sm text-gray-700">Reason for visit (optional)</Label>
                <Textarea
                  id="notes"
                  placeholder="Describe your symptoms or reason for appointment"
                  value={notes}
                  onChange={(e) => setNotes(e.target.value)}
                  className="mt-2"
                  rows={4}
                  data-testid="notes-textarea"
                />
              </CardContent>
            </Card>

            {/* Booking Summary */}
            <Card className="bg-blue-50 border-blue-200" data-testid="summary-card">
              <CardHeader>
                <CardTitle className="text-blue-900">Booking Summary</CardTitle>
              </CardHeader>
              <CardContent className="space-y-2 text-blue-900">
                <div className="flex justify-between">
                  <span>Provider:</span>
                  <span className="font-semibold">{provider.name}</span>
                </div>
                <div className="flex justify-between">
                  <span>Date:</span>
                  <span className="font-semibold">{date.toLocaleDateString()}</span>
                </div>
                <div className="flex justify-between">
                  <span>Time:</span>
                  <span className="font-semibold">{selectedTime || 'Not selected'}</span>
                </div>
                {provider.fees && (
                  <div className="flex justify-between pt-2 border-t border-blue-200">
                    <span>Consultation Fee:</span>
                    <span className="font-bold text-lg">₹{provider.fees}</span>
                  </div>
                )}
              </CardContent>
            </Card>

            {!showPayment ? (
              <Button
                className="w-full"
                size="lg"
                onClick={handleBooking}
                disabled={loading || !selectedTime}
                data-testid="confirm-booking-btn"
              >
                {loading ? 'Booking...' : provider.fees ? 'Proceed to Payment' : 'Confirm Booking'}
              </Button>
            ) : (
              <PaymentGateway 
                appointmentId={appointmentId}
                amount={provider.fees}
                onSuccess={handlePaymentSuccess}
              />
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default BookingPage;