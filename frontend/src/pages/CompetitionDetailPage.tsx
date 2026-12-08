import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeft, RefreshCw } from 'lucide-react';
import { athletesApi } from '../api/athletes';
import { ApiError } from '../api/client';
import { competitionsApi } from '../api/competitions';
import { AppShell } from '../components/layout/AppShell';
import { Alert } from '../components/ui/Alert';
import { Badge } from '../components/ui/Badge';
import { EmptyState, TableSkeleton } from '../components/ui/EmptyState';
import { athleteIdToUuid, isValidUuid, uuidToAthleteId } from '../lib/athleteUuid';
import { previewEligibility, SAMPLE_LICENSES } from '../lib/eligibility';
import { formatShortId, formatUtcDate } from '../lib/format';
import type { AthleteResponse, CompetitionResponse, RegistrationResponse } from '../types/api';

export function CompetitionDetailPage() {
  const { id } = useParams<{ id: string }>();

  const [competition, setCompetition] = useState<CompetitionResponse | null>(null);
  const [registrations, setRegistrations] = useState<RegistrationResponse[]>([]);
  const [athletes, setAthletes] = useState<AthleteResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<unknown>(null);
  const [notice, setNotice] = useState<{ variant: 'ok' | 'warn'; text: string } | null>(null);

  const [mode, setMode] = useState<'directory' | 'custom'>('directory');
  const [selectedAthleteId, setSelectedAthleteId] = useState<string>('');
  const [customUuid, setCustomUuid] = useState<string>('11111111-1111-1111-1111-111111111111');
  const [athleteAge, setAthleteAge] = useState<number>(24);
  const [athleteWeight, setAthleteWeight] = useState<number>(73.0);
  const [licenseNumber, setLicenseNumber] = useState<string>('LIC-1001');
  const [category, setCategory] = useState<string>('SENIOR');
  const [submitting, setSubmitting] = useState(false);

  const loadData = useCallback(async () => {
    if (!id) return;
    setLoading(true);
    setError(null);
    try {
      const [compRes, regRes, athRes] = await Promise.all([
        competitionsApi.get(id),
        competitionsApi.listRegistrations(id),
        athletesApi.list(),
      ]);
      setCompetition(compRes);
      setRegistrations(regRes);
      setAthletes(athRes);
      setCategory(compRes.category);
      if (athRes.length === 0) {
        setMode('custom');
      } else {
        setSelectedAthleteId((prev) => {
          if (prev) return prev;
          const first = athRes[0];
          setAthleteAge(first.age);
          setAthleteWeight(first.weight);
          setLicenseNumber(first.licenseNumber);
          return String(first.id);
        });
      }
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, [id]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const athleteMap = useMemo(() => {
    const map = new Map<number, AthleteResponse>();
    for (const athlete of athletes) {
      map.set(athlete.id, athlete);
    }
    return map;
  }, [athletes]);

  const handleSelectAthlete = (value: string) => {
    setSelectedAthleteId(value);
    const numericId = Number(value);
    const match = athleteMap.get(numericId);
    if (match) {
      setAthleteAge(match.age);
      setAthleteWeight(match.weight);
      setLicenseNumber(match.licenseNumber);
    }
  };

  const resolvedUuid = useMemo(() => {
    if (mode === 'directory' && selectedAthleteId) {
      return athleteIdToUuid(Number(selectedAthleteId));
    }
    return customUuid.trim();
  }, [mode, selectedAthleteId, customUuid]);

  const eligibilityPreview = useMemo(
    () => previewEligibility(athleteAge, athleteWeight, licenseNumber, category),
    [athleteAge, athleteWeight, licenseNumber, category],
  );

  const handleRegister = async (event: FormEvent) => {
    event.preventDefault();
    if (!id) return;
    setError(null);
    setNotice(null);

    if (!isValidUuid(resolvedUuid)) {
      setError('Athlete UUID must follow RFC 4122 format (xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx).');
      return;
    }

    setSubmitting(true);
    try {
      const created = await competitionsApi.registerAthlete(id, {
        athleteId: resolvedUuid,
        athleteAge: Number(athleteAge),
        athleteWeight: Number(athleteWeight),
        licenseNumber: licenseNumber.trim(),
        category: category.trim().toUpperCase(),
      });

      if (created.status === 'ACCEPTED') {
        setNotice({
          variant: 'ok',
          text: `Registration accepted (${formatShortId(created.id)}). Federation license and gRPC eligibility passed.`,
        });
      } else if (created.status === 'REJECTED') {
        setNotice({
          variant: 'warn',
          text: `Registration persisted as REJECTED (${created.rejectionReason ?? 'REJECTED'}).`,
        });
      }
      await loadData();
    } catch (err) {
      if (err instanceof ApiError && err.status === 503) {
        setNotice({
          variant: 'warn',
          text: 'Eligibility service returned 503 Unavailable. Registration was retained as PENDING.',
        });
        await loadData();
      } else {
        setError(err);
      }
    } finally {
      setSubmitting(false);
    }
  };

  const formatAthleteLabel = (athleteUuid: string) => {
    const numericId = uuidToAthleteId(athleteUuid);
    if (numericId !== null) {
      const found = athleteMap.get(numericId);
      if (found) return `${found.firstName} ${found.lastName} (#${found.id})`;
    }
    return formatShortId(athleteUuid);
  };

  return (
    <AppShell
      title={competition ? competition.name : 'Competition Details'}
      actions={
        <>
          <Link to="/competitions" className="btn">
            <ArrowLeft size={14} strokeWidth={1.75} />
            <span>Back</span>
          </Link>
          {competition && (
            <Link to={`/live?competitionId=${encodeURIComponent(competition.id)}`} className="btn btn-ink">
              Live Match
            </Link>
          )}
          <button type="button" className="btn" onClick={() => void loadData()} disabled={loading}>
            <RefreshCw size={14} strokeWidth={1.75} />
            <span>Refresh</span>
          </button>
        </>
      }
    >
      {error ? <Alert variant="err" error={error} onDismiss={() => setError(null)} /> : null}
      {notice && (
        <Alert variant={notice.variant} error={notice.text} onDismiss={() => setNotice(null)} />
      )}

      {competition && (
        <section className="ledger-strip" aria-label="Competition summary">
          <div className="ledger-cell">
            <div className="ledger-cell-label">Discipline &amp; Venue</div>
            <div style={{ fontWeight: 600 }}>{competition.sport}</div>
            <div className="field-hint">{competition.location}</div>
          </div>
          <div className="ledger-cell">
            <div className="ledger-cell-label">Scheduled (UTC)</div>
            <div className="mono" style={{ fontWeight: 600 }}>
              {formatUtcDate(competition.date)}
            </div>
            <div className="field-hint mono">{competition.category}</div>
          </div>
          <div className="ledger-cell">
            <div className="ledger-cell-label">Participants</div>
            <div className="ledger-cell-value">
              {competition.currentParticipants} / {competition.maxParticipants}
            </div>
          </div>
          <div className="ledger-cell">
            <div className="ledger-cell-label">Status</div>
            <div style={{ marginTop: '4px' }}>
              <Badge>{competition.status}</Badge>
            </div>
          </div>
        </section>
      )}

      <div className="split-grid">
        <section className="sheet">
          <div className="sheet-header">
            <h2 className="sheet-title">Athlete Registrations</h2>
            <span className="sheet-meta">{registrations.length} entries</span>
          </div>

          {loading ? (
            <TableSkeleton rows={4} cols={6} />
          ) : registrations.length === 0 ? (
            <EmptyState
              title="No athletes registered yet"
              description="Submit a registration on the right to run Federation license verification and gRPC eligibility checks."
            />
          ) : (
            <div className="table-wrap">
              <table className="ledger-table">
                <thead>
                  <tr>
                    <th>Athlete</th>
                    <th>Age / Weight</th>
                    <th>License</th>
                    <th>Category</th>
                    <th>Status</th>
                    <th>Reason</th>
                  </tr>
                </thead>
                <tbody>
                  {registrations.map((reg) => (
                    <tr key={reg.id}>
                      <td className="td-primary">
                        <div style={{ fontWeight: 600 }}>{formatAthleteLabel(reg.athleteId)}</div>
                        <div className="mono field-hint" title={reg.athleteId}>
                          {formatShortId(reg.athleteId)}
                        </div>
                      </td>
                      <td data-label="Age / Weight" className="tabular nowrap">
                        {reg.athleteAge} yrs · {reg.athleteWeight.toFixed(1)} kg
                      </td>
                      <td data-label="License" className="mono nowrap">
                        {reg.licenseNumber}
                      </td>
                      <td data-label="Category" className="mono">
                        {reg.category}
                      </td>
                      <td data-label="Status">
                        <Badge>{reg.status}</Badge>
                      </td>
                      <td data-label="Reason">
                        {reg.rejectionReason ? (
                          <span className="mono" style={{ color: 'var(--status-err-ink)' }}>
                            {reg.rejectionReason}
                          </span>
                        ) : (
                          <span className="field-hint">—</span>
                        )}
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
            <h2 className="sheet-title">Register Athlete</h2>
            <span className="sheet-meta">SOAP + gRPC Gate</span>
          </div>
          <div className="sheet-body">
            <form onSubmit={handleRegister} style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
              <div className="filter-tabs">
                <button
                  type="button"
                  className={`btn btn-sm${mode === 'directory' ? ' btn-ink' : ''}`}
                  disabled={athletes.length === 0}
                  onClick={() => setMode('directory')}
                >
                  From directory
                </button>
                <button
                  type="button"
                  className={`btn btn-sm${mode === 'custom' ? ' btn-ink' : ''}`}
                  onClick={() => setMode('custom')}
                >
                  Custom UUID
                </button>
              </div>

              {mode === 'directory' && athletes.length > 0 ? (
                <label className="field">
                  <span className="field-label">Select athlete</span>
                  <select
                    className="select"
                    value={selectedAthleteId}
                    onChange={(e) => handleSelectAthlete(e.target.value)}
                  >
                    {athletes.map((athlete) => (
                      <option key={athlete.id} value={athlete.id}>
                        #{athlete.id} · {athlete.firstName} {athlete.lastName} ({athlete.licenseNumber})
                      </option>
                    ))}
                  </select>
                  <span className="field-hint mono">Mapped UUID: {resolvedUuid}</span>
                </label>
              ) : (
                <label className="field">
                  <span className="field-label">Athlete UUID</span>
                  <input
                    className="input mono"
                    value={customUuid}
                    onChange={(e) => setCustomUuid(e.target.value)}
                    required
                  />
                </label>
              )}

              <div className="form-grid">
                <label className="field">
                  <span className="field-label">Age (6–80)</span>
                  <input
                    className="input"
                    type="number"
                    min={1}
                    value={athleteAge}
                    onChange={(e) => setAthleteAge(Number(e.target.value))}
                    required
                  />
                </label>

                <label className="field">
                  <span className="field-label">Weight kg (20–200)</span>
                  <input
                    className="input"
                    type="number"
                    step="0.1"
                    min={1}
                    value={athleteWeight}
                    onChange={(e) => setAthleteWeight(Number(e.target.value))}
                    required
                  />
                </label>
              </div>

              <label className="field">
                <span className="field-label">License number</span>
                <input
                  className="input mono"
                  value={licenseNumber}
                  onChange={(e) => setLicenseNumber(e.target.value)}
                  required
                />
                <div style={{ display: 'flex', gap: '6px', flexWrap: 'wrap', marginTop: '2px' }}>
                  {SAMPLE_LICENSES.map((sample) => (
                    <button
                      key={sample.number}
                      type="button"
                      className="btn btn-sm mono"
                      title={sample.note}
                      onClick={() => setLicenseNumber(sample.number)}
                    >
                      {sample.number}
                    </button>
                  ))}
                </div>
              </label>

              <label className="field">
                <span className="field-label">Registration category</span>
                <input
                  className="input mono"
                  value={category}
                  onChange={(e) => setCategory(e.target.value)}
                  required
                />
              </label>

              <div
                style={{
                  padding: '10px 12px',
                  borderRadius: 'var(--radius-md)',
                  border: '1px solid var(--border-hairline)',
                  background: 'var(--bg-ground)',
                  fontSize: 'var(--text-xs)',
                  display: 'flex',
                  flexDirection: 'column',
                  gap: '4px',
                }}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <strong>Eligibility Pre-check</strong>
                  <Badge tone={eligibilityPreview.eligible ? 'ok' : 'err'}>
                    {eligibilityPreview.eligible ? 'LIKELY_ELIGIBLE' : eligibilityPreview.reasons.join(', ')}
                  </Badge>
                </div>
                <span style={{ color: 'var(--ink-muted)' }}>
                  Inferred: {eligibilityPreview.computedAgeCategory ?? 'OUT_OF_RANGE'} /{' '}
                  {eligibilityPreview.computedWeightCategory ?? 'OUT_OF_RANGE'}. License is checked live on submit.
                </span>
              </div>

              <button
                type="submit"
                className="btn btn-primary"
                disabled={submitting || (competition !== null && competition.status !== 'OPEN')}
              >
                {submitting
                  ? 'Verifying & Registering...'
                  : competition && competition.status !== 'OPEN'
                    ? `Competition is ${competition.status}`
                    : 'Submit Registration'}
              </button>
            </form>
          </div>
        </aside>
      </div>
    </AppShell>
  );
}
