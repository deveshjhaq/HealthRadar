import React, { useState, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Card, CardContent } from '@/components/ui/card';
import { AuthContext } from '@/App';
import { Stethoscope, Hospital, FlaskConical, Microscope, Calendar, Shield, Clock, Star, CheckCircle } from 'lucide-react';
import { useLanguage } from '@/contexts/LanguageContext';
import { t } from '@/translations/translations';
import LanguageSelector from '@/components/LanguageSelector';

const LandingPage = () => {
  const navigate = useNavigate();
  const { user } = useContext(AuthContext);
  const { language } = useLanguage();
  const [searchType, setSearchType] = useState('doctor');
  const [searchLocation, setSearchLocation] = useState('');

  const handleSearch = () => {
    navigate(`/search?type=${searchType}&location=${searchLocation}`);
  };

  const serviceTypes = [
    { value: 'doctor', label: 'Doctor Consultation', icon: Stethoscope, color: 'bg-blue-50 text-blue-600', available: true, desc: 'Find and book appointments with top doctors near you' },
    { value: 'dentist', label: 'Dentist', icon: Microscope, color: 'bg-teal-50 text-teal-600', available: true, desc: 'Expert dental care and treatments' },
    { value: 'lab', label: 'Lab Tests', icon: FlaskConical, color: 'bg-purple-50 text-purple-600', available: true, desc: 'Schedule lab tests with home sample collection' },
    { value: 'ultrasound', label: 'Ultrasound', icon: Hospital, color: 'bg-indigo-50 text-indigo-600', available: true, desc: 'Diagnostic imaging services' },
  ];

  const comingSoonServices = [
    { name: 'Medicines', icon: '💊', desc: 'Order medicines online with home delivery' },
    { name: 'Ambulance', icon: '🚑', desc: 'Emergency ambulance services 24/7' },
    { name: 'Telemedicine', icon: '📹', desc: 'Video consultation available now!', badge: 'Live' },
    { name: 'Home Healthcare', icon: '🏥', desc: 'Nursing and care services at home' },
    { name: 'Disease Alerts', icon: '🔔', desc: 'Get alerts about diseases in your area' },
    { name: 'Insurance', icon: '🛡️', desc: 'Health insurance plans and claims' },
    { name: 'Prescription Scanner', icon: '📱', desc: 'Scan and digitize prescriptions' },
    { name: 'Read & Stay Well', icon: '📚', desc: 'Health articles and tips' },
    { name: 'Health Alarm', icon: '⏰', desc: 'Medication and appointment reminders' },
    { name: 'Sushruta+ AI', icon: '🤖', desc: 'AI-powered health assistant' },
    { name: 'My Fitness', icon: '💪', desc: 'Fitness tracking and workout plans' },
    { name: 'Meditation', icon: '🧘', desc: 'Guided meditation and wellness' },
    { name: 'Blood Bank', icon: '🩸', desc: 'Find blood donors and donation camps' },
  ];

  const features = [
    { icon: Calendar, title: 'Easy Booking', desc: 'Book appointments in seconds' },
    { icon: Shield, title: 'Verified Providers', desc: 'All healthcare professionals verified' },
    { icon: Clock, title: '24/7 Access', desc: 'Book anytime, anywhere' },
    { icon: Star, title: 'Top Rated', desc: 'Choose from best-rated providers' },
  ];

  return (
    <div className="min-h-screen">
      {/* Header */}
      <header className="bg-white border-b border-gray-100 sticky top-0 z-50 shadow-sm">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center space-x-2">
              <div className="w-10 h-10 bg-gradient-to-br from-blue-500 to-blue-600 rounded-lg flex items-center justify-center">
                <Stethoscope className="w-6 h-6 text-white" />
              </div>
              <span className="text-2xl font-bold text-gray-900">HealthRadar</span>
            </div>
            <nav className="hidden md:flex items-center space-x-8">
              <a href="#services" className="text-gray-600 hover:text-blue-600 font-medium">{t('services', language)}</a>
              <a href="#how-it-works" className="text-gray-600 hover:text-blue-600 font-medium">{t('howItWorks', language)}</a>
              <a href="#about" className="text-gray-600 hover:text-blue-600 font-medium">{t('about', language)}</a>
            </nav>
            <div className="flex items-center space-x-3">
              <LanguageSelector />
              {user ? (
                <>
                  <Button variant="outline" onClick={() => navigate('/dashboard')} data-testid="dashboard-btn">{t('dashboard', language)}</Button>
                </>
              ) : (
                <>
                  <Button variant="ghost" onClick={() => navigate('/auth/patient')} data-testid="patient-login-btn">Patient Login</Button>
                  <Button variant="outline" onClick={() => navigate('/auth/business')} data-testid="business-login-btn">Business</Button>
                </>
              )}
            </div>
          </div>
        </div>
      </header>

      {/* Hero Section */}
      <section className="relative bg-gradient-to-br from-blue-50 via-white to-teal-50 py-20">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h1 className="text-4xl sm:text-5xl lg:text-6xl font-bold text-gray-900 mb-6" data-testid="hero-title">
              Your Digital Health Partner
            </h1>
            <p className="text-lg sm:text-xl text-gray-600 max-w-3xl mx-auto mb-8">
              Book appointments, lab tests, and access healthcare services all in one place
            </p>
          </div>

          {/* Enhanced Search Box */}
          <Card className="max-w-5xl mx-auto shadow-xl" data-testid="search-card">
            <CardContent className="p-6">
              <h3 className="text-xl font-semibold text-gray-900 mb-4">Find Healthcare Providers</h3>
              <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                <div>
                  <label className="text-sm font-medium text-gray-700 mb-2 block">Service Type</label>
                  <Select value={searchType} onValueChange={setSearchType}>
                    <SelectTrigger data-testid="service-type-select">
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="all">All Services</SelectItem>
                      <SelectItem value="doctor">Doctor</SelectItem>
                      <SelectItem value="dentist">Dentist</SelectItem>
                      <SelectItem value="lab">Lab Tests</SelectItem>
                      <SelectItem value="ultrasound">Ultrasound</SelectItem>
                      <SelectItem value="hospital">Hospital</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
                <div>
                  <label className="text-sm font-medium text-gray-700 mb-2 block">Specialty</label>
                  <Select defaultValue="all">
                    <SelectTrigger data-testid="specialty-select">
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="all">All Specialties</SelectItem>
                      <SelectItem value="general">General Medicine</SelectItem>
                      <SelectItem value="cardiology">Cardiology</SelectItem>
                      <SelectItem value="dentistry">Dentistry</SelectItem>
                      <SelectItem value="ophthalmology">Ophthalmology</SelectItem>
                      <SelectItem value="multi">Multi-specialty</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
                <div>
                  <label className="text-sm font-medium text-gray-700 mb-2 block">City/Location</label>
                  <Select value={searchLocation} onValueChange={setSearchLocation}>
                    <SelectTrigger data-testid="city-select">
                      <SelectValue placeholder="All Cities" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="all">All Cities</SelectItem>
                      <SelectItem value="Saharsa">Saharsa</SelectItem>
                      <SelectItem value="Supaul">Supaul</SelectItem>
                      <SelectItem value="Madhepura">Madhepura</SelectItem>
                      <SelectItem value="Mumbai">Mumbai</SelectItem>
                      <SelectItem value="Delhi">Delhi</SelectItem>
                      <SelectItem value="Bangalore">Bangalore</SelectItem>
                      <SelectItem value="Patna">Patna</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
                <div className="flex items-end">
                  <Button className="w-full" size="lg" onClick={handleSearch} data-testid="search-btn">
                    Search Now
                  </Button>
                </div>
              </div>
            </CardContent>
          </Card>
        </div>
      </section>

      {/* Our Services - Available Now */}
      <section id="services" className="py-20 bg-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h2 className="text-3xl sm:text-4xl font-bold text-gray-900 mb-4">Our Services</h2>
            <p className="text-lg text-gray-600">Comprehensive healthcare services at your fingertips</p>
          </div>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            {serviceTypes.map((service) => {
              const Icon = service.icon;
              return (
                <Card
                  key={service.value}
                  className="card-hover cursor-pointer group"
                  onClick={() => {
                    setSearchType(service.value);
                    navigate(`/search?type=${service.value}`);
                  }}
                  data-testid={`service-card-${service.value}`}
                >
                  <CardContent className="p-6">
                    <div className={`w-16 h-16 ${service.color} rounded-full flex items-center justify-center mb-4 group-hover:scale-110 transition-transform`}>
                      <Icon className="w-8 h-8" />
                    </div>
                    <h3 className="text-lg font-semibold text-gray-900 mb-2">{service.label}</h3>
                    <p className="text-sm text-gray-600">{service.desc}</p>
                  </CardContent>
                </Card>
              );
            })}
          </div>
        </div>
      </section>

      {/* Coming Soon Services */}
      <section className="py-20 bg-gray-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h2 className="text-3xl sm:text-4xl font-bold text-gray-900 mb-4">More Services Coming Soon</h2>
            <p className="text-lg text-gray-600">Exciting features we're working on for you</p>
          </div>
          <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
            {comingSoonServices.map((service, index) => (
              <Card key={index} className="relative overflow-hidden" data-testid={`coming-soon-${index}`}>
                <CardContent className="p-4 text-center">
                  {service.badge ? (
                    <div className="absolute top-2 right-2">
                      <span className="bg-green-500 text-white text-xs px-2 py-1 rounded-full font-semibold">
                        {service.badge}
                      </span>
                    </div>
                  ) : (
                    <div className="absolute top-2 right-2">
                      <span className="bg-gray-200 text-gray-600 text-xs px-2 py-1 rounded-full">
                        Soon
                      </span>
                    </div>
                  )}
                  <div className="text-4xl mb-2">{service.icon}</div>
                  <h3 className="font-semibold text-gray-900 mb-1 text-sm">{service.name}</h3>
                  <p className="text-xs text-gray-600">{service.desc}</p>
                </CardContent>
              </Card>
            ))}
          </div>
        </div>
      </section>

      {/* Features */}
      <section id="how-it-works" className="py-20 bg-gray-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h2 className="text-3xl sm:text-4xl font-bold text-gray-900 mb-4">Why Choose HealthRadar?</h2>
          </div>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-8">
            {features.map((feature, index) => {
              const Icon = feature.icon;
              return (
                <div key={index} className="text-center" data-testid={`feature-${index}`}>
                  <div className="w-16 h-16 bg-blue-100 rounded-full flex items-center justify-center mx-auto mb-4">
                    <Icon className="w-8 h-8 text-blue-600" />
                  </div>
                  <h3 className="text-xl font-semibold text-gray-900 mb-2">{feature.title}</h3>
                  <p className="text-gray-600">{feature.desc}</p>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* Join Healthcare Network */}
      <section className="py-20 bg-gradient-to-br from-purple-600 to-blue-600">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-12 items-center">
            <div className="text-white">
              <h2 className="text-3xl sm:text-4xl font-bold mb-6">Join Our Healthcare Network</h2>
              <p className="text-xl text-blue-50 mb-8">Partner with us to expand your reach and grow your practice</p>
              <ul className="space-y-4 mb-8">
                <li className="flex items-center space-x-3">
                  <CheckCircle className="w-6 h-6 text-green-300" />
                  <span>Reach thousands of patients</span>
                </li>
                <li className="flex items-center space-x-3">
                  <CheckCircle className="w-6 h-6 text-green-300" />
                  <span>Manage appointments efficiently</span>
                </li>
                <li className="flex items-center space-x-3">
                  <CheckCircle className="w-6 h-6 text-green-300" />
                  <span>Zero commission on first 100 bookings</span>
                </li>
                <li className="flex items-center space-x-3">
                  <CheckCircle className="w-6 h-6 text-green-300" />
                  <span>Digital payment & invoicing</span>
                </li>
              </ul>
              <Button size="lg" variant="secondary" onClick={() => navigate('/auth/business')} data-testid="partner-register-btn">
                Register as Partner
              </Button>
            </div>
            <div className="bg-white/10 backdrop-blur-sm rounded-2xl p-8 border border-white/20">
              <h3 className="text-2xl font-bold text-white mb-6">For Healthcare Providers</h3>
              <div className="space-y-4 text-white">
                <div className="flex items-start space-x-3">
                  <div className="w-8 h-8 bg-white/20 rounded-lg flex items-center justify-center flex-shrink-0">
                    <Stethoscope className="w-5 h-5" />
                  </div>
                  <div>
                    <h4 className="font-semibold mb-1">Doctors & Clinics</h4>
                    <p className="text-sm text-blue-100">List your practice and manage appointments</p>
                  </div>
                </div>
                <div className="flex items-start space-x-3">
                  <div className="w-8 h-8 bg-white/20 rounded-lg flex items-center justify-center flex-shrink-0">
                    <FlaskConical className="w-5 h-5" />
                  </div>
                  <div>
                    <h4 className="font-semibold mb-1">Diagnostic Labs</h4>
                    <p className="text-sm text-blue-100">Offer home sample collection services</p>
                  </div>
                </div>
                <div className="flex items-start space-x-3">
                  <div className="w-8 h-8 bg-white/20 rounded-lg flex items-center justify-center flex-shrink-0">
                    <Hospital className="w-5 h-5" />
                  </div>
                  <div>
                    <h4 className="font-semibold mb-1">Hospitals</h4>
                    <p className="text-sm text-blue-100">Manage staff and multiple departments</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* CTA Section */}
      <section className="py-20 bg-gradient-to-r from-blue-600 to-teal-600">
        <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
          <h2 className="text-3xl sm:text-4xl font-bold text-white mb-6">Ready to Get Started?</h2>
          <p className="text-xl text-blue-50 mb-8">Join thousands of satisfied patients and healthcare providers</p>
          <div className="flex flex-col sm:flex-row items-center justify-center space-y-4 sm:space-y-0 sm:space-x-4">
            <Button size="lg" variant="secondary" onClick={() => navigate('/auth/patient')} data-testid="cta-patient-signup-btn">
              Patient Sign Up
            </Button>
            <Button size="lg" variant="outline" className="bg-white/10 text-white border-white hover:bg-white hover:text-blue-600" onClick={() => navigate('/auth/business')} data-testid="cta-business-signup-btn">
              Register Your Business
            </Button>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="bg-gray-900 text-white py-12">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid grid-cols-1 md:grid-cols-4 gap-8">
            <div>
              <div className="flex items-center space-x-2 mb-4">
                <div className="w-8 h-8 bg-blue-600 rounded-lg flex items-center justify-center">
                  <Stethoscope className="w-5 h-5" />
                </div>
                <span className="text-xl font-bold">HealthRadar</span>
              </div>
              <p className="text-gray-400 text-sm">Your trusted healthcare appointment platform</p>
            </div>
            <div>
              <h4 className="font-semibold mb-4">Services</h4>
              <ul className="space-y-2 text-sm text-gray-400">
                <li><a href="#" className="hover:text-white">Find Doctors</a></li>
                <li><a href="#" className="hover:text-white">Book Lab Tests</a></li>
                <li><a href="#" className="hover:text-white">Dental Care</a></li>
              </ul>
            </div>
            <div>
              <h4 className="font-semibold mb-4">Company</h4>
              <ul className="space-y-2 text-sm text-gray-400">
                <li><a href="#" className="hover:text-white">About Us</a></li>
                <li><a href="#" className="hover:text-white">Contact</a></li>
                <li><a href="#" className="hover:text-white">Careers</a></li>
              </ul>
            </div>
            <div>
              <h4 className="font-semibold mb-4">Legal</h4>
              <ul className="space-y-2 text-sm text-gray-400">
                <li><a href="#" className="hover:text-white">Privacy Policy</a></li>
                <li><a href="#" className="hover:text-white">Terms of Service</a></li>
              </ul>
            </div>
          </div>
          <div className="border-t border-gray-800 mt-8 pt-8 text-center text-sm text-gray-400">
            <p>&copy; 2025 HealthRadar. All rights reserved.</p>
          </div>
        </div>
      </footer>
    </div>
  );
};

export default LandingPage;