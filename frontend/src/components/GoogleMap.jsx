import React, { useEffect, useRef, useState } from 'react';

const GoogleMap = ({ 
  center, 
  markers = [], 
  onLocationSelect, 
  zoom = 12,
  height = '400px',
  width = '100%'
}) => {
  const mapRef = useRef(null);
  const mapInstanceRef = useRef(null);
  const markersRef = useRef([]);
  const [isLoaded, setIsLoaded] = useState(false);

  useEffect(() => {
    // Check if Google Maps is loaded
    if (window.google && window.google.maps) {
      setIsLoaded(true);
    } else {
      // Wait for Google Maps to load
      const checkGoogleMaps = setInterval(() => {
        if (window.google && window.google.maps) {
          setIsLoaded(true);
          clearInterval(checkGoogleMaps);
        }
      }, 100);

      return () => clearInterval(checkGoogleMaps);
    }
  }, []);

  useEffect(() => {
    if (!isLoaded || !mapRef.current) return;

    // Initialize map
    const mapCenter = center || { lat: 28.6139, lng: 77.2090 }; // Default: Delhi
    
    mapInstanceRef.current = new window.google.maps.Map(mapRef.current, {
      center: mapCenter,
      zoom: zoom,
      mapTypeControl: true,
      streetViewControl: true,
      fullscreenControl: true,
    });

    // Add click listener for location selection
    if (onLocationSelect) {
      mapInstanceRef.current.addListener('click', (e) => {
        const location = {
          lat: e.latLng.lat(),
          lng: e.latLng.lng(),
        };
        onLocationSelect(location);
      });
    }

  }, [isLoaded, center, zoom, onLocationSelect]);

  useEffect(() => {
    if (!isLoaded || !mapInstanceRef.current) return;

    // Clear existing markers
    markersRef.current.forEach(marker => marker.setMap(null));
    markersRef.current = [];
    
    // Add new markers
    markers.forEach((marker, index) => {
      const mapMarker = new window.google.maps.Marker({
        position: { lat: marker.lat, lng: marker.lng },
        map: mapInstanceRef.current,
        title: marker.title || `Marker ${index + 1}`,
        icon: marker.icon || undefined,
      });

      markersRef.current.push(mapMarker);

      // Add info window if content provided
      if (marker.content) {
        const infoWindow = new window.google.maps.InfoWindow({
          content: marker.content,
        });

        mapMarker.addListener('click', () => {
          infoWindow.open(mapInstanceRef.current, mapMarker);
        });
      }

      // Add click handler if provided
      if (marker.onClick) {
        mapMarker.addListener('click', () => {
          marker.onClick(marker);
        });
      }
    });
  }, [isLoaded, markers]);

  if (!isLoaded) {
    return (
      <div 
        style={{ 
          width, 
          height, 
          display: 'flex', 
          alignItems: 'center', 
          justifyContent: 'center',
          backgroundColor: '#f0f0f0',
          border: '1px solid #ddd',
          borderRadius: '8px'
        }}
      >
        <div className="text-center">
          <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Loading...</span>
          </div>
          <p className="mt-2 text-muted">Loading Google Maps...</p>
        </div>
      </div>
    );
  }

  return (
    <div 
      ref={mapRef} 
      style={{ 
        width, 
        height,
        borderRadius: '8px',
        border: '1px solid #ddd'
      }} 
    />
  );
};

export default GoogleMap;
