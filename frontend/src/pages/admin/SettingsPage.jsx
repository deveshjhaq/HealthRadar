import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Switch } from '@/components/ui/switch';
import { Textarea } from '@/components/ui/textarea';
import { toast } from 'sonner';
import { useTheme } from '@/contexts/ThemeContext';
import { Settings, Bell, Shield, Database, Mail, Smartphone, Globe, DollarSign } from 'lucide-react';

const API = process.env.REACT_APP_API_URL || 'http://localhost:5000/api';

export default function SettingsPage() {
  const { theme } = useTheme();
  const [loading, setLoading] = useState(false);
  const [settings, setSettings] = useState({
    // General Settings
    siteName: 'HealthRadar',
    siteDescription: 'Healthcare Booking & Management Platform',
    contactEmail: 'admin@healthradar.com',
    contactPhone: '+1234567890',
    
    // Notification Settings
    emailNotifications: true,
    smsNotifications: true,
    pushNotifications: false,
    appointmentReminders: true,
    
    // Security Settings
    twoFactorAuth: false,
    sessionTimeout: 30,
    passwordExpiry: 90,
    maxLoginAttempts: 5,
    
    // Payment Settings
    paymentGateway: 'razorpay',
    currency: 'INR',
    taxRate: 18,
    refundPolicy: 'Refunds processed within 7 business days',
    
    // SMS Settings
    smsProvider: 'fast2sms',
    smsApiKey: '',
    
    // Email Settings
    smtpHost: '',
    smtpPort: 587,
    smtpUsername: '',
    smtpPassword: '',
    
    // Appointment Settings
    bookingAdvanceDays: 30,
    cancellationHours: 24,
    slotDuration: 30,
    maxAppointmentsPerDay: 20
  });

  useEffect(() => {
    fetchSettings();
  }, []);

  const fetchSettings = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.get(`${API}/admin/settings`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      if (response.data) {
        setSettings(prev => ({ ...prev, ...response.data }));
      }
    } catch (error) {
      console.error('Failed to fetch settings:', error);
    }
  };

  const handleSave = async (section) => {
    setLoading(true);
    try {
      const token = localStorage.getItem('token');
      await axios.put(
        `${API}/admin/settings`,
        { section, settings },
        { headers: { Authorization: `Bearer ${token}` } }
      );
      toast.success('Settings saved successfully');
    } catch (error) {
      toast.error('Failed to save settings');
      console.error('Error saving settings:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (field, value) => {
    setSettings(prev => ({ ...prev, [field]: value }));
  };

  return (
    <div className={`min-h-screen p-6 ${theme === 'dark' ? 'bg-gray-900' : 'bg-gray-50'}`}>
      <div className="max-w-7xl mx-auto">
        <div className="flex items-center justify-between mb-6">
          <div>
            <h1 className={`text-3xl font-bold ${theme === 'dark' ? 'text-white' : 'text-gray-900'}`}>
              Settings
            </h1>
            <p className={`mt-1 ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>
              Manage your application settings and configurations
            </p>
          </div>
        </div>

        <Tabs defaultValue="general" className="w-full">
          <TabsList className={`grid w-full grid-cols-5 ${theme === 'dark' ? 'bg-gray-800' : 'bg-white'}`}>
            <TabsTrigger value="general">
              <Settings className="w-4 h-4 mr-2" />
              General
            </TabsTrigger>
            <TabsTrigger value="notifications">
              <Bell className="w-4 h-4 mr-2" />
              Notifications
            </TabsTrigger>
            <TabsTrigger value="security">
              <Shield className="w-4 h-4 mr-2" />
              Security
            </TabsTrigger>
            <TabsTrigger value="payment">
              <DollarSign className="w-4 h-4 mr-2" />
              Payment
            </TabsTrigger>
            <TabsTrigger value="integrations">
              <Globe className="w-4 h-4 mr-2" />
              Integrations
            </TabsTrigger>
          </TabsList>

          {/* General Settings */}
          <TabsContent value="general">
            <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700' : 'bg-white'}>
              <CardHeader>
                <CardTitle className={theme === 'dark' ? 'text-white' : 'text-gray-900'}>
                  General Settings
                </CardTitle>
                <CardDescription>
                  Basic application settings and information
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-6">
                <div className="space-y-2">
                  <Label htmlFor="siteName">Site Name</Label>
                  <Input
                    id="siteName"
                    value={settings.siteName}
                    onChange={(e) => handleChange('siteName', e.target.value)}
                    className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                  />
                </div>
                
                <div className="space-y-2">
                  <Label htmlFor="siteDescription">Site Description</Label>
                  <Textarea
                    id="siteDescription"
                    value={settings.siteDescription}
                    onChange={(e) => handleChange('siteDescription', e.target.value)}
                    className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                  />
                </div>

                <div className="grid grid-cols-2 gap-4">
                  <div className="space-y-2">
                    <Label htmlFor="contactEmail">Contact Email</Label>
                    <Input
                      id="contactEmail"
                      type="email"
                      value={settings.contactEmail}
                      onChange={(e) => handleChange('contactEmail', e.target.value)}
                      className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                    />
                  </div>
                  
                  <div className="space-y-2">
                    <Label htmlFor="contactPhone">Contact Phone</Label>
                    <Input
                      id="contactPhone"
                      value={settings.contactPhone}
                      onChange={(e) => handleChange('contactPhone', e.target.value)}
                      className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                    />
                  </div>
                </div>

                <div className="space-y-2">
                  <Label>Appointment Settings</Label>
                  <div className="grid grid-cols-2 gap-4">
                    <div className="space-y-2">
                      <Label htmlFor="bookingAdvanceDays">Booking Advance (Days)</Label>
                      <Input
                        id="bookingAdvanceDays"
                        type="number"
                        value={settings.bookingAdvanceDays}
                        onChange={(e) => handleChange('bookingAdvanceDays', parseInt(e.target.value))}
                        className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                      />
                    </div>
                    <div className="space-y-2">
                      <Label htmlFor="cancellationHours">Cancellation Notice (Hours)</Label>
                      <Input
                        id="cancellationHours"
                        type="number"
                        value={settings.cancellationHours}
                        onChange={(e) => handleChange('cancellationHours', parseInt(e.target.value))}
                        className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                      />
                    </div>
                    <div className="space-y-2">
                      <Label htmlFor="slotDuration">Slot Duration (Minutes)</Label>
                      <Input
                        id="slotDuration"
                        type="number"
                        value={settings.slotDuration}
                        onChange={(e) => handleChange('slotDuration', parseInt(e.target.value))}
                        className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                      />
                    </div>
                    <div className="space-y-2">
                      <Label htmlFor="maxAppointments">Max Appointments/Day</Label>
                      <Input
                        id="maxAppointments"
                        type="number"
                        value={settings.maxAppointmentsPerDay}
                        onChange={(e) => handleChange('maxAppointmentsPerDay', parseInt(e.target.value))}
                        className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                      />
                    </div>
                  </div>
                </div>

                <Button onClick={() => handleSave('general')} disabled={loading}>
                  {loading ? 'Saving...' : 'Save Changes'}
                </Button>
              </CardContent>
            </Card>
          </TabsContent>

          {/* Notifications */}
          <TabsContent value="notifications">
            <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700' : 'bg-white'}>
              <CardHeader>
                <CardTitle className={theme === 'dark' ? 'text-white' : 'text-gray-900'}>
                  Notification Settings
                </CardTitle>
                <CardDescription>
                  Manage how you receive notifications
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-6">
                <div className="flex items-center justify-between">
                  <div>
                    <Label>Email Notifications</Label>
                    <p className={`text-sm ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>
                      Receive notifications via email
                    </p>
                  </div>
                  <Switch
                    checked={settings.emailNotifications}
                    onCheckedChange={(checked) => handleChange('emailNotifications', checked)}
                  />
                </div>

                <div className="flex items-center justify-between">
                  <div>
                    <Label>SMS Notifications</Label>
                    <p className={`text-sm ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>
                      Receive notifications via SMS
                    </p>
                  </div>
                  <Switch
                    checked={settings.smsNotifications}
                    onCheckedChange={(checked) => handleChange('smsNotifications', checked)}
                  />
                </div>

                <div className="flex items-center justify-between">
                  <div>
                    <Label>Push Notifications</Label>
                    <p className={`text-sm ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>
                      Receive push notifications in browser
                    </p>
                  </div>
                  <Switch
                    checked={settings.pushNotifications}
                    onCheckedChange={(checked) => handleChange('pushNotifications', checked)}
                  />
                </div>

                <div className="flex items-center justify-between">
                  <div>
                    <Label>Appointment Reminders</Label>
                    <p className={`text-sm ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>
                      Send automatic appointment reminders
                    </p>
                  </div>
                  <Switch
                    checked={settings.appointmentReminders}
                    onCheckedChange={(checked) => handleChange('appointmentReminders', checked)}
                  />
                </div>

                <Button onClick={() => handleSave('notifications')} disabled={loading}>
                  {loading ? 'Saving...' : 'Save Changes'}
                </Button>
              </CardContent>
            </Card>
          </TabsContent>

          {/* Security */}
          <TabsContent value="security">
            <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700' : 'bg-white'}>
              <CardHeader>
                <CardTitle className={theme === 'dark' ? 'text-white' : 'text-gray-900'}>
                  Security Settings
                </CardTitle>
                <CardDescription>
                  Manage security and authentication settings
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-6">
                <div className="flex items-center justify-between">
                  <div>
                    <Label>Two-Factor Authentication</Label>
                    <p className={`text-sm ${theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}`}>
                      Require 2FA for admin accounts
                    </p>
                  </div>
                  <Switch
                    checked={settings.twoFactorAuth}
                    onCheckedChange={(checked) => handleChange('twoFactorAuth', checked)}
                  />
                </div>

                <div className="grid grid-cols-2 gap-4">
                  <div className="space-y-2">
                    <Label htmlFor="sessionTimeout">Session Timeout (minutes)</Label>
                    <Input
                      id="sessionTimeout"
                      type="number"
                      value={settings.sessionTimeout}
                      onChange={(e) => handleChange('sessionTimeout', parseInt(e.target.value))}
                      className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                    />
                  </div>
                  
                  <div className="space-y-2">
                    <Label htmlFor="passwordExpiry">Password Expiry (days)</Label>
                    <Input
                      id="passwordExpiry"
                      type="number"
                      value={settings.passwordExpiry}
                      onChange={(e) => handleChange('passwordExpiry', parseInt(e.target.value))}
                      className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                    />
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="maxLoginAttempts">Max Login Attempts</Label>
                    <Input
                      id="maxLoginAttempts"
                      type="number"
                      value={settings.maxLoginAttempts}
                      onChange={(e) => handleChange('maxLoginAttempts', parseInt(e.target.value))}
                      className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                    />
                  </div>
                </div>

                <Button onClick={() => handleSave('security')} disabled={loading}>
                  {loading ? 'Saving...' : 'Save Changes'}
                </Button>
              </CardContent>
            </Card>
          </TabsContent>

          {/* Payment */}
          <TabsContent value="payment">
            <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700' : 'bg-white'}>
              <CardHeader>
                <CardTitle className={theme === 'dark' ? 'text-white' : 'text-gray-900'}>
                  Payment Settings
                </CardTitle>
                <CardDescription>
                  Configure payment gateway and pricing
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-6">
                <div className="grid grid-cols-2 gap-4">
                  <div className="space-y-2">
                    <Label htmlFor="paymentGateway">Payment Gateway</Label>
                    <select
                      id="paymentGateway"
                      value={settings.paymentGateway}
                      onChange={(e) => handleChange('paymentGateway', e.target.value)}
                      className={`w-full p-2 border rounded-md ${
                        theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : 'bg-white border-gray-300'
                      }`}
                    >
                      <option value="razorpay">Razorpay</option>
                      <option value="stripe">Stripe</option>
                      <option value="paytm">Paytm</option>
                      <option value="phonepe">PhonePe</option>
                    </select>
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="currency">Currency</Label>
                    <select
                      id="currency"
                      value={settings.currency}
                      onChange={(e) => handleChange('currency', e.target.value)}
                      className={`w-full p-2 border rounded-md ${
                        theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : 'bg-white border-gray-300'
                      }`}
                    >
                      <option value="INR">INR (₹)</option>
                      <option value="USD">USD ($)</option>
                      <option value="EUR">EUR (€)</option>
                      <option value="GBP">GBP (£)</option>
                    </select>
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="taxRate">Tax Rate (%)</Label>
                    <Input
                      id="taxRate"
                      type="number"
                      value={settings.taxRate}
                      onChange={(e) => handleChange('taxRate', parseFloat(e.target.value))}
                      className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                    />
                  </div>
                </div>

                <div className="space-y-2">
                  <Label htmlFor="refundPolicy">Refund Policy</Label>
                  <Textarea
                    id="refundPolicy"
                    value={settings.refundPolicy}
                    onChange={(e) => handleChange('refundPolicy', e.target.value)}
                    className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                    rows={4}
                  />
                </div>

                <Button onClick={() => handleSave('payment')} disabled={loading}>
                  {loading ? 'Saving...' : 'Save Changes'}
                </Button>
              </CardContent>
            </Card>
          </TabsContent>

          {/* Integrations */}
          <TabsContent value="integrations">
            <div className="space-y-6">
              {/* SMS Integration */}
              <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700' : 'bg-white'}>
                <CardHeader>
                  <CardTitle className={theme === 'dark' ? 'text-white' : 'text-gray-900'}>
                    <Smartphone className="w-5 h-5 inline mr-2" />
                    SMS Integration
                  </CardTitle>
                  <CardDescription>
                    Configure SMS service provider
                  </CardDescription>
                </CardHeader>
                <CardContent className="space-y-4">
                  <div className="space-y-2">
                    <Label htmlFor="smsProvider">SMS Provider</Label>
                    <select
                      id="smsProvider"
                      value={settings.smsProvider}
                      onChange={(e) => handleChange('smsProvider', e.target.value)}
                      className={`w-full p-2 border rounded-md ${
                        theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : 'bg-white border-gray-300'
                      }`}
                    >
                      <option value="fast2sms">Fast2SMS</option>
                      <option value="twilio">Twilio</option>
                      <option value="msg91">MSG91</option>
                    </select>
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="smsApiKey">API Key</Label>
                    <Input
                      id="smsApiKey"
                      type="password"
                      value={settings.smsApiKey}
                      onChange={(e) => handleChange('smsApiKey', e.target.value)}
                      placeholder="Enter your SMS API key"
                      className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                    />
                  </div>

                  <Button onClick={() => handleSave('integrations')} disabled={loading}>
                    {loading ? 'Saving...' : 'Save Changes'}
                  </Button>
                </CardContent>
              </Card>

              {/* Email Integration */}
              <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700' : 'bg-white'}>
                <CardHeader>
                  <CardTitle className={theme === 'dark' ? 'text-white' : 'text-gray-900'}>
                    <Mail className="w-5 h-5 inline mr-2" />
                    Email Integration
                  </CardTitle>
                  <CardDescription>
                    Configure SMTP settings for email
                  </CardDescription>
                </CardHeader>
                <CardContent className="space-y-4">
                  <div className="grid grid-cols-2 gap-4">
                    <div className="space-y-2">
                      <Label htmlFor="smtpHost">SMTP Host</Label>
                      <Input
                        id="smtpHost"
                        value={settings.smtpHost}
                        onChange={(e) => handleChange('smtpHost', e.target.value)}
                        placeholder="smtp.gmail.com"
                        className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                      />
                    </div>

                    <div className="space-y-2">
                      <Label htmlFor="smtpPort">SMTP Port</Label>
                      <Input
                        id="smtpPort"
                        type="number"
                        value={settings.smtpPort}
                        onChange={(e) => handleChange('smtpPort', parseInt(e.target.value))}
                        className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                      />
                    </div>

                    <div className="space-y-2">
                      <Label htmlFor="smtpUsername">SMTP Username</Label>
                      <Input
                        id="smtpUsername"
                        value={settings.smtpUsername}
                        onChange={(e) => handleChange('smtpUsername', e.target.value)}
                        className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                      />
                    </div>

                    <div className="space-y-2">
                      <Label htmlFor="smtpPassword">SMTP Password</Label>
                      <Input
                        id="smtpPassword"
                        type="password"
                        value={settings.smtpPassword}
                        onChange={(e) => handleChange('smtpPassword', e.target.value)}
                        className={theme === 'dark' ? 'bg-gray-700 border-gray-600 text-white' : ''}
                      />
                    </div>
                  </div>

                  <Button onClick={() => handleSave('integrations')} disabled={loading}>
                    {loading ? 'Saving...' : 'Save Changes'}
                  </Button>
                </CardContent>
              </Card>
            </div>
          </TabsContent>
        </Tabs>
      </div>
    </div>
  );
}
