import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { RefreshCw } from 'lucide-react';
import { competitionsApi } from '../api/competitions';
import { notificationsApi } from '../api/notifications';
import { AppShell } from '../components/layout/AppShell';
import { Alert } from '../components/ui/Alert';
import { Badge } from '../components/ui/Badge';
import { EmptyState, TableSkeleton } from '../components/ui/EmptyState';
import { useAuth } from '../context/AuthContext';
import { canManageCompetitions } from '../lib/authStorage';
import { formatUtcDate } from '../lib/format';
import type { CompetitionResponse, NotificationResponse, StatisticsResponse } from '../types/api';

export function OverviewPage() {
  const { session } = useAuth();
  const [stats, setStats] = useState<StatisticsResponse | null>(null);
  const [competitions, setCompetitions] = useState<CompetitionResponse[]>([]);
  const [notifications, setNotifications] = useState<NotificationResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<unknown>(null);

  const loadOverview = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [statsRes, compsRes, notifRes] = await Promise.all([
        notificationsApi.getStats(),
        competitionsApi.list(),
        notificationsApi.list({ page: 0, size: 6 }),
      ]);
      setStats(statsRes);
      setCompetitions(compsRes);
      setNotifications(notifRes.content);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadOverview();
  }, [loadOverview]);

  const handleMarkRead = async (id: string) => {
    try {
      const updated = await notificationsApi.markAsRead(id);
      setNotifications((prev) => prev.map((item) => (item.id === id ? updated : item)));
    } catch (err) {
      setError(err);
    }
  };

  return (
    <AppShell
      title="Competition Timing & Dispatch"
      actions={
        <>
          <button type="button" className="btn" onClick={() => void loadOverview()} disabled={loading}>
            <RefreshCw size={14} strokeWidth={1.75} />
            <span>Refresh</span>
          </button>
          {canManageCompetitions(session?.role) && (
            <Link to="/competitions?create=1" className="btn btn-primary">
              New Competition
            </Link>
          )}
        </>
      }
    >
      {error ? <Alert variant="err" error={error} onDismiss={() => setError(null)} /> : null}

      <section className="ledger-strip" aria-label="Platform statistics">
        <div className="ledger-cell">
          <div className="ledger-cell-label">Competitions Created</div>
          <div className="ledger-cell-value">{stats ? stats.competitionsCreated : '—'}</div>
        </div>
        <div className="ledger-cell">
          <div className="ledger-cell-label">Registrations Created</div>
          <div className="ledger-cell-value">{stats ? stats.registrationsCreated : '—'}</div>
        </div>
        <div className="ledger-cell">
          <div className="ledger-cell-label">Rejected Checks</div>
          <div className="ledger-cell-value">{stats ? stats.registrationsRejected : '—'}</div>
        </div>
        <div className="ledger-cell">
          <div className="ledger-cell-label">Matches Finished</div>
          <div className="ledger-cell-value">{stats ? stats.matchesFinished : '—'}</div>
        </div>
      </section>

      <div className="split-grid">
        <section className="sheet">
          <div className="sheet-header">
            <h2 className="sheet-title">Competitions Ledger</h2>
            <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
              <span className="sheet-meta">{competitions.length} total</span>
              <Link to="/competitions" className="btn btn-sm">
                View all
              </Link>
            </div>
          </div>

          {loading ? (
            <TableSkeleton rows={4} cols={5} />
          ) : competitions.length === 0 ? (
            <EmptyState
              title="No competitions created yet"
              description="Create a competition to open athlete registrations and live match scoring."
              action={
                canManageCompetitions(session?.role) ? (
                  <Link to="/competitions?create=1" className="btn btn-primary btn-sm">
                    Create Competition
                  </Link>
                ) : undefined
              }
            />
          ) : (
            <div className="table-wrap">
              <table className="ledger-table">
                <thead>
                  <tr>
                    <th>Competition</th>
                    <th>Discipline</th>
                    <th>Category</th>
                    <th>Count</th>
                    <th>State</th>
                    <th style={{ textAlign: 'right' }}>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {competitions.slice(0, 8).map((comp) => (
                    <tr key={comp.id}>
                      <td className="td-primary">
                        <Link to={`/competitions/${comp.id}`} style={{ fontWeight: 600, textDecoration: 'none' }}>
                          {comp.name}
                        </Link>
                        <div className="field-hint">{comp.location}</div>
                      </td>
                      <td data-label="Discipline">{comp.sport}</td>
                      <td data-label="Category">
                        <span className="mono">{comp.category}</span>
                      </td>
                      <td data-label="Count" className="tabular nowrap">
                        {comp.currentParticipants} / {comp.maxParticipants}
                      </td>
                      <td data-label="State">
                        <Badge>{comp.status}</Badge>
                      </td>
                      <td className="td-cell-actions">
                        <div className="td-actions">
                          <Link to={`/live?competitionId=${encodeURIComponent(comp.id)}`} className="btn btn-sm">
                            Live
                          </Link>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>

        <aside className="sheet">
          <div className="sheet-header">
            <h2 className="sheet-title">Event Dispatch Log</h2>
            <Link to="/notifications" className="btn btn-sm">
              All alerts
            </Link>
          </div>

          {loading ? (
            <div className="sheet-body">
              <div className="skeleton" style={{ marginBottom: '12px' }} />
              <div className="skeleton" style={{ marginBottom: '12px', width: '85%' }} />
              <div className="skeleton" style={{ width: '70%' }} />
            </div>
          ) : notifications.length === 0 ? (
            <EmptyState
              title="No RabbitMQ events recorded"
              description="Competition, registration, and finished match events appear here as services publish them."
            />
          ) : (
            <div>
              {notifications.map((item) => (
                <div
                  key={item.id}
                  style={{
                    padding: '13px 18px',
                    borderBottom: '1px solid var(--border-row)',
                    background: item.read ? 'transparent' : 'var(--bg-ground)',
                    display: 'flex',
                    flexDirection: 'column',
                    gap: '6px',
                  }}
                >
                  <div
                    style={{
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'space-between',
                      gap: '8px',
                      flexWrap: 'wrap',
                    }}
                  >
                    <Badge>{item.type}</Badge>
                    <span className="sheet-meta mono nowrap">{formatUtcDate(item.createdAt)}</span>
                  </div>
                  <div className="wrap-anywhere" style={{ fontSize: 'var(--text-sm)', color: 'var(--ink-primary)' }}>
                    {item.message}
                  </div>
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                    <span className="mono field-hint">{item.routingKey}</span>
                    {!item.read && (
                      <button type="button" className="btn btn-sm" onClick={() => void handleMarkRead(item.id)}>
                        Mark read
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </aside>
      </div>
    </AppShell>
  );
}
