import React from 'react';
import { Card, CardContent } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '@/components/ui/tooltip';

/**
 * ServiceCard component for displaying healthcare services
 * Supports both active and coming soon services with different styling
 * 
 * @param {Object} service - Service data object
 * @param {string} service.name - Service name
 * @param {string} service.description - Service description
 * @param {React.Component} service.icon - Icon component (from lucide-react)
 * @param {string} service.color - Icon color class (e.g., 'text-blue-600')
 * @param {string} service.bgColor - Background color class (e.g., 'bg-blue-50')
 * @param {string} [service.expected_launch_date] - Expected launch date for coming soon services
 * @param {boolean} isComingSoon - Whether this is a coming soon service
 * @param {Function} onClick - Click handler for the card
 */
const ServiceCard = ({ service, isComingSoon = false, onClick }) => {
  const IconComponent = service.icon;
  
  // Format expected launch date for tooltip
  const formatLaunchDate = (dateString) => {
    if (!dateString) return 'Date TBA';
    try {
      return new Date(dateString).toLocaleDateString('en-US', {
        month: 'long',
        year: 'numeric'
      });
    } catch {
      return 'Date TBA';
    }
  };

  const cardContent = (
    <Card 
      className={`
        hover:shadow-lg transition-all duration-300 cursor-pointer
        ${isComingSoon 
          ? 'opacity-80 hover:opacity-90 border-2 border-dashed border-gray-300' 
          : 'hover:scale-105 border-2 border-transparent hover:border-blue-200'
        }
      `}
      onClick={onClick}
    >
      <CardContent className="p-6">
        {/* Icon Container */}
        <div 
          className={`
            w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4
            ${service.bgColor}
            ${isComingSoon ? 'opacity-70' : ''}
          `}
        >
          <IconComponent className={`w-8 h-8 ${service.color}`} />
        </div>
        
        {/* Service Name */}
        <h3 className={`
          font-semibold text-lg text-center mb-2
          ${isComingSoon ? 'text-gray-700' : 'text-gray-900'}
        `}>
          {service.name}
        </h3>
        
        {/* Service Description */}
        <p className={`
          text-sm text-center mb-3
          ${isComingSoon ? 'text-gray-500' : 'text-gray-600'}
        `}>
          {service.description}
        </p>
        
        {/* Coming Soon Badge */}
        {isComingSoon && (
          <div className="flex justify-center mb-2">
            <Badge 
              variant="secondary" 
              className="bg-yellow-100 text-yellow-800 border border-yellow-300 font-medium"
            >
              Coming Soon
            </Badge>
          </div>
        )}
        
        {/* Expected Launch Date */}
        {isComingSoon && service.expected_launch_date && (
          <p className="text-xs text-gray-500 text-center mt-2">
            Expected: {new Date(service.expected_launch_date).toLocaleDateString('en-US', {
              month: 'short',
              year: 'numeric'
            })}
          </p>
        )}
      </CardContent>
    </Card>
  );

  // Wrap coming soon services with tooltip
  if (isComingSoon) {
    return (
      <TooltipProvider delayDuration={300}>
        <Tooltip>
          <TooltipTrigger asChild>
            {cardContent}
          </TooltipTrigger>
          <TooltipContent 
            side="top" 
            className="max-w-xs bg-gray-900 text-white border-gray-700"
          >
            <div className="space-y-2">
              <p className="font-semibold">{service.name}</p>
              <p className="text-xs text-gray-300">
                {service.description}
              </p>
              {service.expected_launch_date && (
                <p className="text-xs text-blue-300 font-medium">
                  Expected Launch: {formatLaunchDate(service.expected_launch_date)}
                </p>
              )}
            </div>
          </TooltipContent>
        </Tooltip>
      </TooltipProvider>
    );
  }

  // Return card without tooltip for active services
  return cardContent;
};

export default ServiceCard;
