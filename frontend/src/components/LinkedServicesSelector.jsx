import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { API } from '@/App';
import { toast } from 'sonner';
import { Stethoscope, MapPin, Star, ArrowRight } from 'lucide-react';

/**
 * LinkedServicesSelector Component
 * 
 * Displays linked services for a primary provider in the booking flow.
 * Requirement 4.2: When booking with a primary provider, show only linked services
 * and filter out non-linked providers of same type.
 */
const LinkedServicesSelector = ({ primaryProviderId, serviceType, onSelectProvider }) => {
  const [linkedProviders, setLinkedProviders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedProvider, setSelectedProvider] = useState(null);

  useEffect(() => {
    if (primaryProviderId) {
      fetchLinkedProviders();
    }
  }, [primaryProviderId, serviceType]);

  const fetchLinkedProviders = async () => {
    try {
      setLoading(true);
      const params = serviceType ? `?service_type=${serviceType}` : '';
      const response = await axios.get(
        `${API}/providers/booking-context/${primaryProviderId}${params}`
      );
      setLinkedProviders(response.data);
    } catch (error) {
      console.error('Failed to fetch linked providers:', error);
      toast.error('Failed to load linked services');
    } finally {
      setLoading(false);
    }
  };

  const handleSelectProvider = (provider) => {
    setSelectedProvider(provider);
    if (onSelectProvider) {
      onSelectProvider(provider);
    }
  };

  if (loading) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Available Linked Services</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="flex items-center justify-center py-8">
            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
          </div>
        </CardContent>
      </Card>
    );
  }

  if (linkedProviders.length === 0) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Available Linked Services</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="text-center py-8">
            <p className="text-gray-600">No linked services available for this provider.</p>
          </div>
        </CardContent>
      </Card>
    );
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle>Available Linked Services</CardTitle>
        <p className="text-sm text-gray-600 mt-1">
          Select a linked service provider to continue with your booking
        </p>
      </CardHeader>
      <CardContent>
        <div className="space-y-4">
          {linkedProviders.map((provider) => (
            <div
              key={provider.id}
              className={`p-4 border-2 rounded-lg cursor-pointer transition-all ${
                selectedProvider?.id === provider.id
                  ? 'border-blue-600 bg-blue-50'
                  : 'border-gray-200 hover:border-gray-300 hover:bg-gray-50'
              }`}
              onClick={() => handleSelectProvider(provider)}
              data-testid={`linked-provider-${provider.id}`}
            >
              <div className="flex items-start justify-between">
                <div className="flex items-start space-x-4 flex-1">
                  {/* Provider Icon */}
                  <div className="w-12 h-12 bg-gradient-to-br from-blue-500 to-blue-600 rounded-lg flex items-center justify-center flex-shrink-0">
                    <Stethoscope className="w-6 h-6 text-white" />
                  </div>

                  {/* Provider Details */}
                  <div className="flex-1">
                    <div className="flex items-center space-x-2 mb-1">
                      <h3 className="text-lg font-semibold text-gray-900">
                        {provider.name}
                      </h3>
                      {provider.status === 'approved' && (
                        <Badge className="bg-green-100 text-green-800 text-xs">
                          Verified
                        </Badge>
                      )}
                    </div>

                    {provider.specialty && (
                      <p className="text-sm text-gray-600 mb-2">{provider.specialty}</p>
                    )}

                    <div className="flex items-center space-x-4 text-sm text-gray-600">
                      <div className="flex items-center space-x-1">
                        <MapPin className="w-4 h-4" />
                        <span>{provider.location}</span>
                      </div>
                      {provider.rating > 0 && (
                        <div className="flex items-center space-x-1">
                          <Star className="w-4 h-4 text-yellow-400 fill-yellow-400" />
                          <span>{provider.rating.toFixed(1)}</span>
                        </div>
                      )}
                      {provider.experience_years && (
                        <span>{provider.experience_years} years exp.</span>
                      )}
                    </div>

                    {provider.fees && (
                      <div className="mt-2">
                        <span className="text-sm text-gray-600">Consultation Fee: </span>
                        <span className="text-lg font-bold text-gray-900">₹{provider.fees}</span>
                      </div>
                    )}
                  </div>
                </div>

                {/* Selection Indicator */}
                {selectedProvider?.id === provider.id && (
                  <div className="flex items-center justify-center w-8 h-8 bg-blue-600 rounded-full">
                    <ArrowRight className="w-5 h-5 text-white" />
                  </div>
                )}
              </div>
            </div>
          ))}
        </div>

        {selectedProvider && (
          <div className="mt-4 p-4 bg-blue-50 border border-blue-200 rounded-lg">
            <p className="text-sm text-blue-800">
              <strong>Selected:</strong> {selectedProvider.name}
            </p>
            <p className="text-xs text-blue-600 mt-1">
              This service is linked to your primary provider and will be coordinated accordingly.
            </p>
          </div>
        )}
      </CardContent>
    </Card>
  );
};

export default LinkedServicesSelector;
