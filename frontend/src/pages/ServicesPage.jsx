import React, { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { Button } from '@/components/ui/button';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import ServiceCard from '@/components/ServiceCard';
import ComingSoonModal from '@/components/ComingSoonModal';
import { 
  Stethoscope, 
  Activity, 
  Heart, 
  Shield, 
  Microscope,
  Pill,
  Ambulance,
  Video,
  Home,
  AlertCircle,
  FileText,
  Brain,
  Dumbbell,
  Flower2,
  Droplet
} from 'lucide-react';
import axios from 'axios';
import { API } from '@/App';

const ServicesPage = () => {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const [activeTab, setActiveTab] = useState(searchParams.get('category') || 'doctors');
  const [comingSoonServices, setComingSoonServices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedService, setSelectedService] = useState(null);
  const [isModalOpen, setIsModalOpen] = useState(false);

  // Service categories with their active services
  const serviceCategories = {
    doctors: {
      label: 'Doctors',
      icon: Stethoscope,
      active: [
        {
          name: 'General Physician',
          description: 'Consult with experienced general physicians',
          icon: Stethoscope,
          color: 'text-blue-600',
          bgColor: 'bg-blue-50',
          onClick: () => navigate('/search?type=doctor')
        },
        {
          name: 'Specialist Doctors',
          description: 'Find specialists for your specific needs',
          icon: Heart,
          color: 'text-red-600',
          bgColor: 'bg-red-50',
          onClick: () => navigate('/search?type=doctor')
        }
      ],
      comingSoon: []
    },
    labs: {
      label: 'Labs',
      icon: Microscope,
      active: [
        {
          name: 'Diagnostic Tests',
          description: 'Book lab tests and diagnostic services',
          icon: Activity,
          color: 'text-green-600',
          bgColor: 'bg-green-50',
          onClick: () => navigate('/search?type=lab')
        }
      ],
      comingSoon: []
    },
    dentists: {
      label: 'Dentists',
      icon: Heart,
      active: [
        {
          name: 'Dental Care',
          description: 'Book appointments with qualified dentists',
          icon: Heart,
          color: 'text-purple-600',
          bgColor: 'bg-purple-50',
          onClick: () => navigate('/search?type=dentist')
        }
      ],
      comingSoon: []
    },
    ultrasound: {
      label: 'Ultrasound',
      icon: Shield,
      active: [
        {
          name: 'Ultrasound Imaging',
          description: 'Book ultrasound and imaging services',
          icon: Shield,
          color: 'text-indigo-600',
          bgColor: 'bg-indigo-50',
          onClick: () => navigate('/search?type=ultrasound')
        }
      ],
      comingSoon: []
    },
    other: {
      label: 'Other Services',
      icon: Activity,
      active: [
        {
          name: 'Other Healthcare Services',
          description: 'Explore additional healthcare services',
          icon: Activity,
          color: 'text-teal-600',
          bgColor: 'bg-teal-50',
          onClick: () => navigate('/search?type=other')
        }
      ],
      comingSoon: []
    }
  };

  // Icon mapping for coming soon services
  const iconMap = {
    'pill': Pill,
    'ambulance': Ambulance,
    'video': Video,
    'home': Home,
    'alert': AlertCircle,
    'shield': Shield,
    'file': FileText,
    'brain': Brain,
    'dumbbell': Dumbbell,
    'flower': Flower2,
    'droplet': Droplet,
    'activity': Activity,
    'microscope': Microscope,
    'stethoscope': Stethoscope
  };

  useEffect(() => {
    fetchComingSoonServices();
  }, []);

  const fetchComingSoonServices = async () => {
    try {
      setLoading(true);
      const response = await axios.get(`${API}/coming-soon-services`);
      const services = response.data;
      
      // Categorize coming soon services
      services.forEach(service => {
        const category = getCategoryForService(service);
        if (category && serviceCategories[category]) {
          serviceCategories[category].comingSoon.push({
            ...service,
            icon: iconMap[service.icon] || Activity,
            color: 'text-gray-600',
            bgColor: 'bg-gray-50'
          });
        }
      });
      
      setComingSoonServices(services);
    } catch (error) {
      console.error('Error fetching coming soon services:', error);
      // Gracefully handle API errors - the page will still show active services
    } finally {
      setLoading(false);
    }
  };

  const getCategoryForService = (service) => {
    // Map service categories to our tab categories
    const categoryMap = {
      'healthcare': 'doctors',
      'diagnostic': 'labs',
      'dental': 'dentists',
      'imaging': 'ultrasound',
      'emergency': 'other',
      'pharmacy': 'other',
      'wellness': 'other',
      'ai': 'other'
    };
    return categoryMap[service.category] || 'other';
  };

  const handleServiceClick = (service, isComingSoon) => {
    if (isComingSoon) {
      setSelectedService(service);
      setIsModalOpen(true);
    } else if (service.onClick) {
      service.onClick();
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-b from-blue-50 to-white">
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
            <div className="flex items-center space-x-4">
              <Button variant="ghost" onClick={() => navigate('/')}>
                Home
              </Button>
              <Button onClick={() => navigate('/dashboard')} className="bg-blue-600 hover:bg-blue-700">
                Dashboard
              </Button>
            </div>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <section className="py-12">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h1 className="text-4xl font-bold text-gray-900 mb-4">Our Services</h1>
            <p className="text-xl text-gray-600">
              Comprehensive healthcare services at your fingertips
            </p>
          </div>

          {/* Service Tabs */}
          <Tabs value={activeTab} onValueChange={setActiveTab} className="w-full">
            <TabsList className="grid w-full grid-cols-5 mb-8">
              {Object.entries(serviceCategories).map(([key, category]) => {
                const IconComponent = category.icon;
                return (
                  <TabsTrigger key={key} value={key} className="flex items-center space-x-2">
                    <IconComponent className="w-4 h-4" />
                    <span>{category.label}</span>
                  </TabsTrigger>
                );
              })}
            </TabsList>

            {Object.entries(serviceCategories).map(([key, category]) => (
              <TabsContent key={key} value={key} className="space-y-8">
                {/* Active Services */}
                {category.active.length > 0 && (
                  <div>
                    <h2 className="text-2xl font-bold text-gray-900 mb-6">Available Now</h2>
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
                      {category.active.map(service => (
                        <ServiceCard
                          key={service.name}
                          service={service}
                          isComingSoon={false}
                          onClick={() => handleServiceClick(service, false)}
                        />
                      ))}
                    </div>
                  </div>
                )}

                {/* Coming Soon Services */}
                {category.comingSoon.length > 0 && (
                  <div>
                    <h2 className="text-2xl font-bold text-gray-900 mb-6">Coming Soon</h2>
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
                      {category.comingSoon.map(service => (
                        <ServiceCard
                          key={service.id || service.name}
                          service={service}
                          isComingSoon={true}
                          onClick={() => handleServiceClick(service, true)}
                        />
                      ))}
                    </div>
                  </div>
                )}

                {/* Empty State */}
                {category.active.length === 0 && category.comingSoon.length === 0 && (
                  <div className="text-center py-12">
                    <p className="text-gray-500">No services available in this category yet.</p>
                  </div>
                )}
              </TabsContent>
            ))}
          </Tabs>
        </div>
      </section>

      {/* Coming Soon Modal */}
      <ComingSoonModal
        open={isModalOpen}
        onOpenChange={setIsModalOpen}
        service={selectedService}
      />
    </div>
  );
};

export default ServicesPage;
