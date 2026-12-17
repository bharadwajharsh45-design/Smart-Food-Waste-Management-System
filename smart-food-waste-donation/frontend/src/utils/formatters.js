export const FOOD_TYPES = [
  'Cooked Meal',
  'Bakery',
  'Fruits & Vegetables',
  'Packaged Food',
  'Dairy',
  'Beverages',
];

export const DONOR_TYPES = [
  'Restaurant',
  'Hostel',
  'Hotel',
  'Event Organizer',
  'Catering',
  'Household',
];

export function formatDateTime(isoString) {
  if (!isoString) return '—';
  const date = new Date(isoString);
  if (Number.isNaN(date.getTime())) return isoString;
  return date.toLocaleString(undefined, {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function getExpiryMeta(expiryIso) {
  if (!expiryIso) return { label: 'No expiry', urgent: false, expired: false };
  const diffMs = new Date(expiryIso).getTime() - Date.now();
  if (diffMs <= 0) {
    return { label: 'Expired', urgent: true, expired: true };
  }
  const totalMinutes = Math.floor(diffMs / 60000);
  const hours = Math.floor(totalMinutes / 60);
  const minutes = totalMinutes % 60;
  if (hours < 1) {
    return { label: `${minutes}m left`, urgent: true, expired: false };
  }
  if (hours < 4) {
    return { label: `${hours}h ${minutes}m left`, urgent: true, expired: false };
  }
  if (hours < 24) {
    return { label: `${hours}h left`, urgent: false, expired: false };
  }
  const days = Math.floor(hours / 24);
  return { label: `${days}d ${hours % 24}h left`, urgent: false, expired: false };
}

export function statusBadgeClass(status) {
  const key = (status || '').toLowerCase();
  switch (key) {
    case 'available':
      return 'badge badge-available';
    case 'requested':
    case 'pending':
      return 'badge badge-requested';
    case 'accepted':
      return 'badge badge-accepted';
    case 'collected':
      return 'badge badge-collected';
    case 'rejected':
    case 'expired':
      return 'badge badge-danger';
    default:
      return 'badge';
  }
}

export function defaultExpiryInput(hoursFromNow = 6) {
  const d = new Date(Date.now() + hoursFromNow * 3600 * 1000);
  const pad = (n) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(
    d.getHours()
  )}:${pad(d.getMinutes())}`;
}
