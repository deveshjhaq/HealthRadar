import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Card, CardContent } from "./ui/card";
import {
  Stethoscope,
  Pill,
  Ambulance,
  Video,
  Home,
  Camera,
  Clock,
  Brain,
  Droplet,
  Dumbbell,
  Flower2,
  BookOpen,
  Shield,
  AlertTriangle
} from 'lucide-react';

const QuickActionCards = () => {
  const navigate = useNavigate();

  const actions = [
    {
      icon: Stethoscope,
      label: 'Book Appointment',
      description: 'Doctor, Lab, Hospital',
      color: 'from-blue-500 to-blue-600',
      onClick: () => navigate('/search')
    },
    {
      icon: Pill,
      label: 'Order Medicines',
      description: 'Pharmacy & Refill',
      color: 'from-green-500 to-green-600',
      onClick: () => navigate('/medicines')
    },
    {
      icon: Ambulance,
      label: 'Book Ambulance',
      description: 'Emergency Services',
      color: 'from-red-500 to-red-600',
      onClick: () => navigate('/ambulance')
    },
    {
      icon: Video,
      label: 'Telemedicine',
      description: 'Video Consultation',
      color: 'from-purple-500 to-purple-600',
      onClick: () => navigate('/telemedicine')
    },
    {
      icon: Home,
      label: 'Home Healthcare',
      description: 'Nurse, Physio, Tests',
      color: 'from-indigo-500 to-indigo-600',
      onClick: () => navigate('/home-healthcare')
    },
    {
      icon: Camera,
      label: 'Scan Prescription',
      description: 'Image to medicines',
      color: 'from-cyan-500 to-cyan-600',
      onClick: () => navigate('/scan-prescription')
    },
    {
      icon: Clock,
      label: 'Health Alarm',
      description: 'Set reminders',
      color: 'from-orange-500 to-orange-600',
      onClick: () => navigate('/health-alarms')
    },
    {
      icon: Brain,
      label: 'Sushruta+ AI',
      description: 'AI Health Assistant',
      color: 'from-pink-500 to-pink-600',
      onClick: () => navigate('/sushruta-ai')
    },
    {
      icon: Droplet,
      label: 'Blood Bank',
      description: 'Search & Donate',
      color: 'from-red-600 to-red-700',
      onClick: () => navigate('/blood-bank')
    },
    {
      icon: Dumbbell,
      label: 'My Fitness',
      description: 'Track your health',
      color: 'from-teal-500 to-teal-600',
      onClick: () => navigate('/fitness')
    },
    {
      icon: Flower2,
      label: 'Meditation',
      description: 'Mind wellness',
      color: 'from-violet-500 to-violet-600',
      onClick: () => navigate('/meditation')
    },
    {
      icon: BookOpen,
      label: 'Read & Stay Well',
      description: 'Health blogs',
      color: 'from-yellow-500 to-yellow-600',
      onClick: () => navigate('/articles')
    },
    {
      icon: Shield,
      label: 'Insurance',
      description: 'Link & explore',
      color: 'from-blue-600 to-blue-700',
      onClick: () => navigate('/insurance')
    },
    {
      icon: AlertTriangle,
      label: 'Disease Alerts',
      description: 'Local health alerts',
      color: 'from-amber-500 to-amber-600',
      onClick: () => navigate('/disease-alerts')
    }
  ];

  return (
    <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4">
      {actions.map((action, index) => {
        const Icon = action.icon;
        return (
          <Card
            key={index}
            className="cursor-pointer hover:shadow-xl transition-all duration-300 transform hover:-translate-y-1"
            onClick={action.onClick}
          >
            <CardContent className="p-6 flex flex-col items-center text-center space-y-3">
              <div className={`w-16 h-16 rounded-2xl bg-gradient-to-br ${action.color} flex items-center justify-center shadow-lg`}>
                <Icon className="h-8 w-8 text-white" />
              </div>
              <div>
                <h3 className="font-semibold text-gray-900 text-sm mb-1">
                  {action.label}
                </h3>
                <p className="text-xs text-gray-500">
                  {action.description}
                </p>
              </div>
            </CardContent>
          </Card>
        );
      })}
    </div>
  );
};

export default QuickActionCards;
