import React, { useState, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Alert, AlertDescription } from '@/components/ui/alert';
import { AuthContext } from '@/App';
import { Stethoscope, UserCircle, ArrowLeft, CheckCircle2, Loader2 } from 'lucide-react';
import { useLanguage } from '@/contexts/LanguageContext';
import { t } from '@/translations/translations';
import LanguageSelector from '@/components/LanguageSelector';

const PatientAuth = () => {
  const navigate = useNavigate();
  const { login, register } = useContext(AuthContext);
  const { language } = useLanguage();

  const [loginData, setLoginData] = useState({ email: '', password: '' });
  const [registerData, setRegisterData] = useState({
    name: '',
    email: '',
    phone: '',
    password: '',
    role: 'end_user'
  });

  // OTP verification states
  const [otpSent, setOtpSent] = useState(false);
  const [otpCode, setOtpCode] = useState('');
  const [otpVerified, setOtpVerified] = useState(false);
  const [sendingOtp, setSendingOtp] = useState(false);
  const [verifyingOtp, setVerifyingOtp] = useState(false);
  const [otpError, setOtpError] = useState('');
  const [otpSuccess, setOtpSuccess] = useState('');

  const handleLogin = async (e) => {
    e.preventDefault();
    const success = await login(loginData.email, loginData.password);
    if (success) {
      navigate('/dashboard');
    }
  };

  const handleSendOtp = async () => {
    if (!registerData.phone || registerData.phone.length < 10) {
      setOtpError('Please enter a valid phone number');
      return;
    }

    setSendingOtp(true);
    setOtpError('');

    try {
      const response = await fetch(`${process.env.REACT_APP_API_URL || 'http://localhost:8000/api'}/sms/send-otp`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          phone: registerData.phone,
          purpose: 'verification'
        })
      });

      const data = await response.json();

      if (response.ok && data.success) {
        setOtpSent(true);
        setOtpSuccess('OTP sent successfully! Check your phone.');
      } else {
        setOtpError(data.detail || 'Failed to send OTP. Please try again.');
      }
    } catch (error) {
      setOtpError('Error sending OTP. Please try again.');
    } finally {
      setSendingOtp(false);
    }
  };

  const handleVerifyOtp = async () => {
    if (!otpCode || otpCode.length !== 6) {
      setOtpError('Please enter a valid 6-digit OTP');
      return;
    }

    setVerifyingOtp(true);
    setOtpError('');

    try {
      const response = await fetch(`${process.env.REACT_APP_API_URL || 'http://localhost:8000/api'}/sms/verify-otp`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          phone: registerData.phone,
          code: otpCode,
          purpose: 'verification'
        })
      });

      const data = await response.json();

      if (response.ok && data.success) {
        setOtpVerified(true);
        setOtpSuccess('Phone number verified successfully!');
      } else {
        setOtpError(data.detail || 'Invalid OTP. Please try again.');
      }
    } catch (error) {
      setOtpError('Error verifying OTP. Please try again.');
    } finally {
      setVerifyingOtp(false);
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();

    if (!otpVerified) {
      setOtpError('Please verify your phone number with OTP first');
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
          <div className="inline-flex items-center space-x-2 mb-4 cursor-pointer" onClick={() => navigate('/')}>
            <div className="w-12 h-12 bg-gradient-to-br from-blue-500 to-blue-600 rounded-lg flex items-center justify-center">
              <Stethoscope className="w-7 h-7 text-white" />
            </div>
            <span className="text-3xl font-bold text-gray-900">HealthRadar</span>
          </div>
          <div className="flex items-center justify-center space-x-2 mb-2">
            <UserCircle className="w-6 h-6 text-blue-600" />
            <h2 className="text-xl font-semibold text-gray-900">Patient Portal</h2>
          </div>
          <p className="text-gray-600">Book appointments and manage your health</p>
        </div>

        <Card className="shadow-xl" data-testid="patient-auth-card">
          <CardHeader>
            <div className="flex items-center justify-between">
              <div>
                <CardTitle>{t('welcome', language)}</CardTitle>
                <CardDescription>Sign in or create your patient account</CardDescription>
              </div>
              <LanguageSelector />
            </div>
          </CardHeader>
          <CardContent>
            <Tabs defaultValue="login" className="w-full">
              <TabsList className="grid w-full grid-cols-2">
                <TabsTrigger value="login" data-testid="patient-login-tab">{t('login', language)}</TabsTrigger>
                <TabsTrigger value="register" data-testid="patient-register-tab">Register</TabsTrigger>
              </TabsList>

              <TabsContent value="login" data-testid="patient-login-form">
                <form onSubmit={handleLogin} className="space-y-4">
                  <div>
                    <Label htmlFor="patient-login-email">{t('email', language)}</Label>
                    <Input
                      id="patient-login-email"
                      type="email"
                      placeholder="your@email.com"
                      value={loginData.email}
                      onChange={(e) => setLoginData({ ...loginData, email: e.target.value })}
                      required
                      data-testid="patient-login-email-input"
                    />
                  </div>
                  <div>
                    <Label htmlFor="patient-login-password">{t('password', language)}</Label>
                    <Input
                      id="patient-login-password"
                      type="password"
                      placeholder="••••••••"
                      value={loginData.password}
                      onChange={(e) => setLoginData({ ...loginData, password: e.target.value })}
                      required
                      data-testid="patient-login-password-input"
                    />
                  </div>
                  <Button type="submit" className="w-full" data-testid="patient-login-submit-btn">
                    {t('login', language)}
                  </Button>
                </form>
              </TabsContent>

              <TabsContent value="register" data-testid="patient-register-form">
                <form onSubmit={handleRegister} className="space-y-4">
                  <div>
                    <Label htmlFor="patient-register-name">{t('fullName', language)}</Label>
                    <Input
                      id="patient-register-name"
                      type="text"
                      placeholder="John Doe"
                      value={registerData.name}
                      onChange={(e) => setRegisterData({ ...registerData, name: e.target.value })}
                      required
                      data-testid="patient-register-name-input"
                    />
                  </div>
                  <div>
                    <Label htmlFor="patient-register-email">{t('email', language)}</Label>
                    <Input
                      id="patient-register-email"
                      type="email"
                      placeholder="your@email.com"
                      value={registerData.email}
                      onChange={(e) => setRegisterData({ ...registerData, email: e.target.value })}
                      required
                      data-testid="patient-register-email-input"
                    />
                  </div>
                  <div>
                    <Label htmlFor="patient-register-phone">{t('phone', language)}</Label>
                    <div className="space-y-2">
                      <div className="flex gap-2">
                        <Input
                          id="patient-register-phone"
                          type="tel"
                          placeholder="9876543210"
                          value={registerData.phone}
                          onChange={(e) => {
                            setRegisterData({ ...registerData, phone: e.target.value });
                            setOtpSent(false);
                            setOtpVerified(false);
                            setOtpCode('');
                            setOtpError('');
                            setOtpSuccess('');
                          }}
                          required
                          disabled={otpVerified}
                          data-testid="patient-register-phone-input"
                          className="flex-1"
                        />
                        {!otpVerified && (
                          <Button
                            type="button"
                            onClick={handleSendOtp}
                            disabled={sendingOtp || !registerData.phone}
                            variant="outline"
                          >
                            {sendingOtp ? (
                              <>
                                <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                                Sending...
                              </>
                            ) : otpSent ? (
                              'Resend OTP'
                            ) : (
                              'Send OTP'
                            )}
                          </Button>
                        )}
                        {otpVerified && (
                          <div className="flex items-center text-green-600">
                            <CheckCircle2 className="w-5 h-5" />
                          </div>
                        )}
                      </div>

                      {otpSent && !otpVerified && (
                        <div className="flex gap-2">
                          <Input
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
                            {verifyingOtp ? (
                              <>
                                <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                                Verifying...
                              </>
                            ) : (
                              'Verify'
                            )}
                          </Button>
                        </div>
                      )}

                      {otpError && (
                        <Alert variant="destructive" className="py-2">
                          <AlertDescription className="text-sm">{otpError}</AlertDescription>
                        </Alert>
                      )}

                      {otpSuccess && (
                        <Alert className="py-2 bg-green-50 border-green-200">
                          <AlertDescription className="text-sm text-green-800">{otpSuccess}</AlertDescription>
                        </Alert>
                      )}
                    </div>
                  </div>
                  <div>
                    <Label htmlFor="patient-register-password">{t('password', language)}</Label>
                    <Input
                      id="patient-register-password"
                      type="password"
                      placeholder="••••••••"
                      value={registerData.password}
                      onChange={(e) => setRegisterData({ ...registerData, password: e.target.value })}
                      required
                      data-testid="patient-register-password-input"
                    />
                  </div>
                  <Button 
                    type="submit" 
                    className="w-full" 
                    disabled={!otpVerified}
                    data-testid="patient-register-submit-btn"
                  >
                    {otpVerified ? t('createAccount', language) : 'Verify Phone Number First'}
                  </Button>
                </form>
              </TabsContent>
            </Tabs>
          </CardContent>
        </Card>

        <div className="text-center mt-6 space-y-3">
          <Button variant="ghost" onClick={() => navigate('/')} data-testid="back-home-btn">
            <ArrowLeft className="w-4 h-4 mr-2" />
            {t('backToHome', language)}
          </Button>
          <div className="pt-3 border-t">
            <p className="text-sm text-gray-600 mb-2">Are you a healthcare provider?</p>
            <Button variant="outline" onClick={() => navigate('/auth/business')} data-testid="switch-to-business-btn">
              Business Registration →
            </Button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default PatientAuth;