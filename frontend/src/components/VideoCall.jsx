import React, { useState, useEffect, useRef } from 'react';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { API } from '@/App';
import { toast } from 'sonner';
import { Video, VideoOff, Mic, MicOff, PhoneOff, Loader2 } from 'lucide-react';

const VideoCall = ({ appointmentId }) => {
  const [videoRoom, setVideoRoom] = useState(null);
  const [loading, setLoading] = useState(false);
  const [inCall, setInCall] = useState(false);
  const jitsiContainerRef = useRef(null);
  const jitsiApiRef = useRef(null);

  const createVideoRoom = async () => {
    setLoading(true);
    
    try {
      const response = await axios.post(`${API}/video/create-room`, {
        appointment_id: appointmentId
      });

      if (response.data.success) {
        setVideoRoom(response.data);
        toast.success('Video room created successfully!');
      }
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to create video room');
    } finally {
      setLoading(false);
    }
  };

  const startCall = () => {
    if (!videoRoom) return;

    const domain = 'meet.jit.si';
    const options = {
      roomName: videoRoom.room_name,
      width: '100%',
      height: 500,
      parentNode: jitsiContainerRef.current,
      configOverwrite: {
        startWithAudioMuted: false,
        startWithVideoMuted: false,
        prejoinPageEnabled: false
      },
      interfaceConfigOverwrite: {
        TOOLBAR_BUTTONS: [
          'microphone', 'camera', 'closedcaptions', 'desktop',
          'fullscreen', 'fodeviceselection', 'hangup', 'profile',
          'chat', 'recording', 'livestreaming', 'etherpad',
          'sharedvideo', 'settings', 'raisehand', 'videoquality',
          'filmstrip', 'feedback', 'stats', 'shortcuts', 'tileview'
        ]
      }
    };

    const api = new window.JitsiMeetExternalAPI(domain, options);
    jitsiApiRef.current = api;
    setInCall(true);

    api.addEventListener('videoConferenceLeft', () => {
      setInCall(false);
      toast.info('Call ended');
    });
  };

  const endCall = () => {
    if (jitsiApiRef.current) {
      jitsiApiRef.current.dispose();
      jitsiApiRef.current = null;
      setInCall(false);
    }
  };

  useEffect(() => {
    // Load Jitsi script
    const script = document.createElement('script');
    script.src = 'https://meet.jit.si/external_api.js';
    script.async = true;
    document.body.appendChild(script);

    return () => {
      if (jitsiApiRef.current) {
        jitsiApiRef.current.dispose();
      }
      document.body.removeChild(script);
    };
  }, []);

  return (
    <Card data-testid="video-call-card">
      <CardHeader>
        <div className="flex items-center justify-between">
          <div>
            <CardTitle>Video Consultation</CardTitle>
            <CardDescription>Start video call with your doctor</CardDescription>
          </div>
          {videoRoom && (
            <Badge variant="success" className="bg-green-100 text-green-800">
              Room Active
            </Badge>
          )}
        </div>
      </CardHeader>
      <CardContent>
        {!videoRoom ? (
          <div className="text-center py-8">
            <Video className="w-16 h-16 text-gray-400 mx-auto mb-4" />
            <h3 className="text-lg font-semibold text-gray-900 mb-2">Start Video Consultation</h3>
            <p className="text-gray-600 mb-6">Create a secure video room for your appointment</p>
            <Button 
              size="lg" 
              onClick={createVideoRoom}
              disabled={loading}
              data-testid="create-room-btn"
            >
              {loading ? (
                <>
                  <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                  Creating...
                </>
              ) : (
                <>
                  <Video className="w-4 h-4 mr-2" />
                  Create Video Room
                </>
              )}
            </Button>
          </div>
        ) : inCall ? (
          <div>
            <div ref={jitsiContainerRef} className="rounded-lg overflow-hidden" data-testid="video-container" />
            <div className="flex justify-center mt-4">
              <Button 
                variant="destructive" 
                onClick={endCall}
                data-testid="end-call-btn"
              >
                <PhoneOff className="w-4 h-4 mr-2" />
                End Call
              </Button>
            </div>
          </div>
        ) : (
          <div className="space-y-4">
            <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
              <p className="text-sm text-blue-900">
                <strong>Room Name:</strong> {videoRoom.room_name}
              </p>
              <p className="text-xs text-blue-700 mt-2">
                Share this link with your doctor to join the call
              </p>
            </div>
            
            <div className="grid grid-cols-2 gap-4">
              <Button 
                variant="outline" 
                onClick={() => {
                  navigator.clipboard.writeText(videoRoom.jitsi_url);
                  toast.success('Link copied to clipboard!');
                }}
                data-testid="copy-link-btn"
              >
                Copy Room Link
              </Button>
              <Button 
                onClick={startCall}
                data-testid="join-call-btn"
              >
                <Video className="w-4 h-4 mr-2" />
                Join Call
              </Button>
            </div>
          </div>
        )}
      </CardContent>
    </Card>
  );
};

export default VideoCall;