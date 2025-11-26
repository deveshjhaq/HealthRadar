import React, { useEffect, useState } from "react";
import axios from "axios";

const api = axios.create({ baseURL: process.env.REACT_APP_API_URL });
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

function DocumentModal({ open, onClose, provider }) {
  if (!open || !provider) return null;
  const docs = provider.documents || [];
  return (
    <div className="fixed inset-0 bg-black/50 flex items-center justify-center">
      <div className="bg-white w-full max-w-2xl rounded-lg p-4">
        <div className="flex justify-between items-center mb-2">
          <h3 className="text-lg font-semibold">KYC Documents - {provider.name}</h3>
          <button className="text-gray-500" onClick={onClose}>✕</button>
        </div>
        <div className="grid grid-cols-2 gap-4">
          {docs.length === 0 && <p className="text-gray-500">No documents uploaded.</p>}
          {docs.map((d) => (
            <div key={d.id} className="border rounded p-2">
              <p className="text-sm font-medium">{d.type || "Document"}</p>
              {d.url ? (
                <img alt={d.type} src={d.url} className="mt-2 w-full h-40 object-cover rounded" />
              ) : (
                <p className="text-gray-500">No preview</p>
              )}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

export default function ProvidersPending() {
  const [providers, setProviders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [modal, setModal] = useState({ open: false, provider: null });

  const fetchPending = async () => {
    setLoading(true);
    try {
      const res = await api.get("/admin/pending-approvals");
      const list = res.data?.pending_provider_list || res.data?.providers || res.data || [];
      setProviders(Array.isArray(list) ? list : []);
    } catch (e) {
      console.error("Failed to load pending providers", e);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchPending();
  }, []);

  const approve = async (id) => {
    try {
      await api.patch(`/admin/providers/${id}/approve`);
      fetchPending();
    } catch (e) {
      console.error("Approve failed", e);
    }
  };

  const reject = async (id) => {
    const reason = window.prompt("Enter rejection reason (min 10 chars)");
    if (!reason || reason.trim().length < 10) return;
    try {
      await api.patch(`/admin/providers/${id}/reject`, null, { params: { reason } });
      fetchPending();
    } catch (e) {
      console.error("Reject failed", e);
    }
  };

  return (
    <div>
      <h2 className="text-2xl font-semibold mb-4">Provider Verification</h2>
      {loading ? (
        <p>Loading...</p>
      ) : (
        <div className="space-y-3">
          {providers.length === 0 && <p className="text-gray-500">No pending providers.</p>}
          {providers.map((p) => (
            <div key={p.id} className="bg-white rounded border p-4 flex items-center justify-between">
              <div>
                <p className="font-medium">{p.name}</p>
                <p className="text-sm text-gray-600">{p.service_type}</p>
              </div>
              <div className="flex gap-2">
                <button className="px-3 py-2 bg-blue-600 text-white rounded" onClick={() => setModal({ open: true, provider: p })}>👁️ View Documents</button>
                <button className="px-3 py-2 bg-green-600 text-white rounded" onClick={() => approve(p.id)}>✅ Verify & Approve</button>
                <button className="px-3 py-2 bg-red-600 text-white rounded" onClick={() => reject(p.id)}>❌ Reject Application</button>
              </div>
            </div>
          ))}
        </div>
      )}
      <DocumentModal open={modal.open} provider={modal.provider} onClose={() => setModal({ open: false, provider: null })} />
    </div>
  );
}
