# Map Integration Guide

## API Keys Added ✅

### Google Maps API
```
Key: AIzaSyB04_I8Ods-rQBXR-gx0HdLTq5xVGCp4WY
```

### Geoapify API
```
Key: 0c7aa991b61a40bc880ba781add1e681
```

Both keys have been added to:
- `backend/.env`
- `frontend/.env`

---

## Google Maps Integration (Primary)

### 1. Add Script to HTML

Add this to `frontend/public/index.html` before closing `</head>` tag:

```html
<script 
  src="https://maps.googleapis.com/maps/api/js?key=AIzaSyB04_I8Ods-rQBXR-gx0HdLTq5xVGCp4WY&libraries=places"
  async
  defer
></script>
```

### 2. Create Map Component

Create `frontend/src/components/GoogleMap.jsx`:

```jsx
import React, { useEffect, useRef } from 'react';

const GoogleMap = ({ center, markers, onLocationSelect }) => {
  const mapRef = useRef(null);
  const mapInstanceRef = useRef(null);

  useEffect(() => {
    if (!window.google || !mapRef.current) return;

    // Initialize map
    mapInstanceRef.current = new window.google.maps.Map(mapRef.current, {
      center: center || { lat: 28.6139, lng: 77.2090 }, // Default: Delhi
      zoom: 12,
    });

    // Add markers
    if (markers && markers.length > 0) {
      markers.forEach(marker => {
        new window.google.maps.Marker({
          position: { lat: marker.lat, lng: marker.lng },
          map: mapInstanceRef.current,
          title: marker.title,
        });
      });
    }

    // Add click listener
    if (onLocationSelect) {
      mapInstanceRef.current.addListener('click', (e) => {
        onLocationSelect({
          lat: e.latLng.lat(),
          lng: e.latLng.lng(),
        });
      });
    }
  }, [center, markers, onLocationSelect]);

  return <div ref={mapRef} style={{ width: '100%', height: '400px' }} />;
};

export default GoogleMap;
```

### 3. Create Location Search Component

Create `frontend/src/components/LocationSearch.jsx`:

```jsx
import React, { useEffect, useRef, useState } from 'react';

const LocationSearch = ({ onLocationSelect }) => {
  const inputRef = useRef(null);
  const [address, setAddress] = useState('');

  useEffect(() => {
    if (!window.google || !inputRef.current) return;

    const autocomplete = new window.google.maps.places.Autocomplete(inputRef.current, {
      componentRestrictions: { country: 'in' }, // Restrict to India
      fields: ['address_components', 'geometry', 'name'],
    });

    autocomplete.addListener('place_changed', () => {
      const place = autocomplete.getPlace();
      
      if (place.geometry) {
        const location = {
          lat: place.geometry.location.lat(),
          lng: place.geometry.location.lng(),
          address: place.name,
          formatted_address: place.formatted_address,
        };
        
        setAddress(place.name);
        onLocationSelect && onLocationSelect(location);
      }
    });
  }, [onLocationSelect]);

  return (
    <input
      ref={inputRef}
      type="text"
      placeholder="Search location..."
      value={address}
      onChange={(e) => setAddress(e.target.value)}
      className="w-full px-4 py-2 border rounded-lg"
    />
  );
};

export default LocationSearch;
```

### 4. Usage Example

```jsx
import GoogleMap from './components/GoogleMap';
import LocationSearch from './components/LocationSearch';

function ProviderLocationPage() {
  const [selectedLocation, setSelectedLocation] = useState(null);
  const [providers, setProviders] = useState([]);

  const handleLocationSelect = (location) => {
    setSelectedLocation(location);
    // Fetch nearby providers
    fetchNearbyProviders(location.lat, location.lng);
  };

  const markers = providers.map(provider => ({
    lat: provider.latitude,
    lng: provider.longitude,
    title: provider.name,
  }));

  return (
    <div>
      <LocationSearch onLocationSelect={handleLocationSelect} />
      <GoogleMap 
        center={selectedLocation} 
        markers={markers}
        onLocationSelect={handleLocationSelect}
      />
    </div>
  );
}
```

---

## Geoapify Integration (Alternative/Backup)

### 1. Install Geoapify SDK

```bash
cd frontend
npm install @geoapify/geocoder-autocomplete
```

### 2. Create Geoapify Map Component

Create `frontend/src/components/GeoapifyMap.jsx`:

