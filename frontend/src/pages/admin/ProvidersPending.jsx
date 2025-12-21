import React, { useEffect, useState } from "react";
import axios from "axios";
import { toast } from 'sonner';

const api = axios.create({ baseURL: process.env.REACT_APP_API_URL });
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

function DocumentModal({ open, onClose, provider, refresh }) {
  const [docType, setDocType] = useState('medical_license');
  const [file, setFile] = useState(null);
  const [remarks, setRemarks] = useState('');
  const [uploading, setUploading] = useState(false);
  if (!open || !provider) return null;
  const docs = provider.documents || [];

  const upload = async () => {
    if (!file) return toast.error('Select file');
    setUploading(true);
    try {
      const form = new FormData();
      form.append('file', file);
      form.append('doc_type', docType);
      if (remarks) form.append('remarks', remarks);
      await api.post(`/admin/providers/${provider.id}/documents`, form, { headers: { 'Content-Type': 'multipart/form-data' } });
      toast.success('Document uploaded');
      setFile(null); setRemarks('');
      refresh();
    } catch (e) {
      toast.error(e.response?.data?.detail || 'Upload failed');
    } finally { setUploading(false); }
  };

  return (
    <div className="fixed inset-0 bg-black/50 flex items-center justify-center">
      <div className="bg-white w-full max-w-2xl rounded-lg p-4">
        <div className="flex justify-between items-center mb-2">
          <h3 className="text-lg font-semibold">KYC Documents - {provider.name}</h3>
          <button className="text-gray-500" onClick={onClose}>✕</button>
        </div>
        <div className="grid grid-cols-2 gap-4 mb-4">
          {docs.length === 0 && <p className="text-gray-500">No documents uploaded.</p>}
          {docs.map((d) => (
            <div key={d.id} className="border rounded p-2">
              <p className="text-xs font-medium">{d.doc_type || d.type || "Document"}</p>
              {d.file_url || d.url ? (
                <img alt={d.doc_type} src={d.file_url || d.url} className="mt-2 w-full h-40 object-cover rounded" />
              ) : (
                <p className="text-gray-500 text-xs">No preview</p>
              )}
              {d.status && <p className="text-[10px] mt-1">Status: {d.status}</p>}
            </div>
          ))}
        </div>
        <div className="border-t pt-3">
          <h4 className="text-sm font-semibold mb-2">Upload New Document</h4>
            <div className="flex flex-wrap gap-2 mb-2">
              <select className="border rounded px-2 py-1" value={docType} onChange={(e)=>setDocType(e.target.value)}>
                {['medical_license','medical_degree','govt_id','clinic_affiliation','professional_photo','other'].map(t=> <option key={t} value={t}>{t}</option>)}
              </select>
              <input type="file" className="border rounded px-2 py-1" onChange={(e)=>setFile(e.target.files?.[0]||null)} />
              <input placeholder="Remarks (optional)" value={remarks} onChange={(e)=>setRemarks(e.target.value)} className="flex-1 border rounded px-2 py-1" />
              <button disabled={uploading} onClick={upload} className="px-3 py-2 bg-green-600 text-white rounded disabled:opacity-50">{uploading?'Uploading...':'Upload'}</button>
            </div>
        </div>
      </div>
    </div>
  );
}

