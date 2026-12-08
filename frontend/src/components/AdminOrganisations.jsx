import { useCallback, useEffect, useState } from 'react';
import { api, parseError } from '../api.js';
import { validateOrganisation } from '../validators.js';
import { Alert, ConfirmModal, Field, FormModal, Spinner } from './ui.jsx';

const EMPTY = { name: '', address: '' };

export default function AdminOrganisations() {
  const [rows, setRows] = useState(null);
  const [loadError, setLoadError] = useState('');
  const [notice, setNotice] = useState('');

  const [form, setForm] = useState(null);
  const [editingId, setEditingId] = useState(null);
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const [toDelete, setToDelete] = useState(null);
  const [deleteError, setDeleteError] = useState('');

  const load = useCallback(async () => {
    try {
      const res = await api.get('/organisations');
      setRows(res.data);
      setLoadError('');
    } catch (err) {
      setLoadError(parseError(err).message);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const openForm = (row) => {
    setEditingId(row ? row.id : null);
    setForm(row ? { name: row.name, address: row.address || '' } : EMPTY);
    setErrors({});
    setServerError('');
  };

  const set = (name) => (e) => setForm({ ...form, [name]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    const found = validateOrganisation(form);
    setErrors(found);
    if (Object.keys(found).length) return;

    const body = { name: form.name.trim(), address: form.address.trim() || null };
    setSubmitting(true);
    setServerError('');
    try {
      if (editingId) await api.put(`/admin/organisations/${editingId}`, body);
      else await api.post('/admin/organisations', body);
      setForm(null);
      setNotice(editingId ? 'Organisation updated.' : 'Organisation added.');
      await load();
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
      await api.delete(`/admin/organisations/${toDelete.id}`);
      setToDelete(null);
      setNotice('Organisation deleted.');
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
        <h2>Organisations</h2>
        <button type="button" className="btn btn-primary" onClick={() => openForm(null)}>
          Add organisation
        </button>
      </div>
      <p className="muted small">These appear in the drop-down on every alumnus's profile.</p>

      <Alert kind="success" onClose={() => setNotice('')}>{notice}</Alert>
      <Alert kind="error">{loadError}</Alert>

      {rows === null && !loadError && <Spinner />}
      {rows && rows.length === 0 && <p className="empty">No organisations yet. Add the first one.</p>}
      {rows && rows.length > 0 && (
        <div className="table-wrap">
          <table>
            <thead><tr><th>Name</th><th>Address</th><th aria-label="Actions" /></tr></thead>
            <tbody>
              {rows.map((r) => (
                <tr key={r.id}>
                  <td>{r.name}</td>
                  <td>{r.address || <span className="muted">–</span>}</td>
                  <td className="row-actions">
                    <button type="button" className="link-btn" onClick={() => openForm(r)}>Edit</button>
                    <button type="button" className="link-btn danger" onClick={() => { setDeleteError(''); setToDelete(r); }}>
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
          title={editingId ? 'Edit organisation' : 'Add organisation'}
          onClose={() => setForm(null)}
          onSubmit={submit}
          submitting={submitting}
          error={serverError}
        >
          <Field label="Name" htmlFor="orgName" error={errors.name}>
            <input id="orgName" value={form.name} onChange={set('name')} autoFocus />
          </Field>
          <Field label="Address (optional)" htmlFor="orgAddress" error={errors.address}>
            <input id="orgAddress" value={form.address} onChange={set('address')} />
          </Field>
        </FormModal>
      )}

      {toDelete && (
        <ConfirmModal
          title="Delete organisation"
          message={`Delete "${toDelete.name}"? This is only possible if no alumnus has worked there.`}
          onConfirm={confirmDelete}
          onClose={() => setToDelete(null)}
          busy={submitting}
          error={deleteError}
        />
      )}
    </section>
  );
}
