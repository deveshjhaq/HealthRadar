import React, { useEffect, useState } from "react";
import axios from "axios";
import { toast } from 'sonner';

const api = axios.create({ baseURL: process.env.REACT_APP_API_URL });
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export default function FinanceRefunds() {
  const [refunds, setRefunds] = useState([]);
  const [payouts, setPayouts] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [rRes, pRes] = await Promise.all([
        api.get("/refunds/provider"),
        api.get("/payout-accounts"),
      ]);
      setRefunds(rRes.data || []);
      setPayouts(pRes.data || []);
    } catch (e) {
      console.error("Finance data load failed", e);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchData(); }, []);

  const approveRefund = async (id) => {
    try {
      await api.patch(`/refunds/${id}/approve`);
      fetchData();
    } catch (e) {
      console.error("Approve refund failed", e);
    }
  };

  const rejectRefund = async (id) => {
    toast.info("Rejecting refund will notify user");
    // API for reject not explicitly provided; assuming PATCH with status
  };

  return (
    <div>
      <h2 className="text-2xl font-semibold mb-4">Financials & Refunds</h2>
      {loading ? <p>Loading...</p> : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <section className="bg-white border rounded p-4">
            <h3 className="font-semibold mb-2">Refund Requests</h3>
            {refunds.length === 0 && <p className="text-gray-500">No refund requests.</p>}
            <div className="space-y-3">
              {refunds.map((r) => (
                <div key={r.id} className="flex items-center justify-between border rounded p-3">
                  <div>
                    <p className="font-medium">{r.reason || "Refund"} - ₹{r.amount}</p>
                    <p className="text-sm text-gray-600">Status: {r.status}</p>
                  </div>
                  <div className="flex gap-2">
                    <button className="px-3 py-2 bg-green-700 text-white rounded" onClick={() => approveRefund(r.id)}>💸 Approve Refund</button>
                    <button className="px-3 py-2 bg-red-700 text-white rounded" onClick={() => rejectRefund(r.id)}>🚫 Reject Request</button>
                  </div>
                </div>
              ))}
            </div>
          </section>
          <section className="bg-white border rounded p-4">
            <h3 className="font-semibold mb-2">Payout Accounts</h3>
            {payouts.length === 0 && <p className="text-gray-500">No payout accounts.</p>}
            <ul className="space-y-2">
              {payouts.map((p) => (
                <li key={p.id} className="border rounded p-3">
                  <p className="font-medium">{p.bank_name} - {p.account_number}</p>
                  <p className="text-sm text-gray-600">IFSC: {p.ifsc}</p>
                </li>
              ))}
            </ul>
          </section>
        </div>
      )}
    </div>
  );
}
