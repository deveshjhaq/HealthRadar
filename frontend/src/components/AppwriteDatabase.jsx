import React, { useState, useEffect } from 'react';
import axios from 'axios';

const AppwriteDatabase = ({ collectionId, onSuccess, onError }) => {
  const [documents, setDocuments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [formData, setFormData] = useState({});
  const [editingDoc, setEditingDoc] = useState(null);

  const loadDocuments = async () => {
    setLoading(true);
    try {
      const response = await axios.get(`/api/appwrite/database/${collectionId}/documents`);
      
      if (response.data.success) {
        setDocuments(response.data.documents);
      }
    } catch (error) {
      console.error('Load documents error:', error);
      if (onError) onError('Failed to load documents');
    } finally {
      setLoading(false);
    }
  };

  const handleCreate = async () => {
    if (Object.keys(formData).length === 0) {
      if (onError) onError('Please enter some data');
      return;
    }

    try {
      const response = await axios.post(
        `/api/appwrite/database/${collectionId}/documents`,
        formData
      );

      if (response.data.success) {
        setFormData({});
        loadDocuments();
        if (onSuccess) onSuccess('Document created successfully');
      }
    } catch (error) {
      console.error('Create error:', error);
      if (onError) onError(error.response?.data?.detail || 'Failed to create document');
    }
  };

  const handleUpdate = async (documentId) => {
    try {
      const response = await axios.put(
        `/api/appwrite/database/${collectionId}/documents/${documentId}`,
        formData
      );

      if (response.data.success) {
        setFormData({});
        setEditingDoc(null);
        loadDocuments();
        if (onSuccess) onSuccess('Document updated successfully');
      }
    } catch (error) {
      console.error('Update error:', error);
      if (onError) onError('Failed to update document');
    }
  };

  const handleDelete = async (documentId) => {
    if (!window.confirm('Are you sure you want to delete this document?')) return;

    try {
      const response = await axios.delete(
        `/api/appwrite/database/${collectionId}/documents/${documentId}`
      );

      if (response.data.success) {
        loadDocuments();
        if (onSuccess) onSuccess('Document deleted successfully');
      }
    } catch (error) {
      console.error('Delete error:', error);
      if (onError) onError('Failed to delete document');
    }
  };

  const startEdit = (doc) => {
    setEditingDoc(doc.$id);
    // Remove Appwrite metadata fields
    const { $id, $createdAt, $updatedAt, $permissions, $collectionId, $databaseId, ...data } = doc;
    setFormData(data);
  };

  useEffect(() => {
    if (collectionId) {
      loadDocuments();
    }
  }, [collectionId]);

  return (
    <div className="appwrite-database-component">
      <div className="card">
        <div className="card-header">
          <h5>🗄️ Appwrite Database</h5>
          <small className="text-muted">Collection: {collectionId}</small>
        </div>
        <div className="card-body">
          {/* Create/Edit Form */}
          <div className="mb-4">
            <h6>{editingDoc ? 'Edit Document' : 'Create Document'}</h6>
            <div className="mb-3">
              <label className="form-label">Document Data (JSON)</label>
              <textarea
                className="form-control font-monospace"
                rows="5"
                value={JSON.stringify(formData, null, 2)}
                onChange={(e) => {
                  try {
                    setFormData(JSON.parse(e.target.value));
                  } catch (err) {
                    // Invalid JSON, ignore
                  }
                }}
                placeholder='{"name": "John", "email": "john@example.com"}'
              />
              <small className="text-muted">Enter valid JSON data</small>
            </div>
            
            <div className="btn-group">
              {editingDoc ? (
                <>
                  <button
                    className="btn btn-success"
                    onClick={() => handleUpdate(editingDoc)}
                  >
                    <i className="fas fa-save me-2"></i>
                    Update Document
                  </button>
                  <button
                    className="btn btn-secondary"
                    onClick={() => {
                      setEditingDoc(null);
                      setFormData({});
                    }}
                  >
                    Cancel
                  </button>
                </>
              ) : (
                <button
                  className="btn btn-primary"
                  onClick={handleCreate}
                >
                  <i className="fas fa-plus me-2"></i>
                  Create Document
                </button>
              )}
            </div>
          </div>

          {/* Documents List */}
          <div>
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h6>Documents ({documents.length})</h6>
              <button
                className="btn btn-sm btn-outline-primary"
                onClick={loadDocuments}
                disabled={loading}
              >
                {loading ? 'Loading...' : 'Refresh'}
              </button>
            </div>

            {loading ? (
              <div className="text-center py-3">
                <div className="spinner-border text-primary"></div>
              </div>
            ) : documents.length === 0 ? (
              <p className="text-muted text-center py-3">No documents found</p>
            ) : (
              <div className="list-group">
                {documents.map((doc) => (
                  <div key={doc.$id} className="list-group-item">
                    <div className="d-flex w-100 justify-content-between align-items-start mb-2">
                      <div>
                        <h6 className="mb-1">
                          <code>{doc.$id}</code>
                        </h6>
                        <small className="text-muted">
                          Created: {new Date(doc.$createdAt).toLocaleString()}
                        </small>
                      </div>
                      <div className="btn-group btn-group-sm">
                        <button
                          className="btn btn-outline-primary"
                          onClick={() => startEdit(doc)}
                        >
                          <i className="fas fa-edit"></i> Edit
                        </button>
                        <button
                          className="btn btn-outline-danger"
                          onClick={() => handleDelete(doc.$id)}
                        >
                          <i className="fas fa-trash"></i> Delete
                        </button>
                      </div>
                    </div>
                    <pre className="bg-light p-2 rounded mb-0" style={{ fontSize: '0.85rem' }}>
                      {JSON.stringify(
                        Object.fromEntries(
                          Object.entries(doc).filter(([key]) => !key.startsWith('$'))
                        ),
                        null,
                        2
                      )}
                    </pre>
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

export default AppwriteDatabase;
