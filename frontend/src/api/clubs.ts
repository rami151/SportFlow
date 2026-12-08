import { apiRequest } from './client';
import type { ClubRequest, ClubResponse, CoachRequest, CoachResponse } from '../types/api';

export const clubsApi = {
  list: () => apiRequest<ClubResponse[]>('/clubs'),
  get: (id: number) => apiRequest<ClubResponse>(`/clubs/${id}`),
  create: (payload: ClubRequest) => apiRequest<ClubResponse>('/clubs', { method: 'POST', body: payload }),
  update: (id: number, payload: ClubRequest) =>
    apiRequest<ClubResponse>(`/clubs/${id}`, { method: 'PUT', body: payload }),
  remove: (id: number) => apiRequest<void>(`/clubs/${id}`, { method: 'DELETE', responseType: 'void' }),

  listCoaches: (clubId: number) => apiRequest<CoachResponse[]>(`/clubs/${clubId}/coaches`),
  addCoach: (clubId: number, payload: CoachRequest) =>
    apiRequest<CoachResponse>(`/clubs/${clubId}/coaches`, { method: 'POST', body: payload }),
  removeCoach: (clubId: number, coachId: number) =>
    apiRequest<void>(`/clubs/${clubId}/coaches/${coachId}`, { method: 'DELETE', responseType: 'void' }),
};
