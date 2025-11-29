import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/card";
import { Button } from "../components/ui/button";
import { Input } from "../components/ui/input";
import { Label } from "../components/ui/label";
import { Textarea } from "../components/ui/textarea";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "../components/ui/select";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "../components/ui/dialog";
import { Clock, Plus, Trash2, Bell, BellOff } from 'lucide-react';
import { Switch } from "../components/ui/switch";
import PatientHeader from "../components/PatientHeader";

const HealthAlarmsPage = () => {
  const [alarms, setAlarms] = useState([]);
  const [loading, setLoading] = useState(true);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [formData, setFormData] = useState({
    title: '',
    alarm_type: 'medicine',
    time: '09:00',
    repeat: 'daily',
    reminder_for: '',
    notes: ''
  });

  useEffect(() => {
    fetchAlarms();
  }, []);

  const fetchAlarms = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.get(
        `${process.env.REACT_APP_API_URL}/health-alarms`,
        { headers: { Authorization: `Bearer ${token}` } }
      );
      setAlarms(response.data.alarms || []);
    } catch (error) {
      console.error('Error fetching alarms:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const token = localStorage.getItem('token');
      await axios.post(
        `${process.env.REACT_APP_API_URL}/health-alarms`,
        formData,
        { headers: { Authorization: `Bearer ${token}` } }
      );
      setDialogOpen(false);
      fetchAlarms();
      setFormData({ title: '', alarm_type: 'medicine', time: '09:00', repeat: 'daily', reminder_for: '', notes: '' });
    } catch (error) {
      console.error('Error creating alarm:', error);
      alert('Failed to create alarm');
    }
  };

  const handleDelete = async (alarmId) => {
    if (!window.confirm('Delete this alarm?')) return;

    try {
      const token = localStorage.getItem('token');
      await axios.delete(
        `${process.env.REACT_APP_API_URL}/health-alarms/${alarmId}`,
        { headers: { Authorization: `Bearer ${token}` } }
      );
      fetchAlarms();
    } catch (error) {
      console.error('Error deleting alarm:', error);
    }
  };

  const handleToggle = async (alarmId) => {
    try {
      const token = localStorage.getItem('token');
      await axios.patch(
        `${process.env.REACT_APP_API_URL}/health-alarms/${alarmId}/toggle`,
        {},
        { headers: { Authorization: `Bearer ${token}` } }
      );
      fetchAlarms();
    } catch (error) {
      console.error('Error toggling alarm:', error);
    }
  };

  const getAlarmIcon = (type) => {
    const icons = {
      medicine: '💊',
      appointment: '📅',
      water: '💧',
      bp_sugar: '🩺',
      exercise: '💪',
      custom: '⏰'
    };
    return icons[type] || '⏰';
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <PatientHeader />
      
      <div className="container mx-auto px-4 py-8 max-w-6xl">
        <div className="flex justify-between items-center mb-6">
          <div>
            <h1 className="text-3xl font-bold text-gray-900">Health Alarms</h1>
            <p className="text-gray-600 mt-1">Manage your health reminders</p>
          </div>
          <Button onClick={() => setDialogOpen(true)}>
            <Plus className="h-4 w-4 mr-2" />
            New Alarm
          </Button>
        </div>

        {loading ? (
          <div className="grid gap-4">
            {[1, 2, 3].map(i => (
              <div key={i} className="h-24 bg-gray-200 rounded-lg animate-pulse" />
            ))}
          </div>
        ) : alarms.length === 0 ? (
          <Card>
            <CardContent className="py-12 text-center">
              <Clock className="h-16 w-16 mx-auto text-gray-300 mb-4" />
              <h3 className="text-lg font-semibold text-gray-900 mb-2">No alarms yet</h3>
              <p className="text-gray-600 mb-4">Create your first health reminder</p>
              <Button onClick={() => setDialogOpen(true)}>
                <Plus className="h-4 w-4 mr-2" />
                Create Alarm
              </Button>
            </CardContent>
          </Card>
        ) : (
          <div className="grid gap-4">
            {alarms.map((alarm) => (
              <Card key={alarm.id} className={alarm.is_active ? '' : 'opacity-50'}>
                <CardContent className="pt-6">
                  <div className="flex items-start justify-between">
                    <div className="flex items-start space-x-4 flex-1">
                      <div className="text-4xl">{getAlarmIcon(alarm.alarm_type)}</div>
                      <div className="flex-1">
                        <h3 className="font-semibold text-lg text-gray-900">{alarm.title}</h3>
                        <p className="text-sm text-gray-600 capitalize">{alarm.alarm_type.replace('_', ' ')}</p>
                        <div className="flex items-center space-x-4 mt-2 text-sm text-gray-500">
                          <span>🕐 {alarm.time}</span>
                          <span>🔄 {alarm.repeat}</span>
                          {alarm.reminder_for && <span>📅 {alarm.reminder_for}</span>}
                        </div>
                        {alarm.notes && (
                          <p className="text-sm text-gray-600 mt-2">{alarm.notes}</p>
                        )}
                      </div>
                    </div>

                    <div className="flex items-center space-x-3">
                      <Switch
                        checked={alarm.is_active}
                        onCheckedChange={() => handleToggle(alarm.id)}
                      />
                      <Button
                        size="sm"
                        variant="ghost"
                        onClick={() => handleDelete(alarm.id)}
                      >
                        <Trash2 className="h-4 w-4 text-red-600" />
                      </Button>
                    </div>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        )}

        {/* Create Alarm Dialog */}
        <Dialog open={dialogOpen} onOpenChange={setDialogOpen}>
          <DialogContent>
            <DialogHeader>
              <DialogTitle>Create Health Alarm</DialogTitle>
              <DialogDescription>Set a reminder for your health activities</DialogDescription>
            </DialogHeader>

            <form onSubmit={handleSubmit}>
              <div className="space-y-4 py-4">
                <div>
                  <Label>Title *</Label>
                  <Input
                    value={formData.title}
                    onChange={(e) => setFormData({...formData, title: e.target.value})}
                    placeholder="e.g., Take BP Medicine"
                    required
                  />
                </div>

                <div>
                  <Label>Alarm Type *</Label>
                  <Select
                    value={formData.alarm_type}
                    onValueChange={(value) => setFormData({...formData, alarm_type: value})}
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="medicine">💊 Medicine</SelectItem>
                      <SelectItem value="appointment">📅 Appointment</SelectItem>
                      <SelectItem value="water">💧 Drink Water</SelectItem>
                      <SelectItem value="bp_sugar">🩺 BP/Sugar Test</SelectItem>
                      <SelectItem value="exercise">💪 Exercise</SelectItem>
                      <SelectItem value="custom">⏰ Custom</SelectItem>
                    </SelectContent>
                  </Select>
                </div>

                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <Label>Time *</Label>
                    <Input
                      type="time"
                      value={formData.time}
                      onChange={(e) => setFormData({...formData, time: e.target.value})}
                      required
                    />
                  </div>

                  <div>
                    <Label>Repeat *</Label>
                    <Select
                      value={formData.repeat}
                      onValueChange={(value) => setFormData({...formData, repeat: value})}
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="daily">Daily</SelectItem>
                        <SelectItem value="weekly">Weekly</SelectItem>
                        <SelectItem value="monthly">Monthly</SelectItem>
                        <SelectItem value="once">Once</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                </div>

                {formData.repeat === 'once' && (
                  <div>
                    <Label>Date</Label>
                    <Input
                      type="date"
                      value={formData.reminder_for}
                      onChange={(e) => setFormData({...formData, reminder_for: e.target.value})}
                    />
                  </div>
                )}

                <div>
                  <Label>Notes (Optional)</Label>
                  <Textarea
                    value={formData.notes}
                    onChange={(e) => setFormData({...formData, notes: e.target.value})}
                    placeholder="Additional notes..."
                    rows={3}
                  />
                </div>
              </div>

              <DialogFooter>
                <Button type="button" variant="outline" onClick={() => setDialogOpen(false)}>
                  Cancel
                </Button>
                <Button type="submit">Create Alarm</Button>
              </DialogFooter>
            </form>
          </DialogContent>
        </Dialog>
      </div>
    </div>
  );
};

export default HealthAlarmsPage;
