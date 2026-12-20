import { useEffect, useState } from 'react';
import { donationApi } from '../../lib/api';
import { useToast } from '../Toast';
import Badge from '../Badge';
import EmptyState from '../EmptyState';
import { SkeletonCards } from '../Skeleton';
import useLang from '../../hooks/useLang';
import { date, money } from '../../lib/format';
import OfferDialog from './OfferDialog';
import { daysLabel, offerStatus, qty } from './helpers';

/** The farmer's own offers, and the button that starts a new one. */
export default function GiveProduce({ farmer, setPage, goTab, onChange }) {
  const toast = useToast();
  const { t } = useLang();
  const [offers, setOffers] = useState(null);
  const [dialog, setDialog] = useState(false);

  const load = () => donationApi.myOffers().then(setOffers).catch((e) => { toast.error(e.message); setOffers([]); });
  useEffect(() => { load(); /* eslint-disable-next-line */ }, []);
  const refresh = () => { load(); onChange?.(); };

  const cancel = async (o) => {
    if (!window.confirm(t('Cancel this offer? Organisations will no longer be able to collect it.'))) return;
    try { await donationApi.cancelOffer(o.id); toast.success(t('Offer cancelled.')); refresh(); } catch (e) { toast.error(e.message); }
  };
  const sell = async (o) => {
    if (!window.confirm(t('Take this off the donation list and sell it cheaper on the Farm Market instead?'))) return;
    try { await donationApi.offerToSale(o.id); toast.success(t('Listed on the Farm Market at a lower price.')); refresh(); } catch (e) { toast.error(e.message); }
  };

  return (
    <>
      <div className="head-actions" style={{ padding: '0 48px 16px' }}>
        <button className="primary" onClick={() => setDialog(true)}>{t('+ Offer produce')}</button>
      </div>
      <div className="fm-body">
        {!offers ? <SkeletonCards count={3} /> : !offers.length ? (
          <EmptyState icon="♡" title="Nothing offered yet"
            text="Got produce that will spoil before you can sell it? Offer it here. Children's homes, schools and food banks near you are told straight away."
            action="Offer produce" onAction={() => setDialog(true)} />
        ) : (
          <div className="group-grid flush">
            {offers.map((o) => {
              const [label, tone] = offerStatus(o, false);
              return (
                <article className="group-card" key={o.id}>
                  <div className="group-top"><span className="round-icon">❧</span><Badge tone={tone}>{label}</Badge></div>
                  <h2>{qty(o.quantity, o.unit)} {o.product}</h2>
                  <p className="muted">
                    {t('Worth about {value}', { value: money(o.estimatedValue) })}<br />
                    {t('Collect by {day}', { day: date(o.collectBy) })}{o.status === 'OPEN' && <> · {daysLabel(o.daysLeft)}</>}
                  </p>
                  {o.claimedByName && (
                    <p className="muted" style={{ marginTop: 8 }}>
                      {t('{name} will collect it.', { name: o.claimedByName })}
                    </p>
                  )}
                  <div className="group-foot" style={{ marginTop: 12 }}>
                    <span>{o.recordId ? <button className="link-btn" onClick={() => goTab('receipts')}>{t('See receipt')}</button> : null}</span>
                    <div className="row-wrap">
                      {o.allowedActions.includes('CANCEL') && <button className="link-btn" onClick={() => cancel(o)}>{t('Cancel')}</button>}
                      {o.allowedActions.includes('SELL_AT_DISCOUNT') && <button className="secondary" onClick={() => sell(o)}>{t('Sell it cheaper')}</button>}
                    </div>
                  </div>
                </article>
              );
            })}
          </div>
        )}
      </div>
      <OfferDialog open={dialog} farmer={farmer} setPage={setPage} onClose={() => setDialog(false)} onDone={refresh} />
    </>
  );
}
