import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Card, CardContent, CardHeader, CardTitle } from "./ui/card";
import { AlertTriangle, X } from 'lucide-react';
import { Badge } from "./ui/badge";

const DiseaseAlerts = () => {
  const [alerts, setAlerts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [dismissedAlerts, setDismissedAlerts] = useState([]);

  useEffect(() => {
    const dismissed = JSON.parse(localStorage.getItem('dismissedAlerts') || '[]');
    setDismissedAlerts(dismissed);
    fetchDiseaseAlerts();
  }, []);

  const fetchDiseaseAlerts = async () => {
    try {
      const user = JSON.parse(localStorage.getItem('user'));
      const city = user?.city || 'India';
      
      const response = await axios.get(
        `${process.env.REACT_APP_API_URL}/disease-alerts?city=${city}`
      );
      setAlerts(response.data.alerts || []);
    } catch (error) {
      console.error('Error fetching disease alerts:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleDismiss = (alertId) => {
    const updated = [...dismissedAlerts, alertId];
    setDismissedAlerts(updated);
    localStorage.setItem('dismissedAlerts', JSON.stringify(updated));
  };

  const getSeverityColor = (severity) => {
    switch (severity?.toLowerCase()) {
      case 'critical':
        return 'bg-red-500';
      case 'high':
        return 'bg-orange-500';
      case 'medium':
        return 'bg-yellow-500';
      case 'low':
        return 'bg-blue-500';
      default:
        return 'bg-gray-500';
    }
  };

  const getSeverityIcon = (severity) => {
    switch (severity?.toLowerCase()) {
      case 'critical':
      case 'high':
        return '🚨';
      case 'medium':
        return '⚠️';
      case 'low':
        return 'ℹ️';
      default:
        return '📢';
    }
  };

  if (loading) {
    return (
      <div className="animate-pulse h-32 bg-gray-200 rounded-lg"></div>
    );
  }

  const visibleAlerts = alerts.filter(alert => !dismissedAlerts.includes(alert.id));

  if (visibleAlerts.length === 0) {
    return null;
  }

  return (
    <Card className="border-l-4 border-l-amber-500">
      <CardHeader>
        <CardTitle className="flex items-center text-amber-700">
          <AlertTriangle className="mr-2 h-5 w-5" />
          Health Alerts in Your Area
        </CardTitle>
      </CardHeader>
      <CardContent className="space-y-3">
        {visibleAlerts.map((alert) => (
          <div
            key={alert.id}
            className={`relative p-4 rounded-lg ${
              alert.severity === 'critical' || alert.severity === 'high'
                ? 'bg-red-50 border border-red-200'
                : alert.severity === 'medium'
                ? 'bg-yellow-50 border border-yellow-200'
                : 'bg-blue-50 border border-blue-200'
            }`}
          >
            {/* Dismiss button */}
            <button
              onClick={() => handleDismiss(alert.id)}
              className="absolute top-2 right-2 p-1 hover:bg-white/50 rounded-full transition"
            >
              <X className="h-4 w-4 text-gray-500" />
            </button>

            <div className="flex items-start space-x-3 pr-8">
              <div className="text-2xl flex-shrink-0">
                {getSeverityIcon(alert.severity)}
              </div>
              <div className="flex-1">
                <div className="flex items-center space-x-2 mb-1">
                  <h4 className="font-semibold text-gray-900">{alert.title}</h4>
                  <Badge className={`${getSeverityColor(alert.severity)} text-white text-xs`}>
                    {alert.severity}
                  </Badge>
                </div>
                <p className="text-sm text-gray-700 mb-2">{alert.description}</p>
                
                {alert.prevention_tips && (
                  <div className="text-sm text-gray-600">
                    <strong>Prevention:</strong> {alert.prevention_tips}
                  </div>
                )}

                {alert.location && (
                  <div className="text-xs text-gray-500 mt-2">
                    📍 {alert.location}
                  </div>
                )}

                {alert.source && (
                  <div className="text-xs text-gray-400 mt-1">
                    Source: {alert.source} • {new Date(alert.created_at).toLocaleDateString()}
                  </div>
                )}
              </div>
            </div>
          </div>
        ))}
      </CardContent>
    </Card>
  );
};

export default DiseaseAlerts;
