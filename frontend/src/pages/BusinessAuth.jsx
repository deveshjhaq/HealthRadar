import React, { useState, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { AuthContext } from '@/App';
import { Stethoscope, Building2, ArrowLeft } from 'lucide-react';
import { useLanguage } from '@/contexts/LanguageContext';
import { t } from '@/translations/translations';
import LanguageSelector from '@/components/LanguageSelector';

const BusinessAuth = () => {
  const navigate = useNavigate();
  const { login, register } = useContext(AuthContext);
  const { language } = useLanguage();

  const [loginData, setLoginData] = useState({ email: '', password: '' });
  const [registerData, setRegisterData] = useState({
    name: '',
    email: '',
    phone: '',
    password: '',
    role: 'doctor'
  });

  const businessTypes = [
    { value: 'doctor', label: t('doctor', language), icon: '🩺' },
    { value: 'dentist', label: t('dentist', language), icon: '🦷' },
    { value: 'lab', label: t('lab', language), icon: '🔬' },
    { value: 'ultrasound', label: t('ultrasound', language), icon: '📊' },
    { value: 'hospital', label: t('hospital', language), icon: '🏥' },
    { value: 'other_service', label: t('other', language), icon: '⚕️' },
  ];

  const handleLogin = async (e) => {
    e.preventDefault();
    const success = await login(loginData.email, loginData.password);
    if (success) {
      navigate('/dashboard');
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    const success = await register(registerData);
    if (success) {
      navigate('/dashboard');
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-purple-50 via-white to-blue-50 flex items-center justify-center p-4">
      <div className="w-full max-w-md">
        <div className="text-center mb-8">
          <div className="inline-flex items-center space-x-2 mb-4 cursor-pointer" onClick={() => navigate('/')}>
            <div className="w-12 h-12 bg-gradient-to-br from-purple-500 to-purple-600 rounded-lg flex items-center justify-center">
              <Stethoscope className="w-7 h-7 text-white" />
            </div>
            <span className="text-3xl font-bold text-gray-900">HealthRadar</span>
          </div>
          <div className="flex items-center justify-center space-x-2 mb-2">
            <Building2 className="w-6 h-6 text-purple-600" />
            <h2 className="text-xl font-semibold text-gray-900">Business Portal</h2>
          </div>
          <p className="text-gray-600">For healthcare providers and hospitals</p>
        </div>

        <Card className="shadow-xl" data-testid="business-auth-card">
          <CardHeader>
            <div className="flex items-center justify-between">
              <div>
                <CardTitle>{t('welcome', language)}</CardTitle>
                <CardDescription>Register your healthcare business</CardDescription>
              </div>
              <LanguageSelector />
            </div>
          </CardHeader>
          <CardContent>
            <Tabs defaultValue="register" className="w-full">
              <TabsList className="grid w-full grid-cols-2">
                <TabsTrigger value="register" data-testid="business-register-tab">Register Business</TabsTrigger>
                <TabsTrigger value="login" data-testid="business-login-tab">{t('login', language)}</TabsTrigger>
              </TabsList>

              <TabsContent value="register" data-testid="business-register-form">
                <form onSubmit={handleRegister} className="space-y-4">
                  <div>
                    <Label htmlFor="business-type">Business Type *</Label>
                    <Select
                      value={registerData.role}
                      onValueChange={(value) => setRegisterData({ ...registerData, role: value })}
                    >
                      <SelectTrigger data-testid="business-type-select">
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        {businessTypes.map((type) => (
                          <SelectItem key={type.value} value={type.value}>
                            <span className="flex items-center space-x-2">
                              <span>{type.icon}</span>
                              <span>{type.label}</span>
                            </span>
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                  </div>
                  <div>
                    <Label htmlFor="business-register-name">Business/Professional Name *</Label>
                    <Input
                      id="business-register-name"
                      type="text"
                      placeholder="Dr. John's Clinic / ABC Hospital"
                      value={registerData.name}
                      onChange={(e) => setRegisterData({ ...registerData, name: e.target.value })}
                      required
                      data-testid="business-register-name-input"
                    />
                  </div>
                  <div>
                    <Label htmlFor="business-register-email">Business Email *</Label>
                    <Input
                      id="business-register-email"
                      type="email"
                      placeholder="contact@business.com"
                      value={registerData.email}
                      onChange={(e) => setRegisterData({ ...registerData, email: e.target.value })}
                      required
                      data-testid="business-register-email-input"
                    />
                  </div>
                  <div>
                    <Label htmlFor="business-register-phone">Business Phone *</Label>
                    <Input
                      id="business-register-phone"
                      type="tel"
                      placeholder="+91 98765 43210"
                      value={registerData.phone}
                      onChange={(e) => setRegisterData({ ...registerData, phone: e.target.value })}
                      required
                      data-testid="business-register-phone-input"
                    />
                  </div>
                  <div>
                    <Label htmlFor="business-register-password">Password *</Label>
                    <Input
                      id="business-register-password"
                      type="password"
                      placeholder="••••••••"
                      value={registerData.password}
                      onChange={(e) => setRegisterData({ ...registerData, password: e.target.value })}
                      required
                      data-testid="business-register-password-input"
                    />
                  </div>
                  <div className="bg-blue-50 border border-blue-200 rounded-lg p-3">
                    <p className="text-xs text-blue-900">
                      <strong>Note:</strong> After registration, you'll need to complete your business profile with details like location, services, and availability.
                    </p>
                  </div>
                  <Button type="submit" className="w-full" data-testid="business-register-submit-btn">
                    Register Business
                  </Button>
                </form>
              </TabsContent>

              <TabsContent value="login" data-testid="business-login-form">
                <form onSubmit={handleLogin} className="space-y-4">
                  <div>
                    <Label htmlFor="business-login-email">{t('email', language)}</Label>
                    <Input
                      id="business-login-email"
                      type="email"
                      placeholder="your@business.com"
                      value={loginData.email}
                      onChange={(e) => setLoginData({ ...loginData, email: e.target.value })}
                      required
                      data-testid="business-login-email-input"
                    />
                  </div>
                  <div>
                    <Label htmlFor="business-login-password">{t('password', language)}</Label>
                    <Input
                      id="business-login-password"
                      type="password"
                      placeholder="••••••••"
                      value={loginData.password}
                      onChange={(e) => setLoginData({ ...loginData, password: e.target.value })}
                      required
                      data-testid="business-login-password-input"
                    />
                  </div>
                  <Button type="submit" className="w-full" data-testid="business-login-submit-btn">
                    {t('login', language)}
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
            <p className="text-sm text-gray-600 mb-2">Are you a patient?</p>
            <Button variant="outline" onClick={() => navigate('/auth/patient')} data-testid="switch-to-patient-btn">
              Patient Registration →
            </Button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default BusinessAuth;