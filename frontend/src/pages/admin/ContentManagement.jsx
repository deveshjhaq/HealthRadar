import React, { useEffect, useState } from "react";
import axios from "axios";
import { toast } from 'sonner';

const api = axios.create({ baseURL: process.env.REACT_APP_API_URL });
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export default function ContentManagement() {
  const [pendingArticles, setPendingArticles] = useState([]);
  const [bannerFile, setBannerFile] = useState(null);
  const [comingSoonName, setComingSoonName] = useState("");

  const loadPending = async () => {
    try {
      const res = await api.get("/admin/pending-articles");
      setPendingArticles(res.data || []);
    } catch (e) {
      console.error("Load articles failed", e);
    }
  };

  useEffect(() => { loadPending(); }, []);

  const approveArticle = async (id) => {
    try {
      await api.patch(`/admin/articles/${id}/approve`);
      loadPending();
    } catch (e) {
      console.error("Approve article failed", e);
    }
  };

  const createBanner = async (e) => {
    e.preventDefault();
    if (!bannerFile) return;
    const form = new FormData();
    form.append("file", bannerFile);
    try {
      // Upload to Cloudinary then create banner entry
      const up = await api.post("/upload/cloudinary", form);
      await api.post("/banners", { image_url: up.data.url, public_id: up.data.public_id });
      toast.success("Banner created");
    } catch (err) {
      console.error("Create banner failed", err);
    }
  };

  const addComingSoon = async () => {
    if (!comingSoonName.trim()) return;
    try {
      await api.post("/coming-soon-services", { name: comingSoonName, description: "Coming soon" });
      toast.success("Coming soon service added");
      setComingSoonName("");
    } catch (e) {
      console.error("Add coming soon failed", e);
    }
  };

  return (
    <div className="space-y-6">
      <section className="bg-white border rounded p-4">
        <h3 className="font-semibold mb-2">Approve Articles</h3>
        {pendingArticles.length === 0 && <p className="text-gray-500">No pending articles.</p>}
        <div className="space-y-3">
          {pendingArticles.map((a) => (
            <div key={a.id} className="flex items-center justify-between border rounded p-3">
              <div>
                <p className="font-medium">{a.title}</p>
                <p className="text-sm text-gray-600">{a.author_name}</p>
              </div>
              <button className="px-3 py-2 bg-teal-600 text-white rounded" onClick={() => approveArticle(a.id)}>📝 Approve Article</button>
            </div>
          ))}
        </div>
      </section>

      <section className="bg-white border rounded p-4">
        <h3 className="font-semibold mb-2">Create Banner</h3>
        <form onSubmit={createBanner} className="flex items-center gap-3">
          <input type="file" onChange={(e) => setBannerFile(e.target.files?.[0] || null)} />
          <button type="submit" className="px-3 py-2 bg-purple-600 text-white rounded">🖼️ Create Banner</button>
        </form>
      </section>

      <section className="bg-white border rounded p-4">
        <h3 className="font-semibold mb-2">Add Coming Soon</h3>
        <div className="flex items-center gap-3">
          <input className="border rounded px-2 py-1" placeholder="Service name" value={comingSoonName} onChange={(e) => setComingSoonName(e.target.value)} />
          <button className="px-3 py-2 bg-pink-600 text-white rounded" onClick={addComingSoon}>🚀 Add Coming Soon</button>
        </div>
      </section>
    </div>
  );
}
