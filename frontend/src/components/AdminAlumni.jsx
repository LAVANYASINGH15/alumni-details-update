import { useCallback, useEffect, useState } from 'react';
import { api, parseError } from '../api.js';
import { formatDate, validateAlumniCreate } from '../validators.js';
import { Alert, ConfirmModal, Field, FormModal, Modal, Spinner } from './ui.jsx';

const EMPTY = { rollNumber: '', firstName: '', lastName: '', email: '', contactNumber: '' };

export default function AdminAlumni() {
  const [rows, setRows] = useState(null);
  const [loadError, setLoadError] = useState('');
  const [notice, setNotice] = useState('');

  const [form, setForm] = useState(null);
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const [viewing, setViewing] = useState(null);
  const [viewError, setViewError] = useState('');
  const [toDelete, setToDelete] = useState(null);
  const [deleteError, setDeleteError] = useState('');

  const load = useCallback(async () => {
    try {
      const res = await api.get('/admin/alumni');
      setRows(res.data);
      setLoadError('');
    } catch (err) {
      setLoadError(parseError(err).message);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const set = (name) => (e) => setForm({ ...form, [name]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    const found = validateAlumniCreate(form);
    setErrors(found);
    if (Object.keys(found).length) return;

    setSubmitting(true);
    setServerError('');
    try {
      await api.post('/admin/alumni', {
        rollNumber: form.rollNumber.trim(),
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim() || null,
        email: form.email.trim(),
        contactNumber: form.contactNumber.trim() || null,
      });
      setForm(null);
      setNotice('Alumnus registered. They can now sign in with that Google account.');
      await load();
    } catch (err) {
      const parsed = parseError(err);
      setErrors(parsed.fieldErrors);
      setServerError(parsed.message);
    } finally {
      setSubmitting(false);
    }
  };

  const openView = async (row) => {
    setViewError('');
    setViewing({ loading: true, summary: row });
    try {
      const res = await api.get(`/admin/alumni/${row.id}`);
      setViewing({ loading: false, summary: row, profile: res.data });
    } catch (err) {
      setViewError(parseError(err).message);
      setViewing({ loading: false, summary: row });
    }
  };

  const confirmDelete = async () => {
    setSubmitting(true);
    setDeleteError('');
    try {
      await api.delete(`/admin/alumni/${toDelete.id}`);
      setToDelete(null);
      setNotice('Alumnus removed.');
      await load();
    } catch (err) {
      setDeleteError(parseError(err).message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <section className="card">
      <div className="section-head">
        <h2>Registered alumni</h2>
        <button
          type="button"
          className="btn btn-primary"
          onClick={() => { setForm(EMPTY); setErrors({}); setServerError(''); }}
        >
          Register alumnus
        </button>
      </div>

      <Alert kind="success" onClose={() => setNotice('')}>{notice}</Alert>
      <Alert kind="error">{loadError}</Alert>

      {rows === null && !loadError && <Spinner />}
      {rows && rows.length === 0 && <p className="empty">No alumni registered yet.</p>}
      {rows && rows.length > 0 && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Name</th><th>Roll number</th><th>Email</th><th>Contact</th><th aria-label="Actions" /></tr>
            </thead>
            <tbody>
              {rows.map((r) => (
                <tr key={r.id}>
                  <td>{[r.firstName, r.lastName].filter(Boolean).join(' ')}</td>
                  <td className="nowrap">{r.rollNumber}</td>
                  <td>{r.email}</td>
                  <td className="nowrap">{r.contactNumber || <span className="muted">–</span>}</td>
                  <td className="row-actions">
                    <button type="button" className="link-btn" onClick={() => openView(r)}>View</button>
                    <button type="button" className="link-btn danger" onClick={() => { setDeleteError(''); setToDelete(r); }}>
                      Remove
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {form && (
        <FormModal
          title="Register alumnus"
          submitLabel="Register"
          onClose={() => setForm(null)}
          onSubmit={submit}
          submitting={submitting}
          error={serverError}
        >
          <div className="grid-2">
            <Field label="First name" htmlFor="firstName" error={errors.firstName}>
              <input id="firstName" value={form.firstName} onChange={set('firstName')} autoFocus />
            </Field>
            <Field label="Last name" htmlFor="lastName" error={errors.lastName}>
              <input id="lastName" value={form.lastName} onChange={set('lastName')} />
            </Field>
          </div>
          <Field label="Roll number" htmlFor="rollNumber" error={errors.rollNumber}>
            <input id="rollNumber" value={form.rollNumber} onChange={set('rollNumber')} />
          </Field>
          <Field label="Google email" htmlFor="email" error={errors.email} hint="The alumnus signs in with this account.">
            <input id="email" type="email" value={form.email} onChange={set('email')} />
          </Field>
          <Field label="Contact number (optional)" htmlFor="contactNumber" error={errors.contactNumber}>
            <input id="contactNumber" type="tel" value={form.contactNumber} onChange={set('contactNumber')} />
          </Field>
        </FormModal>
      )}

      {viewing && (
        <Modal title={[viewing.summary.firstName, viewing.summary.lastName].filter(Boolean).join(' ')} onClose={() => setViewing(null)}>
          <div className="modal-body">
            <Alert kind="error">{viewError}</Alert>
            {viewing.loading && <Spinner />}
            {viewing.profile && (
              <div className="stack small-gap">
                <p className="muted">{viewing.profile.email} · {viewing.profile.contactNumber || 'no contact number'}</p>
                <h4>Education</h4>
                {viewing.profile.education.length === 0 ? <p className="muted">None added.</p> : (
                  <ul className="plain">
                    {viewing.profile.education.map((e) => (
                      <li key={e.id}>{e.degree}, {e.collegeName} ({e.joiningYear}–{e.passingYear})</li>
                    ))}
                  </ul>
                )}
                <h4>Organisations</h4>
                {viewing.profile.organisations.length === 0 ? <p className="muted">None added.</p> : (
                  <ul className="plain">
                    {viewing.profile.organisations.map((o) => (
                      <li key={o.id}>
                        {o.position}, {o.organisationName} ({formatDate(o.joiningDate)} – {o.leavingDate ? formatDate(o.leavingDate) : 'Present'})
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            )}
          </div>
          <footer className="modal-foot">
            <button type="button" className="btn btn-ghost" onClick={() => setViewing(null)}>Close</button>
          </footer>
        </Modal>
      )}

      {toDelete && (
        <ConfirmModal
          title="Remove alumnus"
          confirmLabel="Remove"
          message={`Remove ${toDelete.firstName} ${toDelete.lastName || ''} (${toDelete.email})? Their education and work records will be deleted and they will no longer be able to sign in.`}
          onConfirm={confirmDelete}
          onClose={() => setToDelete(null)}
          busy={submitting}
          error={deleteError}
        />
      )}
    </section>
  );
}
