import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { API } from '@/App';
import { MapPin, Star, Calendar, Clock, Phone, Mail, Stethoscope, Building2 } from 'lucide-react';
import ReviewSection from '@/components/ReviewSection';

const ProviderProfile = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [provider, setProvider] = useState(null);
  const [branches, setBranches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [branchesLoading, setBranchesLoading] = useState(true);

  useEffect(() => {
    fetchProvider();
    fetchBranches();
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

  const fetchBranches = async () => {
    try {
      const response = await axios.get(`${API}/branches/provider/${id}`);
      setBranches(response.data);
    } catch (error) {
      console.error('Failed to fetch branches:', error);
      setBranches([]);
    } finally {
      setBranchesLoading(false);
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
              <div className="w-10 h-10 bg-blue-600 rounded-lg flex items-center justify-center">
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

      {/* Hero Section with Provider Main Info */}
      <div className="bg-white border-b">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
          <div className="flex items-start space-x-6">
            {/* Provider Avatar */}
            <div className="w-32 h-32 bg-gradient-to-br from-blue-500 to-blue-600 rounded-2xl flex items-center justify-center flex-shrink-0 shadow-lg">
              <Stethoscope className="w-16 h-16 text-white" />
            </div>

            {/* Provider Info */}
            <div className="flex-1">
              <div className="flex items-start justify-between mb-4">
                <div>
                  <h1 className="text-4xl font-bold text-gray-900 mb-2">{provider.name}</h1>
                  <div className="flex items-center space-x-2 mb-3">
                    {provider.specialty && (
                      <Badge className="bg-blue-100 text-blue-800 text-base px-3 py-1">
                        {provider.specialty}
                      </Badge>
                    )}
                    {provider.status === 'approved' && (
                      <Badge className="bg-green-100 text-green-800">
                        <svg className="w-3 h-3 mr-1" fill="currentColor" viewBox="0 0 20 20">
                          <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                        </svg>
                        Verified Provider
                      </Badge>
                    )}
                    <Badge variant="outline" className="capitalize">{provider.service_type}</Badge>
                  </div>

                  {/* Rating & Experience */}
                  <div className="flex items-center space-x-6">
                    <div className="flex items-center space-x-2">
                      <Star className="w-6 h-6 text-yellow-400 fill-yellow-400" />
                      <span className="text-2xl font-bold">{provider.rating || '4.5'}</span>
                      <span className="text-gray-600">(120+ reviews)</span>
                    </div>
                    {provider.experience_years && (
                      <div className="flex items-center space-x-2 text-gray-700">
                        <Clock className="w-5 h-5" />
                        <span className="font-semibold">{provider.experience_years} years experience</span>
                      </div>
                    )}
                  </div>

                  {/* Location */}
                  <div className="flex items-start space-x-2 text-gray-700">
                    <MapPin className="w-5 h-5 mt-0.5" />
                    <div>
                      <p className="font-medium">{provider.location}</p>
                      <p className="text-sm text-gray-600">{provider.address}</p>
                    </div>
                  </div>
                </div>

                {/* Book Button */}
                <div className="flex space-x-3">
                  <Button
                    size="lg"
                    className="bg-blue-600 hover:bg-blue-700 px-8"
                    onClick={() => navigate(`/book/${provider.id}`)}
                  >
                    <Calendar className="w-5 h-5 mr-2" />
                    Book Appointment
                  </Button>
                  {provider.fees && (
                    <div className="flex flex-col justify-center px-6 bg-gray-100 rounded-lg">
                      <p className="text-sm text-gray-600">Consultation Fee</p>
                      <p className="text-2xl font-bold text-gray-900">₹{provider.fees}</p>
                    </div>
                  )}
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Main Content Tabs */}
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
            {/* About & Details */}
            <div className="lg:col-span-2 space-y-6">
              {/* About Section */}
              {provider.description && (
                <Card>
                  <CardHeader>
                    <CardTitle>About {provider.name}</CardTitle>
                  </CardHeader>
                  <CardContent>
                    <p className="text-gray-700 leading-relaxed">{provider.description}</p>
                  </CardContent>
                </Card>
              )}

              {/* Services Offered */}
              <Card>
                <CardHeader>
                  <CardTitle>Services Offered</CardTitle>
                </CardHeader>
                <CardContent>
                  <div className="grid grid-cols-2 gap-3">
                    {['Consultation', 'Diagnosis', 'Treatment', 'Follow-up Care'].map((service, idx) => (
                      <div key={idx} className="flex items-center space-x-2 p-3 bg-gray-50 rounded-lg">
                        <svg className="w-5 h-5 text-green-600" fill="currentColor" viewBox="0 0 20 20">
                          <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                        </svg>
                        <span className="text-sm font-medium">{service}</span>
                      </div>
                    ))}
                  </div>
                </CardContent>
              </Card>

              {/* Branches Section */}
              {!branchesLoading && branches.length > 0 && (
                <Card>
                  <CardHeader>
                    <CardTitle className="flex items-center space-x-2">
                      <Building2 className="w-5 h-5" />
                      <span>Branch Locations</span>
                      <Badge variant="outline" className="ml-2">{branches.length} {branches.length === 1 ? 'Location' : 'Locations'}</Badge>
                    </CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="space-y-4">
                      {branches.map((branch, idx) => (
                        <div 
                          key={branch.id} 
                          className={`p-4 rounded-lg border ${branch.is_main ? 'bg-blue-50 border-blue-200' : 'bg-gray-50 border-gray-200'}`}
                        >
                          <div className="flex items-start justify-between mb-2">
                            <div className="flex items-center space-x-2">
                              <h3 className="font-semibold text-gray-900">{branch.name}</h3>
                              {branch.is_main && (
                                <Badge className="bg-blue-600 text-white text-xs">Main Branch</Badge>
                              )}
                            </div>
                          </div>
                          
                          <div className="space-y-2 text-sm">
                            <div className="flex items-start space-x-2 text-gray-700">
                              <MapPin className="w-4 h-4 mt-0.5 flex-shrink-0" />
                              <div>
                                <p className="font-medium">{branch.location}</p>
                                <p className="text-gray-600">{branch.address}</p>
                              </div>
                            </div>
                            
                            {branch.phone && (
                              <div className="flex items-center space-x-2 text-gray-700">
                                <Phone className="w-4 h-4 flex-shrink-0" />
                                <span>{branch.phone}</span>
                              </div>
                            )}
                            
                            {branch.email && (
                              <div className="flex items-center space-x-2 text-gray-700">
                                <Mail className="w-4 h-4 flex-shrink-0" />
                                <span>{branch.email}</span>
                              </div>
                            )}
                          </div>
                          
                          <div className="mt-3">
                            <Button 
                              size="sm" 
                              variant="outline"
                              className="w-full"
                              onClick={() => navigate(`/book/${provider.id}?branch=${branch.id}`)}
                            >
                              <Calendar className="w-4 h-4 mr-2" />
                              Book at this location
                            </Button>
                          </div>
                        </div>
                      ))}
                    </div>
                  </CardContent>
                </Card>
              )}

              {/* Reviews Section */}
              <ReviewSection providerId={id} />
            </div>

            {/* Sidebar - Contact & Timing */}
            <div className="lg:col-span-1 space-y-6">
              {/* Availability */}
              <Card>
                <CardHeader>
                  <CardTitle className="text-lg">Clinic Timings</CardTitle>
                </CardHeader>
                <CardContent>
                  <div className="space-y-2 text-sm">
                    {['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'].map(day => (
                      <div key={day} className="flex justify-between py-2 border-b last:border-0">
                        <span className="font-medium text-gray-700">{day}</span>
                        <span className="text-gray-600">9:00 AM - 6:00 PM</span>
                      </div>
                    ))}
                    <div className="flex justify-between py-2">
                      <span className="font-medium text-gray-700">Sunday</span>
                      <span className="text-red-600">Closed</span>
                    </div>
                  </div>
                </CardContent>
              </Card>

              {/* Quick Actions */}
              <Card>
                <CardHeader>
                  <CardTitle className="text-lg">Quick Actions</CardTitle>
                </CardHeader>
                <CardContent className="space-y-3">
                  <Button
                    variant="outline"
                    className="w-full justify-start"
                    onClick={() => navigate(`/book/${provider.id}`)}
                  >
                    <Calendar className="w-4 h-4 mr-2" />
                    Schedule Appointment
                  </Button>
                  <Button variant="outline" className="w-full justify-start">
                    <Phone className="w-4 h-4 mr-2" />
                    Call Now
                  </Button>
                  <Button variant="outline" className="w-full justify-start">
                    <Mail className="w-4 h-4 mr-2" />
                    Send Message
                  </Button>
                </CardContent>
              </Card>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ProviderProfile;