import React, { useState, useEffect, useContext, useRef } from 'react';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import { AuthContext, API } from '@/App';
import { toast } from 'sonner';
import { MessageCircle, Send, User } from 'lucide-react';

const AppointmentChat = ({ appointmentId, appointmentStatus }) => {
  const { user } = useContext(AuthContext);
  const [messages, setMessages] = useState([]);
  const [newMessage, setNewMessage] = useState('');
  const [loading, setLoading] = useState(false);
  const [sending, setSending] = useState(false);
  const messagesEndRef = useRef(null);
  const pollingIntervalRef = useRef(null);

  // Check if chat is available (only for confirmed/completed appointments)
  const isChatAvailable = ['confirmed', 'completed'].includes(appointmentStatus);

  useEffect(() => {
    if (isChatAvailable && appointmentId) {
      fetchMessages();
      
      // Start polling for new messages every 5 seconds
      pollingIntervalRef.current = setInterval(() => {
        fetchMessages();
      }, 5000);

      return () => {
        if (pollingIntervalRef.current) {
          clearInterval(pollingIntervalRef.current);
        }
      };
    }
  }, [appointmentId, isChatAvailable]);

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  const fetchMessages = async () => {
    try {
      setLoading(true);
      const response = await axios.get(`${API}/appointments/${appointmentId}/messages`);
      setMessages(response.data);
    } catch (error) {
      console.error('Failed to fetch messages:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSendMessage = async (e) => {
    e.preventDefault();
    
    if (!newMessage.trim()) {
      return;
    }

    setSending(true);
    try {
      await axios.post(`${API}/appointments/${appointmentId}/messages`, {
        message: newMessage.trim()
      });
      
      setNewMessage('');
      fetchMessages();
    } catch (error) {
      toast.error('Failed to send message');
      console.error('Send message error:', error);
    } finally {
      setSending(false);
    }
  };

  if (!isChatAvailable) {
    return (
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center">
            <MessageCircle className="w-5 h-5 mr-2 text-gray-400" />
            Chat
          </CardTitle>
          <CardDescription>Chat with your provider</CardDescription>
        </CardHeader>
        <CardContent>
          <div className="text-center py-8">
            <MessageCircle className="w-12 h-12 text-gray-400 mx-auto mb-4" />
            <p className="text-gray-600">
              Chat is available only for confirmed or completed appointments
            </p>
            <Badge variant="secondary" className="mt-2">
              Status: {appointmentStatus}
            </Badge>
          </div>
        </CardContent>
      </Card>
    );
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle className="flex items-center">
          <MessageCircle className="w-5 h-5 mr-2 text-blue-600" />
          Chat with {user?.role === 'end_user' ? 'Provider' : 'Patient'}
        </CardTitle>
        <CardDescription>
          {messages.length} message{messages.length !== 1 ? 's' : ''}
        </CardDescription>
      </CardHeader>
      <CardContent>
        <div className="space-y-4">
          {/* Messages Area */}
          <div className="h-96 overflow-y-auto border rounded-lg p-4 bg-gray-50 space-y-3">
            {loading && messages.length === 0 ? (
              <div className="text-center text-gray-500">Loading messages...</div>
            ) : messages.length === 0 ? (
              <div className="text-center text-gray-500 py-8">
                <MessageCircle className="w-12 h-12 text-gray-400 mx-auto mb-2" />
                <p>No messages yet. Start the conversation!</p>
              </div>
            ) : (
              messages.map((msg) => {
                const isOwnMessage = msg.sender_id === user?.id;
                return (
                  <div
                    key={msg.id}
                    className={`flex ${isOwnMessage ? 'justify-end' : 'justify-start'}`}
                  >
                    <div
                      className={`max-w-[70%] rounded-lg p-3 ${
                        isOwnMessage
                          ? 'bg-blue-600 text-white'
                          : 'bg-white border border-gray-200'
                      }`}
                    >
                      <div className="flex items-center space-x-2 mb-1">
                        <User className="w-3 h-3" />
                        <span className="text-xs font-semibold capitalize">
                          {msg.sender_role}
                        </span>
                      </div>
                      <p className="text-sm">{msg.message}</p>
                      <p
                        className={`text-xs mt-1 ${
                          isOwnMessage ? 'text-blue-100' : 'text-gray-500'
                        }`}
                      >
                        {new Date(msg.created_at).toLocaleString()}
                      </p>
                    </div>
                  </div>
                );
              })
            )}
            <div ref={messagesEndRef} />
          </div>

          {/* Message Input */}
          <form onSubmit={handleSendMessage} className="flex items-center space-x-2">
            <Input
              value={newMessage}
              onChange={(e) => setNewMessage(e.target.value)}
              placeholder="Type your message..."
              disabled={sending}
              className="flex-1"
            />
            <Button type="submit" disabled={sending || !newMessage.trim()}>
              <Send className="w-4 h-4" />
            </Button>
          </form>

          <p className="text-xs text-gray-500 text-center">
            Messages auto-refresh every 5 seconds
          </p>
        </div>
      </CardContent>
    </Card>
  );
};

export default AppointmentChat;
