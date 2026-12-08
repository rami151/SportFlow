import { useCallback, useEffect, useState } from 'react';
import { RefreshCw } from 'lucide-react';
import { notificationsApi } from '../api/notifications';
import { AppShell } from '../components/layout/AppShell';
import { Alert } from '../components/ui/Alert';
import { Badge } from '../components/ui/Badge';
import { EmptyState, TableSkeleton } from '../components/ui/EmptyState';
import { formatUtcDate } from '../lib/format';
import type { NotificationResponse, NotificationType, PageResponse } from '../types/api';

const TYPE_FILTERS: { value: '' | NotificationType; label: string }[] = [
  { value: '', label: 'All' },
  { value: 'COMPETITION_CREATED', label: 'Competitions' },
  { value: 'REGISTRATION_CREATED', label: 'Registrations' },
  { value: 'REGISTRATION_REJECTED', label: 'Rejections' },
  { value: 'MATCH_FINISHED', label: 'Matches' },
];

export function NotificationsPage() {
  const [typeFilter, setTypeFilter] = useState<'' | NotificationType>('');
  const [pageIndex, setPageIndex] = useState(0);
  const [pageData, setPageData] = useState<PageResponse<NotificationResponse> | null>(null);
  const [expandedId, setExpandedId] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<unknown>(null);

  const loadNotifications = useCallback(async (type: '' | NotificationType, page: number) => {
    setLoading(true);
    setError(null);
    try {
      setPageData(await notificationsApi.list({ type, page, size: 20 }));
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadNotifications(typeFilter, pageIndex);
  }, [typeFilter, pageIndex, loadNotifications]);

  const handleMarkRead = async (id: string) => {
    try {
      const updated = await notificationsApi.markAsRead(id);
      setPageData((prev) =>
        prev
          ? {
              ...prev,
              content: prev.content.map((item) => (item.id === id ? updated : item)),
            }
          : prev,
      );
    } catch (err) {
      setError(err);
    }
  };

  const formatPayload = (raw: string) => {
    try {
      return JSON.stringify(JSON.parse(raw), null, 2);
    } catch {
      return raw;
    }
  };

  return (
    <AppShell
      title="Notifications & Event Audit"
      actions={
        <button type="button" className="btn" onClick={() => void loadNotifications(typeFilter, pageIndex)}>
          <RefreshCw size={14} strokeWidth={1.75} />
          <span>Refresh</span>
        </button>
      }
    >
      {error ? <Alert variant="err" error={error} onDismiss={() => setError(null)} /> : null}

      <div className="toolbar">
        <div className="filter-tabs" role="tablist" aria-label="Filter notifications by event type">
          {TYPE_FILTERS.map((item) => (
            <button
              key={item.label}
              type="button"
              role="tab"
              aria-selected={typeFilter === item.value}
              className={`btn btn-sm${typeFilter === item.value ? ' btn-ink' : ''}`}
              onClick={() => {
                setTypeFilter(item.value);
                setPageIndex(0);
              }}
            >
              {item.label}
            </button>
          ))}
        </div>

        {pageData && (
          <span className="sheet-meta tabular">
            Page {pageData.number + 1} of {Math.max(1, pageData.totalPages)} · {pageData.totalElements} events
          </span>
        )}
      </div>

      <section className="sheet">
        <div className="sheet-header">
          <h2 className="sheet-title">RabbitMQ Event Feed</h2>
          <span className="sheet-meta mono">exchange: sportflow.events</span>
        </div>

        {loading ? (
          <TableSkeleton rows={5} cols={5} />
        ) : !pageData || pageData.content.length === 0 ? (
          <EmptyState
            title="No notifications recorded"
            description="Events published by competition-service and live-service appear here in reverse chronological order."
          />
        ) : (
          <>
            <div className="table-wrap">
              <table className="ledger-table">
                <thead>
                  <tr>
                    <th>Type</th>
                    <th>Routing Key</th>
                    <th>Message</th>
                    <th>Timestamp (UTC)</th>
                    <th style={{ textAlign: 'right' }}>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {pageData.content.map((item) => (
                    <tr
                      key={item.id}
                      style={{ background: item.read ? undefined : 'var(--bg-ground)' }}
                    >
                      <td data-label="Type">
                        <Badge>{item.type}</Badge>
                      </td>
                      <td data-label="Routing Key" className="mono">
                        {item.routingKey}
                      </td>
                      <td data-label="Message" className="td-primary wrap-anywhere">
                        <div style={{ fontWeight: item.read ? 400 : 600 }}>{item.message}</div>
                        {expandedId === item.id && (
                          <pre
                            className="mono"
                            style={{
                              marginTop: '8px',
                              padding: '10px',
                              background: 'var(--bg-ground)',
                              border: '1px solid var(--border-hairline)',
                              borderRadius: 'var(--radius-sm)',
                              overflowX: 'auto',
                              fontSize: '12px',
                            }}
                          >
                            {formatPayload(item.payload)}
                          </pre>
                        )}
                      </td>
                      <td data-label="Timestamp (UTC)" className="mono nowrap">
                        {formatUtcDate(item.createdAt)}
                      </td>
                      <td className="td-cell-actions">
                        <div className="td-actions">
                          <button
                            type="button"
                            className="btn btn-sm"
                            onClick={() => setExpandedId(expandedId === item.id ? null : item.id)}
                          >
                            {expandedId === item.id ? 'Hide JSON' : 'Payload'}
                          </button>
                          {!item.read ? (
                            <button
                              type="button"
                              className="btn btn-sm btn-ink"
                              onClick={() => void handleMarkRead(item.id)}
                            >
                              Mark read
                            </button>
                          ) : (
                            <Badge tone="neutral">Read</Badge>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div
              style={{
                padding: '12px 16px',
                borderTop: '1px solid var(--border-row)',
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
              }}
            >
              <button
                type="button"
                className="btn btn-sm"
                disabled={pageData.first}
                onClick={() => setPageIndex((p) => Math.max(0, p - 1))}
              >
                Previous
              </button>
              <button
                type="button"
                className="btn btn-sm"
                disabled={pageData.last}
                onClick={() => setPageIndex((p) => p + 1)}
              >
                Next
              </button>
            </div>
          </>
        )}
      </section>
    </AppShell>
  );
}
