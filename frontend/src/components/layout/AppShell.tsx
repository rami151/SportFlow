import { useEffect, useState, type ReactNode } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import {
  Activity,
  Bell,
  Building2,
  LayoutDashboard,
  LogOut,
  Menu,
  Trophy,
  Users,
  X,
} from 'lucide-react';
import { notificationsApi } from '../../api/notifications';
import { useAuth } from '../../context/AuthContext';
import { Badge } from '../ui/Badge';

const NAV_ITEMS = [
  { to: '/', label: 'Overview', icon: LayoutDashboard, end: true },
  { to: '/competitions', label: 'Competitions', icon: Trophy },
  { to: '/live', label: 'Live Matches', icon: Activity },
  { to: '/clubs', label: 'Clubs & Coaches', icon: Building2 },
  { to: '/athletes', label: 'Athletes', icon: Users },
  { to: '/notifications', label: 'Notifications', icon: Bell },
];

export function AppShell({
  title,
  actions,
  children,
}: {
  title: string;
  actions?: ReactNode;
  children: ReactNode;
}) {
  const { session, logout } = useAuth();
  const navigate = useNavigate();
  const [mobileNavOpen, setMobileNavOpen] = useState(false);
  const [unreadCount, setUnreadCount] = useState<number>(0);

  useEffect(() => {
    let active = true;
    notificationsApi
      .list({ page: 0, size: 50 })
      .then((page) => {
        if (!active) return;
        setUnreadCount(page.content.filter((item) => !item.read).length);
      })
      .catch(() => {
        // Non-blocking badge: ignore when notification-stats-service is unavailable.
      });
    return () => {
      active = false;
    };
  }, []);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="app-shell">
      {mobileNavOpen && (
        <div
          className="drawer-backdrop"
          style={{ zIndex: 45 }}
          onClick={() => setMobileNavOpen(false)}
          aria-hidden="true"
        />
      )}

      <aside className={`rail${mobileNavOpen ? ' open' : ''}`} aria-label="Primary navigation">
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: '8px' }}>
          <NavLink to="/" className="rail-brand" style={{ flex: 1 }} onClick={() => setMobileNavOpen(false)}>
            <span className="rail-brand-name">SportFlow</span>
            <span className="rail-brand-dot" aria-hidden="true" />
          </NavLink>
          {mobileNavOpen && (
            <button
              type="button"
              className="btn btn-sm mobile-menu-btn"
              onClick={() => setMobileNavOpen(false)}
              aria-label="Close navigation"
            >
              <X size={16} strokeWidth={1.75} />
            </button>
          )}
        </div>

        <nav className="rail-nav">
          {NAV_ITEMS.map(({ to, label, icon: Icon, end }) => (
            <NavLink
              key={to}
              to={to}
              end={end}
              className={({ isActive }) => `rail-link${isActive ? ' active' : ''}`}
              onClick={() => setMobileNavOpen(false)}
            >
              <span className="rail-link-inner">
                <Icon size={16} strokeWidth={1.75} />
                <span>{label}</span>
              </span>
              {to === '/notifications' && unreadCount > 0 && (
                <span className="rail-count" aria-label={`${unreadCount} unread notifications`}>
                  {unreadCount}
                </span>
              )}
            </NavLink>
          ))}
        </nav>

        <div className="rail-footer">
          <div className="rail-user-name">{session?.username}</div>
          <div className="rail-user-meta">
            <Badge tone="neutral">{session?.role ?? 'USER'}</Badge>
            <button type="button" className="btn btn-sm" onClick={handleLogout}>
              <LogOut size={13} strokeWidth={1.75} />
              <span>Sign out</span>
            </button>
          </div>
        </div>
      </aside>

      <div className="main-column">
        <header className="topbar">
          <div className="topbar-left">
            <button
              type="button"
              className="btn btn-sm mobile-menu-btn"
              onClick={() => setMobileNavOpen(true)}
              aria-label="Open navigation"
            >
              <Menu size={16} strokeWidth={1.75} />
            </button>
            <h1 className="topbar-title">{title}</h1>
          </div>
          {actions && <div className="topbar-actions">{actions}</div>}
        </header>

        <main className="page-body">{children}</main>
      </div>
    </div>
  );
}
