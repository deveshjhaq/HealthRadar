import React, { useState, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { AuthContext, API } from '@/App';
import { Stethoscope, CheckCircle } from 'lucide-react';
import { toast } from 'sonner';
import axios from 'axios';

const AuthPage = () => {
  const navigate = useNavigate();
  const { login, register } = useContext(AuthContext);

  const [loginData, setLoginData] = useState({ email: '', password: '' });
  const [registerData, setRegisterData] = useState({
    name: '',
    email: '',
    phone: '',
    password: '',
    role: 'end_user'
  });
  
  // OTP verification state
  const [otpSent, setOtpSent] = useState(false);
  const [otpCode, setOtpCode] = useState('');
  const [phoneVerified, setPhoneVerified] = useState(false);
  const [sendingOtp, setSendingOtp] = useState(false);
  const [verifyingOtp, setVerifyingOtp] = useState(false);

  const handleLogin = async (e) => {
    e.preventDefault();
    const success = await login(loginData.email, loginData.password);
    if (success) {
      navigate('/dashboard');
    }
  };

  const handleSendOtp = async () => {
    if (!registerData.phone || registerData.phone.length < 10) {
      toast.error('Please enter a valid phone number');
      return;
    }
    
    setSendingOtp(true);
    try {
      await axios.post(`${API}/sms/send-otp`, {
        phone: registerData.phone,
        purpose: 'verification'
      });
      setOtpSent(true);
      toast.success('OTP sent to your phone!');
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to send OTP');
    } finally {
      setSendingOtp(false);
    }
  };

  const handleVerifyOtp = async () => {
    if (!otpCode || otpCode.length !== 6) {
      toast.error('Please enter 6-digit OTP');
      return;
    }
    
    setVerifyingOtp(true);
    try {
      await axios.post(`${API}/sms/verify-otp`, {
        phone: registerData.phone,
        code: otpCode,
        purpose: 'verification'
      });
      setPhoneVerified(true);
      toast.success('Phone verified successfully! ✓');
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Invalid or expired OTP');
    } finally {
      setVerifyingOtp(false);
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    
    if (!phoneVerified) {
      toast.error('Please verify your phone number first');
      return;
    }
    
    const success = await register(registerData);
    if (success) {
      navigate('/dashboard');
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-teal-50 flex items-center justify-center p-4">
      <div className="w-full max-w-md">
        <div className="text-center mb-8">
          <div className="inline-flex items-center space-x-2 mb-4">
            <div className="w-12 h-12 bg-gradient-to-br from-blue-500 to-blue-600 rounded-lg flex items-center justify-center">
              <Stethoscope className="w-7 h-7 text-white" />
            </div>
            <span className="text-3xl font-bold text-gray-900">HealthRadar</span>
          </div>
          <p className="text-gray-600">Your healthcare companion</p>
        </div>

        <Card className="shadow-xl" data-testid="auth-card">
          <CardHeader>
            <CardTitle>Welcome</CardTitle>
            <CardDescription>Sign in to your account or create a new one</CardDescription>
          </CardHeader>
          <CardContent>
            <Tabs defaultValue="login" className="w-full">
              <TabsList className="grid w-full grid-cols-2">
                <TabsTrigger value="login" data-testid="login-tab">Login</TabsTrigger>
                <TabsTrigger value="register" data-testid="register-tab">Register</TabsTrigger>
              </TabsList>

              <TabsContent value="login" data-testid="login-form">
                <form onSubmit={handleLogin} className="space-y-4">
                  <div>
                    <Label htmlFor="login-email">Email</Label>
                    <Input
                      id="login-email"
                      type="email"
                      placeholder="your@email.com"
                      value={loginData.email}
                      onChange={(e) => setLoginData({ ...loginData, email: e.target.value })}
                      required
                      data-testid="login-email-input"
                    />
                  </div>
                  <div>
                    <Label htmlFor="login-password">Password</Label>
                    <Input
                      id="login-password"
                      type="password"
                      placeholder="••••••••"
                      value={loginData.password}
                      onChange={(e) => setLoginData({ ...loginData, password: e.target.value })}
                      required
                      data-testid="login-password-input"
                    />
                  </div>
                  <Button type="submit" className="w-full" data-testid="login-submit-btn">
                    Login
                  </Button>
                </form>
              </TabsContent>

              <TabsContent value="register" data-testid="register-form">
                <form onSubmit={handleRegister} className="space-y-4">
                  <div>
                    <Label htmlFor="register-name">Full Name</Label>
                    <Input
                      id="register-name"
                      type="text"
                      placeholder="John Doe"
                      value={registerData.name}
                      onChange={(e) => setRegisterData({ ...registerData, name: e.target.value })}
                      required
                      data-testid="register-name-input"
                    />
                  </div>
                  <div>
                    <Label htmlFor="register-email">Email</Label>
                    <Input
                      id="register-email"
                      type="email"
                      placeholder="your@email.com"
                      value={registerData.email}
                      onChange={(e) => setRegisterData({ ...registerData, email: e.target.value })}
                      required
                      data-testid="register-email-input"
                    />
                  </div>
                  <div>
                    <Label htmlFor="register-phone">Phone Number *</Label>
                    <div className="flex space-x-2">
                      <Input
                        id="register-phone"
                        type="tel"
                        placeholder="9876543210"
                        value={registerData.phone}
                        onChange={(e) => {
                          setRegisterData({ ...registerData, phone: e.target.value });
                          setOtpSent(false);
                          setPhoneVerified(false);
                        }}
                        required
                        disabled={phoneVerified}
                        data-testid="register-phone-input"
                        className={phoneVerified ? 'bg-green-50 border-green-500' : ''}
                      />
                      {!phoneVerified ? (
                        <Button
                          type="button"
                          onClick={handleSendOtp}
                          disabled={sendingOtp || !registerData.phone}
                          variant="outline"
                        >
                          {sendingOtp ? 'Sending...' : otpSent ? 'Resend OTP' : 'Send OTP'}
                        </Button>
                      ) : (
                        <Button type="button" disabled variant="outline" className="bg-green-50">
                          <CheckCircle className="w-4 h-4 text-green-600" />
                        </Button>
                      )}
                    </div>
                  </div>
                  
                  {otpSent && !phoneVerified && (
                    <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
                      <Label htmlFor="otp-input">Enter OTP</Label>
                      <div className="flex space-x-2 mt-2">
                        <Input
                          id="otp-input"
                          type="text"
                          placeholder="Enter 6-digit OTP"
                          value={otpCode}
                          onChange={(e) => setOtpCode(e.target.value)}
                          maxLength={6}
                          className="flex-1"
                        />
                        <Button
                          type="button"
                          onClick={handleVerifyOtp}
                          disabled={verifyingOtp || otpCode.length !== 6}
                        >
                          {verifyingOtp ? 'Verifying...' : 'Verify'}
                        </Button>
                      </div>
                      <p className="text-xs text-gray-600 mt-2">
                        OTP sent to {registerData.phone}
                      </p>
                    </div>
                  )}
                  
                  {phoneVerified && (
                    <div className="bg-green-50 border border-green-200 rounded-lg p-3 flex items-center space-x-2">
                      <CheckCircle className="w-5 h-5 text-green-600" />
                      <span className="text-sm text-green-700 font-medium">Phone number verified ✓</span>
                    </div>
                  )}
                  <div>
                    <Label htmlFor="register-role">Account Type</Label>
                    <Select
                      value={registerData.role}
                      onValueChange={(value) => setRegisterData({ ...registerData, role: value })}
                    >
                      <SelectTrigger data-testid="register-role-select">
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="end_user">Patient</SelectItem>
                        <SelectItem value="doctor">Doctor</SelectItem>
                        <SelectItem value="dentist">Dentist</SelectItem>
                        <SelectItem value="lab">Lab</SelectItem>
                        <SelectItem value="ultrasound">Ultrasound Center</SelectItem>
                        <SelectItem value="hospital">Hospital</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  <div>
                    <Label htmlFor="register-password">Password</Label>
                    <Input
                      id="register-password"
                      type="password"
                      placeholder="••••••••"
                      value={registerData.password}
                      onChange={(e) => setRegisterData({ ...registerData, password: e.target.value })}
                      required
                      data-testid="register-password-input"
                    />
                  </div>
                  <Button 
                    type="submit" 
                    className="w-full" 
                    data-testid="register-submit-btn"
                    disabled={!phoneVerified}
                  >
                    Create Account
                  </Button>
                  {!phoneVerified && (
                    <p className="text-xs text-center text-red-600">
                      Please verify your phone number to continue
                    </p>
                  )}
                </form>
              </TabsContent>
            </Tabs>
          </CardContent>
        </Card>

        <div className="text-center mt-4">
          <Button variant="ghost" onClick={() => navigate('/')} data-testid="back-home-btn">
            Back to Home
          </Button>
        </div>
      </div>
    </div>
  );
};

export default AuthPage;