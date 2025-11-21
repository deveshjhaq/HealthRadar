import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import { API } from '@/App';
import { MessageCircle, User, Calendar, Clock } from 'lucide-react';

const ProviderChats = () => {
  const navigate = useNavigate();
  const [chats, setChats] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchChats();
    
    // Refresh every 10 seconds
    const interval = setInterval(() => {
      fetchChats();
    }, 10000);

    return () => clearInterval(interval);
  }, []);

  const fetchChats = async () => {
    try {
      const response = await axios.get(`${API}/chats/provider`);
      setChats(response.data);
    } catch (error) {
      console.error('Failed to fetch chats:', error);
    } finally {
      setLoading(false);
    }
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'confirmed': return 'bg-green-100 text-green-800';
      case 'pending': return 'bg-yellow-100 text-yellow-800';
      case 'cancelled': return 'bg-red-100 text-red-800';
      case 'completed': return 'bg-blue-100 text-blue-800';
      default: return 'bg-gray-100 text-gray-800';
    }
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle className="flex items-center">
          <MessageCircle className="w-5 h-5 mr-2 text-blue-600" />
          Patient Chats
        </CardTitle>
        <CardDescription>View and respond to patient messages</CardDescription>
      </CardHeader>
      <CardContent>
        {loading ? (
          <div className="text-center py-8">
            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto"></div>
          </div>
        ) : chats.length === 0 ? (
          <div className="text-center py-8">
            <MessageCircle className="w-12 h-12 text-gray-400 mx-auto mb-4" />
            <p className="text-gray-600">No chat messages yet</p>
            <p className="text-sm text-gray-500 mt-2">
              Messages will appear here once patients with confirmed appointments start conversations
            </p>
          </div>
        ) : (
          <div className="space-y-4">
            {chats.map(({ appointment, patient, message_count, last_message }) => (
              <Card
                key={appointment.id}
                className="cursor-pointer hover:shadow-md transition-shadow"
                onClick={() => navigate(`/appointment/${appointment.id}`)}
              >
                <CardContent className="p-4">
                  <div className="flex items-start justify-between">
                    <div className="flex items-start space-x-3 flex-1">
                      <div className="w-10 h-10 bg-blue-100 rounded-full flex items-center justify-center">
                        <User className="w-5 h-5 text-blue-600" />
                      </div>
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center space-x-2 mb-1">
                          <h3 className="font-semibold truncate">{patient?.name || 'Unknown Patient'}</h3>
                          <Badge className={getStatusColor(appointment.status)} className="text-xs">
                            {appointment.status}
                          </Badge>
                        </div>
                        <div className="flex items-center space-x-4 text-xs text-gray-500 mb-2">
                          <div className="flex items-center space-x-1">
                            <Calendar className="w-3 h-3" />
                            <span>{appointment.appointment_date}</span>
                          </div>
                          <div className="flex items-center space-x-1">
                            <Clock className="w-3 h-3" />
                            <span>{appointment.appointment_time}</span>
                          </div>
                        </div>
                        {last_message ? (
                          <div className="space-y-1">
                            <p className="text-sm text-gray-600 truncate">
                              <span className="font-medium capitalize">{last_message.sender_role}: </span>
                              {last_message.message}
                            </p>
                            <p className="text-xs text-gray-400">
                              {new Date(last_message.created_at).toLocaleString()}
                            </p>
                          </div>
                        ) : (
                          <p className="text-sm text-gray-500">No messages yet</p>
                        )}
                      </div>
                    </div>
                    <div className="flex flex-col items-end space-y-2 ml-4">
                      {message_count > 0 && (
                        <Badge variant="default" className="bg-blue-600">
                          {message_count} {message_count === 1 ? 'message' : 'messages'}
                        </Badge>
                      )}
                      <Button variant="outline" size="sm">
                        View Chat
                      </Button>
                    </div>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        )}
        <p className="text-xs text-gray-500 text-center mt-4">
          Chats auto-refresh every 10 seconds
        </p>
      </CardContent>
    </Card>
  );
};

export default ProviderChats;
