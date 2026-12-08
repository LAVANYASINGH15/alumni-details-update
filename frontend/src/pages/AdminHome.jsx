import { useState } from 'react';
import AdminAlumni from '../components/AdminAlumni.jsx';
import AdminOrganisations from '../components/AdminOrganisations.jsx';

export default function AdminHome() {
  const [tab, setTab] = useState('alumni');

  return (
    <div className="stack">
      <h1 className="page-title">Administration</h1>
      <div className="tabs" role="tablist">
        <button type="button" role="tab" aria-selected={tab === 'alumni'}
                className={tab === 'alumni' ? 'tab active' : 'tab'} onClick={() => setTab('alumni')}>
          Alumni
        </button>
        <button type="button" role="tab" aria-selected={tab === 'orgs'}
                className={tab === 'orgs' ? 'tab active' : 'tab'} onClick={() => setTab('orgs')}>
          Organisations
        </button>
      </div>
      {tab === 'alumni' ? <AdminAlumni /> : <AdminOrganisations />}
    </div>
  );
}
