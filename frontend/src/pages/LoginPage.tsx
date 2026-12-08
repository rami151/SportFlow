import { useState, type FormEvent } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { Alert } from '../components/ui/Alert';
import { useAuth } from '../context/AuthContext';

export function LoginPage() {
  const { login, sessionExpiredNotice, clearNotice } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const from = (location.state as { from?: string } | null)?.from || '/';

  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<unknown>(null);

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    setError(null);
    clearNotice();
    if (!username.trim() || !password) {
      setError('Enter both your username (or email) and password.');
      return;
    }

    setSubmitting(true);
    try {
      await login({ username: username.trim(), password });
      navigate(from, { replace: true });
    } catch (err) {
      setError(err);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-sheet">
        <div className="auth-header">
          <span className="rail-brand-name">SportFlow</span>
          <span className="rail-brand-dot" aria-hidden="true" />
        </div>

        <div>
          <h1 style={{ fontSize: 'var(--text-lg)', fontWeight: 600 }}>Sign in</h1>
          <p style={{ fontSize: 'var(--text-sm)', color: 'var(--ink-muted)', marginTop: '4px' }}>
            Access competitions, registrations, club rosters, and live match operations.
          </p>
        </div>

        {sessionExpiredNotice && <Alert variant="warn" error={sessionExpiredNotice} onDismiss={clearNotice} />}
        {error ? <Alert variant="err" error={error} onDismiss={() => setError(null)} /> : null}

        <form onSubmit={handleSubmit} noValidate style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
          <label className="field">
            <span className="field-label">Username or email</span>
            <input
              className="input"
              type="text"
              autoComplete="username"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="organizer1 or user@sportflow.tn"
              required
            />
          </label>

          <label className="field">
            <span className="field-label">Password</span>
            <input
              className="input"
              type="password"
              autoComplete="current-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </label>

          <button type="submit" className="btn btn-primary" disabled={submitting} style={{ marginTop: '4px' }}>
            {submitting ? 'Signing in...' : 'Sign in'}
          </button>
        </form>

        <div style={{ fontSize: 'var(--text-sm)', color: 'var(--ink-muted)', textAlign: 'center' }}>
          Need an account? <Link to="/register">Register</Link>
        </div>
      </div>
    </div>
  );
}
