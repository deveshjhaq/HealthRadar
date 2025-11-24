import React, { useState } from 'react';
import GoogleMap from '../components/GoogleMap';
import LocationSearch from '../components/LocationSearch';
import VideoCall from '../components/VideoCall';
import FileUpload from '../components/FileUpload';

const APITestPage = () => {
  const [selectedLocation, setSelectedLocation] = useState(null);
  const [nearbyProviders, setNearbyProviders] = useState([]);
  const [otpPhone, setOtpPhone] = useState('');
  const [otpCode, setOtpCode] = useState('');
  const [otpSent, setOtpSent] = useState(false);
  const [videoCallActive, setVideoCallActive] = useState(false);
  const [uploadedFiles, setUploadedFiles] = useState([]);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');

  // Location & Map Functions
  const handleLocationSelect = async (location) => {
    setSelectedLocation(location);
    setMessage(`Selected: ${location.address || `${location.lat}, ${location.lng}`}`);
    
    // Fetch nearby providers
    if (location.lat && location.lng) {
      try {
        const response = await fetch(
          `/api/providers/nearby?lat=${location.lat}&lng=${location.lng}&radius_km=10`
        );
        const data = await response.json();
        
        if (data.success) {
          setNearbyProviders(data.providers);
          setMessage(`Found ${data.count} providers nearby`);
        }
      } catch (error) {
        console.error('Error fetching providers:', error);
      }
    }
  };

  const handleMapClick = (location) => {
    setSelectedLocation(location);
    setMessage(`Map clicked: ${location.lat}, ${location.lng}`);
  };

  // OTP Functions
  const sendOTP = async () => {
    if (!otpPhone) {
      setMessage('Please enter phone number');
      return;
    }
    
    setLoading(true);
    try {
      const response = await fetch(`/api/sms/send-otp?phone=${otpPhone}`, {
        method: 'POST'
      });
      const data = await response.json();
      
      if (data.success) {
        setOtpSent(true);
        setMessage('OTP sent successfully!');
      } else {
        setMessage('Failed to send OTP');
      }
    } catch (error) {
      setMessage('Error sending OTP');
    } finally {
      setLoading(false);
    }
  };

  const verifyOTP = async () => {
    if (!otpCode) {
      setMessage('Please enter OTP code');
      return;
    }
    
    setLoading(true);
    try {
      const response = await fetch(
        `/api/sms/verify-otp?phone=${otpPhone}&otp=${otpCode}`,
        { method: 'POST' }
      );
      const data = await response.json();
      
      if (data.success) {
        setMessage('OTP verified successfully!');
        setOtpSent(false);
        setOtpCode('');
      } else {
        setMessage('Invalid OTP');
      }
    } catch (error) {
      setMessage('Error verifying OTP');
    } finally {
      setLoading(false);
    }
  };

  // File Upload Functions
  const handleFileUpload = (result) => {
    const files = Array.isArray(result) ? result : [result];
    setUploadedFiles(prev => [...prev, ...files]);
    setMessage(`Uploaded ${files.length} file(s) successfully!`);
  };

  const handleUploadError = (error) => {
    setMessage(`Upload error: ${error}`);
  };

  // Video Call Functions
  const startVideoCall = () => {
    setVideoCallActive(true);
  };

  const endVideoCall = () => {
    setVideoCallActive(false);
    setMessage('Video call ended');
  };

  const handleVideoError = (error) => {
    setMessage(`Video call error: ${error.message}`);
    setVideoCallActive(false);
  };

  // Prepare map markers
  const mapMarkers = nearbyProviders.map(provider => ({
    lat: provider.latitude,
    lng: provider.longitude,
    title: provider.name,
    content: `
      <div>
        <h6>${provider.name}</h6>
        <p>Type: ${provider.service_type}</p>
        <p>Distance: ${provider.distance_km} km</p>
        <p>Rating: ${provider.rating || 'N/A'}</p>
      </div>
    `,
    onClick: (marker) => {
      setMessage(`Clicked provider: ${marker.title}`);
    }
  }));

  if (videoCallActive) {
    return (
      <div className="container-fluid p-0">
        <VideoCall
          appointmentId="test-appointment-123"
        />
      </div>
    );
  }

  return (
    <div className="container mt-4">
      <h1 className="mb-4">🧪 API Integration Test Page</h1>
      
      {/* Status Message */}
      {message && (
        <div className="alert alert-info alert-dismissible fade show" role="alert">
          {message}
          <button 
            type="button" 
            className="btn-close" 
            onClick={() => setMessage('')}
          ></button>
        </div>
      )}

      <div className="row">
        {/* Location & Maps Section */}
        <div className="col-lg-6 mb-4">
          <div className="card">
            <div className="card-header">
              <h5>🗺️ Location & Maps</h5>
            </div>
            <div className="card-body">
              <div className="mb-3">
                <label className="form-label">Search Location:</label>
                <LocationSearch 
                  onLocationSelect={handleLocationSelect}
                  placeholder="Search for hospitals, clinics..."
                />
              </div>
              
              <div className="mb-3">
                <GoogleMap
                  center={selectedLocation}
                  markers={mapMarkers}
                  onLocationSelect={handleMapClick}
                  height="300px"
                />
              </div>
              
              {selectedLocation && (
                <div className="alert alert-success">
                  <strong>Selected Location:</strong><br/>
                  Lat: {selectedLocation.lat}<br/>
                  Lng: {selectedLocation.lng}<br/>
                  {selectedLocation.address && `Address: ${selectedLocation.address}`}
                </div>
              )}
              
              {nearbyProviders.length > 0 && (
                <div>
                  <h6>Nearby Providers ({nearbyProviders.length}):</h6>
                  <div className="list-group">
                    {nearbyProviders.slice(0, 3).map((provider, index) => (
                      <div key={index} className="list-group-item">
                        <div className="d-flex w-100 justify-content-between">
                          <h6 className="mb-1">{provider.name}</h6>
                          <small>{provider.distance_km} km</small>
                        </div>
                        <p className="mb-1">Type: {provider.service_type}</p>
                        <small>Rating: {provider.rating || 'N/A'}</small>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>

        {/* SMS & OTP Section */}
        <div className="col-lg-6 mb-4">
          <div className="card">
            <div className="card-header">
              <h5>📱 SMS & OTP</h5>
            </div>
            <div className="card-body">
              <div className="mb-3">
                <label className="form-label">Phone Number:</label>
                <input
                  type="tel"
                  className="form-control"
                  placeholder="Enter 10-digit phone number"
                  value={otpPhone}
                  onChange={(e) => setOtpPhone(e.target.value)}
                  disabled={loading}
                />
              </div>
              
              <div className="mb-3">
                <button
                  className="btn btn-primary"
                  onClick={sendOTP}
                  disabled={loading || !otpPhone}
                >
                  {loading ? 'Sending...' : 'Send OTP'}
                </button>
              </div>
              
              {otpSent && (
                <div>
                  <div className="mb-3">
                    <label className="form-label">Enter OTP:</label>
                    <input
                      type="text"
                      className="form-control"
                      placeholder="Enter 6-digit OTP"
                      value={otpCode}
                      onChange={(e) => setOtpCode(e.target.value)}
                      disabled={loading}
                      maxLength={6}
                    />
                  </div>
                  
                  <button
                    className="btn btn-success"
                    onClick={verifyOTP}
                    disabled={loading || !otpCode}
                  >
                    {loading ? 'Verifying...' : 'Verify OTP'}
                  </button>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>

      <div className="row">
        {/* File Upload Section */}
        <div className="col-lg-6 mb-4">
          <div className="card">
            <div className="card-header">
              <h5>☁️ File Upload (Cloudinary)</h5>
            </div>
            <div className="card-body">
              <FileUpload
                onUploadSuccess={handleFileUpload}
              />
              
              {uploadedFiles.length > 0 && (
                <div className="mt-3">
                  <h6>Uploaded Files:</h6>
                  <div className="list-group">
                    {uploadedFiles.map((file, index) => (
                      <div key={index} className="list-group-item">
                        <div className="d-flex w-100 justify-content-between">
                          <h6 className="mb-1">{file.filename}</h6>
                          <small>{file.document_type}</small>
                        </div>
                        <p className="mb-1">
                          <a href={file.url} target="_blank" rel="noopener noreferrer">
                            View File
                          </a>
                        </p>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>

        {/* Video Call Section */}
        <div className="col-lg-6 mb-4">
          <div className="card">
            <div className="card-header">
              <h5>🎥 Video Consultation</h5>
            </div>
            <div className="card-body">
              <p>Test video calling integration (using Jitsi Meet).</p>
              
              <button
                className="btn btn-success btn-lg"
                onClick={startVideoCall}
              >
                <i className="fas fa-video me-2"></i>
                Start Video Call
              </button>
              
              <div className="mt-3">
                <small className="text-muted">
                  This will open a full-screen video call interface.
                  Make sure you have camera and microphone permissions enabled.
                </small>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default APITestPage;
