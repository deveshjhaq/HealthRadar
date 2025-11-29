import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { ChevronLeft, ChevronRight } from 'lucide-react';
import { Card } from "./ui/card";

const BannerSlider = () => {
  const [banners, setBanners] = useState([]);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchBanners();
  }, []);

  useEffect(() => {
    if (banners.length === 0) return;

    // Auto-scroll every 5 seconds
    const interval = setInterval(() => {
      setCurrentIndex((prev) => (prev + 1) % banners.length);
    }, 5000);

    return () => clearInterval(interval);
  }, [banners.length]);

  const fetchBanners = async () => {
    try {
      const response = await axios.get(`${process.env.REACT_APP_API_URL}/banners/active`);
      setBanners(response.data.banners || []);
    } catch (error) {
      console.error('Error fetching banners:', error);
    } finally {
      setLoading(false);
    }
  };

  const handlePrevious = () => {
    setCurrentIndex((prev) => (prev - 1 + banners.length) % banners.length);
  };

  const handleNext = () => {
    setCurrentIndex((prev) => (prev + 1) % banners.length);
  };

  const handleBannerClick = (banner) => {
    if (banner.redirect_type && banner.redirect_id) {
      // Handle different redirect types
      switch (banner.redirect_type) {
        case 'doctor':
          window.location.href = `/provider/${banner.redirect_id}`;
          break;
        case 'lab':
          window.location.href = `/provider/${banner.redirect_id}`;
          break;
        case 'medicine':
          window.location.href = `/medicines`;
          break;
        case 'article':
          window.location.href = `/articles/${banner.redirect_id}`;
          break;
        case 'external':
          window.open(banner.redirect_id, '_blank');
          break;
        default:
          break;
      }
    }
  };

  if (loading) {
    return (
      <div className="w-full h-64 bg-gray-200 rounded-xl animate-pulse"></div>
    );
  }

  if (banners.length === 0) {
    return null;
  }

  return (
    <div className="relative w-full">
      <Card className="overflow-hidden">
        <div className="relative h-64 md:h-80 lg:h-96">
          {/* Banner Image */}
          <div
            className="w-full h-full bg-cover bg-center transition-all duration-500 cursor-pointer"
            style={{
              backgroundImage: `url(${banners[currentIndex]?.image_url || '/placeholder-banner.jpg'})`,
            }}
            onClick={() => handleBannerClick(banners[currentIndex])}
          >
            {/* Overlay with text */}
            <div className="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent flex items-end p-6 md:p-8">
              <div>
                <h2 className="text-white text-2xl md:text-4xl font-bold mb-2">
                  {banners[currentIndex]?.title}
                </h2>
                {banners[currentIndex]?.description && (
                  <p className="text-white/90 text-sm md:text-base max-w-2xl">
                    {banners[currentIndex].description}
                  </p>
                )}
              </div>
            </div>
          </div>

          {/* Previous Button */}
          {banners.length > 1 && (
            <button
              onClick={handlePrevious}
              className="absolute left-4 top-1/2 -translate-y-1/2 bg-white/80 hover:bg-white rounded-full p-2 shadow-lg transition"
            >
              <ChevronLeft className="h-6 w-6 text-gray-800" />
            </button>
          )}

          {/* Next Button */}
          {banners.length > 1 && (
            <button
              onClick={handleNext}
              className="absolute right-4 top-1/2 -translate-y-1/2 bg-white/80 hover:bg-white rounded-full p-2 shadow-lg transition"
            >
              <ChevronRight className="h-6 w-6 text-gray-800" />
            </button>
          )}

          {/* Dots Indicator */}
          {banners.length > 1 && (
            <div className="absolute bottom-4 left-1/2 -translate-x-1/2 flex space-x-2">
              {banners.map((_, index) => (
                <button
                  key={index}
                  onClick={() => setCurrentIndex(index)}
                  className={`w-2 h-2 rounded-full transition-all ${
                    index === currentIndex
                      ? 'bg-white w-8'
                      : 'bg-white/50 hover:bg-white/75'
                  }`}
                />
              ))}
            </div>
          )}
        </div>
      </Card>
    </div>
  );
};

export default BannerSlider;
