import { apiRequest } from './client';
import type {
  CompetitionCreateRequest,
  CompetitionResponse,
  CompetitionUpdateRequest,
  RegistrationCreateRequest,
  RegistrationResponse,
} from '../types/api';

export const competitionsApi = {
  list: () => apiRequest<CompetitionResponse[]>('/competitions'),
  get: (id: string) => apiRequest<CompetitionResponse>(`/competitions/${id}`),
  create: (payload: CompetitionCreateRequest) =>
    apiRequest<CompetitionResponse>('/competitions', { method: 'POST', body: payload }),
  update: (id: string, payload: CompetitionUpdateRequest) =>
    apiRequest<CompetitionResponse>(`/competitions/${id}`, { method: 'PUT', body: payload }),
  remove: (id: string) => apiRequest<void>(`/competitions/${id}`, { method: 'DELETE', responseType: 'void' }),

  listRegistrations: (competitionId: string) =>
    apiRequest<RegistrationResponse[]>(`/competitions/${competitionId}/registrations`),
  registerAthlete: (competitionId: string, payload: RegistrationCreateRequest) =>
    apiRequest<RegistrationResponse>(`/competitions/${competitionId}/registrations`, {
      method: 'POST',
      body: payload,
    }),
  getRegistration: (id: string) => apiRequest<RegistrationResponse>(`/registrations/${id}`),
};
