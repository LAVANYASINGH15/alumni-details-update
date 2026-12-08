import { useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext.jsx';

export default function Layout({ children }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/signin');
  };

  return (
    <div className="shell">
      <header className="topbar">
        <div className="brand">
          <span className="brand-mark" aria-hidden="true">A</span>
          <div>
            <strong>Academic ERP</strong>
            <span className="brand-sub">Alumni details</span>
          </div>
        </div>
        {user && (
          <div className="topbar-user">
            <div className="who">
              <span>{user.name || user.email}</span>
              <span className={`role-badge role-${user.role.toLowerCase()}`}>
                {user.role === 'ADMIN' ? 'Administrator' : 'Alumnus'}
              </span>
            </div>
            <button type="button" className="btn btn-ghost" onClick={handleLogout}>
              Sign out
            </button>
          </div>
        )}
      </header>
      <main className="content">{children}</main>
    </div>
  );
}
