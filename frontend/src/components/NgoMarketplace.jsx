import React, { useMemo, useState } from 'react';
import {
  Search,
  MapPin,
  Clock,
  Scale,
  Building,
  CheckCircle2,
  Send,
  X,
} from 'lucide-react';
import {
  FOOD_TYPES,
  formatDateTime,
  getExpiryMeta,
  statusBadgeClass,
} from '../utils/formatters';

export default function NgoMarketplace({
  ngos,
  selectedNgoId,
  onSelectNgo,
  availableDonations,
  ngoRequests,
  onRequestCollection,
  onUpdateStatus,
  onGoToRegister,
}) {
  const [searchQuery, setSearchQuery] = useState('');
  const [foodTypeFilter, setFoodTypeFilter] = useState('All');
  const [modalDonation, setModalDonation] = useState(null);
  const [requestedKg, setRequestedKg] = useState('');
  const [pickupNotes, setPickupNotes] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const selectedNgo = useMemo(
    () => ngos.find((n) => String(n.id) === String(selectedNgoId)) || null,
    [ngos, selectedNgoId]
  );

  const filteredDonations = useMemo(() => {
    return availableDonations.filter((d) => {
      const matchesType =
        foodTypeFilter === 'All' ||
        d.foodType.toLowerCase() === foodTypeFilter.toLowerCase();
      const needle = searchQuery.trim().toLowerCase();
      const matchesQuery =
        !needle ||
        d.foodName.toLowerCase().includes(needle) ||
        d.pickupLocation.toLowerCase().includes(needle) ||
        d.donorName.toLowerCase().includes(needle);
      return matchesType && matchesQuery;
    });
  }, [availableDonations, foodTypeFilter, searchQuery]);

  const openRequestModal = (donation) => {
    setModalDonation(donation);
    setRequestedKg(String(donation.quantityKg));
    setPickupNotes('Volunteer pickup van ready within 30 minutes.');
  };

  const handleConfirmRequest = async (e) => {
    e.preventDefault();
    if (!selectedNgo || !modalDonation) return;
    setSubmitting(true);
    try {
      await onRequestCollection(modalDonation.id, {
        ngoId: Number(selectedNgo.id),
        requestedQuantityKg: Number(requestedKg),
        pickupNotes,
      });
      setModalDonation(null);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="page-stack">
      <section className="card selector-bar">
        <div className="selector-info">
          <h2>NGO Food Rescue Marketplace</h2>
          <p className="muted-sm">
            Browse verified surplus food donations and request collection before expiry.
          </p>
        </div>
        <div className="selector-control">
          <label htmlFor="active-ngo-select">Acting as NGO</label>
          {ngos.length === 0 ? (
            <button
              type="button"
              className="btn btn-primary btn-sm"
              onClick={onGoToRegister}
            >
              Register an NGO First
            </button>
          ) : (
            <select
              id="active-ngo-select"
              value={selectedNgoId || ''}
              onChange={(e) => onSelectNgo(e.target.value)}
            >
              {ngos.map((ngo) => (
                <option key={ngo.id} value={ngo.id}>
                  {ngo.name} ({ngo.city})
                </option>
              ))}
            </select>
          )}
        </div>
      </section>

      <section className="filter-bar">
        <div className="search-input-wrap">
          <Search size={16} />
          <input
            type="text"
            placeholder="Search by food name, donor, or pickup location..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
          />
        </div>
        <div className="chip-row">
          {['All', ...FOOD_TYPES].map((type) => (
            <button
              key={type}
              type="button"
              className={`chip ${foodTypeFilter === type ? 'active' : ''}`}
              onClick={() => setFoodTypeFilter(type)}
            >
              {type}
            </button>
          ))}
        </div>
      </section>

      <section className="cards-grid">
        {filteredDonations.length === 0 ? (
          <div className="card empty-card">
            <p className="empty-text">
              No available food donations match your current filter.
            </p>
          </div>
        ) : (
          filteredDonations.map((donation) => {
            const expiry = getExpiryMeta(donation.expiryTime);
            const alreadyRequestedByMe =
              selectedNgo &&
              (donation.requests || []).some(
                (r) =>
                  String(r.ngoId) === String(selectedNgo.id) &&
                  (r.status === 'Pending' || r.status === 'Accepted')
              );

            return (
              <article key={donation.id} className="donation-card">
                <div className="donation-card-top">
                  <span className="category-pill">{donation.foodType}</span>
                  <span className={statusBadgeClass(donation.status)}>
                    {donation.status}
                  </span>
                </div>

                <h3>{donation.foodName}</h3>
                {donation.description && (
                  <p className="donation-desc">{donation.description}</p>
                )}

                <div className="meta-list">
                  <div className="meta-item">
                    <Building size={15} />
                    <span>
                      {donation.donorName} ({donation.donorOrganizationType})
                    </span>
                  </div>
                  <div className="meta-item">
                    <Scale size={15} />
                    <span>
                      <strong>{donation.quantityKg} kg</strong> • ~
                      {donation.servingsCount || 0} servings
                    </span>
                  </div>
                  <div className="meta-item">
                    <MapPin size={15} />
                    <span>{donation.pickupLocation}</span>
                  </div>
                  <div className={`meta-item ${expiry.urgent ? 'text-urgent' : ''}`}>
                    <Clock size={15} />
                    <span>
                      Expires {formatDateTime(donation.expiryTime)} ({expiry.label})
                    </span>
                  </div>
                </div>

                <div className="donation-card-footer">
                  {alreadyRequestedByMe ? (
                    <span className="requested-note">
                      <CheckCircle2 size={16} /> Request submitted by {selectedNgo.name}
                    </span>
                  ) : (
                    <button
                      type="button"
                      className="btn btn-primary btn-block"
                      disabled={!selectedNgo || expiry.expired}
                      onClick={() => openRequestModal(donation)}
                    >
                      <Send size={15} /> Request Food Collection
                    </button>
                  )}
                </div>
              </article>
            );
          })
        )}
      </section>

      {selectedNgo && (
        <section className="card">
          <div className="card-header">
            <div>
              <h3>Collection Requests — {selectedNgo.name}</h3>
              <p className="muted-sm">
                Track approval status and confirm once food is picked up
              </p>
            </div>
          </div>

          {ngoRequests.length === 0 ? (
            <p className="empty-text">
              This NGO has not submitted any collection requests yet.
            </p>
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Food Item</th>
                    <th>Donor</th>
                    <th>Qty Requested</th>
                    <th>Pickup Location</th>
                    <th>Request Status</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {ngoRequests.map((req) => (
                    <tr key={req.id}>
                      <td>
                        <strong>{req.foodName}</strong>
                        <div className="muted-sm">{req.foodType}</div>
                      </td>
                      <td>{req.donorName}</td>
                      <td>{req.requestedQuantityKg} kg</td>
                      <td>{req.pickupLocation}</td>
                      <td>
                        <span className={statusBadgeClass(req.status)}>
                          {req.status}
                        </span>
                      </td>
                      <td>
                        {req.status === 'Accepted' ? (
                          <button
                            type="button"
                            className="btn btn-success btn-sm"
                            onClick={() =>
                              onUpdateStatus(req.donationId, {
                                status: 'Collected',
                                requestId: req.id,
                              })
                            }
                          >
                            <CheckCircle2 size={14} /> Mark Collected
                          </button>
                        ) : (
                          <span className="muted-sm">
                            {req.status === 'Pending'
                              ? 'Awaiting donor approval'
                              : formatDateTime(req.collectedAt || req.respondedAt)}
                          </span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {modalDonation && (
        <div className="modal-backdrop" role="dialog" aria-modal="true">
          <div className="modal-card">
            <div className="modal-header">
              <h3>Request Food Collection</h3>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setModalDonation(null)}
              >
                <X size={18} />
              </button>
            </div>
            <form onSubmit={handleConfirmRequest} className="form-stack">
              <div className="summary-box">
                <strong>{modalDonation.foodName}</strong>
                <div className="muted-sm">
                  Donor: {modalDonation.donorName} • Available:{' '}
                  {modalDonation.quantityKg} kg
                </div>
                <div className="muted-sm">
                  Pickup: {modalDonation.pickupLocation}
                </div>
              </div>

              <div className="form-field">
                <label htmlFor="req-qty">Quantity to Collect (kg)</label>
                <input
                  id="req-qty"
                  type="number"
                  step="0.5"
                  min="0.5"
                  max={modalDonation.quantityKg}
                  required
                  value={requestedKg}
                  onChange={(e) => setRequestedKg(e.target.value)}
                />
              </div>

              <div className="form-field">
                <label htmlFor="req-notes">Pickup Notes / ETA</label>
                <textarea
                  id="req-notes"
                  rows="3"
                  value={pickupNotes}
                  onChange={(e) => setPickupNotes(e.target.value)}
                  placeholder="Vehicle details, volunteer contact, arrival ETA..."
                />
              </div>

              <div className="modal-actions">
                <button
                  type="button"
                  className="btn btn-ghost"
                  onClick={() => setModalDonation(null)}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={submitting}
                >
                  {submitting ? 'Sending...' : 'Submit Collection Request'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
