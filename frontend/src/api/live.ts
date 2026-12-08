import { apiRequest } from './client';
import type { LiveEventResponse, MatchEndRequest, MatchStartRequest, ScoreUpdateRequest } from '../types/api';

export const liveApi = {
  getHistory: (competitionId: string) =>
    apiRequest<LiveEventResponse[]>(`/live/${encodeURIComponent(competitionId)}/history`),

  startMatch: (competitionId: string, payload: MatchStartRequest) =>
    apiRequest<LiveEventResponse>(`/live/${encodeURIComponent(competitionId)}/start`, {
      method: 'POST',
      body: payload,
    }),

  updateScore: (competitionId: string, payload: ScoreUpdateRequest) =>
    apiRequest<LiveEventResponse>(`/live/${encodeURIComponent(competitionId)}/score`, {
      method: 'POST',
      body: payload,
    }),

  endMatch: (competitionId: string, payload: MatchEndRequest) =>
    apiRequest<LiveEventResponse>(`/live/${encodeURIComponent(competitionId)}/end`, {
      method: 'POST',
      body: payload,
    }),

  simulate: (competitionId: string, athleteA: string, athleteB: string) => {
    const params = new URLSearchParams({ athleteA, athleteB });
    return apiRequest<string>(`/live/${encodeURIComponent(competitionId)}/simulate?${params.toString()}`, {
      method: 'POST',
      responseType: 'text',
    });
  },
};
