import { useCallback, useEffect, useState } from 'react';
import { donationApi } from '../lib/api';
import StatCard from '../components/StatCard';
import Tabs from '../components/Tabs';
import { useToast } from '../components/Toast';
import useLang from '../hooks/useLang';
import { money } from '../lib/format';
import GiveProduce from '../components/donations/GiveProduce';
import Collect from '../components/donations/Collect';
import Drives from '../components/donations/Drives';
import Receipts from '../components/donations/Receipts';
import OrganisationForm from '../components/donations/OrganisationForm';
import Approvals from '../components/donations/Approvals';

/**
 * Community Giving. Farmers give surplus produce that will not keep to approved organisations near them, or pledge
 * to drives together with other farmers. Organisations collect and run drives. Administrators approve organisations.
 */
export default function Donations({ farmer, setPage }) {
  const toast = useToast();
  const { t } = useLang();
  const role = farmer.role || 'FARMER';
  const isOrg = role === 'CHARITY';
  const isAdmin = role === 'ADMIN';
  const [tab, setTab] = useState(isOrg ? 'collect' : isAdmin ? 'approvals' : 'give');
  const [org, setOrg] = useState(isOrg ? undefined : null);
  const [summary, setSummary] = useState(null);

  const loadSummary = useCallback(() => {
    if (isAdmin) return;
    donationApi.summary().then(setSummary).catch(() => {});
  }, [isAdmin]);

  useEffect(() => {
    loadSummary();
    if (isOrg) {
      donationApi.organisation().then((o) => { setOrg(o || null); if (!o) setTab('profile'); }).catch((e) => { toast.error(e.message); setOrg(null); });
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const approved = !isOrg || !!org?.verified;
  const tabs = isOrg
    ? (approved ? [['collect', 'Produce near you'], ['drives', 'My drives'], ['receipts', 'Receipts'], ['profile', 'My organisation']] : [['profile', 'My organisation']])
    : isAdmin ? [['approvals', 'Approve organisations'], ['drives', 'Drives']]
      : [['give', 'Give produce'], ['drives', 'Community drives'], ['receipts', 'My receipts']];

  return (
    <>
      <div className="page-head">
        <div>
          <p className="eyebrow">{t('COMMUNITY GIVING')}</p>
          <h1>{isOrg ? t('Fresh food for the people you care for') : t('Give produce that will not keep')}</h1>
          <p className="muted">{isOrg
            ? t('Farmers near you share produce that would otherwise go to waste. Say you will collect it, and keep a record of every gift.')
            : t('Instead of throwing produce away, give it to a children\'s home, school, shelter or food bank near you. You get a record of every gift, and you can compare it with selling cheaper.')}</p>
        </div>
        <div className="head-actions"><Tabs value={tab} onChange={setTab} tabs={tabs} /></div>
      </div>

      {isOrg && org && !org.verified && (
        <div className="notice">{t('Your organisation is waiting for approval. We check the registration number first, so only real organisations receive produce. We will tell you as soon as it is done.')}</div>
      )}
      {isOrg && org === null && (
        <div className="notice">{t('Welcome! Tell us about your organisation so we can approve you and start sending you produce.')}</div>
      )}

      {summary && approved && !isAdmin && (
        <div className="stats">
          <StatCard label={isOrg ? 'Gifts received' : 'Gifts made'} value={summary.donations} sub="so far" icon="heart" />
          <StatCard label="Estimated value" value={money(summary.totalValue, 0)} sub="your own estimate" icon="wallet" />
          <StatCard label={isOrg ? 'Farmers who gave' : 'Organisations helped'} value={summary.counterparts} sub="different people" icon="users" />
          <StatCard label={isOrg ? 'Produce near you now' : 'Offers waiting'} value={summary.openOffers} sub={isOrg ? 'ready to collect' : 'to be collected'} icon="leaf" />
        </div>
      )}

      {tab === 'give' && !isOrg && !isAdmin && <GiveProduce farmer={farmer} setPage={setPage} goTab={setTab} onChange={loadSummary} />}
      {tab === 'collect' && isOrg && approved && <Collect onChange={loadSummary} goTab={setTab} />}
      {tab === 'drives' && <Drives role={role} onChange={loadSummary} />}
      {tab === 'receipts' && !isAdmin && <Receipts role={role} />}
      {tab === 'profile' && isOrg && org !== undefined && <OrganisationForm farmer={farmer} org={org} onSaved={(o) => { setOrg(o); loadSummary(); }} />}
      {tab === 'approvals' && isAdmin && <Approvals />}
    </>
  );
}
