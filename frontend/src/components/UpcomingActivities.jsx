import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Card, CardContent, CardHeader, CardTitle } from "./ui/card";
import { Calendar, Pill, FileText, TrendingUp, ChevronRight } from 'lucide-react';
import { Button } from "./ui/button";
import { useNavigate } from 'react-router-dom';

const UpcomingActivities = () => {
  const [upcomingAppointment, setUpcomingAppointment] = useState(null);
  const [nextReminder, setNextReminder] = useState(null);
  const [pendingReports, setPendingReports] = useState([]);
  const [healthGoal, setHealthGoal] = useState(null);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    fetchActivities();
  }, []);

  const fetchActivities = async () => {
    try {
      const token = localStorage.getItem('token');
      const headers = { Authorization: `Bearer ${token}` };

      // Fetch upcoming appointment
      const appointmentsRes = await axios.get(
        `${process.env.REACT_APP_API_URL}/appointments/user?upcoming=1`,
        { headers }
      );
      if (appointmentsRes.data.appointments?.length > 0) {
        setUpcomingAppointment(appointmentsRes.data.appointments[0]);
      }

      // Fetch health alarms for today
      const alarmsRes = await axios.get(
        `${process.env.REACT_APP_API_URL}/health-alarms/today`,
        { headers }
      );
      if (alarmsRes.data.alarms?.length > 0) {
        setNextReminder(alarmsRes.data.alarms[0]);
      }

      // Fetch pending reports
      const reportsRes = await axios.get(
        `${process.env.REACT_APP_API_URL}/reports/pending`,
        { headers }
      );
      setPendingReports(reportsRes.data.reports || []);

      // Fetch health goal
      const goalRes = await axios.get(
        `${process.env.REACT_APP_API_URL}/fitness/current-goal`,
        { headers }
      );
      setHealthGoal(goalRes.data.goal);

    } catch (error) {
      console.error('Error fetching activities:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <Card>
        <CardContent className="p-6">
          <div className="animate-pulse space-y-4">
            <div className="h-4 bg-gray-200 rounded w-3/4"></div>
            <div className="h-4 bg-gray-200 rounded"></div>
            <div className="h-4 bg-gray-200 rounded w-5/6"></div>
          </div>
        </CardContent>
      </Card>
    );
  }

  const hasActivities = upcomingAppointment || nextReminder || pendingReports.length > 0 || healthGoal;

  if (!hasActivities) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>My Upcoming Activities</CardTitle>
        </CardHeader>
        <CardContent>
          <p className="text-gray-500 text-center py-8">
            No upcoming activities. Stay healthy! 💪
          </p>
        </CardContent>
      </Card>
    );
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle className="flex items-center">
          <Calendar className="mr-2 h-5 w-5 text-blue-600" />
          My Upcoming Activities
        </CardTitle>
      </CardHeader>
      <CardContent className="space-y-4">
        {/* Next Appointment */}
        {upcomingAppointment && (
          <div 
            className="flex items-start space-x-4 p-4 bg-blue-50 rounded-lg cursor-pointer hover:bg-blue-100 transition"
            onClick={() => navigate(`/appointment/${upcomingAppointment.id}`)}
          >
            <div className="w-12 h-12 bg-blue-600 rounded-full flex items-center justify-center flex-shrink-0">
              <Calendar className="h-6 w-6 text-white" />
            </div>
            <div className="flex-1">
              <h4 className="font-semibold text-gray-900">📅 Next Appointment</h4>
              <p className="text-sm text-gray-700">
                {upcomingAppointment.provider_name} - {upcomingAppointment.provider_specialty}
              </p>
              <p className="text-sm text-blue-600 font-medium">
                {new Date(upcomingAppointment.date).toLocaleDateString()} at {upcomingAppointment.time}
              </p>
            </div>
            <ChevronRight className="h-5 w-5 text-gray-400" />
          </div>
        )}

        {/* Next Reminder */}
        {nextReminder && (
          <div 
            className="flex items-start space-x-4 p-4 bg-green-50 rounded-lg cursor-pointer hover:bg-green-100 transition"
            onClick={() => navigate('/health-alarms')}
          >
            <div className="w-12 h-12 bg-green-600 rounded-full flex items-center justify-center flex-shrink-0">
              <Pill className="h-6 w-6 text-white" />
            </div>
            <div className="flex-1">
              <h4 className="font-semibold text-gray-900">💊 Next Reminder</h4>
              <p className="text-sm text-gray-700">
                "{nextReminder.title}"
              </p>
              <p className="text-sm text-green-600 font-medium">
                {nextReminder.reminder_for} at {nextReminder.time}
              </p>
            </div>
            <ChevronRight className="h-5 w-5 text-gray-400" />
          </div>
        )}

        {/* Pending Reports */}
        {pendingReports.length > 0 && (
          <div 
            className="flex items-start space-x-4 p-4 bg-amber-50 rounded-lg cursor-pointer hover:bg-amber-100 transition"
            onClick={() => navigate('/reports')}
          >
            <div className="w-12 h-12 bg-amber-600 rounded-full flex items-center justify-center flex-shrink-0">
              <FileText className="h-6 w-6 text-white" />
            </div>
            <div className="flex-1">
              <h4 className="font-semibold text-gray-900">🧪 Report Pending</h4>
              <p className="text-sm text-gray-700">
                {pendingReports[0].test_name} - {pendingReports[0].lab_name}
              </p>
              {pendingReports.length > 1 && (
                <p className="text-sm text-amber-600 font-medium">
                  +{pendingReports.length - 1} more reports
                </p>
              )}
            </div>
            <ChevronRight className="h-5 w-5 text-gray-400" />
          </div>
        )}

        {/* Health Goal */}
        {healthGoal && (
          <div 
            className="flex items-start space-x-4 p-4 bg-purple-50 rounded-lg cursor-pointer hover:bg-purple-100 transition"
            onClick={() => navigate('/fitness')}
          >
            <div className="w-12 h-12 bg-purple-600 rounded-full flex items-center justify-center flex-shrink-0">
              <TrendingUp className="h-6 w-6 text-white" />
            </div>
            <div className="flex-1">
              <h4 className="font-semibold text-gray-900">💪 Health Goal</h4>
              <p className="text-sm text-gray-700">{healthGoal.title}</p>
              <div className="mt-2 w-full bg-purple-200 rounded-full h-2">
                <div
                  className="bg-purple-600 h-2 rounded-full transition-all"
                  style={{ width: `${healthGoal.progress}%` }}
                ></div>
              </div>
              <p className="text-xs text-purple-600 mt-1">
                {healthGoal.progress}% completed
              </p>
            </div>
            <ChevronRight className="h-5 w-5 text-gray-400" />
          </div>
        )}
      </CardContent>
    </Card>
  );
};

export default UpcomingActivities;
