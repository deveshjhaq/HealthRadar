import React, { useState } from 'react';
import axios from 'axios';

const AppwriteStorage = ({ bucketId = 'default', onUploadSuccess, onError }) => {
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [uploadedFile, setUploadedFile] = useState(null);
  const [files, setFiles] = useState([]);
  const [loading, setLoading] = useState(false);

  const handleFileChange = (e) => {
    const selectedFile = e.target.files[0];
    if (selectedFile) {
      // Validate file size (10MB max)
      if (selectedFile.size > 10 * 1024 * 1024) {
        if (onError) onError('File size must be less than 10MB');
        return;
      }
      setFile(selectedFile);
    }
  };

  const handleUpload = async () => {
    if (!file) {
      if (onError) onError('Please select a file');
      return;
    }

    setUploading(true);
    
    try {
      const formData = new FormData();
      formData.append('file', file);

      const response = await axios.post(
        `/api/appwrite/storage/${bucketId}/files`,
        formData,
        {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        }
      );

      if (response.data.success) {
        setUploadedFile(response.data);
        setFile(null);
        if (onUploadSuccess) onUploadSuccess(response.data);
        
        // Refresh file list
        loadFiles();
      }
    } catch (error) {
      console.error('Upload error:', error);
      if (onError) onError(error.response?.data?.detail || 'Upload failed');
    } finally {
      setUploading(false);
    }
  };

  const loadFiles = async () => {
    setLoading(true);
    try {
      const response = await axios.get(`/api/appwrite/storage/${bucketId}/files`);
      
      if (response.data.success) {
        setFiles(response.data.files);
      }
    } catch (error) {
      console.error('Load files error:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (fileId) => {
    if (!window.confirm('Are you sure you want to delete this file?')) return;

    try {
      const response = await axios.delete(`/api/appwrite/storage/${bucketId}/files/${fileId}`);
      
      if (response.data.success) {
        // Refresh file list
        loadFiles();
      }
    } catch (error) {
      console.error('Delete error:', error);
      if (onError) onError('Failed to delete file');
    }
  };

  React.useEffect(() => {
    loadFiles();
  }, [bucketId]);

  return (
    <div className="appwrite-storage-component">
      <div className="card">
        <div className="card-header">
          <h5>📦 Appwrite Storage</h5>
        </div>
        <div className="card-body">
          {/* Upload Section */}
          <div className="mb-4">
            <h6>Upload File</h6>
            <div className="mb-3">
              <input
                type="file"
                className="form-control"
                onChange={handleFileChange}
                disabled={uploading}
              />
              {file && (
                <small className="text-muted d-block mt-2">
                  Selected: {file.name} ({(file.size / 1024).toFixed(2)} KB)
                </small>
              )}
            </div>
            
            <button
              className="btn btn-primary"
              onClick={handleUpload}
              disabled={!file || uploading}
            >
              {uploading ? (
                <>
                  <span className="spinner-border spinner-border-sm me-2"></span>
                  Uploading...
                </>
              ) : (
                <>
                  <i className="fas fa-cloud-upload-alt me-2"></i>
                  Upload to Appwrite
                </>
              )}
            </button>
          </div>

          {/* Success Message */}
          {uploadedFile && (
            <div className="alert alert-success alert-dismissible fade show">
              <strong>Success!</strong> File uploaded: {uploadedFile.name}
              <button
                type="button"
                className="btn-close"
                onClick={() => setUploadedFile(null)}
              ></button>
            </div>
          )}

          {/* Files List */}
          <div>
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h6>Uploaded Files</h6>
              <button
                className="btn btn-sm btn-outline-primary"
                onClick={loadFiles}
                disabled={loading}
              >
                {loading ? 'Loading...' : 'Refresh'}
              </button>
            </div>

            {loading ? (
              <div className="text-center py-3">
                <div className="spinner-border text-primary"></div>
              </div>
            ) : files.length === 0 ? (
              <p className="text-muted text-center py-3">No files uploaded yet</p>
            ) : (
              <div className="list-group">
                {files.map((file) => (
                  <div key={file.file_id} className="list-group-item">
                    <div className="d-flex w-100 justify-content-between align-items-center">
                      <div>
                        <h6 className="mb-1">{file.name}</h6>
                        <small className="text-muted">
                          Size: {(file.size / 1024).toFixed(2)} KB
                        </small>
                      </div>
                      <div>
                        <a
                          href={file.url}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="btn btn-sm btn-outline-primary me-2"
                        >
                          <i className="fas fa-eye"></i> View
                        </a>
                        <button
                          className="btn btn-sm btn-outline-danger"
                          onClick={() => handleDelete(file.file_id)}
                        >
                          <i className="fas fa-trash"></i> Delete
                        </button>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default AppwriteStorage;
