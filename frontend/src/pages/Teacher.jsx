import { useMemo, useState } from 'react';
import '../ai-pages.css';
import { api, FARMER_KEY } from '../lib/api';

const MONTHS = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
const day = (d) => d.toISOString().slice(0, 10);
const addWeeks = (iso, w) => { const d = new Date(`${iso}T00:00:00Z`); d.setUTCDate(d.getUTCDate() + w * 7); return day(d); };
// A 640px copy to send, and a tiny thumbnail to keep in the saved chat.
async function imageBits(file) {
  const img = await createImageBitmap(file);
  const draw = (max, type, q) => {
    const s = Math.min(1, max / Math.max(img.width, img.height));
    const c = document.createElement('canvas');
    c.width = img.width * s; c.height = img.height * s;
    c.getContext('2d').drawImage(img, 0, 0, c.width, c.height);
    return type === 'blob' ? new Promise((done) => c.toBlob(done, 'image/jpeg', q)) : c.toDataURL('image/jpeg', q);
  };
  return { blob: await draw(640, 'blob', 0.85), thumb: await draw(160, 'url', 0.6) };
}

function buildContext(e) {
  const tasks = e.tasks.map((t) => `${t.done ? 'DONE' : 'TODO'} week ${t.week}: ${t.task}`).join('; ');
  const talk = (e.chat || []).slice(-6).map((m) => `${m.role === 'teacher' ? 'Teacher' : 'Farmer'}: ${m.text}`).join(' | ');
  return `${e.crop} in ${e.location}, soil ${e.soil}. Planting date ${e.plantDate}. Today ${day(new Date())}. Plan: ${e.plan.summary} Tasks: ${tasks}. Earlier chat: ${talk}`.slice(0, 2400);
}

const rand = (n) => (Number(n) || 0).toLocaleString('en-ZA', { maximumFractionDigits: 0 });

function storeKey() {
  try { const f = JSON.parse(localStorage.getItem(FARMER_KEY) || '{}'); return `teacher_plans_${f.id || f.phone || 'me'}`; } catch { return 'teacher_plans_me'; }
}
const load = () => { try { return JSON.parse(localStorage.getItem(storeKey()) || '[]'); } catch { return []; } };
const save = (plans) => { try { localStorage.setItem(storeKey(), JSON.stringify(plans)); } catch { /* storage full */ } };

// Phone calendar reminders: one all-day event per task with an 8am alert.
function downloadReminders(entry) {
  const esc = (s) => String(s).replace(/[\\;,]/g, (c) => `\\${c}`).replace(/\n/g, ' ');
  const lines = ['BEGIN:VCALENDAR', 'VERSION:2.0', 'PRODID:-//Agritech//Teacher//EN'];
  entry.tasks.forEach((t, i) => {
    const date = addWeeks(entry.plantDate, t.week).replace(/-/g, '');
    lines.push('BEGIN:VEVENT', `UID:${entry.id}-${i}@agritech`, `DTSTAMP:${date}T000000Z`, `DTSTART;VALUE=DATE:${date}`,
      `SUMMARY:${esc(`${entry.crop}: ${t.task}`)}`, 'BEGIN:VALARM', 'ACTION:DISPLAY', `DESCRIPTION:${esc(t.task)}`, 'TRIGGER:PT8H', 'END:VALARM', 'END:VEVENT');
  });
  lines.push('END:VCALENDAR');
  const a = document.createElement('a');
  a.href = URL.createObjectURL(new Blob([lines.join('\r\n')], { type: 'text/calendar' }));
  a.download = `${entry.crop}-reminders.ics`;
  a.click();
  URL.revokeObjectURL(a.href);
}

