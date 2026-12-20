import { useEffect, useState } from 'react';
import { donationApi } from '../../lib/api';
import { useToast } from '../Toast';
import EmptyState from '../EmptyState';
import { SkeletonCards } from '../Skeleton';
import useLang from '../../hooks/useLang';
import { date, money } from '../../lib/format';
import { printReport, table } from '../../lib/print';
import { orgTypeLabel, qty } from './helpers';

/** Every donation is kept as a record. A receipt opens in a clean page where the browser can print it or save it as PDF. */
export default function Receipts({ role }) {
  const toast = useToast();
  const { t } = useLang();
  const isOrg = role === 'CHARITY';
  const [list, setList] = useState(null);

  useEffect(() => { donationApi.records().then(setList).catch((e) => { toast.error(e.message); setList([]); }); /* eslint-disable-next-line */ }, []);

  const print = (r) => {
    try {
      printReport(t('Donation receipt {no}', { no: r.receiptNumber }), [
        { title: t('Details'), html: table([t('Receipt number'), t('Date')], [[r.receiptNumber, date(r.donatedOn)]]) },
        { title: t('Given by'), html: table([t('Farmer'), t('Town')], [[r.farmerName, r.farmerLocation || '-']]) },
        { title: t('Received by'), html: table([t('Organisation'), t('Type'), t('Registration number'), t('PBO number'), t('Address')],
          [[r.organisationName, t(orgTypeLabel(r.organisationType)), r.registrationNumber || '-', r.pboNumber || t('none'), r.organisationAddress || r.organisationLocation || '-']]) },
        { title: t('What was given'), html: table([t('Produce'), t('Amount'), t('Estimated value each'), t('Estimated total')],
          [[r.product, qty(r.quantity, r.unit), money(r.valuePerUnit), money(r.totalValue)]]) },
        { title: t('About tax'), text: r.taxReceipt
          ? t('This organisation has a public benefit organisation (PBO) number. A tax deduction needs a Section 18A receipt issued by the organisation itself, and only if it is approved for this. Ask them, and check with a tax practitioner. The value above is the farmer\'s own estimate.')
          : t('This is a record of your gift. It is not a tax certificate, because this organisation has not given us a PBO number.') }
      ], t('Community Giving'));
    } catch (e) { toast.error(e.message); }
  };

  if (!list) return <div className="fm-body"><SkeletonCards count={2} /></div>;
  if (!list.length) return <div className="fm-body"><EmptyState icon="≣" title="No receipts yet" text={isOrg ? 'When you confirm that produce arrived, a receipt appears here.' : 'When an organisation confirms it received your produce, your receipt appears here.'} /></div>;
  return (
    <div className="table-panel panel">
      <div className="table-wrap">
        <table>
          <thead><tr>
            <th>{t('Receipt')}</th><th>{t('Date')}</th><th>{t('Produce')}</th><th>{isOrg ? t('From') : t('To')}</th>
            <th className="right">{t('Estimated value')}</th><th />
          </tr></thead>
          <tbody>
            {list.map((r) => (
              <tr key={r.id}>
                <td><b>{r.receiptNumber}</b></td>
                <td>{date(r.donatedOn)}</td>
                <td>{qty(r.quantity, r.unit)} {r.product}</td>
                <td>{isOrg ? r.farmerName : r.organisationName}</td>
                <td className="right">{money(r.totalValue)}</td>
                <td className="right"><button className="secondary" onClick={() => print(r)}>{t('Print or save')}</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
