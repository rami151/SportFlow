import { apiRequest } from './client';
import type { AthleteRequest, AthleteResponse } from '../types/api';

export const athletesApi = {
  list: (clubId?: number | null) => {
    const query = clubId !== undefined && clubId !== null ? `?clubId=${encodeURIComponent(clubId)}` : '';
    return apiRequest<AthleteResponse[]>(`/athletes${query}`);
  },
  get: (id: number) => apiRequest<AthleteResponse>(`/athletes/${id}`),
  create: (payload: AthleteRequest) => apiRequest<AthleteResponse>('/athletes', { method: 'POST', body: payload }),
  update: (id: number, payload: AthleteRequest) =>
    apiRequest<AthleteResponse>(`/athletes/${id}`, { method: 'PUT', body: payload }),
  remove: (id: number) => apiRequest<void>(`/athletes/${id}`, { method: 'DELETE', responseType: 'void' }),
};
