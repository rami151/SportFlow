import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { Plus, Trash2 } from 'lucide-react';
import { athletesApi } from '../api/athletes';
import { clubsApi } from '../api/clubs';
import { AppShell } from '../components/layout/AppShell';
import { Alert } from '../components/ui/Alert';
import { Badge } from '../components/ui/Badge';
import { Drawer } from '../components/ui/Drawer';
import { EmptyState, TableSkeleton } from '../components/ui/EmptyState';
import { useAuth } from '../context/AuthContext';
import { athleteIdToUuid } from '../lib/athleteUuid';
import { canManageAthletes } from '../lib/authStorage';
import { inferAgeCategory, inferWeightCategory, SAMPLE_LICENSES } from '../lib/eligibility';
import type { AthleteRequest, AthleteResponse, ClubResponse } from '../types/api';

const EMPTY_ATHLETE: AthleteRequest = {
  firstName: '',
  lastName: '',
  age: 22,
  weight: 73.0,
  licenseNumber: 'LIC-1001',
  clubId: 1,
};

export function AthletesPage() {
  const { session } = useAuth();
  const canManage = canManageAthletes(session?.role);

  const [athletes, setAthletes] = useState<AthleteResponse[]>([]);
  const [clubs, setClubs] = useState<ClubResponse[]>([]);
  const [clubFilter, setClubFilter] = useState<string>('');
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<unknown>(null);

  const [drawerOpen, setDrawerOpen] = useState(false);
  const [editing, setEditing] = useState<AthleteResponse | null>(null);
  const [form, setForm] = useState<AthleteRequest>(EMPTY_ATHLETE);
  const [saving, setSaving] = useState(false);
  const [drawerError, setDrawerError] = useState<unknown>(null);

  const loadData = useCallback(async (selectedClubId: string) => {
    setLoading(true);
    setError(null);
    try {
      const parsedClubId = selectedClubId ? Number(selectedClubId) : null;
      const [athRes, clubRes] = await Promise.all([athletesApi.list(parsedClubId), clubsApi.list()]);
      setAthletes(athRes);
      setClubs(clubRes);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadData(clubFilter);
  }, [clubFilter, loadData]);

  const clubNameMap = useMemo(() => {
    const map = new Map<number, string>();
    for (const club of clubs) map.set(club.id, club.name);
    return map;
  }, [clubs]);

  const openCreate = () => {
    setEditing(null);
    setDrawerError(null);
    setForm({
      ...EMPTY_ATHLETE,
      clubId: clubs[0]?.id ?? 1,
    });
    setDrawerOpen(true);
  };

  const openEdit = (athlete: AthleteResponse) => {
    setEditing(athlete);
    setDrawerError(null);
    setForm({
      firstName: athlete.firstName,
      lastName: athlete.lastName,
      age: athlete.age,
      weight: athlete.weight,
      licenseNumber: athlete.licenseNumber,
      clubId: athlete.clubId,
    });
    setDrawerOpen(true);
  };

  const handleSave = async (event: FormEvent) => {
    event.preventDefault();
    setSaving(true);
    setDrawerError(null);
    try {
      const payload: AthleteRequest = {
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        age: Number(form.age),
        weight: Number(form.weight),
        licenseNumber: form.licenseNumber.trim(),
        clubId: Number(form.clubId),
      };
      if (editing) {
        await athletesApi.update(editing.id, payload);
      } else {
        await athletesApi.create(payload);
      }
      setDrawerOpen(false);
      await loadData(clubFilter);
    } catch (err) {
      setDrawerError(err);
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (athlete: AthleteResponse) => {
    if (!window.confirm(`Delete athlete "${athlete.firstName} ${athlete.lastName}"?`)) return;
    setError(null);
    try {
      await athletesApi.remove(athlete.id);
      setAthletes((prev) => prev.filter((item) => item.id !== athlete.id));
    } catch (err) {
      setError(err);
    }
  };

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return athletes;
    return athletes.filter(
      (a) =>
        `${a.firstName} ${a.lastName}`.toLowerCase().includes(q) ||
        a.licenseNumber.toLowerCase().includes(q) ||
        a.ageCategory.toLowerCase().includes(q) ||
        a.weightCategory.toLowerCase().includes(q),
    );
  }, [athletes, query]);

  const previewAgeCat = inferAgeCategory(form.age);
  const previewWeightCat = inferWeightCategory(form.weight);

  return (
    <AppShell
      title="Athletes"
      actions={
        canManage ? (
          <button type="button" className="btn btn-primary" onClick={openCreate}>
            <Plus size={15} strokeWidth={1.75} />
            <span>Register Athlete</span>
          </button>
        ) : undefined
      }
    >
      {error ? <Alert variant="err" error={error} onDismiss={() => setError(null)} /> : null}

      <div className="toolbar">
        <select
          className="select"
          style={{ maxWidth: '280px' }}
          value={clubFilter}
          onChange={(e) => setClubFilter(e.target.value)}
          aria-label="Filter by club"
        >
          <option value="">All clubs</option>
          {clubs.map((club) => (
            <option key={club.id} value={club.id}>
              {club.name} ({club.city})
            </option>
          ))}
        </select>

        <input
          className="input"
          type="search"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Search name, license, category..."
          style={{ maxWidth: '300px' }}
          aria-label="Search athletes"
        />
      </div>

      <section className="sheet">
        <div className="sheet-header">
          <h2 className="sheet-title">Athlete Directory</h2>
          <span className="sheet-meta">{filtered.length} athletes</span>
        </div>

        {loading ? (
          <TableSkeleton rows={5} cols={6} />
        ) : filtered.length === 0 ? (
          <EmptyState
            title="No athletes found"
            description="Create an athlete record linked to a club to register them in competitions."
            action={
              canManage ? (
                <button type="button" className="btn btn-primary btn-sm" onClick={openCreate}>
                  Register Athlete
                </button>
              ) : undefined
            }
          />
        ) : (
          <div className="table-wrap">
            <table className="ledger-table">
              <thead>
                <tr>
                  <th>Athlete</th>
                  <th>Club</th>
                  <th>Age &amp; Bracket</th>
                  <th>Weight &amp; Class</th>
                  <th>License</th>
                  {canManage && <th style={{ textAlign: 'right' }}>Actions</th>}
                </tr>
              </thead>
              <tbody>
                {filtered.map((athlete) => (
                  <tr key={athlete.id}>
                    <td className="td-primary">
                      <strong>
                        {athlete.firstName} {athlete.lastName}
                      </strong>
                      <div className="mono field-hint" title={`Registration UUID: ${athleteIdToUuid(athlete.id)}`}>
                        ID #{athlete.id}
                      </div>
                    </td>
                    <td data-label="Club">{clubNameMap.get(athlete.clubId) ?? `Club #${athlete.clubId}`}</td>
                    <td data-label="Age & Bracket" className="tabular nowrap">
                      {athlete.age} yrs <Badge tone="neutral">{athlete.ageCategory}</Badge>
                    </td>
                    <td data-label="Weight & Class" className="tabular nowrap">
                      {athlete.weight.toFixed(1)} kg <Badge tone="neutral">{athlete.weightCategory}</Badge>
                    </td>
                    <td data-label="License" className="mono nowrap">
                      {athlete.licenseNumber}
                    </td>
                    {canManage && (
                      <td className="td-cell-actions">
                        <div className="td-actions">
                          <button type="button" className="btn btn-sm" onClick={() => openEdit(athlete)}>
                            Edit
                          </button>
                          <button
                            type="button"
                            className="btn btn-sm btn-danger"
                            onClick={() => void handleDelete(athlete)}
                            aria-label={`Delete ${athlete.firstName} ${athlete.lastName}`}
                          >
                            <Trash2 size={13} strokeWidth={1.75} />
                          </button>
                        </div>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <Drawer
        open={drawerOpen}
        title={editing ? `Edit ${editing.firstName} ${editing.lastName}` : 'Add Athlete'}
        onClose={() => setDrawerOpen(false)}
      >
        {drawerError ? <Alert variant="err" error={drawerError} onDismiss={() => setDrawerError(null)} /> : null}
        <form onSubmit={handleSave} style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
          <div className="form-grid">
            <label className="field">
              <span className="field-label">First name</span>
              <input
                className="input"
                value={form.firstName}
                onChange={(e) => setForm({ ...form, firstName: e.target.value })}
                required
              />
            </label>
            <label className="field">
              <span className="field-label">Last name</span>
              <input
                className="input"
                value={form.lastName}
                onChange={(e) => setForm({ ...form, lastName: e.target.value })}
                required
              />
            </label>
            <label className="field">
              <span className="field-label">Age (6–80)</span>
              <input
                className="input tabular"
                type="number"
                min={6}
                max={80}
                value={form.age}
                onChange={(e) => setForm({ ...form, age: Number(e.target.value) })}
                required
              />
            </label>
            <label className="field">
              <span className="field-label">Weight kg (20.0–200.0)</span>
              <input
                className="input tabular"
                type="number"
                step="0.1"
                min={20}
                max={200}
                value={form.weight}
                onChange={(e) => setForm({ ...form, weight: Number(e.target.value) })}
                required
              />
            </label>
          </div>

          <label className="field">
            <span className="field-label">Club</span>
            {clubs.length > 0 ? (
              <select
                className="select"
                value={form.clubId}
                onChange={(e) => setForm({ ...form, clubId: Number(e.target.value) })}
              >
                {clubs.map((club) => (
                  <option key={club.id} value={club.id}>
                    {club.name} (#{club.id})
                  </option>
                ))}
              </select>
            ) : (
              <input
                className="input tabular"
                type="number"
                min={1}
                value={form.clubId}
                onChange={(e) => setForm({ ...form, clubId: Number(e.target.value) })}
                required
              />
            )}
          </label>

          <label className="field">
            <span className="field-label">License number</span>
            <input
              className="input mono"
              value={form.licenseNumber}
              onChange={(e) => setForm({ ...form, licenseNumber: e.target.value })}
              required
            />
            <div style={{ display: 'flex', gap: '6px', flexWrap: 'wrap' }}>
              {SAMPLE_LICENSES.map((sample) => (
                <button
                  key={sample.number}
                  type="button"
                  className="btn btn-sm mono"
                  onClick={() => setForm({ ...form, licenseNumber: sample.number })}
                >
                  {sample.number}
                </button>
              ))}
            </div>
          </label>

          <div
            style={{
              padding: '10px 12px',
              background: 'var(--bg-ground)',
              border: '1px solid var(--border-hairline)',
              borderRadius: 'var(--radius-md)',
              fontSize: 'var(--text-xs)',
            }}
          >
            Computed divisions: <strong>{previewAgeCat ?? 'Invalid age'}</strong> ·{' '}
            <strong>{previewWeightCat ?? 'Invalid weight'}</strong>
          </div>

          <div className="form-actions">
            <button type="button" className="btn" onClick={() => setDrawerOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Saving...' : editing ? 'Save changes' : 'Create athlete'}
            </button>
          </div>
        </form>
      </Drawer>
    </AppShell>
  );
}
