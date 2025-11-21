import React, { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Badge } from '@/components/ui/badge';
import { API } from '@/App';
import { MapPin, Star, Calendar, Stethoscope, Search } from 'lucide-react';

const SearchResults = () => {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const [providers, setProviders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchType, setSearchType] = useState(searchParams.get('type') || 'doctor');
  const [searchLocation, setSearchLocation] = useState(searchParams.get('location') || '');
  const [searchName, setSearchName] = useState('');

  useEffect(() => {
    searchProviders();
  }, [searchType, searchLocation]);

  const searchProviders = async () => {
    setLoading(true);
    try {
      const response = await axios.post(`${API}/providers/search`, {
        service_type: searchType || null,
        location: searchLocation || null,
        name: searchName || null
      });
      setProviders(response.data);
    } catch (error) {
      console.error('Search failed:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = () => {
    searchProviders();
  };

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
            <Button variant="outline" onClick={() => navigate('/dashboard')} data-testid="dashboard-btn">
              Dashboard
            </Button>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Search Filters */}
        <Card className="mb-8" data-testid="search-filters-card">
          <CardContent className="p-6">
            <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
              <div>
                <label className="text-sm font-medium text-gray-700 mb-2 block">Service Type</label>
                <Select value={searchType} onValueChange={setSearchType}>
                  <SelectTrigger data-testid="filter-service-type">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="doctor">Doctor</SelectItem>
                    <SelectItem value="dentist">Dentist</SelectItem>
                    <SelectItem value="lab">Lab</SelectItem>
                    <SelectItem value="ultrasound">Ultrasound</SelectItem>
                    <SelectItem value="other">Other</SelectItem>
                  </SelectContent>
                </Select>
              </div>
              <div>
                <label className="text-sm font-medium text-gray-700 mb-2 block">Location</label>
                <Input
                  placeholder="City or area"
                  value={searchLocation}
                  onChange={(e) => setSearchLocation(e.target.value)}
                  data-testid="filter-location"
                />
              </div>
              <div>
                <label className="text-sm font-medium text-gray-700 mb-2 block">Provider Name</label>
                <Input
                  placeholder="Search by name"
                  value={searchName}
                  onChange={(e) => setSearchName(e.target.value)}
                  data-testid="filter-name"
                />
              </div>
              <div className="flex items-end">
                <Button className="w-full" onClick={handleSearch} data-testid="apply-filters-btn">
                  <Search className="w-4 h-4 mr-2" />
                  Search
                </Button>
              </div>
            </div>
          </CardContent>
        </Card>

        {/* Results */}
        <div>
          <h2 className="text-2xl font-bold text-gray-900 mb-6" data-testid="results-title">
            {loading ? 'Searching...' : `Found ${providers.length} provider${providers.length !== 1 ? 's' : ''}`}
          </h2>

          {loading ? (
            <div className="text-center py-12">
              <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
            </div>
          ) : providers.length === 0 ? (
            <Card data-testid="no-results">
              <CardContent className="p-12 text-center">
                <Search className="w-16 h-16 text-gray-400 mx-auto mb-4" />
                <h3 className="text-xl font-semibold text-gray-900 mb-2">No providers found</h3>
                <p className="text-gray-600">Try adjusting your search filters</p>
              </CardContent>
            </Card>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {providers.map((provider) => (
                <Card key={provider.id} className="card-hover" data-testid={`provider-card-${provider.id}`}>
                  <CardHeader>
                    <div className="flex items-start justify-between">
                      <div>
                        <CardTitle className="text-lg">{provider.name}</CardTitle>
                        <CardDescription className="mt-1">
                          {provider.specialty || provider.service_type}
                        </CardDescription>
                      </div>
                      <Badge variant="secondary" className="capitalize">
                        {provider.service_type}
                      </Badge>
                    </div>
                  </CardHeader>
                  <CardContent>
                    <div className="space-y-3">
                      <div className="flex items-center space-x-2 text-sm text-gray-600">
                        <MapPin className="w-4 h-4" />
                        <span>{provider.location}</span>
                      </div>
                      {provider.experience_years && (
                        <div className="text-sm text-gray-600">
                          <span className="font-medium">{provider.experience_years} years</span> experience
                        </div>
                      )}
                      {provider.fees && (
                        <div className="text-lg font-semibold text-gray-900">
                          ₹{provider.fees}
                        </div>
                      )}
                      <div className="flex items-center space-x-1">
                        <Star className="w-4 h-4 text-yellow-400 fill-yellow-400" />
                        <span className="text-sm font-medium">{provider.rating.toFixed(1)}</span>
                      </div>
                      {provider.description && (
                        <p className="text-sm text-gray-600 line-clamp-2">{provider.description}</p>
                      )}
                    </div>
                    <div className="mt-4 pt-4 border-t space-y-2">
                      <Button
                        className="w-full"
                        onClick={() => navigate(`/provider/${provider.id}`)}
                        data-testid={`view-profile-${provider.id}`}
                      >
                        View Profile
                      </Button>
                      <Button
                        variant="outline"
                        className="w-full"
                        onClick={() => navigate(`/book/${provider.id}`)}
                        data-testid={`book-now-${provider.id}`}
                      >
                        <Calendar className="w-4 h-4 mr-2" />
                        Book Now
                      </Button>
                    </div>
                  </CardContent>
                </Card>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default SearchResults;