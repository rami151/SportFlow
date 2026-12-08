import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Plus, Trash2 } from 'lucide-react';
import { athletesApi } from '../api/athletes';
import { clubsApi } from '../api/clubs';
import { AppShell } from '../components/layout/AppShell';
import { Alert } from '../components/ui/Alert';
import { Drawer } from '../components/ui/Drawer';
import { EmptyState, TableSkeleton } from '../components/ui/EmptyState';
import { useAuth } from '../context/AuthContext';
import { canManageClubs } from '../lib/authStorage';
import type { AthleteResponse, ClubRequest, ClubResponse, CoachRequest, CoachResponse } from '../types/api';

const EMPTY_CLUB: ClubRequest = {
  name: '',
  city: '',
  sport: 'Judo',
  foundedYear: 2010,
  email: '',
};

const EMPTY_COACH: CoachRequest = {
  firstName: '',
  lastName: '',
  specialty: 'Judo',
  email: '',
};

export function ClubsPage() {
  const { session } = useAuth();
  const canManage = canManageClubs(session?.role);

  const [clubs, setClubs] = useState<ClubResponse[]>([]);
  const [selectedClub, setSelectedClub] = useState<ClubResponse | null>(null);
  const [coaches, setCoaches] = useState<CoachResponse[]>([]);
  const [clubAthletes, setClubAthletes] = useState<AthleteResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [detailLoading, setDetailLoading] = useState(false);
  const [error, setError] = useState<unknown>(null);

  const [drawerOpen, setDrawerOpen] = useState(false);
  const [editingClub, setEditingClub] = useState<ClubResponse | null>(null);
  const [clubForm, setClubForm] = useState<ClubRequest>(EMPTY_CLUB);
  const [savingClub, setSavingClub] = useState(false);
  const [drawerError, setDrawerError] = useState<unknown>(null);

  const [coachForm, setCoachForm] = useState<CoachRequest>(EMPTY_COACH);
  const [addingCoach, setAddingCoach] = useState(false);

  const loadClubDetails = useCallback(async (club: ClubResponse | null) => {
    if (!club) {
      setCoaches([]);
      setClubAthletes([]);
      return;
    }
    setDetailLoading(true);
    try {
      const [coachesRes, athletesRes] = await Promise.all([
        clubsApi.listCoaches(club.id),
        athletesApi.list(club.id),
      ]);
      setCoaches(coachesRes);
      setClubAthletes(athletesRes);
    } catch (err) {
      setError(err);
    } finally {
      setDetailLoading(false);
    }
  }, []);

  const loadClubs = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const list = await clubsApi.list();
      setClubs(list);
      const nextSelected =
        (selectedClub && list.find((item) => item.id === selectedClub.id)) || list[0] || null;
      setSelectedClub(nextSelected);
      await loadClubDetails(nextSelected);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, [loadClubDetails, selectedClub]);

  useEffect(() => {
    void loadClubs();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleSelectClub = async (club: ClubResponse) => {
    setSelectedClub(club);
    await loadClubDetails(club);
  };

  const openCreateClub = () => {
    setEditingClub(null);
    setDrawerError(null);
    setClubForm(EMPTY_CLUB);
    setDrawerOpen(true);
  };

  const openEditClub = (club: ClubResponse) => {
    setEditingClub(club);
    setDrawerError(null);
    setClubForm({
      name: club.name,
      city: club.city,
      sport: club.sport,
      foundedYear: club.foundedYear,
      email: club.email ?? '',
    });
    setDrawerOpen(true);
  };

  const handleSaveClub = async (event: FormEvent) => {
    event.preventDefault();
    setSavingClub(true);
    setDrawerError(null);
    try {
      const payload: ClubRequest = {
        name: clubForm.name.trim(),
        city: clubForm.city.trim(),
        sport: clubForm.sport.trim(),
        foundedYear: clubForm.foundedYear ? Number(clubForm.foundedYear) : null,
        email: clubForm.email?.trim() ? clubForm.email.trim() : null,
      };
      const saved = editingClub
        ? await clubsApi.update(editingClub.id, payload)
        : await clubsApi.create(payload);
      setDrawerOpen(false);
      setSelectedClub(saved);
      const list = await clubsApi.list();
      setClubs(list);
      await loadClubDetails(saved);
    } catch (err) {
      setDrawerError(err);
    } finally {
      setSavingClub(false);
    }
  };

  const handleDeleteClub = async (club: ClubResponse) => {
    if (!window.confirm(`Delete club "${club.name}" and its coaches?`)) return;
    setError(null);
    try {
      await clubsApi.remove(club.id);
      const list = await clubsApi.list();
      setClubs(list);
      const next = list[0] || null;
      setSelectedClub(next);
      await loadClubDetails(next);
    } catch (err) {
      setError(err);
    }
  };

  const handleAddCoach = async (event: FormEvent) => {
    event.preventDefault();
    if (!selectedClub) return;
    setAddingCoach(true);
    setError(null);
    try {
      await clubsApi.addCoach(selectedClub.id, {
        firstName: coachForm.firstName.trim(),
        lastName: coachForm.lastName.trim(),
        specialty: coachForm.specialty.trim(),
        email: coachForm.email.trim(),
      });
      setCoachForm(EMPTY_COACH);
      await loadClubDetails(selectedClub);
    } catch (err) {
      setError(err);
    } finally {
      setAddingCoach(false);
    }
  };

  const handleRemoveCoach = async (coachId: number) => {
    if (!selectedClub) return;
    setError(null);
    try {
      await clubsApi.removeCoach(selectedClub.id, coachId);
      setCoaches((prev) => prev.filter((item) => item.id !== coachId));
    } catch (err) {
      setError(err);
    }
  };

  return (
    <AppShell
      title="Clubs & Coaches"
      actions={
        canManage ? (
          <button type="button" className="btn btn-primary" onClick={openCreateClub}>
            <Plus size={15} strokeWidth={1.75} />
            <span>New Club</span>
          </button>
        ) : undefined
      }
    >
      {error ? <Alert variant="err" error={error} onDismiss={() => setError(null)} /> : null}

      <div className="split-grid">
        <section className="sheet">
          <div className="sheet-header">
            <h2 className="sheet-title">Registered Clubs</h2>
            <span className="sheet-meta">{clubs.length} clubs</span>
          </div>

          {loading ? (
            <TableSkeleton rows={4} cols={5} />
          ) : clubs.length === 0 ? (
            <EmptyState
              title="No clubs registered"
              description="Create a sports club first so coaches and athletes can be attached to it."
              action={
                canManage ? (
                  <button type="button" className="btn btn-primary btn-sm" onClick={openCreateClub}>
                    Create Club
                  </button>
                ) : undefined
              }
            />
          ) : (
            <div className="table-wrap">
              <table className="ledger-table">
                <thead>
                  <tr>
                    <th>Club</th>
                    <th>City</th>
                    <th>Sport</th>
                    <th>Founded</th>
                    {canManage && <th style={{ textAlign: 'right' }}>Actions</th>}
                  </tr>
                </thead>
                <tbody>
                  {clubs.map((club) => (
                    <tr
                      key={club.id}
                      className={selectedClub?.id === club.id ? 'row-selected' : undefined}
                      onClick={() => void handleSelectClub(club)}
                      style={{ cursor: 'pointer' }}
                    >
                      <td className="td-primary">
                        <strong>{club.name}</strong>
                        <div className="field-hint">{club.email || 'No contact email'}</div>
                      </td>
                      <td data-label="City">{club.city}</td>
                      <td data-label="Sport">{club.sport}</td>
                      <td data-label="Founded" className="tabular">
                        {club.foundedYear ?? '—'}
                      </td>
                      {canManage && (
                        <td className="td-cell-actions" onClick={(e) => e.stopPropagation()}>
                          <div className="td-actions">
                            <button type="button" className="btn btn-sm" onClick={() => openEditClub(club)}>
                              Edit
                            </button>
                            <button
                              type="button"
                              className="btn btn-sm btn-danger"
                              onClick={() => void handleDeleteClub(club)}
                              aria-label={`Delete ${club.name}`}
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

        <aside className="sheet">
          <div className="sheet-header">
            <h2 className="sheet-title">
              {selectedClub ? `${selectedClub.name} Roster` : 'Club Roster'}
            </h2>
            {selectedClub && <span className="sheet-meta">ID #{selectedClub.id}</span>}
          </div>

          {!selectedClub ? (
            <EmptyState title="Select a club" description="Click any club row to inspect coaches and athletes." />
          ) : detailLoading ? (
            <div className="sheet-body">
              <div className="skeleton" style={{ marginBottom: '12px' }} />
              <div className="skeleton" style={{ width: '75%' }} />
            </div>
          ) : (
            <div className="sheet-body" style={{ display: 'flex', flexDirection: 'column', gap: '18px' }}>
              <div>
                <h3 style={{ fontSize: 'var(--text-sm)', fontWeight: 600, marginBottom: '8px' }}>
                  Coaches ({coaches.length})
                </h3>
                {coaches.length === 0 ? (
                  <p className="field-hint">No coaches assigned to this club yet.</p>
                ) : (
                  <div className="roster-list">
                    {coaches.map((coach) => (
                      <div key={coach.id} className="roster-row">
                        <div>
                          <div style={{ fontWeight: 600, fontSize: 'var(--text-sm)' }}>
                            {coach.firstName} {coach.lastName}
                          </div>
                          <div className="field-hint">
                            {coach.specialty} · {coach.email}
                          </div>
                        </div>
                        {canManage && (
                          <button
                            type="button"
                            className="btn btn-sm btn-danger"
                            onClick={() => void handleRemoveCoach(coach.id)}
                            aria-label={`Remove ${coach.firstName} ${coach.lastName}`}
                          >
                            <Trash2 size={13} strokeWidth={1.75} />
                          </button>
                        )}
                      </div>
                    ))}
                  </div>
                )}
              </div>

              {canManage && (
                <form
                  onSubmit={handleAddCoach}
                  style={{
                    borderTop: '1px solid var(--border-row)',
                    paddingTop: '14px',
                    display: 'flex',
                    flexDirection: 'column',
                    gap: '10px',
                  }}
                >
                  <strong style={{ fontSize: 'var(--text-sm)' }}>Add Coach</strong>
                  <div className="form-grid">
                    <input
                      className="input"
                      placeholder="First name"
                      value={coachForm.firstName}
                      onChange={(e) => setCoachForm({ ...coachForm, firstName: e.target.value })}
                      required
                    />
                    <input
                      className="input"
                      placeholder="Last name"
                      value={coachForm.lastName}
                      onChange={(e) => setCoachForm({ ...coachForm, lastName: e.target.value })}
                      required
                    />
                    <input
                      className="input"
                      placeholder="Specialty"
                      value={coachForm.specialty}
                      onChange={(e) => setCoachForm({ ...coachForm, specialty: e.target.value })}
                      required
                    />
                    <input
                      className="input"
                      type="email"
                      placeholder="Email"
                      value={coachForm.email}
                      onChange={(e) => setCoachForm({ ...coachForm, email: e.target.value })}
                      required
                    />
                  </div>
                  <button type="submit" className="btn btn-ink btn-sm" disabled={addingCoach}>
                    {addingCoach ? 'Adding...' : 'Add Coach'}
                  </button>
                </form>
              )}

              <div style={{ borderTop: '1px solid var(--border-row)', paddingTop: '14px' }}>
                <h3 style={{ fontSize: 'var(--text-sm)', fontWeight: 600, marginBottom: '8px' }}>
                  Club Athletes ({clubAthletes.length})
                </h3>
                {clubAthletes.length === 0 ? (
                  <p className="field-hint">No athletes attached to club #{selectedClub.id}.</p>
                ) : (
                  <div className="roster-list">
                    {clubAthletes.map((a) => (
                      <div key={a.id} className="roster-row" style={{ fontSize: 'var(--text-sm)' }}>
                        <span>
                          {a.firstName} {a.lastName}
                        </span>
                        <span className="mono field-hint">
                          {a.licenseNumber} · {a.ageCategory}
                        </span>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          )}
        </aside>
      </div>

      <Drawer
        open={drawerOpen}
        title={editingClub ? `Edit ${editingClub.name}` : 'Create Club'}
        onClose={() => setDrawerOpen(false)}
      >
        {drawerError ? <Alert variant="err" error={drawerError} onDismiss={() => setDrawerError(null)} /> : null}
        <form onSubmit={handleSaveClub} style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
          <label className="field">
            <span className="field-label">Club name</span>
            <input
              className="input"
              value={clubForm.name}
              onChange={(e) => setClubForm({ ...clubForm, name: e.target.value })}
              required
            />
          </label>
          <div className="form-grid">
            <label className="field">
              <span className="field-label">City</span>
              <input
                className="input"
                value={clubForm.city}
                onChange={(e) => setClubForm({ ...clubForm, city: e.target.value })}
                required
              />
            </label>
            <label className="field">
              <span className="field-label">Sport</span>
              <input
                className="input"
                value={clubForm.sport}
                onChange={(e) => setClubForm({ ...clubForm, sport: e.target.value })}
                required
              />
            </label>
            <label className="field">
              <span className="field-label">Founded year (≥ 1850)</span>
              <input
                className="input tabular"
                type="number"
                min={1850}
                value={clubForm.foundedYear ?? ''}
                onChange={(e) =>
                  setClubForm({ ...clubForm, foundedYear: e.target.value ? Number(e.target.value) : null })
                }
              />
            </label>
            <label className="field">
              <span className="field-label">Contact email</span>
              <input
                className="input"
                type="email"
                value={clubForm.email ?? ''}
                onChange={(e) => setClubForm({ ...clubForm, email: e.target.value })}
              />
            </label>
          </div>
          <div className="form-actions">
            <button type="button" className="btn" onClick={() => setDrawerOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary" disabled={savingClub}>
              {savingClub ? 'Saving...' : editingClub ? 'Save changes' : 'Create club'}
            </button>
          </div>
        </form>
      </Drawer>
    </AppShell>
  );
}
