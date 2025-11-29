import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Building2, MapPin, Phone, Mail, Users, CheckCircle } from 'lucide-react';
import { toast } from 'sonner';
import { useTheme } from '@/contexts/ThemeContext';

const API = process.env.REACT_APP_API_URL || 'http://localhost:8000/api';

export default function HospitalsManagement() {
  const { theme } = useTheme();
  const [hospitals, setHospitals] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showEdit, setShowEdit] = useState(false);
  const [editHospital, setEditHospital] = useState(null);
  const [updating, setUpdating] = useState(false);

  useEffect(() => {
    fetchHospitals();
  }, []);

  const fetchHospitals = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.get(`${API}/admin/hospitals`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      setHospitals(response.data);
    } catch (error) {
      toast.error('Failed to fetch hospitals');
    } finally {
      setLoading(false);
    }
  };

  const handleVerify = async (hospitalId) => {
    try {
      const token = localStorage.getItem('token');
      await axios.patch(`${API}/admin/hospitals/${hospitalId}/verify`, {}, {
        headers: { Authorization: `Bearer ${token}` }
      });
      toast.success('Hospital verified successfully');
      fetchHospitals();
    } catch (error) {
      toast.error('Failed to verify hospital');
    }
  };

  const openEdit = (h) => {
    setEditHospital({
      id: h.id,
      name: h.name || '',
      location: h.location || '',
      address: h.address || '',
      phone: h.phone || '',
      email: h.email || '',
      description: h.description || '',
      facilities: Array.isArray(h.facilities) ? h.facilities.join(', ') : ''
    });
    setShowEdit(true);
  };

  const submitEdit = async () => {
    if (!editHospital) return;
    setUpdating(true);
    try {
      const token = localStorage.getItem('token');
      const payload = {
        name: editHospital.name,
        location: editHospital.location,
        address: editHospital.address,
        phone: editHospital.phone,
        email: editHospital.email,
        description: editHospital.description,
        facilities: editHospital.facilities.split(',').map(f => f.trim()).filter(f => f)
      };
      await axios.patch(`${API}/admin/hospitals/${editHospital.id}`, payload, { headers: { Authorization: `Bearer ${token}` } });
      toast.success('Hospital updated');
      setShowEdit(false);
      fetchHospitals();
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Update failed');
    } finally {
      setUpdating(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-screen">
        <div className="animate-spin rounded-full h-16 w-16 border-t-2 border-b-2 border-blue-500"></div>
      </div>
    );
  }

  return (
    <div className={`min-h-screen p-6 ${theme === 'dark' ? 'bg-gray-900 text-white' : 'bg-gray-50'}`}>
      <div className="mb-6">
        <h1 className="text-3xl font-bold mb-2">Hospitals Management</h1>
        <p className={theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}>
          Manage and verify hospital registrations
        </p>
      </div>

      {hospitals.length === 0 ? (
        <Card className={theme === 'dark' ? 'bg-gray-800 border-gray-700' : ''}>
          <CardContent className="p-12 text-center">
            <Building2 className="w-16 h-16 mx-auto mb-4 text-gray-400" />
            <h3 className="text-xl font-semibold mb-2">No Hospitals Yet</h3>
            <p className={theme === 'dark' ? 'text-gray-400' : 'text-gray-600'}>
              No hospitals have registered yet
            </p>
          </CardContent>
        </Card>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {hospitals.map((hospital) => (
            <Card key={hospital.id} className={theme === 'dark' ? 'bg-gray-800 border-gray-700' : ''}>
              <CardHeader>
                <div className="flex items-start justify-between">
                  <div className="flex items-center space-x-3">
                    <div className="p-2 bg-blue-500 rounded-lg">
                      <Building2 className="w-6 h-6 text-white" />
                    </div>
                    <div>
                      <CardTitle className="text-lg">{hospital.name}</CardTitle>
                      {hospital.verified && (
                        <Badge className="mt-1 bg-green-500">
                          <CheckCircle className="w-3 h-3 mr-1" />
                          Verified
                        </Badge>
                      )}
                    </div>
                  </div>
                </div>
              </CardHeader>
              <CardContent className="space-y-3">
                <div className="flex items-center space-x-2 text-sm">
                  <MapPin className="w-4 h-4 text-gray-400" />
                  <span>{hospital.address}, {hospital.location}</span>
                </div>
                <div className="flex items-center space-x-2 text-sm">
                  <Phone className="w-4 h-4 text-gray-400" />
                  <span>{hospital.phone}</span>
                </div>
                <div className="flex items-center space-x-2 text-sm">
                  <Mail className="w-4 h-4 text-gray-400" />
                  <span>{hospital.email}</span>
                </div>
                <div className="flex items-center space-x-2 text-sm">
                  <Users className="w-4 h-4 text-gray-400" />
                  <span>{hospital.provider_count || 0} Providers</span>
                </div>
                
                {hospital.facilities && hospital.facilities.length > 0 && (
                  <div className="mt-3">
                    <p className="text-sm font-semibold mb-2">Facilities:</p>
                    <div className="flex flex-wrap gap-2">
                      {hospital.facilities.map((facility, idx) => (
                        <Badge key={idx} variant="outline">{facility}</Badge>
                      ))}
                    </div>
                  </div>
                )}

                <div className="grid grid-cols-2 gap-2 mt-4">
                  {!hospital.verified && (
                    <Button 
                      onClick={() => handleVerify(hospital.id)}
                      className="w-full bg-green-500 hover:bg-green-600"
                    >
                      Verify
                    </Button>
                  )}
                  <Button
                    variant="secondary"
                    onClick={() => openEdit(hospital)}
                    className="w-full bg-indigo-600 hover:bg-indigo-700 text-white"
                  >
                    Edit
                  </Button>
                </div>
              </CardContent>
            </Card>
          ))}
        </div>
      )}
      {showEdit && editHospital && (
        <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50" onClick={()=>setShowEdit(false)}>
          <div className={`rounded-lg shadow-xl w-full max-w-xl p-6 ${theme==='dark'?'bg-gray-800 text-white':'bg-white'}`} onClick={(e)=>e.stopPropagation()}>
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-xl font-semibold">Edit Hospital</h3>
              <button className="text-gray-400" onClick={()=>setShowEdit(false)}>✖</button>
            </div>
            <div className="space-y-3">
              <input className="w-full border rounded px-3 py-2" placeholder="Name" value={editHospital.name} onChange={(e)=>setEditHospital({...editHospital,name:e.target.value})} />
              <input className="w-full border rounded px-3 py-2" placeholder="Location" value={editHospital.location} onChange={(e)=>setEditHospital({...editHospital,location:e.target.value})} />
              <input className="w-full border rounded px-3 py-2" placeholder="Address" value={editHospital.address} onChange={(e)=>setEditHospital({...editHospital,address:e.target.value})} />
              <input className="w-full border rounded px-3 py-2" placeholder="Phone" value={editHospital.phone} onChange={(e)=>setEditHospital({...editHospital,phone:e.target.value})} />
              <input className="w-full border rounded px-3 py-2" placeholder="Email" value={editHospital.email} onChange={(e)=>setEditHospital({...editHospital,email:e.target.value})} />
              <textarea className="w-full border rounded px-3 py-2" rows={3} placeholder="Description" value={editHospital.description} onChange={(e)=>setEditHospital({...editHospital,description:e.target.value})} />
              <input className="w-full border rounded px-3 py-2" placeholder="Facilities (comma separated)" value={editHospital.facilities} onChange={(e)=>setEditHospital({...editHospital,facilities:e.target.value})} />
              <Button disabled={updating} onClick={submitEdit} className="w-full bg-indigo-600 hover:bg-indigo-700 text-white disabled:opacity-50">{updating?'Saving...':'Save Changes'}</Button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
