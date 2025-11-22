import React, { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Badge } from '@/components/ui/badge';
import { Slider } from '@/components/ui/slider';
import { API } from '@/App';
import { MapPin, Star, Calendar, Stethoscope, Search, Filter, Video, ArrowLeft, CheckCircle } from 'lucide-react';

const SearchResults = () => {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const [providers, setProviders] = useState([]);
  const [filteredProviders, setFilteredProviders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchType, setSearchType] = useState(searchParams.get('type') || 'doctor');
  const [searchLocation, setSearchLocation] = useState(searchParams.get('location') || '');
  const [searchName, setSearchName] = useState('');
  const [specialty, setSpecialty] = useState('all');
  const [maxFees, setMaxFees] = useState([5000]);
  const [sortBy, setSortBy] = useState('rating');

  const specialties = [
    'All Specialties',
    'Cardiology',
    'Dermatology',
    'Pediatrics',
    'Orthopedics',
    'Gynecology',
    'Neurology',
    'Psychiatry',
    'General Medicine',
    'ENT',
    'Ophthalmology',
  ];

  useEffect(() => {
    searchProviders();
  }, [searchType, searchLocation]);

  useEffect(() => {
    applyFilters();
  }, [providers, specialty, maxFees, sortBy, searchName]);

  const searchProviders = async () => {
    setLoading(true);
    try {
      const response = await axios.post(`${API}/providers/search`, {
        service_type: searchType || null,
        location: searchLocation || null,
      });
      setProviders(response.data);
    } catch (error) {
      console.error('Search failed:', error);
    } finally {
      setLoading(false);
    }
  };

  const applyFilters = () => {
    let filtered = [...providers];

    // Name filter
    if (searchName) {
      filtered = filtered.filter(p => 
        p.name.toLowerCase().includes(searchName.toLowerCase())
      );
    }

    // Specialty filter
    if (specialty && specialty !== 'all' && specialty !== 'All Specialties') {
      filtered = filtered.filter(p => 
        p.specialty && p.specialty.toLowerCase() === specialty.toLowerCase()
      );
    }

    // Fees filter
    if (maxFees[0] < 5000) {
      filtered = filtered.filter(p => (p.fees || 0) <= maxFees[0]);
    }

    // Sort
    if (sortBy === 'rating') {
      filtered.sort((a, b) => (b.rating || 0) - (a.rating || 0));
    } else if (sortBy === 'fees_low') {
      filtered.sort((a, b) => (a.fees || 0) - (b.fees || 0));
    } else if (sortBy === 'fees_high') {
      filtered.sort((a, b) => (b.fees || 0) - (a.fees || 0));
    } else if (sortBy === 'experience') {
      filtered.sort((a, b) => (b.experience_years || 0) - (a.experience_years || 0));
    }

    setFilteredProviders(filtered);
  };

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b border-gray-100 sticky top-0 z-50 shadow-sm">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center space-x-4">
              <Button variant="ghost" onClick={() => navigate('/')}>
                <ArrowLeft className="w-4 h-4 mr-2" />
                Back
              </Button>
              <div className="flex items-center space-x-2">
                <div className="w-10 h-10 bg-blue-600 rounded-lg flex items-center justify-center">
                  <Stethoscope className="w-6 h-6 text-white" />
                </div>
                <span className="text-2xl font-bold text-gray-900">HealthRadar</span>
              </div>
            </div>
            <Button onClick={() => navigate('/dashboard')} className="bg-blue-600 hover:bg-blue-700">
              Dashboard
            </Button>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Search Bar */}
        <Card className="mb-8 shadow-lg">
          <CardContent className="p-6">
            <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Service Type</label>
                <Select value={searchType} onValueChange={setSearchType}>
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="doctor">Doctor</SelectItem>
                    <SelectItem value="dentist">Dentist</SelectItem>
                    <SelectItem value="lab">Lab Tests</SelectItem>
                    <SelectItem value="ultrasound">Ultrasound</SelectItem>
                  </SelectContent>
                </Select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Specialty</label>
                <Select value={specialty} onValueChange={setSpecialty}>
                  <SelectTrigger>
                    <SelectValue placeholder="All Specialties" />
                  </SelectTrigger>
                  <SelectContent>
                    {specialties.map((spec) => (
                      <SelectItem key={spec} value={spec}>{spec}</SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Location</label>
                <Input
                  placeholder="City or area"
                  value={searchLocation}
                  onChange={(e) => setSearchLocation(e.target.value)}
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Provider Name</label>
                <Input
                  placeholder="Search by name"
                  value={searchName}
                  onChange={(e) => setSearchName(e.target.value)}
                />
              </div>
            </div>
          </CardContent>
        </Card>

        <div className="grid grid-cols-1 lg:grid-cols-4 gap-6">
          {/* Filters Sidebar */}
          <div className="lg:col-span-1">
            <Card className="sticky top-24">
              <CardHeader>
                <CardTitle className="flex items-center text-lg">
                  <Filter className="w-5 h-5 mr-2" />
                  Filters
                </CardTitle>
              </CardHeader>
              <CardContent className="space-y-6">
                {/* Sort By */}
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Sort By</label>
                  <Select value={sortBy} onValueChange={setSortBy}>
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="rating">Highest Rated</SelectItem>
                      <SelectItem value="experience">Most Experienced</SelectItem>
                      <SelectItem value="fees_low">Fees: Low to High</SelectItem>
                      <SelectItem value="fees_high">Fees: High to Low</SelectItem>
                    </SelectContent>
                  </Select>
                </div>

                {/* Max Fees Slider */}
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Max Consultation Fees: ₹{maxFees[0]}
                  </label>
                  <Slider
                    value={maxFees}
                    onValueChange={setMaxFees}
                    max={5000}
                    min={0}
                    step={100}
                    className="mt-2"
                  />
                  <div className="flex justify-between text-xs text-gray-500 mt-1">
                    <span>₹0</span>
                    <span>₹5000+</span>
                  </div>
                </div>

                {/* Results Count */}
                <div className="pt-4 border-t">
                  <p className="text-sm text-gray-600">
                    <strong>{filteredProviders.length}</strong> providers found
                  </p>
                </div>
              </CardContent>
            </Card>
          </div>

          {/* Results */}
          <div className="lg:col-span-3">
            {loading ? (
              <div className="flex items-center justify-center py-20">
                <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
              </div>
            ) : filteredProviders.length === 0 ? (
              <Card>
                <CardContent className="text-center py-20">
                  <Search className="w-16 h-16 text-gray-400 mx-auto mb-4" />
                  <h3 className="text-xl font-semibold text-gray-900 mb-2">No providers found</h3>
                  <p className="text-gray-600 mb-4">Try adjusting your search criteria</p>
                  <Button onClick={() => navigate('/')} variant="outline">
                    Go Back Home
                  </Button>
                </CardContent>
              </Card>
            ) : (
              <div className="space-y-4">
                {filteredProviders.map((provider) => (
                  <Card 
                    key={provider.id} 
                    className="hover:shadow-lg transition-shadow cursor-pointer"
                    onClick={() => navigate(`/provider/${provider.id}`)}
                  >
                    <CardContent className="p-6">
                      <div className="flex items-start justify-between">
                        <div className="flex items-start space-x-4 flex-1">
                          {/* Provider Avatar */}
                          <div className="w-20 h-20 bg-gradient-to-br from-blue-500 to-blue-600 rounded-lg flex items-center justify-center flex-shrink-0">
                            <Stethoscope className="w-10 h-10 text-white" />
                          </div>

                          {/* Provider Info */}
                          <div className="flex-1 min-w-0">
                            <div className="flex items-start justify-between mb-2">
                              <div>
                                <h3 className="text-xl font-bold text-gray-900 mb-1">{provider.name}</h3>
                                <div className="flex items-center space-x-2 mb-2">
                                  {provider.specialty && (
                                    <Badge className="bg-blue-100 text-blue-800">
                                      {provider.specialty}
                                    </Badge>
                                  )}
                                  {provider.status === 'approved' && (
                                    <Badge className="bg-green-100 text-green-800">
                                      <CheckCircle className="w-3 h-3 mr-1" />
                                      Verified
                                    </Badge>
                                  )}
                                  <Badge variant="outline" className="capitalize">
                                    {provider.service_type}
                                  </Badge>
                                </div>
                              </div>
                            </div>

                            {/* Experience & Rating */}
                            <div className="flex items-center space-x-4 mb-3 text-sm text-gray-600">
                              {provider.experience_years && (
                                <span className="font-medium">
                                  {provider.experience_years} years experience
                                </span>
                              )}
                              <div className="flex items-center space-x-1">
                                <Star className="w-4 h-4 fill-yellow-400 text-yellow-400" />
                                <span className="font-medium">{provider.rating || '4.5'}</span>
                                <span className="text-gray-500">(120+ reviews)</span>
                              </div>
                            </div>

                            {/* Location */}
                            <div className="flex items-center space-x-2 text-sm text-gray-600 mb-3">
                              <MapPin className="w-4 h-4" />
                              <span>{provider.location}</span>
                            </div>

                            {/* Description */}
                            {provider.description && (
                              <p className="text-sm text-gray-600 line-clamp-2 mb-3">
                                {provider.description}
                              </p>
                            )}

                            {/* Actions */}
                            <div className="flex items-center space-x-3">
                              <Button 
                                className="bg-blue-600 hover:bg-blue-700"
                                onClick={(e) => {
                                  e.stopPropagation();
                                  navigate(`/book/${provider.id}`);
                                }}
                              >
                                <Calendar className="w-4 h-4 mr-2" />
                                Book Appointment
                              </Button>
                              <Button 
                                variant="outline"
                                onClick={(e) => {
                                  e.stopPropagation();
                                  navigate(`/provider/${provider.id}`);
                                }}
                              >
                                View Profile
                              </Button>
                            </div>
                          </div>
                        </div>

                        {/* Fees */}
                        <div className="text-right ml-4">
                          {provider.fees ? (
                            <>
                              <p className="text-2xl font-bold text-gray-900">₹{provider.fees}</p>
                              <p className="text-sm text-gray-500">Consultation fee</p>
                            </>
                          ) : (
                            <p className="text-sm text-gray-500">Contact for fees</p>
                          )}
                        </div>
                      </div>
                    </CardContent>
                  </Card>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default SearchResults;