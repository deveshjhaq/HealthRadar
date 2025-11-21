import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { API } from '@/App';
import { MapPin, Star, Calendar, Clock, Phone, Mail, Stethoscope } from 'lucide-react';
import ReviewSection from '@/components/ReviewSection';

const ProviderProfile = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [provider, setProvider] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchProvider();
  }, [id]);

  const fetchProvider = async () => {
    try {
      const response = await axios.get(`${API}/providers/${id}`);
      setProvider(response.data);
    } catch (error) {
      console.error('Failed to fetch provider:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (!provider) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <div className="text-center">
          <h2 className="text-2xl font-bold text-gray-900 mb-4">Provider not found</h2>
          <Button onClick={() => navigate('/search')}>Back to Search</Button>
        </div>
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
            <Button variant="outline" onClick={() => navigate('/search')} data-testid="back-search-btn">
              Back to Search
            </Button>
          </div>
        </div>
      </header>

      <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Main Info */}
          <div className="lg:col-span-2 space-y-6">
            <Card data-testid="provider-main-info">
              <CardHeader>
                <div className="flex items-start justify-between">
                  <div>
                    <div className="flex items-center space-x-3 mb-2">
                      <CardTitle className="text-3xl">{provider.name}</CardTitle>
                      <Badge variant="secondary" className="capitalize">{provider.service_type}</Badge>
                    </div>
                    {provider.specialty && (
                      <p className="text-lg text-gray-600">{provider.specialty}</p>
                    )}
                  </div>
                </div>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  <div className="flex items-center space-x-2 text-gray-700">
                    <MapPin className="w-5 h-5" />
                    <div>
                      <p className="font-medium">{provider.location}</p>
                      <p className="text-sm text-gray-600">{provider.address}</p>
                    </div>
                  </div>

                  {provider.experience_years && (
                    <div className="flex items-center space-x-2 text-gray-700">
                      <Clock className="w-5 h-5" />
                      <span><span className="font-semibold">{provider.experience_years} years</span> of experience</span>
                    </div>
                  )}

                  <div className="flex items-center space-x-2">
                    <Star className="w-5 h-5 text-yellow-400 fill-yellow-400" />
                    <span className="text-lg font-semibold">{provider.rating.toFixed(1)}</span>
                    <span className="text-gray-600">(Reviews)</span>
                  </div>

                  {provider.description && (
                    <div className="pt-4 border-t">
                      <h3 className="font-semibold text-gray-900 mb-2">About</h3>
                      <p className="text-gray-700">{provider.description}</p>
                    </div>
                  )}
                </div>
              </CardContent>
            </Card>

            {/* Reviews Section */}
            <ReviewSection providerId={id} />
          </div>

          {/* Booking Sidebar */}
          <div className="lg:col-span-1">
            <Card className="sticky top-24" data-testid="booking-sidebar">
              <CardHeader>
                <CardTitle>Book Appointment</CardTitle>
              </CardHeader>
              <CardContent className="space-y-4">
                {provider.fees && (
                  <div>
                    <p className="text-sm text-gray-600 mb-1">Consultation Fee</p>
                    <p className="text-3xl font-bold text-gray-900">₹{provider.fees}</p>
                  </div>
                )}

                <Button
                  className="w-full"
                  size="lg"
                  onClick={() => navigate(`/book/${provider.id}`)}
                  data-testid="book-appointment-btn"
                >
                  <Calendar className="w-5 h-5 mr-2" />
                  Book Appointment
                </Button>

                <div className="pt-4 border-t space-y-2">
                  <p className="text-sm font-medium text-gray-700">Available Timings</p>
                  <p className="text-sm text-gray-600">Mon - Sat: 9:00 AM - 6:00 PM</p>
                </div>
              </CardContent>
            </Card>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ProviderProfile;