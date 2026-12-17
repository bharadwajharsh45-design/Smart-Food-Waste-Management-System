const API_BASE = import.meta.env.VITE_API_BASE_URL || '/api';

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
    ...options,
  });

  const text = await response.text();
  const payload = text ? JSON.parse(text) : null;

  if (!response.ok) {
    const validationDetail = payload?.validationErrors
      ? Object.values(payload.validationErrors).join(' ')
      : '';
    const message =
      validationDetail ||
      payload?.message ||
      `Request failed with status ${response.status}`;
    throw new Error(message);
  }

  return payload;
}

export const api = {
  // Donors
  getDonors: () => request('/donors'),
  registerDonor: (data) =>
    request('/donors', { method: 'POST', body: JSON.stringify(data) }),

  // NGOs
  getNgos: () => request('/ngos'),
  registerNgo: (data) =>
    request('/ngos', { method: 'POST', body: JSON.stringify(data) }),

  // Donations
  getAllDonations: (params = {}) => {
    const qs = new URLSearchParams();
    if (params.donorId) qs.set('donorId', params.donorId);
    if (params.status && params.status !== 'All') qs.set('status', params.status);
    const suffix = qs.toString() ? `?${qs.toString()}` : '';
    return request(`/donations${suffix}`);
  },
  getAvailableDonations: (params = {}) => {
    const qs = new URLSearchParams();
    if (params.foodType && params.foodType !== 'All') qs.set('foodType', params.foodType);
    if (params.query) qs.set('query', params.query);
    const suffix = qs.toString() ? `?${qs.toString()}` : '';
    return request(`/donations/available${suffix}`);
  },
  postDonation: (data) =>
    request('/donations', { method: 'POST', body: JSON.stringify(data) }),
  requestCollection: (donationId, data) =>
    request(`/donations/${donationId}/request`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  updateDonationStatus: (donationId, data) =>
    request(`/donations/${donationId}/status`, {
      method: 'PUT',
      body: JSON.stringify(data),
    }),
  getStatistics: () => request('/donations/statistics'),

  // Collection Requests
  getNgoRequests: (ngoId) => request(`/requests/ngo/${ngoId}`),
  getAllRequests: () => request('/requests'),
};
