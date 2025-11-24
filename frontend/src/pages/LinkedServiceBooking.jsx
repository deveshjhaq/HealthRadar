import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, useSearchParams } from 'react-router-dom';
import axios from 'axios';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Calendar } from '@/components/ui/calendar';
import { Textarea } from '@/components/ui/textarea';
import { Label } from '@/components/ui/label';
import { API } from '@/App';
import { toast } from 'sonner';
import { Stethoscope, Clock, Video, MapPin, CheckCircle, ArrowLeft } from 'lucide-react';
import LinkedServicesSelector from '@/components/LinkedServicesSelector';
import PaymentGateway from '@/components/PaymentGateway';

/**
 * LinkedServiceBooking Page
 * 
 * Handles booking flow for linked services.
 * Requirement 4.2: When booking with a primary provider, show only linked services
 * and filter out non-linked providers of same type.
 */
const LinkedServiceBooking = () => {
  const { primaryProviderId } = useParams();
  const [searchParams] = useSearchParams();
  const serviceType = searchParams.get('service_type');
  const navigate = useNavigate();
  
  const [primaryProvider, setPrimaryProvider] = useState(null);
  const [selectedLinkedProvider, setSelectedLinkedProvider] = useState(null);
  const [date, setDate] = useState(new Date());
  const [selectedTime, setSelectedTime] = useState('');
  const [consultationType, setConsultationType] = useState('in-person');
  const [notes, setNotes] = useState('');
  const [loading, setLoading] = useState(false);
  const [showPayment, setShowPayment] = useState(false);
  const [appointmentId, setAppointmentId] = useState(null);

  const timeSlots = [
    '09:00', '09:30', '10:00', '10:30', '11:00', '11:30',
    '14:00', '14:30', '15:00', '15:30', '16:00', '16:30', '17:00'
  ];

  useEffect(() => {
    fetchPrimaryProvider();
  }, [primaryProviderId]);

  const fetchPrimaryProvider = async () => {
    try {
      const response = await axios.get(`${API}/providers/${primaryProviderId}`);
      setPrimaryProvider(response.data);
    } catch (error) {
      console.error('Failed to fetch primary provider:', error);
      toast.error('Failed to load provider details');
    }
  };

  const handleLinkedProviderSelect = (provider) => {
    setSelectedLinkedProvider(provider);
  };

  const handleBooking = async () => {
    if (!selectedLinkedProvider) {
      toast.error('Please select a linked service provider');
      return;
    }

    if (!selectedTime) {
      toast.error('Please select a time slot');
      return;
    }

    setLoading(true);
    try {
      const formattedDate = date.toISOString().split('T')[0];
      
      // Create appointment with referring_provider_id (Requirement 4.5)
      const response = await axios.post(`${API}/appointments`, {
        provider_id: selectedLinkedProvider.id,
        referring_provider_id: primaryProviderId,  // Track the referring provider
        appointment_date: formattedDate,
        appointment_time: selectedTime,
        consultation_type: consultationType,
        notes: notes || null
      });

      setAppointmentId(response.data.id);
      
      // Show payment if provider has fees
      if (selectedLinkedProvider.fees && selectedLinkedProvider.fees > 0) {
        setShowPayment(true);
        toast.success('Appointment created! Please complete payment.');
      } else {
        toast.success('Linked service appointment booked successfully!');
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
    toast.success('Payment successful! Linked service appointment confirmed.');
    navigate('/dashboard');
  };

  if (!primaryProvider) {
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
            <Button 
              variant="outline" 
              onClick={() => navigate(`/provider/${primaryProviderId}`)}
              data-testid="back-provider-btn"
            >
              <ArrowLeft className="w-4 h-4 mr-2" />
              Back to Provider
            </Button>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Page Header */}
        <div className="mb-6">
          <h1 className="text-3xl font-bold text-gray-900 mb-2" data-testid="booking-title">
            Book Linked Service
          </h1>
          <p className="text-gray-600">
            Referred by <span className="font-semibold">{primaryProvider.name}</span>
            {serviceType && <span> • {serviceType.charAt(0).toUpperCase() + serviceType.slice(1)} Services</span>}
          </p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          {/* Left Column - Provider Selection */}
          <div className="space-y-6">
            <LinkedServicesSelector
              primaryProviderId={primaryProviderId}
              serviceType={serviceType}
              onSelectProvider={handleLinkedProviderSelect}
            />
          </div>

          {/* Right Column - Booking Details */}
          <div className="space-y-6">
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

            {/* Consultation Type */}
            <Card>
              <CardHeader>
                <CardTitle>Consultation Type</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="grid grid-cols-2 gap-4">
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
                      <MapPin className="w-8 h-8 text-blue-600" />
                      <p className="font-semibold text-gray-900">In-Person</p>
                    </div>
                  </div>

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
                      <Video className="w-8 h-8 text-blue-600" />
                      <p className="font-semibold text-gray-900">Video</p>
                    </div>
                  </div>
                </div>
              </CardContent>
            </Card>

            {/* Time Slots */}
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

            {/* Notes */}
            <Card data-testid="notes-card">
              <CardHeader>
                <CardTitle>Additional Notes</CardTitle>
              </CardHeader>
              <CardContent>
                <Label htmlFor="notes" className="text-sm text-gray-700">
                  Reason for visit (optional)
                </Label>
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
            {selectedLinkedProvider && (
              <Card className="bg-blue-50 border-blue-200" data-testid="summary-card">
                <CardHeader>
                  <CardTitle className="text-blue-900">Booking Summary</CardTitle>
                </CardHeader>
                <CardContent className="space-y-2 text-blue-900">
                  <div className="flex justify-between">
                    <span>Referred by:</span>
                    <span className="font-semibold">{primaryProvider.name}</span>
                  </div>
                  <div className="flex justify-between">
                    <span>Service Provider:</span>
                    <span className="font-semibold">{selectedLinkedProvider.name}</span>
                  </div>
                  <div className="flex justify-between">
                    <span>Date:</span>
                    <span className="font-semibold">{date.toLocaleDateString()}</span>
                  </div>
                  <div className="flex justify-between">
                    <span>Time:</span>
                    <span className="font-semibold">{selectedTime || 'Not selected'}</span>
                  </div>
                  {selectedLinkedProvider.fees && (
                    <div className="flex justify-between pt-2 border-t border-blue-200">
                      <span>Consultation Fee:</span>
                      <span className="font-bold text-lg">₹{selectedLinkedProvider.fees}</span>
                    </div>
                  )}
                </CardContent>
              </Card>
            )}

            {/* Booking Button */}
            {!showPayment ? (
              <Button
                className="w-full"
                size="lg"
                onClick={handleBooking}
                disabled={loading || !selectedTime || !selectedLinkedProvider}
                data-testid="confirm-booking-btn"
              >
                {loading ? 'Booking...' : selectedLinkedProvider?.fees ? 'Proceed to Payment' : 'Confirm Booking'}
              </Button>
            ) : (
              <PaymentGateway 
                appointmentId={appointmentId}
                amount={selectedLinkedProvider.fees}
                onSuccess={handlePaymentSuccess}
              />
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default LinkedServiceBooking;
