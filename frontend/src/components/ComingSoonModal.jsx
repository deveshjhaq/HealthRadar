import React, { useState } from 'react';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Calendar, Bell, CheckCircle } from 'lucide-react';
import { toast } from 'sonner';
import axios from 'axios';
import { API } from '@/App';

/**
 * ComingSoonModal component for displaying coming soon service details
 * and allowing users to subscribe for launch notifications
 * 
 * Requirements: 36.3, 36.4
 * 
 * @param {boolean} open - Whether the modal is open
 * @param {Function} onOpenChange - Callback when modal open state changes
 * @param {Object} service - Coming soon service data
 * @param {string} service.id - Service ID
 * @param {string} service.name - Service name
 * @param {string} service.description - Full service description
 * @param {string} service.expected_launch_date - Expected launch date (ISO format)
 * @param {React.Component} service.icon - Icon component
 * @param {string} service.color - Icon color class
 * @param {string} service.bgColor - Background color class
 */
const ComingSoonModal = ({ open, onOpenChange, service }) => {
  const [isSubscribing, setIsSubscribing] = useState(false);
  const [isSubscribed, setIsSubscribed] = useState(false);

  if (!service) return null;

  const IconComponent = service.icon;

  const handleNotifyMe = async () => {
    try {
      setIsSubscribing(true);
      
      // Get auth token from localStorage
      const token = localStorage.getItem('token');
      
      if (!token) {
        toast.error("Please login to subscribe for notifications");
        return;
      }

      const response = await axios.post(
        `${API}/coming-soon-services/${service.id}/notify-me`,
        {},
        {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        }
      );

      // Check if already subscribed
      if (response.data.message.includes('already subscribed')) {
        setIsSubscribed(true);
        toast.info("You're already subscribed for notifications about this service");
      } else {
        setIsSubscribed(true);
        toast.success(`We'll notify you when ${service.name} launches`);
      }
    } catch (error) {
      console.error('Error subscribing for notifications:', error);
      
      if (error.response?.status === 401) {
        toast.error("Please login to subscribe for notifications");
      } else if (error.response?.status === 404) {
        toast.error("This service is no longer available");
      } else if (error.response?.status === 400 && error.response?.data?.detail?.includes('already active')) {
        toast.success("This service is now active! You can start using it.");
      } else {
        toast.error("Unable to subscribe for notifications. Please try again later.");
      }
    } finally {
      setIsSubscribing(false);
    }
  };

  const formatLaunchDate = (dateString) => {
    if (!dateString) return 'To be announced';
    
    try {
      const date = new Date(dateString);
      return date.toLocaleDateString('en-US', {
        month: 'long',
        year: 'numeric'
      });
    } catch (error) {
      return 'To be announced';
    }
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[500px]">
        <DialogHeader>
          {/* Icon */}
          <div className="flex justify-center mb-4">
            <div 
              className={`
                w-20 h-20 rounded-full flex items-center justify-center
                ${service.bgColor}
              `}
            >
              <IconComponent className={`w-10 h-10 ${service.color}`} />
            </div>
          </div>

          {/* Title with Coming Soon Badge */}
          <div className="flex flex-col items-center space-y-2">
            <DialogTitle className="text-2xl font-bold text-center">
              {service.name}
            </DialogTitle>
            <Badge 
              variant="secondary" 
              className="bg-yellow-100 text-yellow-800 border border-yellow-300 font-medium"
            >
              Coming Soon
            </Badge>
          </div>

          {/* Description */}
          <DialogDescription className="text-center text-base pt-4">
            {service.description}
          </DialogDescription>
        </DialogHeader>

        {/* Expected Launch Date */}
        <div className="flex items-center justify-center space-x-2 py-4 bg-blue-50 rounded-lg">
          <Calendar className="w-5 h-5 text-blue-600" />
          <div className="text-sm">
            <span className="font-medium text-gray-700">Expected Launch: </span>
            <span className="text-blue-600 font-semibold">
              {formatLaunchDate(service.expected_launch_date)}
            </span>
          </div>
        </div>

        {/* Footer with Notify Me Button */}
        <DialogFooter className="flex-col sm:flex-col space-y-2">
          {isSubscribed ? (
            <div className="flex items-center justify-center space-x-2 py-3 bg-green-50 rounded-lg w-full">
              <CheckCircle className="w-5 h-5 text-green-600" />
              <span className="text-green-700 font-medium">
                You're subscribed for updates!
              </span>
            </div>
          ) : (
            <Button
              onClick={handleNotifyMe}
              disabled={isSubscribing}
              className="w-full bg-blue-600 hover:bg-blue-700"
              size="lg"
            >
              <Bell className="w-4 h-4 mr-2" />
              {isSubscribing ? 'Subscribing...' : 'Notify Me When Available'}
            </Button>
          )}
          
          <p className="text-xs text-gray-500 text-center">
            We'll send you a notification when this service launches
          </p>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
};

export default ComingSoonModal;
