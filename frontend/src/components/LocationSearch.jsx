import React, { useEffect, useRef, useState } from 'react';

const LocationSearch = ({ 
  onLocationSelect, 
  placeholder = "Search location...",
  className = "form-control",
  defaultValue = ""
}) => {
  const inputRef = useRef(null);
  const autocompleteRef = useRef(null);
  const [inputValue, setInputValue] = useState(defaultValue);
  const [isLoaded, setIsLoaded] = useState(false);

  useEffect(() => {
    // Check if Google Maps is loaded
    if (window.google && window.google.maps && window.google.maps.places) {
      setIsLoaded(true);
    } else {
      // Wait for Google Maps to load
      const checkGoogleMaps = setInterval(() => {
        if (window.google && window.google.maps && window.google.maps.places) {
          setIsLoaded(true);
          clearInterval(checkGoogleMaps);
        }
      }, 100);

      return () => clearInterval(checkGoogleMaps);
    }
  }, []);

  useEffect(() => {
    if (!isLoaded || !inputRef.current) return;

    // Initialize autocomplete
    autocompleteRef.current = new window.google.maps.places.Autocomplete(
      inputRef.current,
      {
        componentRestrictions: { country: 'in' }, // Restrict to India
        fields: ['address_components', 'geometry', 'name', 'formatted_address'],
        types: ['establishment', 'geocode'], // Include both places and addresses
      }
    );

    // Add place changed listener
    autocompleteRef.current.addListener('place_changed', () => {
      const place = autocompleteRef.current.getPlace();
      
      if (place.geometry) {
        const location = {
          lat: place.geometry.location.lat(),
          lng: place.geometry.location.lng(),
          address: place.name || place.formatted_address,
          formatted_address: place.formatted_address,
          place_id: place.place_id,
          address_components: place.address_components,
        };
        
        setInputValue(place.name || place.formatted_address);
        
        if (onLocationSelect) {
          onLocationSelect(location);
        }
      } else {
        console.warn('No geometry found for the selected place');
      }
    });

    // Cleanup
    return () => {
      if (autocompleteRef.current) {
        window.google.maps.event.clearInstanceListeners(autocompleteRef.current);
      }
    };
  }, [isLoaded, onLocationSelect]);

  const handleInputChange = (e) => {
    setInputValue(e.target.value);
  };

  const handleClearLocation = () => {
    setInputValue('');
    if (onLocationSelect) {
      onLocationSelect(null);
    }
  };

  return (
    <div className="position-relative">
      <input
        ref={inputRef}
        type="text"
        className={className}
        placeholder={placeholder}
        value={inputValue}
        onChange={handleInputChange}
        disabled={!isLoaded}
      />
      
      {inputValue && (
        <button
          type="button"
          className="btn btn-sm btn-outline-secondary position-absolute"
          style={{
            right: '8px',
            top: '50%',
            transform: 'translateY(-50%)',
            border: 'none',
            background: 'transparent',
            fontSize: '18px',
            lineHeight: '1',
            padding: '2px 6px'
          }}
          onClick={handleClearLocation}
          title="Clear location"
        >
          ×
        </button>
      )}
      
      {!isLoaded && (
        <div className="position-absolute" style={{ right: '8px', top: '50%', transform: 'translateY(-50%)' }}>
          <div className="spinner-border spinner-border-sm text-muted" role="status">
            <span className="visually-hidden">Loading...</span>
          </div>
        </div>
      )}
    </div>
  );
};

export default LocationSearch;
