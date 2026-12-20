import { useEffect, useState } from 'react';
import { donationApi } from '../../lib/api';
import { useToast } from '../Toast';
import Badge from '../Badge';
import EmptyState from '../EmptyState';
import { SkeletonCards } from '../Skeleton';
import useLang from '../../hooks/useLang';
import { date } from '../../lib/format';
import { orgTypeLabel } from './helpers';

/** Administrators check the registration number of each organisation before it can receive produce. */
export default function Approvals() {
  const toast = useToast();
  const { t } = useLang();
  const [list, setList] = useState(null);

  const load = () => donationApi.adminOrganisations().then(setList).catch((e) => { toast.error(e.message); setList([]); });
  useEffect(() => { load(); /* eslint-disable-next-line */ }, []);

  const decide = async (o, approve) => {
    const note = approve ? '' : window.prompt(t('Tell them what to fix (they will see this):'), t('Please check your registration number and details.'));
    if (!approve && note === null) return;
    try {
      await donationApi.decide(o.id, { approve, note });
      toast.success(approve ? t('Organisation approved.') : t('We told them what to fix.'));
      load();
    } catch (e) { toast.error(e.message); }
  };

  if (!list) return <div className="fm-body"><SkeletonCards count={3} /></div>;
  if (!list.length) return <div className="fm-body"><EmptyState icon="♡" title="No organisations yet" text="When a children's home, school, shelter or food bank signs up it will appear here for you to approve." /></div>;
  return (
    <div className="fm-body">
      <div className="group-grid flush">
        {list.map((o) => (
          <article className="group-card" key={o.id}>
            <div className="group-top">
              <span className="round-icon">♡</span>
              <Badge tone={o.verified ? 'good' : 'warn'}>{o.verified ? 'Approved' : 'Waiting for approval'}</Badge>
            </div>
            <p className="eyebrow">{t(orgTypeLabel(o.orgType)).toUpperCase()}</p>
            <h2>{o.name}</h2>
            <p className="muted">
              {o.location}{o.contact ? ` · ${o.contact}` : ''}<br />
              {t('Registration number')}: <b>{o.registrationNumber}</b><br />
              {t('PBO number')}: <b>{o.pboNumber || t('none')}</b><br />
              {t('Registered on')} {date(o.createdAt)}
            </p>
            {o.about && <p className="muted" style={{ marginTop: 8 }}>{o.about}</p>}
            <div className="group-foot" style={{ marginTop: 12 }}>
              <span />
              <div className="row-wrap">
                {o.verified && <button className="link-btn" onClick={() => decide(o, false)}>{t('Withdraw approval')}</button>}
                {!o.verified && <button className="link-btn" onClick={() => decide(o, false)}>{t('Not yet')}</button>}
                {!o.verified && <button className="primary" onClick={() => decide(o, true)}>{t('Approve')}</button>}
              </div>
            </div>
          </article>
        ))}
      </div>
    </div>
  );
}
