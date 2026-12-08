import { useState } from 'react';
import { api, parseError } from '../api.js';
import { validateContact } from '../validators.js';
import { Alert, Field } from './ui.jsx';

export default function ContactSection({ profile, onSaved }) {
  const [editing, setEditing] = useState(false);
  const [value, setValue] = useState('');
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);

  const startEdit = () => {
    setValue(profile.contactNumber || '');
    setErrors({});
    setServerError('');
    setSaved(false);
    setEditing(true);
  };

  const submit = async (e) => {
    e.preventDefault();
    const found = validateContact(value);
    setErrors(found);
    if (Object.keys(found).length) return;

    setSaving(true);
    setServerError('');
    try {
      const res = await api.put('/alumni/me/contact', { contactNumber: value.trim() });
      onSaved(res.data);
      setEditing(false);
      setSaved(true);
    } catch (err) {
      const parsed = parseError(err);
      setErrors(parsed.fieldErrors);
      setServerError(Object.keys(parsed.fieldErrors).length ? '' : parsed.message);
    } finally {
      setSaving(false);
    }
  };

  const fullName = [profile.firstName, profile.lastName].filter(Boolean).join(' ');

  return (
    <section className="card">
      <div className="section-head">
        <h2>Contact information</h2>
        {!editing && (
          <button type="button" className="btn btn-ghost" onClick={startEdit}>
            Edit
          </button>
        )}
      </div>

      <dl className="facts">
        <div><dt>Name</dt><dd>{fullName}</dd></div>
        <div><dt>Roll number</dt><dd>{profile.rollNumber}</dd></div>
        <div><dt>Email</dt><dd>{profile.email}</dd></div>
        {!editing && (
          <div>
            <dt>Contact number</dt>
            <dd>{profile.contactNumber || <span className="muted">Not added yet</span>}</dd>
          </div>
        )}
      </dl>

      {saved && !editing && <Alert kind="success" onClose={() => setSaved(false)}>Contact number updated.</Alert>}

      {editing && (
        <form onSubmit={submit} noValidate className="inline-form">
          <Alert kind="error">{serverError}</Alert>
          <Field label="Contact number" htmlFor="contactNumber" error={errors.contactNumber} hint="10 to 13 digits, e.g. 9876543210 or +919876543210">
            <input
              id="contactNumber"
              type="tel"
              value={value}
              onChange={(e) => setValue(e.target.value)}
              autoFocus
            />
          </Field>
          <div className="actions">
            <button type="button" className="btn btn-ghost" onClick={() => setEditing(false)} disabled={saving}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Saving…' : 'Save contact number'}
            </button>
          </div>
        </form>
      )}
    </section>
  );
}
