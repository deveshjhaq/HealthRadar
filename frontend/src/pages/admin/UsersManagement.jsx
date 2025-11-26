import React, { useEffect, useState } from "react";
import axios from "axios";

const api = axios.create({ baseURL: process.env.REACT_APP_API_URL });
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export default function UsersManagement() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchUsers = async () => {
    setLoading(true);
    try {
      const res = await api.get("/appwrite/users", { params: { limit: 50 } }).catch(async () => {
        // Fallback: fetch from platform users if available
        const count = await api.get("/dashboard/admin");
        return { data: { users: [], count: count.data?.platform_statistics?.total_users || 0 } };
      });
      const list = res.data?.users || res.data || [];
      setUsers(Array.isArray(list) ? list : []);
    } catch (e) {
      console.error("Failed to load users", e);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchUsers(); }, []);

  const toggleSuspend = async (user) => {
    try {
      const newStatus = !user.suspended;
      await api.patch(`/admin/users/${user.id}/suspend`, null, { params: { suspended: newStatus } });
      fetchUsers();
    } catch (e) {
      console.error("Suspend/Activate failed", e);
    }
  };

  const viewAppointments = async (user) => {
    try {
      const res = await api.get("/appointments/user", { params: { user_id: user.id } });
      alert(`Appointments: ${res.data?.length || 0}`);
    } catch (e) {
      console.error("Fetch appointments failed", e);
    }
  };

  return (
    <div>
      <h2 className="text-2xl font-semibold mb-4">User Management</h2>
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
                <button className="px-3 py-2 bg-orange-500 text-white rounded" onClick={() => toggleSuspend(u)}>
                  {u.suspended ? "🔄 Activate" : "⛔ Suspend"}
                </button>
                <button className="px-3 py-2 bg-gray-600 text-white rounded" onClick={() => viewAppointments(u)}>📅 View Appointments</button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
