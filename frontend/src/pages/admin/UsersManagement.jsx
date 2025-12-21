import React, { useEffect, useState } from "react";
import axios from "axios";
import { toast } from 'sonner';

const api = axios.create({ baseURL: process.env.REACT_APP_API_URL });
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export default function UsersManagement() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [roleFilter, setRoleFilter] = useState('all');
  const [suspendedFilter, setSuspendedFilter] = useState('all');
  const [total, setTotal] = useState(0);
  const limit = 20;
  const [insights, setInsights] = useState(null);
  const [insightsLoading, setInsightsLoading] = useState(false);
  const [showModal, setShowModal] = useState(false);
  const [selectedUser, setSelectedUser] = useState(null);
  // Create User Dialog
  const [showCreate, setShowCreate] = useState(false);
  const [createForm, setCreateForm] = useState({
    name: "",
    email: "",
    phone: "",
    password: "",
    role: "end_user"
  });
  const [creating, setCreating] = useState(false);
  // Edit User Dialog
  const [showEdit, setShowEdit] = useState(false);
  const [editForm, setEditForm] = useState({});
  const [updating, setUpdating] = useState(false);

  const fetchUsers = async () => {
    setLoading(true);
    try {
      const params = { skip: page * limit, limit };
      if (roleFilter !== 'all') params.role = roleFilter;
      if (suspendedFilter !== 'all') params.suspended = suspendedFilter === 'true';
      const res = await api.get("/admin/users", { params });
      const data = res.data;
      const list = Array.isArray(data.items) ? data.items : [];
      setUsers(list);
      setTotal(data.total || list.length);
    } catch (e) {
      console.error("Failed to load users", e);
    } finally {
      setLoading(false);
    }
  };

  const openCreate = () => {
    setCreateForm({ name: "", email: "", phone: "", password: "", role: "end_user" });
    setShowCreate(true);
  };

  const submitCreate = async () => {
    if (!createForm.email || !createForm.password || !createForm.phone || !createForm.name) return toast.error("All fields required");
    setCreating(true);
    try {
      await api.post("/admin/users", createForm);
      setShowCreate(false);
      fetchUsers();
      toast.success('User created');
    } catch (e) {
      toast.error(e.response?.data?.detail || "Create failed");
    } finally {
      setCreating(false);
    }
  };

  const openEdit = (user) => {
    setSelectedUser(user);
    setEditForm({
      name: user.name || "",
      email: user.email || "",
      phone: user.phone || "",
      role: user.role || "end_user",
      gender: user.gender || "",
      blood_group: user.blood_group || "",
      suspended: user.suspended || false
    });
    setShowEdit(true);
  };

  const submitEdit = async () => {
    if (!selectedUser) return;
    setUpdating(true);
    try {
      await api.patch(`/admin/users/${selectedUser.id}`, editForm);
      setShowEdit(false);
      fetchUsers();
      toast.success('User updated');
    } catch (e) {
      toast.error(e.response?.data?.detail || "Update failed");
    } finally {
      setUpdating(false);
    }
  };

  const openInsights = async (user) => {
    setSelectedUser(user);
    setShowModal(true);
    setInsights(null);
    setInsightsLoading(true);
    try {
      const res = await api.get(`/admin/users/${user.id}/analytics`);
      setInsights(res.data);
    } catch (e) {
      console.error("Load analytics failed", e);
    } finally {
      setInsightsLoading(false);
    }
  };

  useEffect(() => { fetchUsers(); }, [page, roleFilter, suspendedFilter]);

  const toggleSuspend = async (user) => {
    try {
      const newStatus = !user.suspended;
      await api.patch(`/admin/users/${user.id}/suspend`, { suspended: newStatus });
      fetchUsers();
      toast.success(newStatus ? 'User suspended' : 'User activated');
    } catch (e) {
      console.error("Suspend/Activate failed", e);
      toast.error(e.response?.data?.detail || 'Suspend toggle failed');
    }
  };

  const viewAppointments = async (user) => {
    try {
      // Admin view: fetch appointments for selected user if supported, else show user's own count via stats
      const res = await api.get("/appointments/user");
      const list = res.data?.appointments || res.data || [];
      toast(`Appointments: ${Array.isArray(list) ? list.length : 0}`);
    } catch (e) {
      console.error("Fetch appointments failed", e);
    }
  };

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-2xl font-semibold">User Management</h2>
        <button onClick={openCreate} className="px-4 py-2 bg-green-600 text-white rounded">➕ Add User</button>
      </div>
      <div className="flex flex-wrap gap-3 mb-4 items-center">
        <select className="border rounded px-3 py-2" value={roleFilter} onChange={(e)=>{setPage(0);setRoleFilter(e.target.value);}}>
          <option value="all">All Roles</option>
          {['end_user','doctor','dentist','lab','ultrasound','other_service','hospital','employee','admin'].map(r=> <option key={r} value={r}>{r}</option>)}
        </select>
        <select className="border rounded px-3 py-2" value={suspendedFilter} onChange={(e)=>{setPage(0);setSuspendedFilter(e.target.value);}}>
          <option value="all">All Status</option>
          <option value="false">Active</option>
          <option value="true">Suspended</option>
        </select>
        <span className="text-sm text-gray-600">Total: {total}</span>
      </div>
      {loading ? <p>Loading...</p> : (
        <div className="space-y-3">
          {users.length === 0 && <p className="text-gray-500">No users found.</p>}
          {users.map((u) => (
            <div key={u.id} className="bg-white rounded border p-4 flex items-center justify-between">
              <div>
                <p className="font-medium">{u.name || u.email}</p>
                <p className="text-sm text-gray-600">{u.email}</p>
              </div>
              <div className="flex gap-2">
                <button className="px-3 py-2 bg-blue-600 text-white rounded" onClick={() => openInsights(u)}>ℹ️ Insights</button>
                <button className="px-3 py-2 bg-indigo-600 text-white rounded" onClick={() => openEdit(u)}>✏️ Edit</button>
                <button className="px-3 py-2 bg-orange-500 text-white rounded" onClick={() => toggleSuspend(u)}>
                  {u.suspended ? "🔄 Activate" : "⛔ Suspend"}
                </button>
                <button className="px-3 py-2 bg-gray-600 text-white rounded" onClick={() => viewAppointments(u)}>📅 View Appointments</button>
              </div>
            </div>
          ))}
          <div className="flex justify-between items-center pt-4">
            <button disabled={page===0} onClick={()=>setPage(p=>Math.max(0,p-1))} className="px-3 py-2 bg-gray-200 rounded disabled:opacity-50">Prev</button>
            <span className="text-sm">Page {page+1} / {Math.max(1, Math.ceil(total/limit))}</span>
            <button disabled={(page+1)*limit >= total} onClick={()=>setPage(p=>p+1)} className="px-3 py-2 bg-gray-200 rounded disabled:opacity-50">Next</button>
          </div>
        </div>
      )}
      {showModal && (
        <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50" onClick={() => setShowModal(false)}>
          <div className="bg-white rounded-lg shadow-xl w-full max-w-2xl p-6" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-xl font-semibold">User Insights</h3>
              <button className="text-gray-500" onClick={() => setShowModal(false)}>✖</button>
            </div>
            {!insights || insightsLoading ? (
              <p>Loading insights…</p>
            ) : (
              <div className="space-y-3">
                <div>
                  <p className="font-medium">{selectedUser?.name || selectedUser?.email}</p>
                  <p className="text-sm text-gray-600">{selectedUser?.email}</p>
                </div>
                <div className="grid grid-cols-2 gap-3">
                  <div className="p-3 rounded border">
                    <p className="text-sm text-gray-600">Last Login</p>
                    <p className="font-medium text-xs">{insights.last_login_at ? new Date(insights.last_login_at).toLocaleString() : "Never"}</p>
                  </div>
                  <div className="p-3 rounded border">
                    <p className="text-sm text-gray-600">Last Login IP</p>
                    <p className="font-medium">{insights.last_login_ip || "Not captured"}</p>
                  </div>
                  <div className="p-3 rounded border">
                    <p className="text-sm text-gray-600">Last Active</p>
                    <p className="font-medium text-xs">{insights.last_active_at ? new Date(insights.last_active_at).toLocaleString() : "Never"}</p>
                  </div>
                  <div className="p-3 rounded border">
                    <p className="text-sm text-gray-600">Active Days</p>
                    <p className="font-medium">{insights.active_days_count}</p>
                  </div>
                  <div className="p-3 rounded border">
                    <p className="text-sm text-gray-600">Device Info</p>
                    <p className="font-medium text-xs truncate" title={insights.last_login_device || "Not captured"}>{insights.last_login_device || "Not captured"}</p>
                  </div>
                  <div className="p-3 rounded border">
                    <p className="text-sm text-gray-600">Total Actions</p>
                    <p className="font-medium">{insights.total_actions || 0}</p>
                  </div>
                </div>
                <div className="p-3 rounded border">
                  <p className="text-sm text-gray-600 mb-1">Top Services Used</p>
                  {(!insights.services_used_top || insights.services_used_top.length === 0) ? (
                    <p className="text-gray-500">No usage yet.</p>
                  ) : (
                    <ul className="list-disc list-inside text-sm">
                      {insights.services_used_top.map((s) => (
                        <li key={s.service_type}>{s.service_type}: {s.count}</li>
                      ))}
                    </ul>
                  )}
                </div>
              </div>
            )}
          </div>
        </div>
      )}
      {showCreate && (
        <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50" onClick={() => setShowCreate(false)}>
          <div className="bg-white rounded-lg shadow-xl w-full max-w-lg p-6" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-xl font-semibold">Add New User</h3>
              <button className="text-gray-500" onClick={() => setShowCreate(false)}>✖</button>
            </div>
            <div className="space-y-3">
              <input
                placeholder="Name"
                className="w-full border rounded px-3 py-2"
                value={createForm.name}
                onChange={(e) => setCreateForm({ ...createForm, name: e.target.value })}
              />
              <input
                placeholder="Email"
                className="w-full border rounded px-3 py-2"
                value={createForm.email}
                onChange={(e) => setCreateForm({ ...createForm, email: e.target.value })}
              />
              <input
                placeholder="Phone"
                className="w-full border rounded px-3 py-2"
                value={createForm.phone}
                onChange={(e) => setCreateForm({ ...createForm, phone: e.target.value })}
              />
              <input
                placeholder="Password"
                type="password"
                className="w-full border rounded px-3 py-2"
                value={createForm.password}
                onChange={(e) => setCreateForm({ ...createForm, password: e.target.value })}
              />
              <select
                className="w-full border rounded px-3 py-2"
                value={createForm.role}
                onChange={(e) => setCreateForm({ ...createForm, role: e.target.value })}
              >
                {['end_user','doctor','dentist','lab','ultrasound','other_service','hospital','employee','admin'].map(r => (
                  <option key={r} value={r}>{r}</option>
                ))}
              </select>
              <button
                disabled={creating}
                onClick={submitCreate}
                className="w-full bg-green-600 text-white py-2 rounded disabled:opacity-50"
              >{creating ? 'Creating...' : 'Create User'}</button>
            </div>
          </div>
        </div>
      )}
      {showEdit && selectedUser && (
        <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50" onClick={() => setShowEdit(false)}>
          <div className="bg-white rounded-lg shadow-xl w-full max-w-lg p-6" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-xl font-semibold">Edit User</h3>
              <button className="text-gray-500" onClick={() => setShowEdit(false)}>✖</button>
            </div>
            <div className="space-y-3">
              <input
                placeholder="Name"
                className="w-full border rounded px-3 py-2"
                value={editForm.name || ''}
                onChange={(e) => setEditForm({ ...editForm, name: e.target.value })}
              />
              <input
                placeholder="Email"
                className="w-full border rounded px-3 py-2"
                value={editForm.email || ''}
                onChange={(e) => setEditForm({ ...editForm, email: e.target.value })}
              />
              <input
                placeholder="Phone"
                className="w-full border rounded px-3 py-2"
                value={editForm.phone || ''}
                onChange={(e) => setEditForm({ ...editForm, phone: e.target.value })}
              />
              <select
                className="w-full border rounded px-3 py-2"
                value={editForm.role || 'end_user'}
                onChange={(e) => setEditForm({ ...editForm, role: e.target.value })}
              >
                {['end_user','doctor','dentist','lab','ultrasound','other_service','hospital','employee','admin'].map(r => (
                  <option key={r} value={r}>{r}</option>
                ))}
              </select>
              <div className="flex gap-2">
                <select
                  className="w-1/2 border rounded px-3 py-2"
                  value={editForm.gender || ''}
                  onChange={(e) => setEditForm({ ...editForm, gender: e.target.value })}
                >
                  <option value="">Gender</option>
                  {['male','female','other','prefer_not_to_say'].map(g => <option key={g} value={g}>{g}</option>)}
                </select>
                <select
                  className="w-1/2 border rounded px-3 py-2"
                  value={editForm.blood_group || ''}
                  onChange={(e) => setEditForm({ ...editForm, blood_group: e.target.value })}
                >
                  <option value="">Blood Group</option>
                  {['A+','A-','B+','B-','AB+','AB-','O+','O-'].map(bg => <option key={bg} value={bg}>{bg}</option>)}
                </select>
              </div>
              <label className="flex items-center gap-2 text-sm">
                <input
                  type="checkbox"
                  checked={!!editForm.suspended}
                  onChange={(e) => setEditForm({ ...editForm, suspended: e.target.checked })}
                /> Suspended
              </label>
              <button
                disabled={updating}
                onClick={submitEdit}
                className="w-full bg-indigo-600 text-white py-2 rounded disabled:opacity-50"
              >{updating ? 'Saving...' : 'Save Changes'}</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

// Create User Modal
// (Placed after component export for clarity) -- simple internal usage
