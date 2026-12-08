import { useState } from 'react';
import { api, parseError } from '../api.js';
import { validateEducation } from '../validators.js';
import { Alert, ConfirmModal, Field, FormModal } from './ui.jsx';

const EMPTY = { degree: '', collegeName: '', joiningYear: '', passingYear: '', address: '' };

export default function EducationSection({ items, onChanged }) {
  const [form, setForm] = useState(null); // null = closed, otherwise the form values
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
      degree: item.degree,
      collegeName: item.collegeName,
      joiningYear: String(item.joiningYear),
      passingYear: String(item.passingYear),
      address: item.address || '',
    });
    setErrors({});
    setServerError('');
  };

  const close = () => setForm(null);
  const set = (name) => (e) => setForm({ ...form, [name]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    const found = validateEducation(form);
    setErrors(found);
    if (Object.keys(found).length) return;

    const body = {
      degree: form.degree.trim(),
      collegeName: form.collegeName.trim(),
      joiningYear: Number(form.joiningYear),
      passingYear: Number(form.passingYear),
      address: form.address.trim() || null,
    };
    setSubmitting(true);
    setServerError('');
    try {
      if (editingId) await api.put(`/alumni/me/education/${editingId}`, body);
      else await api.post('/alumni/me/education', body);
      setNotice(editingId ? 'Qualification updated.' : 'Qualification added.');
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
      await api.delete(`/alumni/me/education/${toDelete.id}`);
      setToDelete(null);
      setNotice('Qualification deleted.');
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
        <h2>Educational qualifications</h2>
        <button type="button" className="btn btn-primary" onClick={openAdd}>
          Add qualification
        </button>
      </div>

      <Alert kind="success" onClose={() => setNotice('')}>{notice}</Alert>

      {items.length === 0 ? (
        <p className="empty">No qualifications yet. Add your degrees, starting with the most recent.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Degree</th>
                <th>Institution</th>
                <th>Years</th>
                <th aria-label="Actions" />
              </tr>
            </thead>
            <tbody>
              {items.map((item) => (
                <tr key={item.id}>
                  <td>{item.degree}</td>
                  <td>
                    {item.collegeName}
                    {item.address && <div className="muted small">{item.address}</div>}
                  </td>
                  <td className="nowrap">{item.joiningYear} – {item.passingYear}</td>
                  <td className="row-actions">
                    <button type="button" className="link-btn" onClick={() => openEdit(item)}>Edit</button>
                    <button
                      type="button"
                      className="link-btn danger"
                      onClick={() => { setDeleteError(''); setToDelete(item); }}
                    >
                      Delete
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
          title={editingId ? 'Edit qualification' : 'Add qualification'}
          onClose={close}
          onSubmit={submit}
          submitting={submitting}
          error={serverError}
        >
          <Field label="Degree" htmlFor="degree" error={errors.degree}>
            <input id="degree" value={form.degree} onChange={set('degree')} placeholder="e.g. M.Tech in Computer Science" autoFocus />
          </Field>
          <Field label="College / university" htmlFor="collegeName" error={errors.collegeName}>
            <input id="collegeName" value={form.collegeName} onChange={set('collegeName')} />
          </Field>
          <div className="grid-2">
            <Field label="Joining year" htmlFor="joiningYear" error={errors.joiningYear}>
              <input id="joiningYear" type="number" inputMode="numeric" value={form.joiningYear} onChange={set('joiningYear')} />
            </Field>
            <Field label="Passing year" htmlFor="passingYear" error={errors.passingYear}>
              <input id="passingYear" type="number" inputMode="numeric" value={form.passingYear} onChange={set('passingYear')} />
            </Field>
          </div>
          <Field label="Institution address (optional)" htmlFor="address" error={errors.address}>
            <input id="address" value={form.address} onChange={set('address')} />
          </Field>
        </FormModal>
      )}

      {toDelete && (
        <ConfirmModal
          title="Delete qualification"
          message={`Delete "${toDelete.degree}" from ${toDelete.collegeName}? This cannot be undone.`}
          onConfirm={confirmDelete}
          onClose={() => setToDelete(null)}
          busy={submitting}
          error={deleteError}
        />
      )}
    </section>
  );
}
