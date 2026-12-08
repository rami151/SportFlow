import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { Plus, Trash2 } from 'lucide-react';
import { competitionsApi } from '../api/competitions';
import { AppShell } from '../components/layout/AppShell';
import { Alert } from '../components/ui/Alert';
import { Badge } from '../components/ui/Badge';
import { Drawer } from '../components/ui/Drawer';
import { EmptyState, TableSkeleton } from '../components/ui/EmptyState';
import { useAuth } from '../context/AuthContext';
import { canManageCompetitions } from '../lib/authStorage';
import { datetimeLocalToUtcIso, formatUtcDate, toDatetimeLocalValue } from '../lib/format';
import type { CompetitionResponse, CompetitionStatus } from '../types/api';

const STATUS_FILTERS: ('ALL' | CompetitionStatus)[] = ['ALL', 'OPEN', 'CLOSED', 'FINISHED'];
const CATEGORY_SUGGESTIONS = [
  'SENIOR',
  'JUNIOR',
  'VETERAN',
  'SENIOR_LIGHTWEIGHT',
  'SENIOR_MIDDLEWEIGHT',
  'SENIOR_HEAVYWEIGHT',
  'JUNIOR_LIGHTWEIGHT',
];

interface CompetitionFormState {
  name: string;
  sport: string;
  location: string;
  dateLocal: string;
  category: string;
  maxParticipants: number;
  status: CompetitionStatus;
}

const EMPTY_FORM: CompetitionFormState = {
  name: '',
  sport: 'Judo',
  location: '',
  dateLocal: toDatetimeLocalValue(undefined),
  category: 'SENIOR',
  maxParticipants: 32,
  status: 'OPEN',
};

