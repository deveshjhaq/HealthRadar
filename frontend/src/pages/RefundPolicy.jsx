import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Button } from '@/components/ui/button';
import { Stethoscope, ArrowLeft } from 'lucide-react';

const RefundPolicy = () => {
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
        <h1 className="text-4xl font-bold text-gray-900 mb-8">Refund & Cancellation Policy</h1>

        <div className="bg-white rounded-lg shadow-sm p-8 space-y-6 text-gray-700">
          <p className="text-sm text-gray-600">Last updated: November 2025</p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">1. Cancellation Policy</h2>
          
          <h3 className="text-xl font-semibold text-gray-900 mt-6">1.1 Cancellation by Patient</h3>
          <ul className="list-disc list-inside space-y-2 ml-4">
            <li><strong>24+ hours before appointment:</strong> Full refund (100% of consultation fee)</li>
            <li><strong>12-24 hours before appointment:</strong> 50% refund of consultation fee</li>
            <li><strong>Less than 12 hours before appointment:</strong> No refund</li>
            <li><strong>No-show:</strong> No refund and may affect future booking privileges</li>
          </ul>

          <h3 className="text-xl font-semibold text-gray-900 mt-6">1.2 Cancellation by Healthcare Provider</h3>
          <p>
            If a healthcare provider cancels an appointment for any reason, you will receive a full refund (100%) of the consultation fee. Additionally, we will help you reschedule with another available provider at your convenience.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">2. Refund Process</h2>
          <p>
            Refunds will be processed within 5-7 business days from the date of cancellation approval. The refund will be credited to the original payment method used during booking.
          </p>
          <ul className="list-disc list-inside space-y-2 ml-4">
            <li>Credit/Debit Card: 5-7 business days</li>
            <li>Net Banking: 5-7 business days</li>
            <li>UPI/Wallets: 2-3 business days</li>
            <li>Bank Transfer: 7-10 business days</li>
          </ul>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">3. Non-Refundable Charges</h2>
          <p>
            The following charges are non-refundable:
          </p>
          <ul className="list-disc list-inside space-y-2 ml-4">
            <li>Platform convenience fee</li>
            <li>Payment gateway charges</li>
            <li>Subscription fees (except as required by law)</li>
          </ul>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">4. Rescheduling Policy</h2>
          <p>
            You can reschedule your appointment without any charges if done at least 24 hours before the scheduled time. Rescheduling within 24 hours may be subject to availability and provider consent.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">5. Emergency Situations</h2>
          <p>
            In case of genuine emergencies or medical reasons preventing you from attending the appointment, please contact our support team immediately. We will review such cases on an individual basis and may offer a full or partial refund at our discretion.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">6. Technical Issues</h2>
          <p>
            If you face any technical issues during a video consultation that prevent you from completing the session, please report it immediately. We will investigate and provide appropriate resolution, which may include a full refund or free rescheduling.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">7. How to Cancel</h2>
          <p>
            To cancel an appointment:
          </p>
          <ol className="list-decimal list-inside space-y-2 ml-4">
            <li>Log in to your HealthRadar account</li>
            <li>Go to "My Appointments"</li>
            <li>Select the appointment you wish to cancel</li>
            <li>Click on "Cancel Appointment"</li>
            <li>Provide a reason for cancellation</li>
            <li>Confirm cancellation</li>
          </ol>
          <p className="mt-4">
            You will receive a confirmation email/SMS once the cancellation is processed.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">8. Contact for Refund Queries</h2>
          <div className="bg-gray-50 p-6 rounded-lg mt-4">
            <p>For any refund-related queries, please contact us:</p>
            <p className="mt-2">Email: <a href="mailto:refunds@healthradar.com" className="text-blue-600 hover:underline">refunds@healthradar.com</a></p>
            <p>Support: <a href="mailto:support@healthradar.com" className="text-blue-600 hover:underline">support@healthradar.com</a></p>
            <p>Phone: +91 1800-XXX-XXXX (9 AM - 6 PM, Mon-Sat)</p>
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

export default RefundPolicy;
