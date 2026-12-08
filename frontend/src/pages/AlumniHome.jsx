import { useCallback, useEffect, useState } from 'react';
import { api, parseError } from '../api.js';
import { Alert, Spinner } from '../components/ui.jsx';
import ContactSection from '../components/ContactSection.jsx';
import EducationSection from '../components/EducationSection.jsx';
import WorkSection from '../components/WorkSection.jsx';

export default function AlumniHome() {
  const [profile, setProfile] = useState(null);
  const [organisations, setOrganisations] = useState([]);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    try {
      const [p, o] = await Promise.all([api.get('/alumni/me'), api.get('/organisations')]);
      setProfile(p.data);
      setOrganisations(o.data);
      setError('');
    } catch (err) {
      setError(parseError(err).message);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  if (!profile) {
    return error ? (
      <>
        <Alert kind="error">{error}</Alert>
        <button type="button" className="btn btn-primary" onClick={load}>Try again</button>
      </>
    ) : (
      <Spinner />
    );
  }

  return (
    <div className="stack">
      <h1 className="page-title">Your alumni profile</h1>
      <Alert kind="error">{error}</Alert>
      <ContactSection profile={profile} onSaved={setProfile} />
      <EducationSection items={profile.education} onChanged={load} />
      <WorkSection items={profile.organisations} organisations={organisations} onChanged={load} />
    </div>
  );
}
