import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Alert } from '../components/ui/Alert';
import { useAuth } from '../context/AuthContext';
import type { Role } from '../types/api';

const ROLES: { value: Role; label: string; summary: string }[] = [
  { value: 'ORGANIZER', label: 'Organizer', summary: 'Create competitions and operate live match scoring.' },
  { value: 'COACH', label: 'Coach', summary: 'Manage club rosters and submit athlete registrations.' },
  { value: 'ATHLETE', label: 'Athlete', summary: 'View competitions, registration statuses, and live scores.' },
  { value: 'ADMIN', label: 'Admin', summary: 'Full access across clubs, athletes, competitions, and audit feed.' },
];

export function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();

  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState<Role>('ORGANIZER');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<unknown>(null);

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    setError(null);
    if (username.trim().length < 3) {
      setError('Username must be at least 3 characters.');
      return;
    }
    if (!email.trim() || !email.includes('@')) {
      setError('Enter a valid email address.');
      return;
    }
    if (password.length < 6) {
      setError('Password must be at least 6 characters.');
      return;
    }

    setSubmitting(true);
    try {
      await register({
        username: username.trim(),
        email: email.trim(),
        password,
        role,
      });
      navigate('/', { replace: true });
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
          <h1 style={{ fontSize: 'var(--text-lg)', fontWeight: 600 }}>Create account</h1>
          <p style={{ fontSize: 'var(--text-sm)', color: 'var(--ink-muted)', marginTop: '4px' }}>
            Register a SportFlow user role to issue a gateway JWT session.
          </p>
        </div>

        {error ? <Alert variant="err" error={error} onDismiss={() => setError(null)} /> : null}

        <form onSubmit={handleSubmit} noValidate style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
          <label className="field">
            <span className="field-label">Username</span>
            <input
              className="input"
              type="text"
              minLength={3}
              maxLength={100}
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="min 3 characters"
              required
            />
          </label>

          <label className="field">
            <span className="field-label">Email</span>
            <input
              className="input"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="name@sportflow.tn"
              required
            />
          </label>

          <label className="field">
            <span className="field-label">Password</span>
            <input
              className="input"
              type="password"
              minLength={6}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="min 6 characters"
              required
            />
          </label>

          <label className="field">
            <span className="field-label">Role</span>
            <select className="select" value={role} onChange={(e) => setRole(e.target.value as Role)}>
              {ROLES.map((item) => (
                <option key={item.value} value={item.value}>
                  {item.label}
                </option>
              ))}
            </select>
            <span className="field-hint">{ROLES.find((item) => item.value === role)?.summary}</span>
          </label>

          <button type="submit" className="btn btn-primary" disabled={submitting} style={{ marginTop: '4px' }}>
            {submitting ? 'Creating account...' : 'Create account'}
          </button>
        </form>

        <div style={{ fontSize: 'var(--text-sm)', color: 'var(--ink-muted)', textAlign: 'center' }}>
          Already registered? <Link to="/login">Sign in</Link>
        </div>
      </div>
    </div>
  );
}
