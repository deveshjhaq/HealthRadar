import React, { useState, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Card, CardContent } from '@/components/ui/card';
import { AuthContext } from '@/App';
import { Stethoscope, Heart, Brain, Baby, Users, Activity, Flower2, Shield, Star } from 'lucide-react';
import { useLanguage } from '@/contexts/LanguageContext';
import LanguageSelector from '@/components/LanguageSelector';
import FAQSection from '@/components/FAQSection';

const LandingPage = () => {
  const navigate = useNavigate();
  const { user } = useContext(AuthContext);
  const { language } = useLanguage();
  const [searchType, setSearchType] = useState('doctor');
  const [searchLocation, setSearchLocation] = useState('');

  const handleSearch = () => {
    navigate(`/search?type=${searchType}&location=${searchLocation}`);
  };

  // Health Categories with Icons (inspired by reference app)
  const healthCategories = [
    { name: 'Primary Care', icon: Stethoscope, color: 'bg-blue-500', bgLight: 'bg-blue-50' },
    { name: 'Manage Condition', icon: Activity, color: 'bg-green-500', bgLight: 'bg-green-50' },
    { name: 'Mental Health', icon: Brain, color: 'bg-yellow-500', bgLight: 'bg-yellow-50' },
    { name: 'Sexual Health', icon: Heart, color: 'bg-pink-500', bgLight: 'bg-pink-50' },
    { name: 'Children Health', icon: Baby, color: 'bg-red-500', bgLight: 'bg-red-50' },
    { name: 'Senior Health', icon: Users, color: 'bg-orange-500', bgLight: 'bg-orange-50' },
    { name: 'Women Health', icon: Flower2, color: 'bg-purple-500', bgLight: 'bg-purple-50' },
    { name: 'Men Health', icon: Shield, color: 'bg-indigo-500', bgLight: 'bg-indigo-50' },
    { name: 'Wellness', icon: Activity, color: 'bg-teal-500', bgLight: 'bg-teal-50' },
  ];

  const testimonials = [
    {
      rating: 5,
      text: "Doctor was available right away, listened to my symptoms and prescribed the right medication. He made sure to explain the medicines clearly.",
      bgColor: 'bg-amber-50'
    },
    {
      rating: 5,
      text: "The doctor made me feel comfortable right away, very easy to ask about concerns I might have had and great feedback from my provider.",
      bgColor: 'bg-blue-50'
    },
    {
      rating: 5,
      text: "My doctor was very professional, thorough, and careful to ask me numerous relevant questions. She answered my questions not only in detail but also patiently.",
      bgColor: 'bg-yellow-50'
    },
    {
      rating: 5,
      text: "It was quick & easy to book the appointment. I was able to get a PC appointment the next morning... within 12 hours! I connected and chatted with my provider immediately.",
      bgColor: 'bg-green-50'
    },
  ];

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
              <LanguageSelector />
              {user ? (
                <Button onClick={() => navigate('/dashboard')} className="bg-blue-600 hover:bg-blue-700">
                  Dashboard
                </Button>
              ) : (
                <>
                  <Button variant="ghost" onClick={() => navigate('/auth/patient')}>
                    Log in
                  </Button>
                  <Button onClick={() => navigate('/auth/business')} className="bg-blue-600 hover:bg-blue-700">
                    Book Consultation
                  </Button>
                </>
              )}
            </div>
          </div>
        </div>
      </header>

      {/* Hero Section */}
      <section className="py-20">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h1 className="text-5xl sm:text-6xl lg:text-7xl font-bold text-gray-900 mb-6 leading-tight">
              The place where<br />
              <span className="text-blue-600">doctors listen</span> - to you
            </h1>
            <p className="text-xl text-gray-600 max-w-3xl mx-auto mb-10">
              Online primary care that's affordable with or without insurance.<br />
              Quality healthcare, accessible anytime, anywhere.
            </p>

            {/* CTA Buttons */}
            <div className="flex items-center justify-center space-x-4 mb-16">
              <Button 
                size="lg" 
                className="bg-blue-600 hover:bg-blue-700 text-lg px-8 py-6"
                onClick={() => navigate('/search')}
              >
                Book a video visit
              </Button>
              <Button 
                size="lg" 
                variant="outline"
                className="border-2 border-gray-300 text-lg px-8 py-6 hover:bg-gray-50"
                onClick={() => navigate('/auth/business')}
              >
                Login as Doctor
              </Button>
            </div>

            {/* Health Categories */}
            <div className="grid grid-cols-3 md:grid-cols-5 lg:grid-cols-9 gap-6 mb-8">
              {healthCategories.map((category, index) => (
                <div 
                  key={index} 
                  className="flex flex-col items-center space-y-2 cursor-pointer group"
                  onClick={() => navigate('/services')}
                >
                  <div className={`w-16 h-16 ${category.color} rounded-full flex items-center justify-center group-hover:scale-110 transition-transform`}>
                    <category.icon className="w-8 h-8 text-white" />
                  </div>
                  <span className="text-sm font-medium text-gray-700 text-center">{category.name}</span>
                </div>
              ))}
            </div>

            {/* Statistics */}
            <div className="flex items-center justify-center space-x-8 text-sm text-gray-600">
              <div className="flex items-center space-x-2">
                <div className="w-2 h-2 bg-green-500 rounded-full"></div>
                <span className="font-medium">500+ Certified Doctors</span>
              </div>
              <div className="flex items-center space-x-2">
                <div className="w-2 h-2 bg-green-500 rounded-full"></div>
                <span className="font-medium">50,000+ Satisfied Patients</span>
              </div>
              <div className="flex items-center space-x-2">
                <div className="w-2 h-2 bg-green-500 rounded-full"></div>
                <span className="font-medium">24/7 Available</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Testimonials Section */}
      <section className="py-20 bg-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h2 className="text-4xl font-bold text-gray-900 mb-4">Our patient love us</h2>
            <div className="flex items-center justify-center space-x-2">
              <span className="text-5xl font-bold text-gray-900">4.8</span>
              <div className="flex space-x-1">
                {[1, 2, 3, 4, 5].map((star) => (
                  <Star key={star} className="w-6 h-6 fill-yellow-400 text-yellow-400" />
                ))}
              </div>
              <span className="text-gray-600 ml-2">72K+ reviews</span>
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            {testimonials.map((testimonial, index) => (
              <Card key={index} className={`${testimonial.bgColor} border-0`}>
                <CardContent className="p-6">
                  <div className="flex space-x-1 mb-4">
                    {[...Array(testimonial.rating)].map((_, i) => (
                      <Star key={i} className="w-5 h-5 fill-yellow-400 text-yellow-400" />
                    ))}
                  </div>
                  <p className="text-sm text-gray-700 leading-relaxed">
                    {testimonial.text}
                  </p>
                </CardContent>
              </Card>
            ))}
          </div>
        </div>
      </section>

      {/* Services Section */}
      <section className="py-20 bg-gray-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h2 className="text-4xl font-bold text-gray-900 mb-4">Our Services</h2>
            <p className="text-xl text-gray-600">Comprehensive healthcare services at your fingertips</p>
          </div>

          {/* Search Box */}
          <Card className="max-w-4xl mx-auto mb-12 shadow-lg">
            <CardContent className="p-6">
              <h3 className="text-2xl font-bold text-gray-900 mb-6">Find Healthcare Providers</h3>
              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Service Type</label>
                  <Select value={searchType} onValueChange={setSearchType}>
                    <SelectTrigger className="w-full">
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
                  <Select>
                    <SelectTrigger className="w-full">
                      <SelectValue placeholder="All Specialties" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="all">All Specialties</SelectItem>
                      <SelectItem value="cardiology">Cardiology</SelectItem>
                      <SelectItem value="dermatology">Dermatology</SelectItem>
                      <SelectItem value="pediatrics">Pediatrics</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">City/Location</label>
                  <Input
                    placeholder="All Cities"
                    value={searchLocation}
                    onChange={(e) => setSearchLocation(e.target.value)}
                    className="w-full"
                  />
                </div>
              </div>
              <Button 
                className="w-full mt-6 bg-blue-600 hover:bg-blue-700 text-lg py-6"
                onClick={handleSearch}
              >
                Search Now
              </Button>
            </CardContent>
          </Card>

          {/* Service Cards */}
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            {[
              { name: 'Doctor Consultation', icon: Stethoscope, color: 'text-blue-600', bg: 'bg-blue-50', category: 'doctors' },
              { name: 'Lab Tests', icon: Activity, color: 'text-green-600', bg: 'bg-green-50', category: 'labs' },
              { name: 'Dental Care', icon: Heart, color: 'text-purple-600', bg: 'bg-purple-50', category: 'dentists' },
              { name: 'Diagnostic Imaging', icon: Shield, color: 'text-indigo-600', bg: 'bg-indigo-50', category: 'ultrasound' },
            ].map((service, index) => (
              <Card key={index} className="hover:shadow-lg transition-shadow cursor-pointer" onClick={() => navigate(`/services?category=${service.category}`)}>
                <CardContent className="p-6 text-center">
                  <div className={`w-16 h-16 ${service.bg} rounded-full flex items-center justify-center mx-auto mb-4`}>
                    <service.icon className={`w-8 h-8 ${service.color}`} />
                  </div>
                  <h3 className="font-semibold text-lg text-gray-900">{service.name}</h3>
                </CardContent>
              </Card>
            ))}
          </div>
          
          <div className="flex justify-center mt-8">
            <Button 
              size="lg"
              variant="outline"
              className="border-2 border-blue-600 text-blue-600 hover:bg-blue-50"
              onClick={() => navigate('/services')}
            >
              View All Services
            </Button>
          </div>
        </div>
      </section>

      {/* Read & Stay Well Section */}
      <section className="py-20 bg-gradient-to-br from-green-50 to-blue-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h2 className="text-4xl font-bold text-gray-900 mb-4">Read & Stay Well</h2>
            <p className="text-xl text-gray-600">Expert health articles from verified medical professionals</p>
          </div>

          <div className="flex justify-center mb-8">
            <Button 
              size="lg"
              className="bg-green-600 hover:bg-green-700"
              onClick={() => navigate('/articles')}
            >
              View All Articles →
            </Button>
          </div>

          <p className="text-center text-gray-600 text-sm mb-8">
            Our doctors and healthcare providers share valuable health tips and medical knowledge
          </p>
        </div>
      </section>

      {/* Coming Soon Section */}
      <section className="py-20 bg-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h2 className="text-4xl font-bold text-gray-900 mb-4">Coming Soon</h2>
            <p className="text-xl text-gray-600">Exciting new features on the horizon</p>
          </div>

          <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-6">
            {[
              { name: 'Medicines', emoji: '💊' },
              { name: 'Ambulance', emoji: '🚑' },
              { name: 'Home Healthcare', emoji: '🏥' },
              { name: 'Insurance', emoji: '🛡️' },
              { name: 'Blood Bank', emoji: '🩸' },
              { name: 'My Fitness', emoji: '💪' },
              { name: 'Meditation', emoji: '🧘' },
              { name: 'AI Assistant', emoji: '🤖' },
              { name: 'Health Articles', emoji: '📚' },
              { name: 'Prescription Scanner', emoji: '📱' },
            ].map((feature, index) => (
              <Card 
                key={index} 
                className="hover:shadow-md transition-shadow opacity-75 cursor-pointer"
                onClick={() => navigate('/services')}
              >
                <CardContent className="p-6 text-center">
                  <div className="text-4xl mb-3">{feature.emoji}</div>
                  <p className="text-sm font-medium text-gray-700">{feature.name}</p>
                  <span className="inline-block mt-2 px-3 py-1 bg-yellow-100 text-yellow-800 text-xs font-medium rounded-full">
                    Coming Soon
                  </span>
                </CardContent>
              </Card>
            ))}
          </div>

          <div className="flex justify-center mt-8">
            <Button 
              size="lg"
              className="bg-blue-600 hover:bg-blue-700"
              onClick={() => navigate('/services')}
            >
              View All Services →
            </Button>
          </div>
        </div>
      </section>

      {/* FAQ Section */}
      <section className="py-20 bg-white">
        <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h2 className="text-3xl md:text-4xl font-bold text-gray-900 mb-4">
              Frequently Asked Questions
            </h2>
            <p className="text-xl text-gray-600">
              Get answers to common questions about HealthRadar
            </p>
          </div>

          <FAQSection />
        </div>
      </section>

      {/* Footer */}
      <footer className="bg-gray-900 text-white py-12">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid grid-cols-1 md:grid-cols-4 gap-8 mb-8">
            {/* Brand Section */}
            <div className="col-span-1">
              <div className="flex items-center space-x-2 mb-4">
                <div className="w-10 h-10 bg-blue-600 rounded-lg flex items-center justify-center">
                  <Stethoscope className="w-6 h-6 text-white" />
                </div>
                <span className="text-2xl font-bold">HealthRadar</span>
              </div>
              <p className="text-gray-400 text-sm">
                Your trusted healthcare companion for booking appointments, consultations, and managing your health.
              </p>
            </div>

            {/* About Section */}
            <div>
              <h3 className="text-lg font-semibold mb-4">About</h3>
              <ul className="space-y-2 text-gray-400 text-sm">
                <li>
                  <a href="#" className="hover:text-white transition-colors">About Us</a>
                </li>
                <li>
                  <a href="#" className="hover:text-white transition-colors">Blog</a>
                </li>
                <li>
                  <a href="#" className="hover:text-white transition-colors">Careers</a>
                </li>
                <li>
                  <a href="#" className="hover:text-white transition-colors">Press</a>
                </li>
                <li>
                  <a href="#" className="hover:text-white transition-colors">Contact Us</a>
                </li>
              </ul>
            </div>

            {/* Other Links */}
            <div>
              <h3 className="text-lg font-semibold mb-4">Other Links</h3>
              <ul className="space-y-2 text-gray-400 text-sm">
                <li>
                  <a href="#" className="hover:text-white transition-colors">Career</a>
                </li>
                <li>
                  <a href="#" className="hover:text-white transition-colors">Product</a>
                </li>
                <li>
                  <a href="#" className="hover:text-white transition-colors">Partner</a>
                </li>
              </ul>
            </div>

            {/* Policies */}
            <div>
              <h3 className="text-lg font-semibold mb-4">Policies</h3>
              <ul className="space-y-2 text-gray-400 text-sm">
                <li>
                  <a href="/terms" className="hover:text-white transition-colors">Terms & Conditions</a>
                </li>
                <li>
                  <a href="/privacy" className="hover:text-white transition-colors">Privacy Policy</a>
                </li>
                <li>
                  <a href="/refund-policy" className="hover:text-white transition-colors">Refund & Cancellation Policy</a>
                </li>
                <li>
                  <a href="#" className="hover:text-white transition-colors">Shipping Policy</a>
                </li>
              </ul>
            </div>
          </div>

          {/* Bottom Footer */}
          <div className="border-t border-gray-800 pt-8">
            <div className="flex flex-col md:flex-row items-center justify-between">
              <div className="text-gray-400 text-sm mb-4 md:mb-0">
                <p>&copy; 2025 HealthRadar. All rights reserved.</p>
              </div>
              <div className="flex items-center space-x-6">
                <a href="#" className="text-gray-400 hover:text-white transition-colors text-sm">
                  Facebook
                </a>
                <a href="#" className="text-gray-400 hover:text-white transition-colors text-sm">
                  Twitter
                </a>
                <a href="#" className="text-gray-400 hover:text-white transition-colors text-sm">
                  Instagram
                </a>
                <a href="#" className="text-gray-400 hover:text-white transition-colors text-sm">
                  LinkedIn
                </a>
              </div>
            </div>
          </div>
        </div>
      </footer>
    </div>
  );
};

export default LandingPage;