export default function Teacher() {
  const [form, setForm] = useState({ crop: '', location: '', soil: 'unsure', month: MONTHS[new Date().getMonth()] });
  const [plans, setPlans] = useState(load);
  const [openId, setOpenId] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [note, setNote] = useState('');
  const [photo, setPhoto] = useState(null);
  const [chatBusy, setChatBusy] = useState(false);
  const [chatError, setChatError] = useState('');
  const entry = plans.find((p) => p.id === openId);
  const dueNow = entry ? entry.tasks.filter((t) => !t.done && addWeeks(entry.plantDate, t.week) <= day(new Date())) : [];
  const lastAt = entry?.chat?.length ? entry.chat[entry.chat.length - 1].at : null;
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  function update(id, patch) {
    setPlans((prev) => { const next = prev.map((p) => (p.id === id ? { ...p, ...patch } : p)); save(next); return next; });
  }

  async function checkIn() {
    setChatBusy(true); setChatError('');
    try {
      const bits = photo ? await imageBits(photo) : null;
      const mine = { role: 'farmer', text: note.trim() || '(photo)', thumb: bits?.thumb, at: Date.now() };
      const body = new FormData();
      body.append('context', buildContext(entry));
      body.append('message', note.trim());
      if (bits) body.append('photo', bits.blob, 'photo.jpg');
      const r = await api('/ai/teacher/chat', { method: 'POST', body, timeoutMs: 590000 });
      if (!r || typeof r !== 'object' || !r.reply) throw new Error('The answer came out incomplete. Please try again.');
      update(entry.id, { chat: [...(entry.chat || []), mine, { role: 'teacher', text: r.reply, steps: r.nextSteps, pro: r.seeProfessional, at: Date.now() }] });
      setNote(''); setPhoto(null);
    } catch (err) { setChatError(err.message); }
    setChatBusy(false);
  }

  async function create() {
    setBusy(true); setError('');
    try {
      const plan = await api('/ai/teacher/plan', { method: 'POST', body: JSON.stringify(form), timeoutMs: 590000 });
      if (!plan || typeof plan !== 'object' || !Array.isArray(plan.tasks)) throw new Error('The plan came out incomplete. Please try again.');
      const tasks = plan.tasks.filter((t) => t && t.task).sort((a, b) => a.week - b.week).map((t) => ({ week: Math.max(0, Number(t.week) || 0), task: t.task, done: false }));
      const e = { id: String(Date.now()), crop: form.crop, location: form.location, soil: form.soil, plantDate: day(new Date()), plan, tasks, money: {}, actual: {} };
      const next = [e, ...plans];
      setPlans(next); save(next); setOpenId(e.id);
    } catch (err) { setError(err.message); }
    setBusy(false);
  }

  const profit = (m) => (Number(m.yieldKg) || 0) * (Number(m.priceKg) || 0) - (Number(m.cost) || 0);
  const planned = useMemo(() => (entry ? profit(entry.money) : 0), [entry]);

  const today = day(new Date());
  const done = entry ? entry.tasks.filter((t) => t.done).length : 0;
  const pct = (p) => (p.tasks.length ? Math.round((p.tasks.filter((t) => t.done).length / p.tasks.length) * 100) : 0);
  const filled = (m) => m.cost && m.yieldKg && m.priceKg;
  const diff = entry && filled(entry.money) && filled(entry.actual) ? profit(entry.actual) - planned : 0;
  const when = (iso) => new Date(`${iso}T00:00:00`).toLocaleDateString('en-ZA', { day: 'numeric', month: 'short' });
  const field = (label, k, group, unit) => (
    <div className="ag-field" key={k}><label>{label}</label>
      <input type="number" min="0" inputMode="decimal" placeholder={unit} value={entry[group][k] ?? ''}
        onChange={(e) => update(entry.id, { [group]: { ...entry[group], [k]: e.target.value } })} /></div>);

  return (
    <>
      <div className="page-head"><div>
        <h1>Agritech Teacher</h1>
        <p className="muted">Tell us what you want to grow. You get a step-by-step plan, calendar reminders and a profit check. Come back later to report your progress.</p>
      </div></div>
      <div className="ag-wrap">
        <div className="ag-cols">
          <section className="panel">
            <h2>Plan a new crop</h2>
            <p className="ag-sub">The plan is a guide. Confirm it with a soil test or your extension officer.</p>
            <div className="ag-field"><label>Crop</label><input value={form.crop} onChange={set('crop')} maxLength={60} placeholder="e.g. maize" /></div>
            <div className="ag-field"><label>Your area</label><input value={form.location} onChange={set('location')} maxLength={80} placeholder="e.g. Pietermaritzburg, KwaZulu-Natal" /></div>
            <div className="ag-row">
              <div className="ag-field"><label>Soil</label><select value={form.soil} onChange={set('soil')}>
                <option value="unsure">Not sure</option><option value="sandy">Sandy</option><option value="loam">Loam</option><option value="clay">Clay</option></select></div>
              <div className="ag-field"><label>Plant in</label><select value={form.month} onChange={set('month')}>{MONTHS.map((m) => <option key={m}>{m}</option>)}</select></div>
            </div>
            <button className="primary full" disabled={busy || !form.crop.trim() || !form.location.trim()} onClick={create}>{busy ? 'Writing your plan…' : 'Make my plan'}</button>
            {busy && <p className="ag-hint">The teacher is writing your plan on this computer. It can take a few minutes, so keep this page open.</p>}
            {error && <div className="error" style={{ marginTop: 12 }}>{error}</div>}
          </section>

          <section className="panel">
            <h2>My plans</h2>
            <p className="ag-sub">Saved on this phone or computer only.</p>
            {plans.length === 0 ? (
              <div className="ag-empty"><b>No plans yet</b>Make your first plan and it will appear here, so you can compare crops.</div>
            ) : (
              <div className="ag-plans">{plans.map((p) => (
                <div key={p.id} style={{ display: 'grid', gap: 6 }}>
                  <button className={`ag-plan-card${p.id === openId ? ' on' : ''}`} onClick={() => setOpenId(p.id)}>
                    <span className="ag-plan-top"><b>{p.crop}</b><span className="ag-meta">{pct(p)}% done</span></span>
                    <span className="ag-bar"><i style={{ width: `${pct(p)}%` }} /></span>
                    <span className="ag-meta">{p.location} · Planned profit R{rand(profit(p.money))}{p.actual.yieldKg ? ` · Actual R${rand(profit(p.actual))}` : ''}</span>
                  </button>
                  <button className="ag-link" onClick={() => { const n = plans.filter((x) => x.id !== p.id); setPlans(n); save(n); if (openId === p.id) setOpenId(null); }}>Delete plan</button>
                </div>))}</div>
            )}
          </section>
        </div>

        {entry && (
          <>
            <section className="panel">
              <div className="ag-head">
                <div><h2>{entry.crop}</h2><p className="ag-sub" style={{ margin: 0 }}>{entry.location}</p></div>
                <div className="ag-chips">
                  <span className="badge good">{pct(entry)}% done</span>
                  <span className="badge info">About {entry.plan.weeksToHarvest} weeks to harvest</span>
                  {entry.soil !== 'unsure' && <span className="badge">{entry.soil} soil</span>}
                </div>
              </div>
              <p style={{ lineHeight: 1.6, fontSize: 14 }}>{entry.plan.summary}</p>
              <div className="ag-know">
                {[['When to plant', entry.plan.plantingWindow], ['Weather it needs', entry.plan.weatherNeeds], ['Watering', entry.plan.wateringPlan], ['Harvest', entry.plan.harvestTiming]].map(([t, v]) => (
                  <div key={t}><b>{t}</b><p>{v}</p></div>))}
              </div>
              <div className="ag-two">
                <div><h3>Soil and feeding</h3><ul className="ag-list">{entry.plan.soilAndFertiliser.map((s) => <li key={s}>{s}</li>)}</ul></div>
                <div><h3>Pests and diseases to watch</h3><ul className="ag-list">{entry.plan.pestsAndDiseases.map((s) => <li key={s}>{s}</li>)}</ul></div>
              </div>
              <p className="ag-hint">We never give amounts or doses. Follow the product label, a soil test or your extension officer.</p>
            </section>

            <div className="ag-cols">
              <section className="panel">
                <h2>Your calendar</h2>
                <p className="ag-sub">{done} of {entry.tasks.length} tasks done.{dueNow.length > 0 ? ` ${dueNow.length} due now.` : ''}</p>
                <div className="ag-field"><label>Planting date</label>
                  <input type="date" value={entry.plantDate} onChange={(e) => e.target.value && update(entry.id, { plantDate: e.target.value })} /></div>
                <button className="secondary full" style={{ marginBottom: 18 }} onClick={() => downloadReminders(entry)}>Add reminders to my phone calendar</button>
                <ol className="ag-timeline">{entry.tasks.map((t, i) => {
                  const date = addWeeks(entry.plantDate, t.week);
                  return (
                    <li key={i} className={t.done ? 'done' : date <= today ? 'late' : ''}>
                      <label><input type="checkbox" checked={t.done}
                        onChange={() => update(entry.id, { tasks: entry.tasks.map((x, j) => (j === i ? { ...x, done: !x.done } : x)) })} />
                        <span className="ag-when">{when(date)} · week {t.week}</span><span className="ag-what">{t.task}</span></label>
                    </li>);
                })}</ol>
              </section>

              <section className="panel">
                <h2>Will it pay?</h2>
                <p className="ag-sub">{entry.plan.yieldNote} Use your own prices and costs, or ask your buyer or extension officer.</p>
                <h3 style={{ marginTop: 6 }}>Your plan</h3>
                {field('Total cost to grow (R)', 'cost', 'money', 'R')}
                <div className="ag-row">{field('Expected harvest (kg)', 'yieldKg', 'money', 'kg')}{field('Price (R per kg)', 'priceKg', 'money', 'R')}</div>
                {filled(entry.money) && <div className="ag-stat"><span>Planned profit</span><strong>R{rand(planned)}</strong></div>}
                <h3>After harvest</h3>
                {field('Actual cost (R)', 'cost', 'actual', 'R')}
                <div className="ag-row">{field('Actual harvest (kg)', 'yieldKg', 'actual', 'kg')}{field('Actual price (R per kg)', 'priceKg', 'actual', 'R')}</div>
                {filled(entry.actual) && (
                  <div className="ag-stats">
                    <div className="ag-stat"><span>Actual profit</span><strong>R{rand(profit(entry.actual))}</strong></div>
                    {filled(entry.money) && <div className={`ag-stat ${diff >= 0 ? 'good' : 'bad'}`}><span>Compared with plan</span><strong>{diff >= 0 ? '+' : '−'}R{rand(Math.abs(diff))}</strong></div>}
                  </div>)}
              </section>
            </div>

            <section className="panel">
              <h2>Check in with your teacher</h2>
              <p className="ag-sub">{lastAt ? `Last check-in: ${Math.floor((Date.now() - lastAt) / 86400000)} days ago.` : 'No check-ins yet. Come back after a week and tell us what you did and how it looks.'}</p>
              {dueNow.length > 0 && <div className="ag-alert">Due now: {dueNow.map((t) => t.task).join('; ')}</div>}
              <div className="ag-chat">{(entry.chat || []).map((m, i) => (
                <div key={i} className={`ag-msg ${m.role === 'teacher' ? '' : 'me'}`}>
                  <div className="ag-av">{m.role === 'teacher' ? 'T' : 'Me'}</div>
                  <div className="ag-bubble">
                    <small>{m.role === 'teacher' ? 'Teacher' : 'You'} · {new Date(m.at).toLocaleDateString('en-ZA', { day: 'numeric', month: 'short' })}</small>
                    {m.thumb && <img src={m.thumb} alt="Your photo" />}
                    <div>{m.text}</div>
                    {m.steps?.length > 0 && <ul>{m.steps.map((s) => <li key={s}>{s}</li>)}</ul>}
                    {m.pro && <div className="ag-alert">Please also ask a vet or extension officer, or use Disease Check.</div>}
                  </div>
                </div>))}</div>
              <div className="ag-composer">
                <div className="ag-field" style={{ margin: 0 }}><textarea rows={3} maxLength={600} value={note} onChange={(e) => setNote(e.target.value)}
                  placeholder="What have you done since last time? What do you see now?" /></div>
                <div className="ag-actions">
                  <label className="secondary">{photo ? `Photo: ${photo.name.slice(0, 18)}` : 'Add a photo'}
                    <input type="file" accept="image/*" hidden onChange={(e) => setPhoto(e.target.files[0] || null)} /></label>
                  <button className="primary" disabled={chatBusy || (!note.trim() && !photo)} onClick={checkIn}>{chatBusy ? 'Thinking…' : 'Send update'}</button>
                </div>
                {chatBusy && <p className="ag-hint" style={{ margin: 0 }}>The teacher is reading your update. This can take a few minutes.</p>}
                {chatError && <div className="error">{chatError}</div>}
              </div>
            </section>
          </>
        )}
      </div>
    </>
  );
}
