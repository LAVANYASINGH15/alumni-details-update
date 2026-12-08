import { useState } from 'react';
import { api, parseError } from '../api.js';
import { formatDate, validateWork } from '../validators.js';
import { Alert, ConfirmModal, Field, FormModal } from './ui.jsx';

const EMPTY = { organisationId: '', position: '', joiningDate: '', leavingDate: '', current: false };

export default function WorkSection({ items, organisations, onChanged }) {
  const [form, setForm] = useState(null);
  const [editingId, setEditingId] = useState(null);
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [toDelete, setToDelete] = useState(null);
  const [deleteError, setDeleteError] = useState('');
  const [notice, setNotice] = useState('');

  const openAdd = () => {
    setEditingId(null);
    setForm(EMPTY);
    setErrors({});
    setServerError('');
  };

  const openEdit = (item) => {
    setEditingId(item.id);
    setForm({
      organisationId: String(item.organisationId),
      position: item.position,
      joiningDate: item.joiningDate,
      leavingDate: item.leavingDate || '',
      current: !item.leavingDate,
    });
    setErrors({});
    setServerError('');
  };

  const close = () => setForm(null);
  const set = (name) => (e) => setForm({ ...form, [name]: e.target.value });
  const toggleCurrent = (e) =>
    setForm({ ...form, current: e.target.checked, leavingDate: e.target.checked ? '' : form.leavingDate });

  const submit = async (e) => {
    e.preventDefault();
    const found = validateWork(form);
    setErrors(found);
    if (Object.keys(found).length) return;

    const body = {
      organisationId: Number(form.organisationId),
      position: form.position.trim(),
      joiningDate: form.joiningDate,
      leavingDate: form.current ? null : form.leavingDate,
    };
    setSubmitting(true);
    setServerError('');
    try {
      if (editingId) await api.put(`/alumni/me/organisations/${editingId}`, body);
      else await api.post('/alumni/me/organisations', body);
      setNotice(editingId ? 'Work record updated.' : 'Work record added.');
      close();
      await onChanged();
    } catch (err) {
      const parsed = parseError(err);
      setErrors(parsed.fieldErrors);
      setServerError(parsed.message);
    } finally {
      setSubmitting(false);
    }
  };

  const confirmDelete = async () => {
    setSubmitting(true);
    setDeleteError('');
    try {
      await api.delete(`/alumni/me/organisations/${toDelete.id}`);
      setToDelete(null);
      setNotice('Work record deleted.');
      await onChanged();
    } catch (err) {
      setDeleteError(parseError(err).message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <section className="card">
      <div className="section-head">
        <h2>Organisations worked / working for</h2>
        <button type="button" className="btn btn-primary" onClick={openAdd}>
          Add organisation
        </button>
      </div>

      <Alert kind="success" onClose={() => setNotice('')}>{notice}</Alert>

      {items.length === 0 ? (
        <p className="empty">Nothing here yet. Add the organisations you have worked for, including your current one.</p>
      ) : (
        <ol className="timeline">
          {items.map((item) => (
            <li key={item.id} className={item.leavingDate ? '' : 'is-current'}>
              <div className="timeline-main">
                <strong>{item.organisationName}</strong>
                <span>{item.position}</span>
                <span className="muted small">
                  {formatDate(item.joiningDate)} – {item.leavingDate ? formatDate(item.leavingDate) : 'Present'}
                </span>
              </div>
              <div className="row-actions">
                <button type="button" className="link-btn" onClick={() => openEdit(item)}>Edit</button>
                <button
                  type="button"
                  className="link-btn danger"
                  onClick={() => { setDeleteError(''); setToDelete(item); }}
                >
                  Delete
                </button>
              </div>
            </li>
          ))}
        </ol>
      )}

      {form && (
        <FormModal
          title={editingId ? 'Edit work record' : 'Add organisation'}
          onClose={close}
          onSubmit={submit}
          submitting={submitting}
          error={serverError}
        >
          <Field
            label="Organisation"
            htmlFor="organisationId"
            error={errors.organisationId}
            hint={organisations.length === 0 ? 'No organisations are available yet. Ask the administrator to add one.' : undefined}
          >
            <select id="organisationId" value={form.organisationId} onChange={set('organisationId')} autoFocus>
              <option value="">Select an organisation</option>
              {organisations.map((o) => (
                <option key={o.id} value={o.id}>{o.name}</option>
              ))}
            </select>
          </Field>
          <Field label="Position" htmlFor="position" error={errors.position}>
            <input id="position" value={form.position} onChange={set('position')} placeholder="e.g. Software Engineer" />
          </Field>
          <div className="grid-2">
            <Field label="Joining date" htmlFor="joiningDate" error={errors.joiningDate}>
              <input id="joiningDate" type="date" value={form.joiningDate} onChange={set('joiningDate')} />
            </Field>
            <Field label="Leaving date" htmlFor="leavingDate" error={errors.leavingDate}>
              <input id="leavingDate" type="date" value={form.leavingDate} onChange={set('leavingDate')} disabled={form.current} />
            </Field>
          </div>
          <label className="check">
            <input type="checkbox" checked={form.current} onChange={toggleCurrent} />
            I currently work here
          </label>
        </FormModal>
      )}

      {toDelete && (
        <ConfirmModal
          title="Delete work record"
          message={`Remove ${toDelete.position} at ${toDelete.organisationName} from your profile?`}
          onConfirm={confirmDelete}
          onClose={() => setToDelete(null)}
          busy={submitting}
          error={deleteError}
        />
      )}
    </section>
  );
}
