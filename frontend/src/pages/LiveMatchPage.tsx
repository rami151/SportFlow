import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Play, RefreshCw, Square } from 'lucide-react';
import { competitionsApi } from '../api/competitions';
import { liveApi } from '../api/live';
import { AppShell } from '../components/layout/AppShell';
import { Alert } from '../components/ui/Alert';
import { Badge } from '../components/ui/Badge';
import { EmptyState, TableSkeleton } from '../components/ui/EmptyState';
import { useAuth } from '../context/AuthContext';
import { canOperateLiveMatches } from '../lib/authStorage';
import { formatUtcDate } from '../lib/format';
import type { CompetitionResponse, LiveEventResponse } from '../types/api';

export function LiveMatchPage() {
  const { session } = useAuth();
  const canOperate = canOperateLiveMatches(session?.role);
  const [searchParams, setSearchParams] = useSearchParams();

  const [competitions, setCompetitions] = useState<CompetitionResponse[]>([]);
  const [competitionId, setCompetitionId] = useState<string>(
    searchParams.get('competitionId') || 'sim-comp-001',
  );
  const [history, setHistory] = useState<LiveEventResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<unknown>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [polling, setPolling] = useState(true);

  const [athleteA, setAthleteA] = useState('Malek Jaziri');
  const [athleteB, setAthleteB] = useState('Ons Jabeur');
  const [scoreA, setScoreA] = useState(0);
  const [scoreB, setScoreB] = useState(0);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    competitionsApi
      .list()
      .then(setCompetitions)
      .catch(() => {
        // Non-blocking: live service also accepts arbitrary IDs like comp-1 or sim-comp-001.
      });
  }, []);

  const fetchHistory = useCallback(async (targetId: string, silent = false) => {
    if (!targetId.trim()) return;
    if (!silent) setLoading(true);
    try {
      const events = await liveApi.getHistory(targetId.trim());
      setHistory(events);
      if (events.length > 0) {
        const latest = events[events.length - 1];
        setAthleteA(latest.athleteA);
        setAthleteB(latest.athleteB);
        setScoreA(latest.scoreA);
        setScoreB(latest.scoreB);
      }
      setError(null);
    } catch (err) {
      setError(err);
    } finally {
      if (!silent) setLoading(false);
    }
  }, []);

  useEffect(() => {
    void fetchHistory(competitionId);
  }, [competitionId, fetchHistory]);

  const latestEvent = history.length > 0 ? history[history.length - 1] : null;
  const matchState: 'NOT_STARTED' | 'LIVE' | 'ENDED' = !latestEvent
    ? 'NOT_STARTED'
    : latestEvent.eventType === 'END'
      ? 'ENDED'
      : 'LIVE';

  useEffect(() => {
    if (!polling || matchState === 'ENDED') return;
    const timer = window.setInterval(() => {
      if (document.visibilityState === 'visible') {
        void fetchHistory(competitionId, true);
      }
    }, 2000);
    return () => window.clearInterval(timer);
  }, [polling, matchState, competitionId, fetchHistory]);

  const handleCompetitionSwitch = (nextId: string) => {
    setCompetitionId(nextId);
    setNotice(null);
    if (nextId.trim()) {
      setSearchParams({ competitionId: nextId.trim() }, { replace: true });
    }
  };

  const runAction = async (fn: () => Promise<unknown>, successNote?: string) => {
    setBusy(true);
    setError(null);
    setNotice(null);
    try {
      await fn();
      if (successNote) setNotice(successNote);
      await fetchHistory(competitionId, true);
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  };

  const handleStart = (e: FormEvent) => {
    e.preventDefault();
    void runAction(
      () => liveApi.startMatch(competitionId, { athleteA: athleteA.trim(), athleteB: athleteB.trim() }),
      'Match started.',
    );
  };

  const handleScoreUpdate = (nextA: number, nextB: number) => {
    setScoreA(nextA);
    setScoreB(nextB);
    void runAction(() =>
      liveApi.updateScore(competitionId, {
        athleteA: athleteA.trim(),
        athleteB: athleteB.trim(),
        scoreA: nextA,
        scoreB: nextB,
      }),
    );
  };

  const handleEnd = () => {
    void runAction(
      () =>
        liveApi.endMatch(competitionId, {
          athleteA: athleteA.trim(),
          athleteB: athleteB.trim(),
          scoreA,
          scoreB,
        }),
      'Match ended and match.finished published to RabbitMQ.',
    );
  };

  const handleSimulate = () => {
    setPolling(true);
    void runAction(async () => {
      const text = await liveApi.simulate(competitionId, athleteA.trim(), athleteB.trim());
      setNotice(text);
    });
  };

  const orderedTimeline = useMemo(() => [...history].reverse(), [history]);

  return (
    <AppShell
      title="Live Match Center"
      actions={
        <>
          <button
            type="button"
            className={`btn${polling ? ' btn-ink' : ''}`}
            onClick={() => setPolling((prev) => !prev)}
          >
            <span>{polling ? 'Polling 2s: On' : 'Polling: Paused'}</span>
          </button>
          <button type="button" className="btn" onClick={() => void fetchHistory(competitionId)}>
            <RefreshCw size={14} strokeWidth={1.75} />
            <span>Refresh</span>
          </button>
        </>
      }
    >
      {error ? <Alert variant="err" error={error} onDismiss={() => setError(null)} /> : null}
      {notice && <Alert variant="ok" error={notice} onDismiss={() => setNotice(null)} />}

      <div className="toolbar">
        <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap', alignItems: 'center', flex: 1 }}>
          <select
            className="select"
            style={{ maxWidth: '300px' }}
            value={competitions.some((c) => c.id === competitionId) ? competitionId : ''}
            onChange={(e) => {
              if (e.target.value) handleCompetitionSwitch(e.target.value);
            }}
            aria-label="Pick competition"
          >
            <option value="">Custom Match ID...</option>
            {competitions.map((comp) => (
              <option key={comp.id} value={comp.id}>
                {comp.name} ({comp.status})
              </option>
            ))}
          </select>

          <input
            className="input mono"
            style={{ maxWidth: '280px' }}
            value={competitionId}
            onChange={(e) => handleCompetitionSwitch(e.target.value)}
            placeholder="comp-1 or sim-comp-001"
            aria-label="Competition or match identifier"
          />

          <div className="filter-tabs">
            <button type="button" className="btn btn-sm mono" onClick={() => handleCompetitionSwitch('sim-comp-001')}>
              sim-comp-001
            </button>
            <button type="button" className="btn btn-sm mono" onClick={() => handleCompetitionSwitch('comp-1')}>
              comp-1
            </button>
          </div>
        </div>

        <Badge tone={matchState === 'LIVE' ? 'live' : matchState === 'ENDED' ? 'neutral' : 'warn'}>
          {matchState === 'LIVE' && <span className="live-dot" aria-hidden="true" />}
          <span>{matchState}</span>
        </Badge>
      </div>

      <div className="split-grid">
        <section className="sheet">
          <div className="sheet-header">
            <h2 className="sheet-title">Scoreboard &amp; Event History</h2>
            <span className="sheet-meta mono">{competitionId}</span>
          </div>

          <div className="scoreboard">
            <div className="score-side">
              <span className="field-hint">Athlete A</span>
              <span className="score-athlete">{latestEvent ? latestEvent.athleteA : athleteA}</span>
              <span className="score-digits">{latestEvent ? latestEvent.scoreA : scoreA}</span>
            </div>

            <div className="score-vs">VS</div>

            <div className="score-side right">
              <span className="field-hint">Athlete B</span>
              <span className="score-athlete">{latestEvent ? latestEvent.athleteB : athleteB}</span>
              <span className="score-digits">{latestEvent ? latestEvent.scoreB : scoreB}</span>
            </div>
          </div>

          {loading ? (
            <TableSkeleton rows={4} cols={5} />
          ) : orderedTimeline.length === 0 ? (
            <EmptyState
              title="No live events for this match ID"
              description="Start a match or trigger an async simulation from the control panel, or switch to sim-comp-001."
            />
          ) : (
            <div className="table-wrap">
              <table className="ledger-table">
                <thead>
                  <tr>
                    <th>Event</th>
                    <th>Matchup</th>
                    <th>Score</th>
                    <th>Recorded (UTC)</th>
                  </tr>
                </thead>
                <tbody>
                  {orderedTimeline.map((ev) => (
                    <tr key={ev.id}>
                      <td data-label="Event">
                        <Badge>{ev.eventType}</Badge>
                      </td>
                      <td data-label="Matchup" className="td-primary">
                        {ev.athleteA} vs {ev.athleteB}
                      </td>
                      <td data-label="Score" className="mono nowrap">
                        {ev.scoreA} : {ev.scoreB}
                      </td>
                      <td data-label="Recorded (UTC)" className="mono nowrap">
                        {formatUtcDate(ev.createdAt)}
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
            <h2 className="sheet-title">Match Controls</h2>
            <span className="sheet-meta">{canOperate ? 'Operator' : 'Read-only'}</span>
          </div>
          <div className="sheet-body" style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
            {!canOperate ? (
              <Alert
                variant="info"
                error={`Signed in as ${session?.role}. Match scoring controls are enabled for ORGANIZER and ADMIN roles.`}
              />
            ) : (
              <>
                <form onSubmit={handleStart} style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
                  <label className="field">
                    <span className="field-label">Athlete A</span>
                    <input
                      className="input"
                      value={athleteA}
                      onChange={(e) => setAthleteA(e.target.value)}
                      required
                    />
                  </label>
                  <label className="field">
                    <span className="field-label">Athlete B</span>
                    <input
                      className="input"
                      value={athleteB}
                      onChange={(e) => setAthleteB(e.target.value)}
                      required
                    />
                  </label>

                  <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
                    <button
                      type="submit"
                      className={`btn${matchState === 'LIVE' ? '' : ' btn-primary'}`}
                      disabled={busy}
                    >
                      <Play size={14} strokeWidth={1.75} />
                      <span>Start Match</span>
                    </button>
                    <button type="button" className="btn" disabled={busy} onClick={handleSimulate}>
                      Simulate Match
                    </button>
                  </div>
                </form>

                <div style={{ borderTop: '1px solid var(--border-row)', paddingTop: '14px', display: 'flex', flexDirection: 'column', gap: '12px' }}>
                  <div className="form-grid">
                    <label className="field">
                      <span className="field-label">Score A</span>
                      <input
                        className="input tabular"
                        type="number"
                        min={0}
                        value={scoreA}
                        onChange={(e) => setScoreA(Math.max(0, Number(e.target.value)))}
                      />
                    </label>
                    <label className="field">
                      <span className="field-label">Score B</span>
                      <input
                        className="input tabular"
                        type="number"
                        min={0}
                        value={scoreB}
                        onChange={(e) => setScoreB(Math.max(0, Number(e.target.value)))}
                      />
                    </label>
                  </div>

                  <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
                    <button
                      type="button"
                      className="btn btn-sm"
                      disabled={busy}
                      onClick={() => handleScoreUpdate(scoreA + 1, scoreB)}
                    >
                      +1 {athleteA.split(' ')[0] || 'A'}
                    </button>
                    <button
                      type="button"
                      className="btn btn-sm"
                      disabled={busy}
                      onClick={() => handleScoreUpdate(scoreA, scoreB + 1)}
                    >
                      +1 {athleteB.split(' ')[0] || 'B'}
                    </button>
                    <button
                      type="button"
                      className={`btn btn-sm${matchState === 'LIVE' ? ' btn-primary' : ' btn-ink'}`}
                      disabled={busy}
                      onClick={() => handleScoreUpdate(scoreA, scoreB)}
                    >
                      Push Score
                    </button>
                  </div>

                  <button type="button" className="btn btn-danger" disabled={busy} onClick={handleEnd}>
                    <Square size={13} strokeWidth={1.75} />
                    <span>End Match &amp; Publish Result</span>
                  </button>
                </div>
              </>
            )}
          </div>
        </aside>
      </div>
    </AppShell>
  );
}
