import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Button } from '@/components/ui/button';
import { Stethoscope, ArrowLeft } from 'lucide-react';

const TermsConditions = () => {
  const navigate = useNavigate();

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white border-b border-gray-200 sticky top-0 z-50 shadow-sm">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center space-x-2 cursor-pointer" onClick={() => navigate('/')}>
              <div className="w-10 h-10 bg-gradient-to-br from-blue-500 to-blue-600 rounded-lg flex items-center justify-center">
                <Stethoscope className="w-6 h-6 text-white" />
              </div>
              <span className="text-2xl font-bold text-gray-900">HealthRadar</span>
            </div>
            <Button variant="outline" onClick={() => navigate('/')}>
              <ArrowLeft className="w-4 h-4 mr-2" />
              Back to Home
            </Button>
          </div>
        </div>
      </header>

      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <h1 className="text-4xl font-bold text-gray-900 mb-8">Terms & Conditions</h1>

        <div className="bg-white rounded-lg shadow-sm p-8 space-y-6 text-gray-700">
          <p className="text-sm text-gray-600">Last updated: November 2025</p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">1. Acceptance of Terms</h2>
          <p>
            By accessing and using HealthRadar's services, you accept and agree to be bound by the terms and provision of this agreement. If you do not agree to abide by the above, please do not use this service.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">2. Use of Services</h2>
          <p>
            HealthRadar provides an online platform for booking healthcare appointments, consultations, and related services. You agree to use the Services only for lawful purposes and in accordance with these Terms.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">3. User Accounts</h2>
          <p>
            When you create an account with us, you must provide information that is accurate, complete, and current at all times. Failure to do so constitutes a breach of the Terms, which may result in immediate termination of your account.
          </p>
          <p>
            You are responsible for safeguarding the password that you use to access the Service and for any activities or actions under your password.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">4. Appointments and Bookings</h2>
          <ul className="list-disc list-inside space-y-2 ml-4">
            <li>All appointments are subject to availability and confirmation by the healthcare provider</li>
            <li>You agree to arrive on time for your scheduled appointments</li>
            <li>Cancellations must be made at least 24 hours in advance for a full refund</li>
            <li>Late cancellations or no-shows may be subject to cancellation fees</li>
          </ul>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">5. Payments</h2>
          <p>
            Payment for services is required at the time of booking. We accept various payment methods through our secure payment gateway. All fees are non-refundable except as required by law or as explicitly stated in our Refund Policy.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">6. Medical Disclaimer</h2>
          <p>
            HealthRadar is a platform that connects patients with healthcare providers. We do not provide medical advice, diagnosis, or treatment. The healthcare providers on our platform are independent professionals, and HealthRadar is not responsible for their actions or medical advice.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">7. Privacy</h2>
          <p>
            Your privacy is important to us. Please review our Privacy Policy to understand how we collect, use, and protect your personal information.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">8. Intellectual Property</h2>
          <p>
            The Service and its original content, features, and functionality are and will remain the exclusive property of HealthRadar and its licensors. The Service is protected by copyright, trademark, and other laws.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">9. Limitation of Liability</h2>
          <p>
            In no event shall HealthRadar, nor its directors, employees, partners, agents, suppliers, or affiliates, be liable for any indirect, incidental, special, consequential or punitive damages, including without limitation, loss of profits, data, use, goodwill, or other intangible losses.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">10. Changes to Terms</h2>
          <p>
            We reserve the right, at our sole discretion, to modify or replace these Terms at any time. We will provide notice of any significant changes by posting the new Terms on this page.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">11. Contact Us</h2>
          <div className="bg-gray-50 p-6 rounded-lg mt-4">
            <p>If you have any questions about these Terms, please contact us:</p>
            <p className="mt-2">Email: <a href="mailto:support@healthradar.com" className="text-blue-600 hover:underline">support@healthradar.com</a></p>
            <p>Address: 123 Healthcare Avenue, Medical District, Bangalore - 560001</p>
          </div>

          <div className="border-t border-gray-200 mt-8 pt-8">
            <p className="text-sm text-gray-600">
              © 2025 HealthRadar. All rights reserved.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default TermsConditions;
