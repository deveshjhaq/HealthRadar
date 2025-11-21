import React, { useState } from 'react';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { API } from '@/App';
import { toast } from 'sonner';
import { CreditCard, Loader2, CheckCircle2 } from 'lucide-react';

const PaymentGateway = ({ appointmentId, amount, onSuccess }) => {
  const [loading, setLoading] = useState(false);
  const [paymentStatus, setPaymentStatus] = useState(null);

  const handlePayment = async () => {
    setLoading(true);
    
    try {
      // Create payment order
      const response = await axios.post(`${API}/payments/create-order`, {
        appointment_id: appointmentId,
        amount: amount
      });

      if (response.data && response.data.payment_session_id) {
        // Redirect to Cashfree payment page
        const paymentSessionId = response.data.payment_session_id;
        const cashfreeUrl = `https://payments.cashfree.com/order/#/${paymentSessionId}`;
        
        // Open payment in new window
        const paymentWindow = window.open(cashfreeUrl, '_blank', 'width=800,height=600');
        
        // Poll for payment status
        const pollInterval = setInterval(async () => {
          try {
            const statusResponse = await axios.get(`${API}/payments/status/${response.data.order_id}`);
            
            if (statusResponse.data.order_status === 'PAID') {
              clearInterval(pollInterval);
              if (paymentWindow) paymentWindow.close();
              setPaymentStatus('success');
              toast.success('Payment successful!');
              if (onSuccess) onSuccess();
            } else if (statusResponse.data.order_status === 'FAILED') {
              clearInterval(pollInterval);
              if (paymentWindow) paymentWindow.close();
              setPaymentStatus('failed');
              toast.error('Payment failed. Please try again.');
            }
          } catch (error) {
            console.error('Status check error:', error);
          }
        }, 3000);
        
        // Stop polling after 10 minutes
        setTimeout(() => {
          clearInterval(pollInterval);
          setLoading(false);
        }, 600000);
      }
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to initiate payment');
      setLoading(false);
    }
  };

  return (
    <Card data-testid="payment-gateway">
      <CardHeader>
        <CardTitle>Payment</CardTitle>
        <CardDescription>Secure payment powered by Cashfree</CardDescription>
      </CardHeader>
      <CardContent>
        {paymentStatus === 'success' ? (
          <div className="text-center py-8" data-testid="payment-success">
            <CheckCircle2 className="w-16 h-16 text-green-600 mx-auto mb-4" />
            <h3 className="text-xl font-semibold text-gray-900 mb-2">Payment Successful!</h3>
            <p className="text-gray-600">Your appointment is confirmed</p>
          </div>
        ) : (
          <div className="space-y-4">
            <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
              <div className="flex items-center justify-between">
                <span className="text-gray-700 font-medium">Consultation Fee:</span>
                <span className="text-2xl font-bold text-gray-900">₹{amount}</span>
              </div>
            </div>
            
            <div className="space-y-2 text-sm text-gray-600">
              <div className="flex items-center space-x-2">
                <CheckCircle2 className="w-4 h-4 text-green-600" />
                <span>Secure payment gateway</span>
              </div>
              <div className="flex items-center space-x-2">
                <CheckCircle2 className="w-4 h-4 text-green-600" />
                <span>UPI, Cards, Net Banking accepted</span>
              </div>
              <div className="flex items-center space-x-2">
                <CheckCircle2 className="w-4 h-4 text-green-600" />
                <span>Instant confirmation via SMS</span>
              </div>
            </div>

            <Button 
              className="w-full" 
              size="lg" 
              onClick={handlePayment}
              disabled={loading}
              data-testid="pay-now-btn"
            >
              {loading ? (
                <>
                  <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                  Processing...
                </>
              ) : (
                <>
                  <CreditCard className="w-4 h-4 mr-2" />
                  Pay ₹{amount}
                </>
              )}
            </Button>
            
            <p className="text-xs text-center text-gray-500">
              By proceeding, you agree to our terms and conditions
            </p>
          </div>
        )}
      </CardContent>
    </Card>
  );
};

export default PaymentGateway;