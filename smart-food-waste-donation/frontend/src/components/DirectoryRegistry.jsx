import React, { useState } from 'react';
import { Building2, HandHeart, Mail, Phone, MapPin } from 'lucide-react';
import { DONOR_TYPES } from '../utils/formatters';

export default function DirectoryRegistry({
  donors,
  ngos,
  onRegisterDonor,
  onRegisterNgo,
}) {
  const [donorForm, setDonorForm] = useState({
    name: '',
    organizationType: 'Restaurant',
    email: '',
    phone: '',
    address: '',
    city: 'Bhopal',
  });

  const [ngoForm, setNgoForm] = useState({
    name: '',
    registrationNumber: '',
    contactPerson: '',
    email: '',
    phone: '',
    address: '',
    city: 'Bhopal',
    capacityKg: '150',
  });

  const [savingDonor, setSavingDonor] = useState(false);
  const [savingNgo, setSavingNgo] = useState(false);

  const submitDonor = async (e) => {
    e.preventDefault();
    setSavingDonor(true);
    try {
      await onRegisterDonor(donorForm);
      setDonorForm({
        name: '',
        organizationType: 'Restaurant',
        email: '',
        phone: '',
        address: '',
        city: 'Bhopal',
      });
    } finally {
      setSavingDonor(false);
    }
  };

  const submitNgo = async (e) => {
    e.preventDefault();
    setSavingNgo(true);
    try {
      await onRegisterNgo({
        ...ngoForm,
        capacityKg: ngoForm.capacityKg ? Number(ngoForm.capacityKg) : 100,
      });
      setNgoForm({
        name: '',
        registrationNumber: '',
        contactPerson: '',
        email: '',
        phone: '',
        address: '',
        city: 'Bhopal',
        capacityKg: '150',
      });
    } finally {
      setSavingNgo(false);
    }
  };

  return (
    <div className="page-stack">
      <div className="two-col-grid">
        <section className="card">
          <div className="card-header">
            <h3>
              <Building2 size={18} /> Register Food Donor
            </h3>
          </div>
          <form onSubmit={submitDonor} className="form-stack">
            <div className="form-row">
              <div className="form-field">
                <label htmlFor="d-name">Donor / Organization Name *</label>
                <input
                  id="d-name"
                  type="text"
                  required
                  placeholder="e.g., Campus Hostel Mess"
                  value={donorForm.name}
                  onChange={(e) =>
                    setDonorForm({ ...donorForm, name: e.target.value })
                  }
                />
              </div>
              <div className="form-field">
                <label htmlFor="d-type">Organization Type *</label>
                <select
                  id="d-type"
                  value={donorForm.organizationType}
                  onChange={(e) =>
                    setDonorForm({ ...donorForm, organizationType: e.target.value })
                  }
                >
                  {DONOR_TYPES.map((t) => (
                    <option key={t} value={t}>
                      {t}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            <div className="form-row">
              <div className="form-field">
                <label htmlFor="d-email">Email *</label>
                <input
                  id="d-email"
                  type="email"
                  required
                  placeholder="contact@donor.org"
                  value={donorForm.email}
                  onChange={(e) =>
                    setDonorForm({ ...donorForm, email: e.target.value })
                  }
                />
              </div>
              <div className="form-field">
                <label htmlFor="d-phone">Phone *</label>
                <input
                  id="d-phone"
                  type="text"
                  required
                  placeholder="+91 98765 43210"
                  value={donorForm.phone}
                  onChange={(e) =>
                    setDonorForm({ ...donorForm, phone: e.target.value })
                  }
                />
              </div>
            </div>

            <div className="form-row">
              <div className="form-field">
                <label htmlFor="d-address">Pickup Address *</label>
                <input
                  id="d-address"
                  type="text"
                  required
                  placeholder="Street / Campus / Landmark"
                  value={donorForm.address}
                  onChange={(e) =>
                    setDonorForm({ ...donorForm, address: e.target.value })
                  }
                />
              </div>
              <div className="form-field">
                <label htmlFor="d-city">City *</label>
                <input
                  id="d-city"
                  type="text"
                  required
                  value={donorForm.city}
                  onChange={(e) =>
                    setDonorForm({ ...donorForm, city: e.target.value })
                  }
                />
              </div>
            </div>

            <button
              type="submit"
              className="btn btn-primary btn-block"
              disabled={savingDonor}
            >
              {savingDonor ? 'Registering Donor...' : 'Register Donor'}
            </button>
          </form>
        </section>

        <section className="card">
          <div className="card-header">
            <h3>
              <HandHeart size={18} /> Register Partner NGO
            </h3>
          </div>
          <form onSubmit={submitNgo} className="form-stack">
            <div className="form-row">
              <div className="form-field">
                <label htmlFor="n-name">NGO Name *</label>
                <input
                  id="n-name"
                  type="text"
                  required
                  placeholder="e.g., Seva Food Bank"
                  value={ngoForm.name}
                  onChange={(e) => setNgoForm({ ...ngoForm, name: e.target.value })}
                />
              </div>
              <div className="form-field">
                <label htmlFor="n-reg">Registration No. *</label>
                <input
                  id="n-reg"
                  type="text"
                  required
                  placeholder="NGO-MP-2026-001"
                  value={ngoForm.registrationNumber}
                  onChange={(e) =>
                    setNgoForm({ ...ngoForm, registrationNumber: e.target.value })
                  }
                />
              </div>
            </div>

            <div className="form-row">
              <div className="form-field">
                <label htmlFor="n-contact">Contact Person *</label>
                <input
                  id="n-contact"
                  type="text"
                  required
                  placeholder="Coordinator Name"
                  value={ngoForm.contactPerson}
                  onChange={(e) =>
                    setNgoForm({ ...ngoForm, contactPerson: e.target.value })
                  }
                />
              </div>
              <div className="form-field">
                <label htmlFor="n-cap">Daily Capacity (kg)</label>
                <input
                  id="n-cap"
                  type="number"
                  min="1"
                  value={ngoForm.capacityKg}
                  onChange={(e) =>
                    setNgoForm({ ...ngoForm, capacityKg: e.target.value })
                  }
                />
              </div>
            </div>

            <div className="form-row">
              <div className="form-field">
                <label htmlFor="n-email">Email *</label>
                <input
                  id="n-email"
                  type="email"
                  required
                  placeholder="team@ngo.org"
                  value={ngoForm.email}
                  onChange={(e) => setNgoForm({ ...ngoForm, email: e.target.value })}
                />
              </div>
              <div className="form-field">
                <label htmlFor="n-phone">Phone *</label>
                <input
                  id="n-phone"
                  type="text"
                  required
                  placeholder="+91 91234 56789"
                  value={ngoForm.phone}
                  onChange={(e) => setNgoForm({ ...ngoForm, phone: e.target.value })}
                />
              </div>
            </div>

            <div className="form-row">
              <div className="form-field">
                <label htmlFor="n-addr">Office / Kitchen Address *</label>
                <input
                  id="n-addr"
                  type="text"
                  required
                  placeholder="Area / Street"
                  value={ngoForm.address}
                  onChange={(e) =>
                    setNgoForm({ ...ngoForm, address: e.target.value })
                  }
                />
              </div>
              <div className="form-field">
                <label htmlFor="n-city">City *</label>
                <input
                  id="n-city"
                  type="text"
                  required
                  value={ngoForm.city}
                  onChange={(e) => setNgoForm({ ...ngoForm, city: e.target.value })}
                />
              </div>
            </div>

            <button
              type="submit"
              className="btn btn-primary btn-block"
              disabled={savingNgo}
            >
              {savingNgo ? 'Registering NGO...' : 'Register NGO'}
            </button>
          </form>
        </section>
      </div>

      <div className="two-col-grid">
        <section className="card">
          <div className="card-header">
            <h3>Registered Donors ({donors.length})</h3>
          </div>
          {donors.length === 0 ? (
            <p className="empty-text">No donors registered yet.</p>
          ) : (
            <div className="directory-list">
              {donors.map((d) => (
                <div key={d.id} className="directory-item">
                  <div className="directory-title">
                    <strong>{d.name}</strong>
                    <span className="category-pill">{d.organizationType}</span>
                  </div>
                  <div className="inline-meta-group">
                    <span className="inline-meta">
                      <Mail size={13} /> {d.email}
                    </span>
                    <span className="inline-meta">
                      <Phone size={13} /> {d.phone}
                    </span>
                    <span className="inline-meta">
                      <MapPin size={13} /> {d.address}, {d.city}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>

        <section className="card">
          <div className="card-header">
            <h3>Partner NGOs ({ngos.length})</h3>
          </div>
          {ngos.length === 0 ? (
            <p className="empty-text">No NGOs registered yet.</p>
          ) : (
            <div className="directory-list">
              {ngos.map((n) => (
                <div key={n.id} className="directory-item">
                  <div className="directory-title">
                    <strong>{n.name}</strong>
                    <span className="category-pill">{n.registrationNumber}</span>
                  </div>
                  <div className="muted-sm">
                    Contact: {n.contactPerson} • Capacity: {n.capacityKg || 100} kg/day
                  </div>
                  <div className="inline-meta-group">
                    <span className="inline-meta">
                      <Mail size={13} /> {n.email}
                    </span>
                    <span className="inline-meta">
                      <Phone size={13} /> {n.phone}
                    </span>
                    <span className="inline-meta">
                      <MapPin size={13} /> {n.address}, {n.city}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
