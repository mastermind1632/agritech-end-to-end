import { useEffect, useMemo, useRef, useState } from 'react';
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

  return (
    <section className="panel">
      <h2>Crop and animal disease check</h2>
      <p>Take a clear, close photo in daylight. The check runs on our own server and can take a few minutes.</p>
      <p><label>Type <select value={kind} onChange={(e) => setKind(e.target.value)}>
        <option value="crop">Crop</option><option value="animal">Animal</option>
      </select></label></p>
      {camOpen ? (
        <div>
          <video ref={videoRef} autoPlay playsInline muted style={{ width: '100%', maxWidth: 480 }} />
          <p><button className="btn primary" onClick={snap}>Take photo</button>{' '}
            <button className="btn" onClick={stopCamera}>Cancel</button></p>
        </div>
      ) : (
        <p>
          <button className="btn" onClick={openCamera}>Use camera</button>{' '}
          <label className="btn">Upload photo
            <input type="file" accept="image/*" hidden onChange={(e) => setFile(e.target.files[0] || null)} />
          </label>
          <input ref={phoneCamRef} type="file" accept="image/*" capture="environment" hidden
            onChange={(e) => setFile(e.target.files[0] || null)} />
        </p>
      )}
      {preview && !camOpen && <p><img src={preview} alt="Selected" style={{ maxWidth: 240, borderRadius: 8 }} /></p>}
      <p><textarea maxLength={500} value={notes} onChange={(e) => setNotes(e.target.value)}
        placeholder="What have you noticed, and since when?" style={{ width: '100%' }} /></p>
      <button className="btn primary" disabled={!file || busy || camOpen} onClick={check}>{busy ? 'Checking… please wait' : 'Check photo'}</button>
      {error && <p role="alert">{error}</p>}
      {result && (
        <div>
          <h3>{result.problem} (confidence: {result.confidence})</h3>
          {(result.seeProfessional || result.confidence === 'low') &&
            <p role="alert"><strong>Please consult a vet or agricultural extension officer.</strong></p>}
          <p>{result.explanation}</p>
          <h4>What to do</h4>
          <ul>{result.treatment.map((s) => <li key={s}>{s}</li>)}</ul>
          <h4>Safety</h4>
          <ul>{result.safety.map((s) => <li key={s}>{s}</li>)}</ul>
          <h4>If left untreated</h4>
          <p>{result.ifUntreated}</p>
          <h4>Compare the costs (your own figures)</h4>
          <p><label>Treatment quote (R) <input type="number" min="0" value={cost} onChange={(e) => setCost(e.target.value)} /></label></p>
          <p><label>Value you could lose (R) <input type="number" min="0" value={loss} onChange={(e) => setLoss(e.target.value)} /></label></p>
          {cost && loss && <p>{Number(cost) < Number(loss)
            ? `Treatment costs R${loss - cost} less than the possible loss.`
            : 'Treatment costs as much as or more than the possible loss. Get advice before spending.'}</p>}
          <small>This is AI guidance, not a diagnosis. Follow the product label for dosage.</small>
        </div>
      )}
    </section>
  );
}