export default function ProvidersPending() {
  const [providers, setProviders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [serviceTypeFilter, setServiceTypeFilter] = useState('all');
  const [hospitalFilter, setHospitalFilter] = useState('all');
  const [total, setTotal] = useState(0);
  const limit = 20;
  const [modal, setModal] = useState({ open: false, provider: null });
  const [showCreate, setShowCreate] = useState(false);
  const [showEdit, setShowEdit] = useState(false);
  const [editProvider, setEditProvider] = useState(null);
  const [hospitals, setHospitals] = useState([]);
  const [users, setUsers] = useState([]);
  const [createForm, setCreateForm] = useState({
    mode: 'existing', // existing | new_user
    user_id: '',
    user_email: '',
    user_password: '',
    user_phone: '',
    user_role: 'doctor',
    service_type: 'doctor',
    name: '',
    specialty: '',
    experience_years: '',
    fees: '',
    location: '',
    address: '',
    description: '',
    parent_hospital_id: ''
  });
  const [creating, setCreating] = useState(false);
  const [updating, setUpdating] = useState(false);

  const fetchPending = async () => {
    setLoading(true);
    try {
      const params = { skip: page * limit, limit };
      if (serviceTypeFilter !== 'all') params.service_type = serviceTypeFilter;
      if (hospitalFilter !== 'all') params.hospital_attached = hospitalFilter === 'attached';
      const res = await api.get("/admin/pending-approvals", { params });
      const data = res.data;
      const list = Array.isArray(data.items) ? data.items : [];
      setProviders(list);
      setTotal(data.total || list.length);
    } catch (e) {
      console.error("Failed to load pending providers", e);
    } finally {
      setLoading(false);
    }
  };

  const fetchHospitals = async () => {
    try {
      const res = await api.get('/hospitals');
      setHospitals(Array.isArray(res.data) ? res.data : []);
    } catch (e) { console.error('Hospitals load failed', e); }
  };

  const fetchUsers = async () => {
    try {
      const res = await api.get('/admin/users', { params: { limit: 200 } });
      const list = Array.isArray(res.data.items) ? res.data.items : (Array.isArray(res.data) ? res.data : []);
      // Filter provider-suitable roles
      setUsers(list.filter(u => ['doctor','dentist','lab','ultrasound','other_service'].includes(u.role)));
    } catch (e) { console.error('Users load failed', e); }
  };

  useEffect(() => {
    fetchPending();
    fetchHospitals();
    fetchUsers();
  }, [page, serviceTypeFilter, hospitalFilter]);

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

  const openCreate = () => {
    setCreateForm({
      mode: 'existing',
      user_id: '', user_email: '', user_password: '', user_phone: '', user_role: 'doctor',
      service_type: 'doctor', name: '', specialty: '', experience_years: '', fees: '', location: '', address: '', description: '', parent_hospital_id: ''
    });
    setShowCreate(true);
  };

  const submitCreate = async () => {
    if (!createForm.name || !createForm.service_type || !createForm.location || !createForm.address) return toast.error('Name, service_type, location & address required');
    if (createForm.mode === 'existing' && !createForm.user_id) return toast.error('Select existing user');
    if (createForm.mode === 'new_user' && (!createForm.user_email || !createForm.user_password || !createForm.user_phone)) return toast.error('New user email, password, phone required');
    setCreating(true);
    try {
      const payload = { ...createForm };
      if (payload.mode === 'existing') {
        delete payload.user_email; delete payload.user_password; delete payload.user_phone; delete payload.user_role; 
      } else {
        delete payload.user_id;
      }
      delete payload.mode;
      // Cast numbers
      if (payload.experience_years) payload.experience_years = parseInt(payload.experience_years, 10);
      if (payload.fees) payload.fees = parseFloat(payload.fees);
      await api.post('/admin/providers', payload);
      setShowCreate(false);
      fetchPending();
      toast.success('Provider created');
    } catch (e) { toast.error(e.response?.data?.detail || 'Create failed'); }
    finally { setCreating(false); }
  };

  const openEdit = (p) => {
    setEditProvider(p);
    setShowEdit(true);
  };

  const submitEdit = async () => {
    if (!editProvider) return;
    setUpdating(true);
    try {
      const payload = {};
      ['name','specialty','experience_years','fees','location','address','description','parent_hospital_id','status','rejection_reason'].forEach(f => {
        if (editProvider[f] !== undefined && editProvider[f] !== null && editProvider[f] !== '') payload[f] = editProvider[f];
      });
      if (payload.experience_years) payload.experience_years = parseInt(payload.experience_years, 10);
      if (payload.fees) payload.fees = parseFloat(payload.fees);
      await api.patch(`/admin/providers/${editProvider.id}`, payload);
      setShowEdit(false);
      fetchPending();
      toast.success('Provider updated');
    } catch (e) { toast.error(e.response?.data?.detail || 'Update failed'); }
    finally { setUpdating(false); }
  };

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-2xl font-semibold">Provider Verification</h2>
        <button onClick={openCreate} className="px-4 py-2 bg-green-600 text-white rounded">➕ Add Provider</button>
      </div>
      <div className="flex flex-wrap gap-3 mb-4 items-center">
        <select className="border rounded px-3 py-2" value={serviceTypeFilter} onChange={(e)=>{setPage(0);setServiceTypeFilter(e.target.value);}}>
          <option value="all">All Services</option>
          {['doctor','dentist','lab','ultrasound','other'].map(st=> <option key={st} value={st}>{st}</option>)}
        </select>
        <select className="border rounded px-3 py-2" value={hospitalFilter} onChange={(e)=>{setPage(0);setHospitalFilter(e.target.value);}}>
          <option value="all">All Providers</option>
          <option value="attached">Hospital Attached</option>
          <option value="independent">Independent</option>
        </select>
        <span className="text-sm text-gray-600">Total: {total}</span>
      </div>
      {loading ? (
        <p>Loading...</p>
      ) : (
        <div className="space-y-3">
          {providers.length === 0 && <p className="text-gray-500">No pending providers.</p>}
          {providers.map((entry) => {
            const p = entry.provider || entry; // backward compatibility
            return (
              <div key={p.id} className="bg-white rounded border p-4 flex items-center justify-between">
                <div>
                  <p className="font-medium">{p.name}</p>
                  <p className="text-sm text-gray-600">{p.service_type}</p>
                </div>
                <div className="flex gap-2">
                  <button className="px-3 py-2 bg-blue-600 text-white rounded" onClick={() => setModal({ open: true, provider: p })}>📄 Docs</button>
                  <button className="px-3 py-2 bg-indigo-600 text-white rounded" onClick={() => openEdit(p)}>✏️ Edit</button>
                  <button className="px-3 py-2 bg-green-600 text-white rounded" onClick={() => approve(p.id)}>✅ Verify & Approve</button>
                  <button className="px-3 py-2 bg-red-600 text-white rounded" onClick={() => reject(p.id)}>❌ Reject Application</button>
                </div>
              </div>
            );
          })}
          <div className="flex justify-between items-center pt-4">
            <button disabled={page===0} onClick={()=>setPage(p=>Math.max(0,p-1))} className="px-3 py-2 bg-gray-200 rounded disabled:opacity-50">Prev</button>
            <span className="text-sm">Page {page+1} / {Math.max(1, Math.ceil(total/limit))}</span>
            <button disabled={(page+1)*limit >= total} onClick={()=>setPage(p=>p+1)} className="px-3 py-2 bg-gray-200 rounded disabled:opacity-50">Next</button>
          </div>
        </div>
      )}
      <DocumentModal open={modal.open} provider={modal.provider} refresh={fetchPending} onClose={() => setModal({ open: false, provider: null })} />
      {showCreate && (
        <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50" onClick={() => setShowCreate(false)}>
          <div className="bg-white rounded-lg shadow-xl w-full max-w-2xl p-6 overflow-y-auto max-h-[90vh]" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-xl font-semibold">Add Provider</h3>
              <button className="text-gray-500" onClick={() => setShowCreate(false)}>✖</button>
            </div>
            <div className="space-y-4">
              <div className="flex gap-4">
                <button
                  className={`px-3 py-2 rounded ${createForm.mode==='existing'?'bg-blue-600 text-white':'bg-gray-200'}`}
                  onClick={() => setCreateForm({ ...createForm, mode: 'existing' })}
                >Existing User</button>
                <button
                  className={`px-3 py-2 rounded ${createForm.mode==='new_user'?'bg-blue-600 text-white':'bg-gray-200'}`}
                  onClick={() => setCreateForm({ ...createForm, mode: 'new_user' })}
                >New User</button>
              </div>
              {createForm.mode === 'existing' ? (
                <select
                  className="w-full border rounded px-3 py-2"
                  value={createForm.user_id}
                  onChange={(e) => setCreateForm({ ...createForm, user_id: e.target.value })}
                >
                  <option value="">Select Provider User</option>
                  {users.map(u => <option key={u.id} value={u.id}>{u.name || u.email} ({u.role})</option>)}
                </select>
              ) : (
                <div className="space-y-3">
                  <input placeholder="User Email" className="w-full border rounded px-3 py-2" value={createForm.user_email} onChange={(e)=>setCreateForm({...createForm,user_email:e.target.value})} />
                  <input placeholder="User Password" type="password" className="w-full border rounded px-3 py-2" value={createForm.user_password} onChange={(e)=>setCreateForm({...createForm,user_password:e.target.value})} />
                  <input placeholder="User Phone" className="w-full border rounded px-3 py-2" value={createForm.user_phone} onChange={(e)=>setCreateForm({...createForm,user_phone:e.target.value})} />
                  <select className="w-full border rounded px-3 py-2" value={createForm.user_role} onChange={(e)=>setCreateForm({...createForm,user_role:e.target.value})}>
                    {['doctor','dentist','lab','ultrasound','other_service'].map(r => <option key={r} value={r}>{r}</option>)}
                  </select>
                </div>
              )}
              <div className="grid grid-cols-2 gap-3">
                <select className="border rounded px-3 py-2" value={createForm.service_type} onChange={(e)=>setCreateForm({...createForm,service_type:e.target.value})}>
                  {['doctor','dentist','lab','ultrasound','other'].map(st => <option key={st} value={st}>{st}</option>)}
                </select>
                <input placeholder="Name" className="border rounded px-3 py-2" value={createForm.name} onChange={(e)=>setCreateForm({...createForm,name:e.target.value})} />
                <input placeholder="Specialty" className="border rounded px-3 py-2" value={createForm.specialty} onChange={(e)=>setCreateForm({...createForm,specialty:e.target.value})} />
                <input placeholder="Experience Years" className="border rounded px-3 py-2" value={createForm.experience_years} onChange={(e)=>setCreateForm({...createForm,experience_years:e.target.value})} />
                <input placeholder="Fees" className="border rounded px-3 py-2" value={createForm.fees} onChange={(e)=>setCreateForm({...createForm,fees:e.target.value})} />
                <input placeholder="Location" className="border rounded px-3 py-2" value={createForm.location} onChange={(e)=>setCreateForm({...createForm,location:e.target.value})} />
                <input placeholder="Address" className="border rounded px-3 py-2" value={createForm.address} onChange={(e)=>setCreateForm({...createForm,address:e.target.value})} />
              </div>
              <textarea placeholder="Description" className="w-full border rounded px-3 py-2" rows={3} value={createForm.description} onChange={(e)=>setCreateForm({...createForm,description:e.target.value})} />
              <select className="w-full border rounded px-3 py-2" value={createForm.parent_hospital_id} onChange={(e)=>setCreateForm({...createForm,parent_hospital_id:e.target.value})}>
                <option value="">Attach Hospital (Optional)</option>
                {hospitals.map(h => <option key={h.id} value={h.id}>{h.name}</option>)}
              </select>
              <button disabled={creating} onClick={submitCreate} className="w-full bg-green-600 text-white py-2 rounded disabled:opacity-50">
                {creating ? 'Creating...' : 'Create Provider'}
              </button>
            </div>
          </div>
        </div>
      )}
      {showEdit && editProvider && (
        <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50" onClick={()=>setShowEdit(false)}>
          <div className="bg-white rounded-lg shadow-xl w-full max-w-2xl p-6 overflow-y-auto max-h-[90vh]" onClick={(e)=>e.stopPropagation()}>
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-xl font-semibold">Edit Provider</h3>
              <button className="text-gray-500" onClick={()=>setShowEdit(false)}>✖</button>
            </div>
            <div className="grid grid-cols-2 gap-3 mb-4">
              <input className="border rounded px-3 py-2" value={editProvider.name||''} onChange={(e)=>setEditProvider({...editProvider,name:e.target.value})} placeholder="Name" />
              <input className="border rounded px-3 py-2" value={editProvider.specialty||''} onChange={(e)=>setEditProvider({...editProvider,specialty:e.target.value})} placeholder="Specialty" />
              <input className="border rounded px-3 py-2" value={editProvider.experience_years||''} onChange={(e)=>setEditProvider({...editProvider,experience_years:e.target.value})} placeholder="Experience Years" />
              <input className="border rounded px-3 py-2" value={editProvider.fees||''} onChange={(e)=>setEditProvider({...editProvider,fees:e.target.value})} placeholder="Fees" />
              <input className="border rounded px-3 py-2" value={editProvider.location||''} onChange={(e)=>setEditProvider({...editProvider,location:e.target.value})} placeholder="Location" />
              <input className="border rounded px-3 py-2" value={editProvider.address||''} onChange={(e)=>setEditProvider({...editProvider,address:e.target.value})} placeholder="Address" />
            </div>
            <textarea className="w-full border rounded px-3 py-2 mb-3" rows={3} value={editProvider.description||''} onChange={(e)=>setEditProvider({...editProvider,description:e.target.value})} placeholder="Description" />
            <select className="w-full border rounded px-3 py-2 mb-3" value={editProvider.parent_hospital_id||''} onChange={(e)=>setEditProvider({...editProvider,parent_hospital_id:e.target.value})}>
              <option value="">Attach Hospital (Optional)</option>
              {hospitals.map(h => <option key={h.id} value={h.id}>{h.name}</option>)}
            </select>
            <select className="w-full border rounded px-3 py-2 mb-3" value={editProvider.status||'pending'} onChange={(e)=>setEditProvider({...editProvider,status:e.target.value})}>
              {['pending','approved','rejected'].map(s => <option key={s} value={s}>{s}</option>)}
            </select>
            {editProvider.status==='rejected' && (
              <input className="w-full border rounded px-3 py-2 mb-3" placeholder="Rejection Reason" value={editProvider.rejection_reason||''} onChange={(e)=>setEditProvider({...editProvider,rejection_reason:e.target.value})} />
            )}
            <button disabled={updating} onClick={submitEdit} className="w-full bg-indigo-600 text-white py-2 rounded disabled:opacity-50">{updating ? 'Saving...' : 'Save Changes'}</button>
          </div>
        </div>
      )}
    </div>
  );
}
