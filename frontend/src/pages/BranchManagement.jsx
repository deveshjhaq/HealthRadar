import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Badge } from '@/components/ui/badge';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog';
import { API } from '@/App';
import { toast } from 'sonner';
import { MapPin, Phone, Mail, Plus, Trash2, Building } from 'lucide-react';

const BranchManagement = ({ providerId }) => {
  const [branches, setBranches] = useState([]);
  const [showDialog, setShowDialog] = useState(false);
  const [loading, setLoading] = useState(true);

  const [branchData, setBranchData] = useState({
    name: '',
    location: '',
    address: '',
    phone: '',
    email: '',
    is_main: false
  });

  useEffect(() => {
    if (providerId) {
      fetchBranches();
    }
  }, [providerId]);

  const fetchBranches = async () => {
    try {
      const response = await axios.get(`${API}/branches/provider/${providerId}`);
      setBranches(response.data);
    } catch (error) {
      console.error('Failed to fetch branches:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleAddBranch = async () => {
    try {
      await axios.post(`${API}/branches`, {
        ...branchData,
        provider_id: providerId
      });
      setShowDialog(false);
      toast.success('Branch added successfully!');
      setBranchData({
        name: '',
        location: '',
        address: '',
        phone: '',
        email: '',
        is_main: false
      });
      fetchBranches();
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to add branch');
    }
  };

  const handleDeleteBranch = async (branchId) => {
    try {
      await axios.delete(`${API}/branches/${branchId}`);
      toast.success('Branch deleted successfully');
      fetchBranches();
    } catch (error) {
      toast.error('Failed to delete branch');
    }
  };

  return (
    <Card data-testid="branch-management-card">
      <CardHeader>
        <div className="flex items-center justify-between">
          <div>
            <CardTitle>Branch Management</CardTitle>
            <CardDescription>Manage your multiple locations (Case 3)</CardDescription>
          </div>
          <Dialog open={showDialog} onOpenChange={setShowDialog}>
            <DialogTrigger asChild>
              <Button data-testid="add-branch-btn">
                <Plus className="w-4 h-4 mr-2" />
                Add Branch
              </Button>
            </DialogTrigger>
            <DialogContent data-testid="add-branch-dialog">
              <DialogHeader>
                <DialogTitle>Add New Branch</DialogTitle>
                <DialogDescription>Add a new location for your practice</DialogDescription>
              </DialogHeader>
              <div className="space-y-4">
                <div>
                  <Label>Branch Name</Label>
                  <Input
                    placeholder="e.g., Downtown Branch"
                    value={branchData.name}
                    onChange={(e) => setBranchData({...branchData, name: e.target.value})}
                    data-testid="branch-name-input"
                  />
                </div>
                <div>
                  <Label>Location</Label>
                  <Input
                    placeholder="City/Area"
                    value={branchData.location}
                    onChange={(e) => setBranchData({...branchData, location: e.target.value})}
                    data-testid="branch-location-input"
                  />
                </div>
                <div>
                  <Label>Address</Label>
                  <Input
                    placeholder="Full address"
                    value={branchData.address}
                    onChange={(e) => setBranchData({...branchData, address: e.target.value})}
                    data-testid="branch-address-input"
                  />
                </div>
                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <Label>Phone</Label>
                    <Input
                      type="tel"
                      placeholder="+91 98765 43210"
                      value={branchData.phone}
                      onChange={(e) => setBranchData({...branchData, phone: e.target.value})}
                      data-testid="branch-phone-input"
                    />
                  </div>
                  <div>
                    <Label>Email (Optional)</Label>
                    <Input
                      type="email"
                      placeholder="branch@example.com"
                      value={branchData.email}
                      onChange={(e) => setBranchData({...branchData, email: e.target.value})}
                      data-testid="branch-email-input"
                    />
                  </div>
                </div>
                <Button onClick={handleAddBranch} className="w-full" data-testid="save-branch-btn">
                  Save Branch
                </Button>
              </div>
            </DialogContent>
          </Dialog>
        </div>
      </CardHeader>
      <CardContent>
        {loading ? (
          <div className="text-center py-8">
            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto"></div>
          </div>
        ) : branches.length === 0 ? (
          <div className="text-center py-8" data-testid="no-branches">
            <Building className="w-12 h-12 text-gray-400 mx-auto mb-4" />
            <p className="text-gray-600 mb-4">No branches added yet</p>
            <Button onClick={() => setShowDialog(true)} data-testid="add-first-branch-btn">
              Add Your First Branch
            </Button>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {branches.map((branch) => (
              <Card key={branch.id} className="card-hover" data-testid={`branch-${branch.id}`}>
                <CardContent className="p-4">
                  <div className="flex items-start justify-between mb-3">
                    <div>
                      <h3 className="font-semibold text-gray-900 flex items-center space-x-2">
                        <span>{branch.name}</span>
                        {branch.is_main && <Badge variant="secondary">Main</Badge>}
                      </h3>
                    </div>
                    <Button
                      size="sm"
                      variant="ghost"
                      onClick={() => handleDeleteBranch(branch.id)}
                      data-testid={`delete-branch-${branch.id}`}
                    >
                      <Trash2 className="w-4 h-4 text-red-600" />
                    </Button>
                  </div>
                  <div className="space-y-2 text-sm">
                    <div className="flex items-center space-x-2 text-gray-600">
                      <MapPin className="w-4 h-4" />
                      <span>{branch.location}</span>
                    </div>
                    <p className="text-gray-600 text-xs">{branch.address}</p>
                    <div className="flex items-center space-x-2 text-gray-600">
                      <Phone className="w-4 h-4" />
                      <span>{branch.phone}</span>
                    </div>
                    {branch.email && (
                      <div className="flex items-center space-x-2 text-gray-600">
                        <Mail className="w-4 h-4" />
                        <span>{branch.email}</span>
                      </div>
                    )}
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        )}
      </CardContent>
    </Card>
  );
};

export default BranchManagement;