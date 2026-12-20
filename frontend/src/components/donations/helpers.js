import { tr } from '../../lib/i18n.js';

export const UNITS = ['kg', 'tonne', 'crate', 'bag', 'bunch', 'head', 'dozen', 'litre'];

export const ORG_TYPES = [
  ['ORPHANAGE', "Orphanage or children's home"], ['SCHOOL', 'School'], ['SHELTER', 'Shelter'],
  ['FOOD_BANK', 'Food bank or soup kitchen'], ['OTHER', 'Other community organisation']
];

export const orgTypeLabel = (type) => (ORG_TYPES.find(([v]) => v === type) || [null, 'Community organisation'])[1];

export const inDays = (n) => new Date(Date.now() + n * 86400000).toISOString().slice(0, 10);

/** "25 kg", "60 bunch": the server sends numbers like 60.00, so drop the trailing zeros. */
export const qty = (n, unit) => `${Number(n)} ${unit}`;

export function daysLabel(days) {
  if (days == null) return '';
  if (days <= 0) return tr('today');
  return tr(days === 1 ? '{n} day left' : '{n} days left', { n: days });
}

/** Asks the phone or browser where it is, so nearby organisations can be matched by distance. */
export function currentPlace() {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) { reject(new Error(tr('This device cannot share its location. Please type your town instead.'))); return; }
    navigator.geolocation.getCurrentPosition(
      (pos) => resolve({ latitude: Number(pos.coords.latitude.toFixed(5)), longitude: Number(pos.coords.longitude.toFixed(5)) }),
      () => reject(new Error(tr('We could not find your location. Please type your town instead.'))),
      { enableHighAccuracy: false, timeout: 10000 }
    );
  });
}

/** What the farmer sees as the state of an offer, in plain words. For an organisation the wording changes. */
export function offerStatus(o, asOrganisation) {
  const farmer = {
    OPEN: ['Waiting for an organisation', 'info'], CLAIMED: ['An organisation will collect it', 'warn'],
    COLLECTED: ['Donated. Thank you!', 'good'], SOLD: ['Moved to the Farm Market', 'good'],
    CANCELLED: ['Cancelled', 'neutral'], EXPIRED: ['Nobody collected it in time', 'bad']
  };
  const org = { OPEN: ['Available to collect', 'info'], CLAIMED: ['You are collecting this', 'warn'], COLLECTED: ['Received', 'good'] };
  return (asOrganisation ? org : farmer)[o.status] || [o.status, 'neutral'];
}

export const poolStatus = (s) => ({
  OPEN: ['Taking pledges', 'info'], FILLED: ['Full', 'good'], CLOSED: ['Closed', 'neutral'], EXPIRED: ['Ended', 'neutral']
}[s] || [s, 'neutral']);

export const pledgeStatus = (s) => ({
  PLEDGED: ['Promised', 'warn'], RECEIVED: ['Received', 'good'], CANCELLED: ['Cancelled', 'neutral']
}[s] || [s, 'neutral']);
