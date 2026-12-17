import React from 'react';
import {
  PackageCheck,
  Scale,
  Utensils,
  Building2,
  HandHeart,
  Clock,
  ArrowRight,
} from 'lucide-react';
import { formatDateTime, statusBadgeClass } from '../utils/formatters';

export default function StatsDashboard({
  stats,
  donations,
  onNavigate,
}) {
  const safeStats = stats || {
    totalDonations: 0,
    availableDonations: 0,
    requestedDonations: 0,
    acceptedDonations: 0,
    collectedDonations: 0,
    expiredDonations: 0,
    totalQuantityPostedKg: 0,
    totalQuantityCollectedKg: 0,
    totalServingsSaved: 0,
    totalDonors: 0,
    totalNgos: 0,
    totalCollectionRequests: 0,
    donationsByFoodType: {},
  };

  const foodTypeEntries = Object.entries(safeStats.donationsByFoodType || {});
  const maxFoodCount = Math.max(1, ...foodTypeEntries.map(([, count]) => count));

  const collectionRate =
    safeStats.totalQuantityPostedKg > 0
      ? Math.round(
          (safeStats.totalQuantityCollectedKg / safeStats.totalQuantityPostedKg) * 100
        )
      : 0;

  return (
    <div className="page-stack">
      <section className="hero-banner">
        <div className="hero-content">
          <span className="hero-eyebrow">Zero Food Waste Initiative</span>
          <h1>Turn Surplus Meals Into Community Nourishment</h1>
          <p>
            Connect restaurants, hostels, hotels, and events directly with verified
            NGOs for timely surplus food pickup before expiry.
          </p>
          <div className="hero-cta">
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => onNavigate('donor')}
            >
              Post Surplus Food <ArrowRight size={16} />
            </button>
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => onNavigate('ngo')}
            >
              Browse Available Donations
            </button>
          </div>
        </div>
        <div className="hero-highlight">
          <div className="hero-ring">
            <div className="hero-ring-value">{collectionRate}%</div>
            <div className="hero-ring-label">Kg Rescued</div>
          </div>
          <div className="hero-highlight-meta">
            <div>
              <strong>{safeStats.totalQuantityCollectedKg} kg</strong> collected out of{' '}
              <strong>{safeStats.totalQuantityPostedKg} kg</strong> posted
            </div>
            <div className="muted-sm">
              {safeStats.totalServingsSaved} meals delivered to communities
            </div>
          </div>
        </div>
      </section>

      <section className="kpi-grid">
        <div className="kpi-card">
          <div className="kpi-icon emerald">
            <PackageCheck size={20} />
          </div>
          <div>
            <div className="kpi-label">Total Donations</div>
            <div className="kpi-value">{safeStats.totalDonations}</div>
            <div className="kpi-sub">
              {safeStats.availableDonations} available now
            </div>
          </div>
        </div>

        <div className="kpi-card">
          <div className="kpi-icon amber">
            <Scale size={20} />
          </div>
          <div>
            <div className="kpi-label">Quantity Collected</div>
            <div className="kpi-value">{safeStats.totalQuantityCollectedKg} kg</div>
            <div className="kpi-sub">
              of {safeStats.totalQuantityPostedKg} kg posted
            </div>
          </div>
        </div>

        <div className="kpi-card">
          <div className="kpi-icon teal">
            <Utensils size={20} />
          </div>
          <div>
            <div className="kpi-label">Meals Saved</div>
            <div className="kpi-value">{safeStats.totalServingsSaved}</div>
            <div className="kpi-sub">
              across {safeStats.collectedDonations} completed pickups
            </div>
          </div>
        </div>

        <div className="kpi-card">
          <div className="kpi-icon indigo">
            <Building2 size={20} />
          </div>
          <div>
            <div className="kpi-label">Active Network</div>
            <div className="kpi-value">
              {safeStats.totalDonors} / {safeStats.totalNgos}
            </div>
            <div className="kpi-sub">Donors / Registered NGOs</div>
          </div>
        </div>
      </section>

      <section className="two-col-grid">
        <div className="card">
          <div className="card-header">
            <h3>Donation Lifecycle Breakdown</h3>
            <span className="muted-sm">
              {safeStats.totalCollectionRequests} total NGO requests
            </span>
          </div>
          <div className="lifecycle-grid">
            <div className="lifecycle-tile available">
              <span className="lifecycle-num">{safeStats.availableDonations}</span>
              <span className="lifecycle-label">Available</span>
            </div>
            <div className="lifecycle-tile requested">
              <span className="lifecycle-num">{safeStats.requestedDonations}</span>
              <span className="lifecycle-label">Requested</span>
            </div>
            <div className="lifecycle-tile accepted">
              <span className="lifecycle-num">{safeStats.acceptedDonations}</span>
              <span className="lifecycle-label">Accepted</span>
            </div>
            <div className="lifecycle-tile collected">
              <span className="lifecycle-num">{safeStats.collectedDonations}</span>
              <span className="lifecycle-label">Collected</span>
            </div>
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <h3>Donations by Food Category</h3>
            <HandHeart size={18} className="icon-muted" />
          </div>
          {foodTypeEntries.length === 0 ? (
            <p className="empty-text">No donations recorded yet.</p>
          ) : (
            <div className="bar-list">
              {foodTypeEntries.map(([foodType, count]) => (
                <div key={foodType} className="bar-row">
                  <div className="bar-label-row">
                    <span>{foodType}</span>
                    <strong>{count}</strong>
                  </div>
                  <div className="bar-track">
                    <div
                      className="bar-fill"
                      style={{ width: `${Math.round((count / maxFoodCount) * 100)}%` }}
                    />
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </section>

      <section className="card">
        <div className="card-header">
          <div>
            <h3>Recent Food Donations</h3>
            <p className="muted-sm">Live feed synced from MySQL database</p>
          </div>
          <button
            type="button"
            className="btn btn-ghost btn-sm"
            onClick={() => onNavigate('ngo')}
          >
            Open Marketplace <ArrowRight size={14} />
          </button>
        </div>

        {donations.length === 0 ? (
          <p className="empty-text">
            No donations found. Visit the Donor Portal to post surplus food.
          </p>
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Food Item</th>
                  <th>Donor</th>
                  <th>Category</th>
                  <th>Qty / Servings</th>
                  <th>Pickup Location</th>
                  <th>Expiry</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {donations.slice(0, 8).map((d) => (
                  <tr key={d.id}>
                    <td>
                      <strong>{d.foodName}</strong>
                    </td>
                    <td>{d.donorName}</td>
                    <td>{d.foodType}</td>
                    <td>
                      {d.quantityKg} kg ({d.servingsCount || 0} meals)
                    </td>
                    <td>{d.pickupLocation}</td>
                    <td>
                      <span className="inline-meta">
                        <Clock size={13} />
                        {formatDateTime(d.expiryTime)}
                      </span>
                    </td>
                    <td>
                      <span className={statusBadgeClass(d.status)}>{d.status}</span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
