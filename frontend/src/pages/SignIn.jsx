import { Navigate, useSearchParams } from 'react-router-dom';
import { useAuth } from '../AuthContext.jsx';
import { Alert, Spinner } from '../components/ui.jsx';

const MESSAGES = {
  unregistered_user:
    'This Google account is not registered. Ask the administrator to add your email, then try again.',
  email_not_verified: 'Google could not confirm this email address. Use a verified Google account.',
  session_expired: 'Your session expired. Please sign in again.',
  login_failed: 'Sign-in did not complete. Please try again.',
};

export default function SignIn() {
  const { user, loading } = useAuth();
  const [params] = useSearchParams();
  const code = params.get('error');

  if (loading) return <Spinner />;
  if (user) return <Navigate to={user.role === 'ADMIN' ? '/admin' : '/alumni'} replace />;

  const message = code ? MESSAGES[code] || MESSAGES.login_failed : '';

  return (
    <div className="signin-wrap">
      <section className="card narrow signin-card">
        <h1>Keep your alumni record current</h1>
        <p className="muted">
          Sign in with the Google account registered with the institute to update your contact details,
          qualifications and the organisations you have worked for.
        </p>
        <Alert kind="error">{message}</Alert>
        {/* Full-page navigation: Spring Security starts the Google OAuth2 flow here. */}
        <a className="btn btn-google" href="/oauth2/authorization/google">
          <svg width="18" height="18" viewBox="0 0 48 48" aria-hidden="true">
            <path fill="#EA4335" d="M24 9.5c3.5 0 6.6 1.2 9.1 3.6l6.8-6.8C35.8 2.4 30.3 0 24 0 14.6 0 6.5 5.4 2.6 13.2l7.9 6.1C12.4 13.5 17.7 9.5 24 9.5z"/>
            <path fill="#4285F4" d="M46.5 24.5c0-1.6-.1-3.1-.4-4.5H24v9h12.7c-.6 3-2.3 5.5-4.8 7.2l7.5 5.8c4.4-4.1 7.1-10.1 7.1-17.5z"/>
            <path fill="#FBBC05" d="M10.5 28.7A14.5 14.5 0 0 1 9.5 24c0-1.6.3-3.2.8-4.7l-7.9-6.1A24 24 0 0 0 0 24c0 3.9.9 7.5 2.6 10.8l7.9-6.1z"/>
            <path fill="#34A853" d="M24 48c6.5 0 11.9-2.1 15.9-5.8l-7.5-5.8c-2.1 1.4-4.8 2.3-8.4 2.3-6.3 0-11.6-4-13.5-9.8l-7.9 6.1C6.5 42.6 14.6 48 24 48z"/>
          </svg>
          Sign in with Google
        </a>
      </section>
    </div>
  );
}
