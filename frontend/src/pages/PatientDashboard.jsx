import React from 'react';
import { useNavigate } from 'react-router-dom';
import PatientHeader from '../components/PatientHeader';
import BannerSlider from '../components/BannerSlider';
import QuickActionCards from '../components/QuickActionCards';
import UpcomingActivities from '../components/UpcomingActivities';
import FamilyMembers from '../components/FamilyMembers';
import DiseaseAlerts from '../components/DiseaseAlerts';

const PatientDashboard = () => {
  const navigate = useNavigate();

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Fixed Header */}
      <PatientHeader />

      {/* Main Content */}
      <div className="container mx-auto px-4 py-8 max-w-7xl space-y-8">
        {/* Banner/Offers Slider */}
        <section>
          <BannerSlider />
        </section>

        {/* Disease Alerts */}
        <section>
          <DiseaseAlerts />
        </section>

        {/* Quick Action Cards */}
        <section>
          <h2 className="text-2xl font-bold text-gray-900 mb-4">Quick Actions</h2>
          <QuickActionCards />
        </section>

        {/* Two Column Layout: Activities + Family */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Upcoming Activities */}
          <div className="lg:col-span-2">
            <UpcomingActivities />
          </div>

          {/* Family Members */}
          <div className="lg:col-span-1">
            <FamilyMembers />
          </div>
        </div>

        {/* Additional Info Cards */}
        <section className="grid grid-cols-1 md:grid-cols-3 gap-6">
          <div 
            className="bg-gradient-to-br from-blue-500 to-blue-600 rounded-xl p-6 text-white cursor-pointer hover:shadow-xl transition"
            onClick={() => navigate('/articles')}
          >
            <h3 className="text-xl font-semibold mb-2">📚 Health Articles</h3>
            <p className="text-blue-100 text-sm">Read latest health tips and articles</p>
          </div>

          <div 
            className="bg-gradient-to-br from-purple-500 to-purple-600 rounded-xl p-6 text-white cursor-pointer hover:shadow-xl transition"
            onClick={() => navigate('/fitness')}
          >
            <h3 className="text-xl font-semibold mb-2">💪 Fitness Tracker</h3>
            <p className="text-purple-100 text-sm">Track your daily fitness goals</p>
          </div>

          <div 
            className="bg-gradient-to-br from-pink-500 to-pink-600 rounded-xl p-6 text-white cursor-pointer hover:shadow-xl transition"
            onClick={() => navigate('/meditation')}
          >
            <h3 className="text-xl font-semibold mb-2">🧘 Meditation</h3>
            <p className="text-pink-100 text-sm">Practice mindfulness and meditation</p>
          </div>
        </section>

        {/* Emergency Banner */}
        <section className="bg-red-50 border-2 border-red-200 rounded-xl p-6">
          <div className="flex items-center justify-between">
            <div>
              <h3 className="text-xl font-bold text-red-900 mb-2">🚑 Emergency Services</h3>
              <p className="text-red-700">Need immediate medical assistance? Call ambulance or emergency helpline</p>
            </div>
            <button 
              onClick={() => navigate('/ambulance')}
              className="bg-red-600 hover:bg-red-700 text-white px-6 py-3 rounded-lg font-semibold transition"
            >
              Call Ambulance
            </button>
          </div>
        </section>
      </div>
    </div>
  );
};

export default PatientDashboard;