```jsx
import React, { useEffect, useRef } from 'react';

const GeoapifyMap = ({ center, markers }) => {
  const mapRef = useRef(null);

  useEffect(() => {
    if (!mapRef.current) return;

    // Initialize Leaflet map with Geoapify tiles
    const map = L.map(mapRef.current).setView(
      [center?.lat || 28.6139, center?.lng || 77.2090],
      12
    );

    L.tileLayer(
      `https://maps.geoapify.com/v1/tile/osm-bright/{z}/{x}/{y}.png?apiKey=${process.env.REACT_APP_GEOAPIFY_API_KEY}`,
      {
        attribution: '© Geoapify',
      }
    ).addTo(map);

    // Add markers
    if (markers && markers.length > 0) {
      markers.forEach(marker => {
        L.marker([marker.lat, marker.lng])
          .addTo(map)
          .bindPopup(marker.title);
      });
    }

    return () => map.remove();
  }, [center, markers]);

  return <div ref={mapRef} style={{ width: '100%', height: '400px' }} />;
};

export default GeoapifyMap;
```

### 3. Geoapify Geocoding (Address to Coordinates)

```javascript
const geocodeAddress = async (address) => {
  const response = await fetch(
    `https://api.geoapify.com/v1/geocode/search?text=${encodeURIComponent(address)}&apiKey=${process.env.REACT_APP_GEOAPIFY_API_KEY}`
  );
  const data = await response.json();
  
  if (data.features && data.features.length > 0) {
    const { lat, lon } = data.features[0].properties;
    return { lat, lng: lon };
  }
  return null;
};
```

---

## Backend Integration

### 1. Calculate Distance Between Locations

Add to `backend/server.py`:

```python
from math import radians, sin, cos, sqrt, atan2

def calculate_distance(lat1, lon1, lat2, lon2):
    """Calculate distance between two coordinates in kilometers"""
    R = 6371  # Earth's radius in km
    
    lat1, lon1, lat2, lon2 = map(radians, [lat1, lon1, lat2, lon2])
    
    dlat = lat2 - lat1
    dlon = lon2 - lon1
    
    a = sin(dlat/2)**2 + cos(lat1) * cos(lat2) * sin(dlon/2)**2
    c = 2 * atan2(sqrt(a), sqrt(1-a))
    
    return R * c

@api_router.get("/providers/nearby")
async def get_nearby_providers(
    lat: float,
    lng: float,
    radius_km: float = 10,
    service_type: Optional[str] = None
):
    """Get providers within specified radius"""
    providers = await db.providers.find({"status": "approved"}).to_list(1000)
    
    nearby_providers = []
    for provider in providers:
        if 'latitude' in provider and 'longitude' in provider:
            distance = calculate_distance(
                lat, lng,
                provider['latitude'], provider['longitude']
            )
            
            if distance <= radius_km:
                provider['distance_km'] = round(distance, 2)
                nearby_providers.append(provider)
    
    # Sort by distance
    nearby_providers.sort(key=lambda x: x['distance_km'])
    
    return nearby_providers
```

### 2. Geocode Address (Backend)

```python
import os
import httpx

@api_router.post("/geocode")
async def geocode_address(address: str):
    """Convert address to coordinates using Google Maps Geocoding API"""
    api_key = os.getenv('GOOGLE_MAPS_API_KEY')
    
    async with httpx.AsyncClient() as client:
        response = await client.get(
            f"https://maps.googleapis.com/maps/api/geocode/json",
            params={
                'address': address,
                'key': api_key
            }
        )
        data = response.json()
        
        if data['status'] == 'OK' and data['results']:
            location = data['results'][0]['geometry']['location']
            return {
                'lat': location['lat'],
                'lng': location['lng'],
                'formatted_address': data['results'][0]['formatted_address']
            }
        
        raise HTTPException(status_code=404, detail="Location not found")
```

---

## Features to Implement

### 1. Provider Location Display
- Show provider locations on map
- Display distance from user
- Filter by radius

### 2. Branch Locations
- Show all branches of a provider on map
- Allow users to select nearest branch

### 3. Hospital Internal Services Map
- Display hospital location
- Show internal services within hospital

### 4. Ambulance Tracking (Future)
- Real-time ambulance location
- Route optimization
- ETA calculation

### 5. Home Healthcare Service Area
- Define service coverage area
- Check if user location is within service area

---

## Testing

### Test Google Maps Integration:
```bash
# Open browser console and check
console.log(window.google); // Should show Google Maps API object
```

### Test Geoapify:
```bash
curl "https://api.geoapify.com/v1/geocode/search?text=Delhi&apiKey=0c7aa991b61a40bc880ba781add1e681"
```

---

## Important Notes

1. **Google Maps Quota**: Free tier has limits (check Google Cloud Console)
2. **Geoapify Backup**: Use if Google Maps quota exceeds
3. **Store Coordinates**: Save lat/lng when provider registers
4. **Privacy**: Don't expose exact user location without permission
5. **Caching**: Cache geocoding results to reduce API calls

---

## Next Steps

1. Add map script to `public/index.html`
2. Create map components
3. Update provider registration to capture coordinates
4. Implement nearby provider search
5. Add distance-based filtering
6. Test on mobile devices

---

**Status**: API keys configured ✅  
**Ready for**: Frontend integration