export function CompetitionsPage() {
  const { session } = useAuth();
  const canManage = canManageCompetitions(session?.role);
  const [searchParams, setSearchParams] = useSearchParams();

  const [competitions, setCompetitions] = useState<CompetitionResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<unknown>(null);
  const [statusFilter, setStatusFilter] = useState<'ALL' | CompetitionStatus>('ALL');
  const [query, setQuery] = useState('');

  const [drawerOpen, setDrawerOpen] = useState(false);
  const [editing, setEditing] = useState<CompetitionResponse | null>(null);
  const [form, setForm] = useState<CompetitionFormState>(EMPTY_FORM);
  const [saving, setSaving] = useState(false);
  const [drawerError, setDrawerError] = useState<unknown>(null);

  const loadCompetitions = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setCompetitions(await competitionsApi.list());
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadCompetitions();
  }, [loadCompetitions]);

  useEffect(() => {
    if (searchParams.get('create') === '1' && canManage) {
      setEditing(null);
      setForm({ ...EMPTY_FORM, dateLocal: toDatetimeLocalValue(undefined) });
      setDrawerOpen(true);
      setSearchParams({}, { replace: true });
    }
  }, [searchParams, setSearchParams, canManage]);

  const openCreate = () => {
    setEditing(null);
    setDrawerError(null);
    setForm({ ...EMPTY_FORM, dateLocal: toDatetimeLocalValue(undefined) });
    setDrawerOpen(true);
  };

  const openEdit = (comp: CompetitionResponse) => {
    setEditing(comp);
    setDrawerError(null);
    setForm({
      name: comp.name,
      sport: comp.sport,
      location: comp.location,
      dateLocal: toDatetimeLocalValue(comp.date),
      category: comp.category,
      maxParticipants: comp.maxParticipants,
      status: comp.status,
    });
    setDrawerOpen(true);
  };

  const handleSave = async (event: FormEvent) => {
    event.preventDefault();
    setSaving(true);
    setDrawerError(null);
    try {
      const basePayload = {
        name: form.name.trim(),
        sport: form.sport.trim(),
        location: form.location.trim(),
        date: datetimeLocalToUtcIso(form.dateLocal),
        category: form.category.trim().toUpperCase(),
        maxParticipants: Number(form.maxParticipants),
      };
      if (editing) {
        await competitionsApi.update(editing.id, { ...basePayload, status: form.status });
      } else {
        await competitionsApi.create(basePayload);
      }
      setDrawerOpen(false);
      await loadCompetitions();
    } catch (err) {
      setDrawerError(err);
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (comp: CompetitionResponse) => {
    if (!window.confirm(`Delete competition "${comp.name}" and its registrations?`)) return;
    setError(null);
    try {
      await competitionsApi.remove(comp.id);
      setCompetitions((prev) => prev.filter((item) => item.id !== comp.id));
    } catch (err) {
      setError(err);
    }
  };

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return competitions.filter((comp) => {
      if (statusFilter !== 'ALL' && comp.status !== statusFilter) return false;
      if (!q) return true;
      return (
        comp.name.toLowerCase().includes(q) ||
        comp.sport.toLowerCase().includes(q) ||
        comp.location.toLowerCase().includes(q) ||
        comp.category.toLowerCase().includes(q)
      );
    });
  }, [competitions, statusFilter, query]);

  return (
    <AppShell
      title="Competitions"
      actions={
        canManage ? (
          <button type="button" className="btn btn-primary" onClick={openCreate}>
            <Plus size={15} strokeWidth={1.75} />
            <span>New Competition</span>
          </button>
        ) : undefined
      }
    >
      {error ? <Alert variant="err" error={error} onDismiss={() => setError(null)} /> : null}

      <div className="toolbar">
        <div className="filter-tabs" role="tablist" aria-label="Filter by status">
          {STATUS_FILTERS.map((status) => (
            <button
              key={status}
              type="button"
              role="tab"
              aria-selected={statusFilter === status}
              className={`btn btn-sm${statusFilter === status ? ' btn-ink' : ''}`}
              onClick={() => setStatusFilter(status)}
            >
              {status}
            </button>
          ))}
        </div>

        <input
          className="input"
          type="search"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Search name, sport, location, category..."
          style={{ maxWidth: '320px' }}
          aria-label="Search competitions"
        />
      </div>

      <section className="sheet">
        <div className="sheet-header">
          <h2 className="sheet-title">Scheduled Competitions</h2>
          <span className="sheet-meta">{filtered.length} shown</span>
        </div>

        {loading ? (
          <TableSkeleton rows={5} cols={6} />
        ) : filtered.length === 0 ? (
          <EmptyState
            title="No matching competitions"
            description="Adjust the status filter or create a new sporting competition."
            action={
              canManage ? (
                <button type="button" className="btn btn-primary btn-sm" onClick={openCreate}>
                  New Competition
                </button>
              ) : undefined
            }
          />
        ) : (
          <div className="table-wrap">
            <table className="ledger-table">
              <thead>
                <tr>
                  <th>Competition</th>
                  <th>Sport</th>
                  <th>Date (UTC)</th>
                  <th>Category</th>
                  <th>Capacity</th>
                  <th>Status</th>
                  <th style={{ textAlign: 'right' }}>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((comp) => (
                  <tr key={comp.id}>
                    <td className="td-primary">
                      <Link to={`/competitions/${comp.id}`} style={{ fontWeight: 600, textDecoration: 'none' }}>
                        {comp.name}
                      </Link>
                      <div className="field-hint">{comp.location}</div>
                    </td>
                    <td data-label="Sport">{comp.sport}</td>
                    <td data-label="Date (UTC)" className="mono nowrap">
                      {formatUtcDate(comp.date)}
                    </td>
                    <td data-label="Category">
                      <span className="mono">{comp.category}</span>
                    </td>
                    <td data-label="Capacity" className="tabular nowrap">
                      {comp.currentParticipants} / {comp.maxParticipants}
                    </td>
                    <td data-label="Status">
                      <Badge>{comp.status}</Badge>
                    </td>
                    <td className="td-cell-actions">
                      <div className="td-actions">
                        <Link to={`/competitions/${comp.id}`} className="btn btn-sm">
                          Open
                        </Link>
                        <Link to={`/live?competitionId=${encodeURIComponent(comp.id)}`} className="btn btn-sm">
                          Live
                        </Link>
                        {canManage && (
                          <>
                            <button type="button" className="btn btn-sm" onClick={() => openEdit(comp)}>
                              Edit
                            </button>
                            <button
                              type="button"
                              className="btn btn-sm btn-danger"
                              onClick={() => void handleDelete(comp)}
                              aria-label={`Delete ${comp.name}`}
                            >
                              <Trash2 size={13} strokeWidth={1.75} />
                            </button>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <Drawer
        open={drawerOpen}
        title={editing ? `Edit ${editing.name}` : 'Create Competition'}
        onClose={() => setDrawerOpen(false)}
      >
        {drawerError ? <Alert variant="err" error={drawerError} onDismiss={() => setDrawerError(null)} /> : null}
        <form onSubmit={handleSave} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
          <div className="form-grid">
            <label className="field form-full">
              <span className="field-label">Competition name</span>
              <input
                className="input"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                placeholder="Tunis Judo Open 2026"
                required
              />
            </label>

            <label className="field">
              <span className="field-label">Sport</span>
              <input
                className="input"
                value={form.sport}
                onChange={(e) => setForm({ ...form, sport: e.target.value })}
                placeholder="Judo"
                required
              />
            </label>

            <label className="field">
              <span className="field-label">Category</span>
              <input
                className="input"
                list="category-suggestions"
                value={form.category}
                onChange={(e) => setForm({ ...form, category: e.target.value })}
                placeholder="SENIOR"
                required
              />
              <datalist id="category-suggestions">
                {CATEGORY_SUGGESTIONS.map((cat) => (
                  <option key={cat} value={cat} />
                ))}
              </datalist>
            </label>

            <label className="field form-full">
              <span className="field-label">Location</span>
              <input
                className="input"
                value={form.location}
                onChange={(e) => setForm({ ...form, location: e.target.value })}
                placeholder="Palais des Sports, Tunis"
                required
              />
            </label>

            <label className="field">
              <span className="field-label">Scheduled date &amp; time (UTC)</span>
              <input
                className="input"
                type="datetime-local"
                value={form.dateLocal}
                onChange={(e) => setForm({ ...form, dateLocal: e.target.value })}
                required
              />
            </label>

            <label className="field">
              <span className="field-label">Max participants</span>
              <input
                className="input"
                type="number"
                min={1}
                value={form.maxParticipants}
                onChange={(e) => setForm({ ...form, maxParticipants: Number(e.target.value) })}
                required
              />
            </label>

            {editing && (
              <label className="field form-full">
                <span className="field-label">Status</span>
                <select
                  className="select"
                  value={form.status}
                  onChange={(e) => setForm({ ...form, status: e.target.value as CompetitionStatus })}
                >
                  <option value="OPEN">OPEN</option>
                  <option value="CLOSED">CLOSED</option>
                  <option value="FINISHED">FINISHED</option>
                </select>
              </label>
            )}
          </div>

          <div className="form-actions">
            <button type="button" className="btn" onClick={() => setDrawerOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Saving...' : editing ? 'Save changes' : 'Create competition'}
            </button>
          </div>
        </form>
      </Drawer>
    </AppShell>
  );
}
