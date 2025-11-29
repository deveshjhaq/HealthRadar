import React, { useEffect, useState } from "react";
import axios from "axios";
import PatientHeader from "../components/PatientHeader";
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/card";
import { Input } from "../components/ui/input";
import { Label } from "../components/ui/label";
import { Textarea } from "../components/ui/textarea";
import { Button } from "../components/ui/button";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "../components/ui/select";

const bloodGroups = ["A+","A-","B+","B-","AB+","AB-","O+","O-"];
const genders = [
  { value: "male", label: "Male" },
  { value: "female", label: "Female" },
  { value: "other", label: "Other" },
  { value: "prefer_not_to_say", label: "Prefer not to say" },
];

const api = axios.create({ baseURL: `${process.env.REACT_APP_BACKEND_URL || "http://localhost:8000"}` });
api.interceptors.request.use((config)=>{
  const token = localStorage.getItem("token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export default function ProfilePage() {
  const [form, setForm] = useState({
    name: "",
    email: "",
    phone: "",
    gender: "unspecified",
    blood_group: "all",
    dob: "",
    address: "",
    emergency_contact: "",
    aadhar_no: "",
    other_info: "",
  });
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    const fetchProfile = async () => {
      try {
        const res = await api.get(`/api/profile`);
        const data = res.data || {};
        setForm({
          name: data.name || "",
          email: data.email || "",
          phone: data.phone || "",
          gender: data.gender || "unspecified",
          blood_group: data.blood_group || "all",
          dob: data.dob || "",
          address: data.address || "",
          emergency_contact: data.emergency_contact || "",
          aadhar_no: data.aadhar_no || "",
          other_info: data.other_info || "",
        });
        // mirror minimal user for header quick greeting
        localStorage.setItem("user", JSON.stringify({ name: data.name, email: data.email }));
      } catch (e) {
        console.error("Failed to load profile", e);
      }
    };
    fetchProfile();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = { ...form };
      if (payload.blood_group === "all") delete payload.blood_group;
      if (payload.gender === "unspecified") delete payload.gender;
      const res = await api.patch(`/api/profile`, payload);
      setForm((f) => ({ ...f, ...res.data }));
      alert("Profile updated successfully");
    } catch (e) {
      const msg = e.response?.data?.detail || "Update failed";
      alert(msg);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <PatientHeader />
      <div className="container mx-auto px-4 py-8 max-w-3xl">
        <Card>
          <CardHeader>
            <CardTitle>My Profile</CardTitle>
          </CardHeader>
          <CardContent>
            <form onSubmit={handleSubmit} className="space-y-6">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <Label>Name</Label>
                  <Input value={form.name} onChange={(e)=>setForm({...form, name: e.target.value})} required />
                </div>
                <div>
                  <Label>Email</Label>
                  <Input type="email" value={form.email} onChange={(e)=>setForm({...form, email: e.target.value})} required />
                </div>
                <div>
                  <Label>Phone</Label>
                  <Input value={form.phone} onChange={(e)=>setForm({...form, phone: e.target.value})} />
                </div>
                <div>
                    <Label>Gender</Label>
                    <Select value={form.gender} onValueChange={(v)=>setForm({...form, gender: v})}>
                      <SelectTrigger>
                        <SelectValue placeholder="Select gender" />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="unspecified">Not set</SelectItem>
                        {genders.map(g => (
                          <SelectItem key={g.value} value={g.value}>{g.label}</SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                  </div>
                  <div>
                  <Label>Blood Group</Label>
                  <Select value={form.blood_group} onValueChange={(v)=>setForm({...form, blood_group: v})}>
                    <SelectTrigger>
                      <SelectValue placeholder="Select blood group" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="all">Not set</SelectItem>
                      {bloodGroups.map(bg => (
                        <SelectItem key={bg} value={bg}>{bg}</SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>
                <div>
                  <Label>Date of Birth</Label>
                  <Input type="date" value={form.dob} onChange={(e)=>setForm({...form, dob: e.target.value})} />
                </div>
                <div>
                  <Label>Emergency Contact</Label>
                  <Input value={form.emergency_contact} onChange={(e)=>setForm({...form, emergency_contact: e.target.value})} />
                </div>
                <div className="md:col-span-2">
                  <Label>Address</Label>
                  <Textarea rows={3} value={form.address} onChange={(e)=>setForm({...form, address: e.target.value})} />
                </div>
                <div>
                  <Label>Aadhar Number</Label>
                  <Input value={form.aadhar_no} onChange={(e)=>setForm({...form, aadhar_no: e.target.value})} placeholder="12-digit" />
                </div>
              </div>
              <div>
                <Label>Other Info</Label>
                <Textarea rows={4} value={form.other_info} onChange={(e)=>setForm({...form, other_info: e.target.value})} />
              </div>
              <div className="flex justify-end">
                <Button type="submit" disabled={saving}>{saving ? "Saving..." : "Save Changes"}</Button>
              </div>
            </form>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
