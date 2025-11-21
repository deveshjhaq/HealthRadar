import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Badge } from '@/components/ui/badge';
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { API } from '@/App';
import { toast } from 'sonner';
import { Upload, FileText, CheckCircle, XCircle, Clock, AlertCircle } from 'lucide-react';

const KYCUpload = ({ providerId, serviceType, status, rejectionReason }) => {
  const [documents, setDocuments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [showUploadDialog, setShowUploadDialog] = useState(false);
  const [uploading, setUploading] = useState(false);
  
  const [uploadData, setUploadData] = useState({
    doc_type: '',
    file: null,
    file_url: ''
  });

  // Document types based on service type
  const getDocumentTypes = () => {
    const common = [
      { value: 'govt_id', label: 'Government ID (Aadhaar/Passport/DL)' },
      { value: 'professional_photo', label: 'Professional Photo' }
    ];

    if (serviceType === 'doctor' || serviceType === 'dentist') {
      return [
        ...common,
        { value: 'medical_degree', label: 'Medical Degree Certificate' },
        { value: 'medical_license', label: 'Medical Registration Certificate' },
        { value: 'clinic_affiliation', label: 'Clinic/Hospital Affiliation Proof' }
      ];
    } else if (serviceType === 'lab') {
      return [
        ...common,
        { value: 'lab_registration', label: 'Lab Registration Certificate' },
        { value: 'nabl_certificate', label: 'NABL Certificate (if applicable)' },
        { value: 'gst_certificate', label: 'GST Certificate' },
        { value: 'lab_photo', label: 'Lab Exterior/Interior Photo' }
      ];
    } else if (serviceType === 'hospital') {
      return [
        ...common,
        { value: 'hospital_registration', label: 'Hospital Registration Certificate' },
        { value: 'trade_license', label: 'Trade License' },
        { value: 'fire_safety', label: 'Fire & Safety Certificate' },
        { value: 'gst_certificate', label: 'GST Certificate' },
        { value: 'hospital_photo', label: 'Hospital Photos' }
      ];
    } else if (serviceType === 'ultrasound') {
      return [
        ...common,
        { value: 'medical_degree', label: 'Medical Degree' },
        { value: 'radiology_license', label: 'Radiology License' },
        { value: 'clinic_registration', label: 'Clinic Registration' }
      ];
    } else {
      return [
        ...common,
        { value: 'business_registration', label: 'Business Registration' },
        { value: 'service_license', label: 'Service License' }
      ];
    }
  };

  useEffect(() => {
    if (providerId) {
      fetchDocuments();
    }
  }, [providerId]);

  const fetchDocuments = async () => {
    try {
      setLoading(true);
      const response = await axios.get(`${API}/providers/${providerId}/documents`);
      setDocuments(response.data);
    } catch (error) {
      console.error('Failed to fetch documents:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleFileChange = async (e) => {
    const file = e.target.files[0];
    if (!file) return;

    // Validate file size (max 5MB)
    if (file.size > 5 * 1024 * 1024) {
      toast.error('File size should be less than 5MB');
      return;
    }

    setUploading(true);
    try {
      // Upload to Cloudinary
      const formData = new FormData();
      formData.append('file', file);

      const uploadResponse = await axios.post(`${API}/upload/document`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });

      setUploadData({
        ...uploadData,
        file: file,
        file_url: uploadResponse.data.url
      });
      toast.success('File uploaded successfully!');
    } catch (error) {
      toast.error('Failed to upload file');
      console.error('Upload error:', error);
    } finally {
      setUploading(false);
    }
  };

  const handleSubmitDocument = async () => {
    if (!uploadData.doc_type || !uploadData.file_url) {
      toast.error('Please select document type and upload file');
      return;
    }

    try {
      await axios.post(`${API}/providers/${providerId}/documents`, {
        provider_id: providerId,
        doc_type: uploadData.doc_type,
        file_url: uploadData.file_url
      });

      toast.success('Document submitted successfully!');
      setShowUploadDialog(false);
      setUploadData({ doc_type: '', file: null, file_url: '' });
      fetchDocuments();
    } catch (error) {
      toast.error(error.response?.data?.detail || 'Failed to submit document');
    }
  };

  const getStatusIcon = (docStatus) => {
    switch (docStatus) {
      case 'verified':
        return <CheckCircle className="w-5 h-5 text-green-600" />;
      case 'rejected':
        return <XCircle className="w-5 h-5 text-red-600" />;
      default:
        return <Clock className="w-5 h-5 text-yellow-600" />;
    }
  };

  const getStatusBadge = (docStatus) => {
    switch (docStatus) {
      case 'verified':
        return <Badge variant="success">Verified</Badge>;
      case 'rejected':
        return <Badge variant="destructive">Rejected</Badge>;
      default:
        return <Badge variant="secondary">Pending</Badge>;
    }
  };

  const getProviderStatusBadge = () => {
    switch (status) {
      case 'approved':
        return (
          <div className="flex items-center space-x-2 text-green-600">
            <CheckCircle className="w-5 h-5" />
            <span className="font-semibold">Verified & Approved</span>
          </div>
        );
      case 'rejected':
        return (
          <div className="flex items-center space-x-2 text-red-600">
            <XCircle className="w-5 h-5" />
            <span className="font-semibold">Rejected</span>
          </div>
        );
      default:
        return (
          <div className="flex items-center space-x-2 text-yellow-600">
            <Clock className="w-5 h-5" />
            <span className="font-semibold">Pending Verification</span>
          </div>
        );
    }
  };

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <div>
            <CardTitle className="flex items-center">
              <FileText className="w-5 h-5 mr-2 text-blue-600" />
              KYC Documents & Verification
            </CardTitle>
            <CardDescription>Upload required documents for account verification</CardDescription>
          </div>
          <div>{getProviderStatusBadge()}</div>
        </div>
      </CardHeader>
      <CardContent>
        {status === 'rejected' && rejectionReason && (
          <div className="mb-6 p-4 bg-red-50 border border-red-200 rounded-lg">
            <div className="flex items-start space-x-2">
              <AlertCircle className="w-5 h-5 text-red-600 mt-0.5" />
              <div>
                <p className="font-semibold text-red-900">Rejection Reason:</p>
                <p className="text-sm text-red-700">{rejectionReason}</p>
                <p className="text-xs text-red-600 mt-2">Please re-upload correct documents.</p>
              </div>
            </div>
          </div>
        )}

        {status === 'pending' && (
          <div className="mb-6 p-4 bg-yellow-50 border border-yellow-200 rounded-lg">
            <div className="flex items-start space-x-2">
              <Clock className="w-5 h-5 text-yellow-600 mt-0.5" />
              <div>
                <p className="font-semibold text-yellow-900">Verification in Progress</p>
                <p className="text-sm text-yellow-700">
                  Your documents are being reviewed by our admin team. This usually takes 24-48 hours.
                </p>
                <p className="text-xs text-yellow-600 mt-1">
                  You can continue uploading additional documents if needed.
                </p>
              </div>
            </div>
          </div>
        )}

        {status === 'approved' && (
          <div className="mb-6 p-4 bg-green-50 border border-green-200 rounded-lg">
            <div className="flex items-start space-x-2">
              <CheckCircle className="w-5 h-5 text-green-600 mt-0.5" />
              <div>
                <p className="font-semibold text-green-900">Account Verified! 🎉</p>
                <p className="text-sm text-green-700">
                  Your account has been approved. You can now accept appointments and provide services to patients.
                </p>
              </div>
            </div>
          </div>
        )}

        <div className="flex items-center justify-between mb-4">
          <h3 className="font-semibold text-lg">Uploaded Documents</h3>
          {status !== 'approved' && (
            <Dialog open={showUploadDialog} onOpenChange={setShowUploadDialog}>
              <DialogTrigger asChild>
                <Button>
                  <Upload className="w-4 h-4 mr-2" />
                  Upload Document
                </Button>
              </DialogTrigger>
              <DialogContent>
                <DialogHeader>
                  <DialogTitle>Upload KYC Document</DialogTitle>
                  <DialogDescription>
                    Upload required documents for verification
                  </DialogDescription>
                </DialogHeader>
                <div className="space-y-4">
                  <div>
                    <Label>Document Type</Label>
                    <Select
                      value={uploadData.doc_type}
                      onValueChange={(val) => setUploadData({ ...uploadData, doc_type: val })}
                    >
                      <SelectTrigger>
                        <SelectValue placeholder="Select document type" />
                      </SelectTrigger>
                      <SelectContent>
                        {getDocumentTypes().map((docType) => (
                          <SelectItem key={docType.value} value={docType.value}>
                            {docType.label}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                  </div>
                  <div>
                    <Label>Upload File (Max 5MB)</Label>
                    <Input
                      type="file"
                      accept="image/*,.pdf"
                      onChange={handleFileChange}
                      disabled={uploading}
                    />
                    {uploading && <p className="text-sm text-gray-500 mt-1">Uploading...</p>}
                    {uploadData.file && (
                      <p className="text-sm text-green-600 mt-1">✓ {uploadData.file.name}</p>
                    )}
                  </div>
                  <Button
                    onClick={handleSubmitDocument}
                    disabled={!uploadData.doc_type || !uploadData.file_url || uploading}
                    className="w-full"
                  >
                    Submit Document
                  </Button>
                </div>
              </DialogContent>
            </Dialog>
          )}
        </div>

        {loading ? (
          <div className="text-center py-8">
            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto"></div>
          </div>
        ) : documents.length === 0 ? (
          <div className="text-center py-8">
            <FileText className="w-12 h-12 text-gray-400 mx-auto mb-4" />
            <p className="text-gray-600 mb-4">No documents uploaded yet</p>
            <Button onClick={() => setShowUploadDialog(true)}>
              <Upload className="w-4 h-4 mr-2" />
              Upload Your First Document
            </Button>
          </div>
        ) : (
          <div className="space-y-3">
            {documents.map((doc) => (
              <Card key={doc.id} className="border-l-4 border-l-blue-500">
                <CardContent className="p-4">
                  <div className="flex items-start justify-between">
                    <div className="flex items-start space-x-3 flex-1">
                      {getStatusIcon(doc.status)}
                      <div className="flex-1">
                        <div className="flex items-center space-x-2 mb-1">
                          <h4 className="font-semibold capitalize">
                            {doc.doc_type.replace(/_/g, ' ')}
                          </h4>
                          {getStatusBadge(doc.status)}
                        </div>
                        <a
                          href={doc.file_url}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="text-sm text-blue-600 hover:underline"
                        >
                          View Document
                        </a>
                        <p className="text-xs text-gray-500 mt-1">
                          Uploaded: {new Date(doc.created_at).toLocaleString()}
                        </p>
                        {doc.remarks && (
                          <p className="text-xs text-gray-600 mt-1">
                            <strong>Remarks:</strong> {doc.remarks}
                          </p>
                        )}
                      </div>
                    </div>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        )}

        {status !== 'approved' && documents.length > 0 && (
          <div className="mt-4 p-3 bg-blue-50 border border-blue-200 rounded text-sm text-blue-800">
            <strong>Note:</strong> Please ensure all required documents are uploaded for faster verification.
            Minimum {serviceType === 'doctor' || serviceType === 'dentist' ? '3' : serviceType === 'hospital' ? '4' : '2'} documents required.
          </div>
        )}
      </CardContent>
    </Card>
  );
};

export default KYCUpload;
