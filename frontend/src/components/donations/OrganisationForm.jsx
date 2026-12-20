import { useEffect, useState } from 'react';
import { donationApi } from '../../lib/api';
import { useToast } from '../Toast';
import Badge from '../Badge';
import useLang from '../../hooks/useLang';
import { ORG_TYPES, currentPlace } from './helpers';

const blank = { orgType: 'ORPHANAGE', registrationNumber: '', pboNumber: '', address: '', location: '', latitude: null, longitude: null, serviceRadiusKm: 50, about: '' };

/** The organisation's own details. Until an administrator approves them it cannot be told about any produce. */
export default function OrganisationForm({ farmer, org, onSaved }) {
  const toast = useToast();
  const { t } = useLang();
  const [form, setForm] = useState({ ...blank, location: farmer.location || '' });
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (org) setForm({ ...blank, ...org, pboNumber: org.pboNumber || '', address: org.address || '', about: org.about || '' });
  }, [org]);

  const set = (name) => (e) => setForm({ ...form, [name]: e.target.value });
  const useMyPlace = async () => {
    try { const p = await currentPlace(); setForm((f) => ({ ...f, ...p })); toast.success(t('Your location was added.')); } catch (e) { toast.error(e.message); }
  };
  const save = async (e) => {
    e.preventDefault(); setError(''); setBusy(true);
    try {
      const saved = await donationApi.saveOrganisation({ ...form, serviceRadiusKm: Number(form.serviceRadiusKm) });
      onSaved(saved);
      toast.success(saved.verified ? t('Your details were saved.') : t('Saved. We will check your registration number and tell you when you are approved.'));
    } catch (err) { setError(err.message); }
    setBusy(false);
  };

  return (
    <div className="panel" style={{ margin: '0 48px 48px' }}>
      <div className="panel-head">
        <div>
          <h2>{t('Your organisation')}</h2>
          <p className="muted">{t('Farmers will see your name and town. Your registration number is only seen by our administrators.')}</p>
        </div>
        {org && <Badge tone={org.verified ? 'good' : 'warn'}>{org.verified ? 'Approved' : 'Waiting for approval'}</Badge>}
      </div>
      <form onSubmit={save}>
        <div className="form-grid">
          <label>{t('What kind of organisation are you?')}
            <select value={form.orgType} onChange={set('orgType')}>{ORG_TYPES.map(([v, l]) => <option key={v} value={v}>{t(l)}</option>)}</select>
          </label>
          <label>{t('Registration number (NPO or company)')}
            <input value={form.registrationNumber} onChange={set('registrationNumber')} maxLength={40} required />
          </label>
          <label>{t('Public benefit organisation (PBO) number, if you have one')}
            <input value={form.pboNumber} onChange={set('pboNumber')} maxLength={40} placeholder={t('Needed to give farmers a tax receipt')} />
          </label>
          <label>{t('Town or area')}
            <input value={form.location} onChange={set('location')} maxLength={150} placeholder={t('e.g. Polokwane')} required />
          </label>
          <label className="span-all">{t('Street address')}
            <input value={form.address} onChange={set('address')} maxLength={200} />
          </label>
          <label>{t('How far can you travel to collect? (km)')}
            <input type="number" min="1" max="200" value={form.serviceRadiusKm} onChange={set('serviceRadiusKm')} />
          </label>
          <div style={{ display: 'grid', alignContent: 'end' }}>
            <button type="button" className="secondary" onClick={useMyPlace}>
              {form.latitude != null ? t('Update my location') : t('Use my location')}
            </button>
          </div>
          <label className="span-all">{t('Tell farmers about the people you look after')}
            <textarea rows={3} value={form.about} onChange={set('about')} maxLength={500} />
          </label>
        </div>
        {error && <div className="error" style={{ marginBottom: 12 }}>{error}</div>}
        <button className="primary" disabled={busy}>{busy ? t('Saving...') : t('Save my details')}</button>
      </form>
    </div>
  );
}
