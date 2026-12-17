import React, { useMemo, useState } from 'react';
import {
  PlusCircle,
  Check,
  XCircle,
  PackageCheck,
  MapPin,
  Clock,
  Phone,
} from 'lucide-react';
import {
  FOOD_TYPES,
  defaultExpiryInput,
  formatDateTime,
  statusBadgeClass,
} from '../utils/formatters';

export default function DonorPortal({
  donors,
  selectedDonorId,
  onSelectDonor,
  donations,
  onPostDonation,
  onUpdateStatus,
  onGoToRegister,
}) {
  const selectedDonor = useMemo(
    () => donors.find((d) => String(d.id) === String(selectedDonorId)) || null,
    [donors, selectedDonorId]
  );

  const [form, setForm] = useState({
    foodName: '',
    foodType: 'Cooked Meal',
    quantityKg: '',
    servingsCount: '',
    pickupLocation: '',
    expiryTime: defaultExpiryInput(6),
    description: '',
  });
  const [submitting, setSubmitting] = useState(false);

  const donorDonations = useMemo(() => {
    if (!selectedDonor) return [];
    return donations.filter((d) => String(d.donorId) === String(selectedDonor.id));
  }, [donations, selectedDonor]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!selectedDonor) return;
    setSubmitting(true);
    try {
      await onPostDonation({
        donorId: Number(selectedDonor.id),
        foodName: form.foodName,
        foodType: form.foodType,
        quantityKg: Number(form.quantityKg),
        servingsCount: form.servingsCount ? Number(form.servingsCount) : null,
        pickupLocation: form.pickupLocation || `${selectedDonor.address}, ${selectedDonor.city}`,
        expiryTime: form.expiryTime.length === 16 ? `${form.expiryTime}:00` : form.expiryTime,
        description: form.description,
      });
      setForm({
        foodName: '',
        foodType: 'Cooked Meal',
        quantityKg: '',
        servingsCount: '',
        pickupLocation: '',
        expiryTime: defaultExpiryInput(6),
        description: '',
      });
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="page-stack">
      <section className="card selector-bar">
        <div className="selector-info">
          <h2>Donor Surplus Food Portal</h2>
          <p className="muted-sm">
            Post surplus meals and review incoming NGO pickup requests.
          </p>
        </div>
        <div className="selector-control">
          <label htmlFor="active-donor-select">Acting as Donor</label>
          {donors.length === 0 ? (
            <button
              type="button"
              className="btn btn-primary btn-sm"
              onClick={onGoToRegister}
            >
              Register a Donor First
            </button>
          ) : (
            <select
              id="active-donor-select"
              value={selectedDonorId || ''}
              onChange={(e) => onSelectDonor(e.target.value)}
            >
              {donors.map((donor) => (
                <option key={donor.id} value={donor.id}>
                  {donor.name} ({donor.organizationType})
                </option>
              ))}
            </select>
          )}
        </div>
      </section>

      <div className="portal-grid">
        <section className="card">
          <div className="card-header">
            <h3>
              <PlusCircle size={18} /> Post Surplus Food
            </h3>
          </div>

          <form onSubmit={handleSubmit} className="form-stack">
            <div className="form-field">
              <label htmlFor="food-name">Food Item(s) *</label>
              <input
                id="food-name"
                type="text"
                required
                placeholder="e.g., Veg Pulao, Dal Tadka & Rotis"
                value={form.foodName}
                onChange={(e) => setForm({ ...form, foodName: e.target.value })}
              />
            </div>

            <div className="form-row">
              <div className="form-field">
                <label htmlFor="food-type">Food Type *</label>
                <select
                  id="food-type"
                  value={form.foodType}
                  onChange={(e) => setForm({ ...form, foodType: e.target.value })}
                >
                  {FOOD_TYPES.map((type) => (
                    <option key={type} value={type}>
                      {type}
                    </option>
                  ))}
                </select>
              </div>

              <div className="form-field">
                <label htmlFor="qty-kg">Quantity (kg) *</label>
                <input
                  id="qty-kg"
                  type="number"
                  step="0.5"
                  min="0.5"
                  required
                  placeholder="e.g., 15"
                  value={form.quantityKg}
                  onChange={(e) => setForm({ ...form, quantityKg: e.target.value })}
                />
              </div>
            </div>

            <div className="form-row">
              <div className="form-field">
                <label htmlFor="servings">Estimated Servings</label>
                <input
                  id="servings"
                  type="number"
                  min="1"
                  placeholder="Auto-calculated if blank"
                  value={form.servingsCount}
                  onChange={(e) =>
                    setForm({ ...form, servingsCount: e.target.value })
                  }
                />
              </div>

              <div className="form-field">
                <label htmlFor="expiry-time">Safe Consumption Expiry *</label>
                <input
                  id="expiry-time"
                  type="datetime-local"
                  required
                  value={form.expiryTime}
                  onChange={(e) => setForm({ ...form, expiryTime: e.target.value })}
                />
              </div>
            </div>

            <div className="form-field">
              <label htmlFor="pickup-location">Pickup Location *</label>
              <input
                id="pickup-location"
                type="text"
                required
                placeholder={
                  selectedDonor
                    ? `${selectedDonor.address}, ${selectedDonor.city}`
                    : 'Enter pickup gate / landmark'
                }
                value={form.pickupLocation}
                onChange={(e) =>
                  setForm({ ...form, pickupLocation: e.target.value })
                }
              />
            </div>

            <div className="form-field">
              <label htmlFor="food-desc">Packaging &amp; Storage Notes</label>
              <textarea
                id="food-desc"
                rows="2"
                placeholder="e.g., Packed in sealed insulated food containers"
                value={form.description}
                onChange={(e) => setForm({ ...form, description: e.target.value })}
              />
            </div>

            <button
              type="submit"
              className="btn btn-primary btn-block"
              disabled={!selectedDonor || submitting}
            >
              {submitting ? 'Publishing...' : 'Publish Food Donation'}
            </button>
          </form>
        </section>

        <section className="page-stack">
          <div className="card">
            <div className="card-header">
              <div>
                <h3>
                  My Donations &amp; NGO Requests{' '}
                  {selectedDonor ? `(${donorDonations.length})` : ''}
                </h3>
                <p className="muted-sm">
                  Accept or reject NGO collection requests and mark pickups collected
                </p>
              </div>
            </div>

            {donorDonations.length === 0 ? (
              <p className="empty-text">
                No donations posted by this donor yet. Use the form on the left to post
                surplus food.
              </p>
            ) : (
              <div className="donor-donation-list">
                {donorDonations.map((donation) => (
                  <div key={donation.id} className="donor-donation-item">
                    <div className="donation-card-top">
                      <div>
                        <strong>{donation.foodName}</strong>{' '}
                        <span className="category-pill">{donation.foodType}</span>
                      </div>
                      <span className={statusBadgeClass(donation.status)}>
                        {donation.status}
                      </span>
                    </div>

                    <div className="inline-meta-group">
                      <span>
                        <strong>{donation.quantityKg} kg</strong> (
                        {donation.servingsCount || 0} servings)
                      </span>
                      <span className="inline-meta">
                        <MapPin size={13} /> {donation.pickupLocation}
                      </span>
                      <span className="inline-meta">
                        <Clock size={13} /> Expires {formatDateTime(donation.expiryTime)}
                      </span>
                    </div>

                    {(donation.requests || []).length > 0 && (
                      <div className="requests-sublist">
                        <div className="sublist-title">NGO Collection Requests</div>
                        {donation.requests.map((req) => (
                          <div key={req.id} className="request-row">
                            <div className="request-row-info">
                              <div className="request-row-head">
                                <strong>{req.ngoName}</strong>
                                <span className={statusBadgeClass(req.status)}>
                                  {req.status}
                                </span>
                              </div>
                              <div className="muted-sm">
                                Requested {req.requestedQuantityKg} kg •{' '}
                                <Phone size={12} /> {req.ngoPhone}
                              </div>
                              {req.pickupNotes && (
                                <div className="request-note">"{req.pickupNotes}"</div>
                              )}
                            </div>

                            <div className="request-row-actions">
                              {req.status === 'Pending' && (
                                <>
                                  <button
                                    type="button"
                                    className="btn btn-success btn-sm"
                                    onClick={() =>
                                      onUpdateStatus(donation.id, {
                                        status: 'Accepted',
                                        requestId: req.id,
                                      })
                                    }
                                  >
                                    <Check size={14} /> Accept
                                  </button>
                                  <button
                                    type="button"
                                    className="btn btn-danger btn-sm"
                                    onClick={() =>
                                      onUpdateStatus(donation.id, {
                                        status: 'Rejected',
                                        requestId: req.id,
                                      })
                                    }
                                  >
                                    <XCircle size={14} /> Reject
                                  </button>
                                </>
                              )}

                              {req.status === 'Accepted' && (
                                <button
                                  type="button"
                                  className="btn btn-primary btn-sm"
                                  onClick={() =>
                                    onUpdateStatus(donation.id, {
                                      status: 'Collected',
                                      requestId: req.id,
                                    })
                                  }
                                >
                                  <PackageCheck size={14} /> Mark Collected
                                </button>
                              )}
                            </div>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                ))}
              </div>
            )}
          </div>
        </section>
      </div>
    </div>
  );
}
