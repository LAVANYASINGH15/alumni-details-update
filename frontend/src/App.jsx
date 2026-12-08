import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './AuthContext.jsx';
import Layout from './components/Layout.jsx';
import { Spinner } from './components/ui.jsx';
import SignIn from './pages/SignIn.jsx';
import AlumniHome from './pages/AlumniHome.jsx';
import AdminHome from './pages/AdminHome.jsx';

function homeFor(user) {
  return user.role === 'ADMIN' ? '/admin' : '/alumni';
}

/** Route guard: must be signed in, and (optionally) hold a specific role. */
function Protected({ role, children }) {
  const { user, loading } = useAuth();
  if (loading) return <Spinner />;
  if (!user) return <Navigate to="/signin" replace />;
  if (role && user.role !== role) return <Navigate to={homeFor(user)} replace />;
  return <Layout>{children}</Layout>;
}

function RootRedirect() {
  const { user, loading } = useAuth();
  if (loading) return <Spinner />;
  return <Navigate to={user ? homeFor(user) : '/signin'} replace />;
}

function NotFound() {
  return (
    <div className="signin-wrap">
      <div className="card narrow">
        <h1>Page not found</h1>
        <p className="muted">The page you are looking for does not exist.</p>
        <a className="btn btn-primary" href="/">Go to home</a>
      </div>
    </div>
  );
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<RootRedirect />} />
      <Route path="/signin" element={<SignIn />} />
      <Route path="/alumni" element={<Protected role="ALUMNI"><AlumniHome /></Protected>} />
      <Route path="/admin" element={<Protected role="ADMIN"><AdminHome /></Protected>} />
      <Route path="*" element={<NotFound />} />
    </Routes>
  );
}
