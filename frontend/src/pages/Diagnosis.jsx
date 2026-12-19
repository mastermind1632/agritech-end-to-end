import { useEffect, useMemo, useRef, useState } from 'react';
import '../ai-pages.css';
import { api } from '../lib/api';

// Shrinks photos before upload: faster on a slow server and uses less data.
async function shrink(file) {
  const img = await createImageBitmap(file);
  const scale = Math.min(1, 640 / Math.max(img.width, img.height));
  const canvas = document.createElement('canvas');
  canvas.width = img.width * scale;
  canvas.height = img.height * scale;
  canvas.getContext('2d').drawImage(img, 0, 0, canvas.width, canvas.height);
  return new Promise((done) => canvas.toBlob(done, 'image/jpeg', 0.85));
}

export default function Diagnosis() {
  const [kind, setKind] = useState('crop');
  const [file, setFile] = useState(null);
  const [notes, setNotes] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [cost, setCost] = useState('');
  const [loss, setLoss] = useState('');
  const [camOpen, setCamOpen] = useState(false);
  const videoRef = useRef(null);
  const streamRef = useRef(null);
  const phoneCamRef = useRef(null);
  const preview = useMemo(() => (file ? URL.createObjectURL(file) : ''), [file]);
  useEffect(() => () => preview && URL.revokeObjectURL(preview), [preview]);

  function stopCamera() {
    streamRef.current?.getTracks().forEach((t) => t.stop());
    streamRef.current = null;
    setCamOpen(false);
  }
  useEffect(() => () => streamRef.current?.getTracks().forEach((t) => t.stop()), []);
  useEffect(() => { if (camOpen && videoRef.current) videoRef.current.srcObject = streamRef.current; }, [camOpen]);

  // Live camera where the browser allows it (HTTPS or localhost); otherwise the phone's own camera app.
  async function openCamera() {
    setError('');
    if (!navigator.mediaDevices?.getUserMedia) return phoneCamRef.current.click();
    try {
      streamRef.current = await navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } });
      setCamOpen(true);
    } catch { phoneCamRef.current.click(); }
  }

  function snap() {
    const v = videoRef.current;
    const canvas = document.createElement('canvas');
    canvas.width = v.videoWidth;
    canvas.height = v.videoHeight;
    canvas.getContext('2d').drawImage(v, 0, 0);
    canvas.toBlob((blob) => { setFile(new File([blob], 'camera.jpg', { type: 'image/jpeg' })); stopCamera(); }, 'image/jpeg', 0.9);
  }

  async function check() {
    setBusy(true); setError(''); setResult(null); setCost(''); setLoss('');
    try {
      const body = new FormData();
      body.append('photo', await shrink(file), 'photo.jpg');
      body.append('kind', kind);
      body.append('notes', notes);
      setResult(await api('/ai/diagnosis', { method: 'POST', body, timeoutMs: 230000 }));
    } catch (e) { setError(e.message); }
    setBusy(false);
  }

  const verdict = cost && loss ? Number(cost) < Number(loss) : null;
  return (
    <>
      <div className="page-head"><div>
        <h1>Crop and animal disease check</h1>
        <p className="muted">Photograph what looks wrong. You get the likely problem, what to do and what to watch for, in plain language.</p>
      </div></div>
      <div className="ag-wrap"><div className="ag-cols">
        <section className="panel">
          <h2>Your photo</h2>
          <p className="ag-sub">Take a clear, close photo in daylight. The check runs on this server and can take a few minutes.</p>
          <div className="ag-seg">{[['crop', 'Crop'], ['animal', 'Animal']].map(([k, label]) => (
            <button key={k} className={kind === k ? 'on' : ''} onClick={() => setKind(k)}>{label}</button>))}</div>
          <div className="ag-photo">
            {camOpen ? <video ref={videoRef} autoPlay playsInline muted />
              : preview ? <img src={preview} alt="Selected" />
              : <span>No photo yet.<br />Use the camera or upload one.</span>}
          </div>
          {camOpen ? (
            <div className="ag-actions"><button className="primary" onClick={snap}>Take photo</button><button className="secondary" onClick={stopCamera}>Cancel</button></div>
          ) : (
            <div className="ag-actions">
              <button className="secondary" onClick={openCamera}>Use camera</button>
              <label className="secondary">Upload photo
                <input type="file" accept="image/*" hidden onChange={(e) => setFile(e.target.files[0] || null)} /></label>
              <input ref={phoneCamRef} type="file" accept="image/*" capture="environment" hidden onChange={(e) => setFile(e.target.files[0] || null)} />
            </div>
          )}
          <div className="ag-field" style={{ marginTop: 14 }}><label>What have you noticed? (optional)</label>
            <textarea rows={3} maxLength={500} value={notes} onChange={(e) => setNotes(e.target.value)} placeholder="What have you noticed, and since when?" /></div>
          <button className="primary full" disabled={!file || busy || camOpen} onClick={check}>{busy ? 'Checking…' : 'Check photo'}</button>
          {busy && <p className="ag-hint">Please keep this page open while we look at your photo.</p>}
          {error && <div className="error" style={{ marginTop: 12 }}>{error}</div>}
        </section>

        <section className="panel">
          {!result ? (
            <div className="ag-empty"><b>Your result will appear here</b>You will see the likely problem, what to do, safety steps and a cost check.</div>
          ) : (
            <>
              <div className="ag-head">
                <h2>{result.problem}</h2>
                <span className={`badge ${result.confidence === 'low' ? 'bad' : 'info'}`}>{result.confidence} confidence</span>
              </div>
              {(result.seeProfessional || result.confidence === 'low') &&
                <div className="ag-alert">Please consult a vet or agricultural extension officer.</div>}
              <p style={{ lineHeight: 1.6, fontSize: 14 }}>{result.explanation}</p>
              <div className="ag-two">
                <div><h3>What to do</h3><ul className="ag-list">{result.treatment.map((s) => <li key={s}>{s}</li>)}</ul></div>
                <div><h3>Safety</h3><ul className="ag-list">{result.safety.map((s) => <li key={s}>{s}</li>)}</ul></div>
              </div>
              <h3>If left untreated</h3>
              <p style={{ margin: 0, fontSize: 14, lineHeight: 1.6 }}>{result.ifUntreated}</p>
              <h3>Is treatment worth it? (your own figures)</h3>
              <div className="ag-row">
                <div className="ag-field"><label>Treatment quote (R)</label><input type="number" min="0" inputMode="decimal" value={cost} onChange={(e) => setCost(e.target.value)} /></div>
                <div className="ag-field"><label>Value you could lose (R)</label><input type="number" min="0" inputMode="decimal" value={loss} onChange={(e) => setLoss(e.target.value)} /></div>
              </div>
              {verdict !== null && (
                <div className={`ag-stat ${verdict ? 'good' : 'bad'}`}><span>{verdict ? 'Treatment costs less than the possible loss' : 'Treatment costs as much as or more than the possible loss'}</span>
                  <strong>{verdict ? `R${loss - cost} saved` : 'Get advice first'}</strong></div>)}
              <p className="ag-hint">This is AI guidance, not a diagnosis. Follow the product label for any dose.</p>
            </>
          )}
        </section>
      </div></div>
    </>
  );
}
