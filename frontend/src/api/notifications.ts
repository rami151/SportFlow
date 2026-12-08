import { apiRequest } from './client';
import type {
  NotificationResponse,
  NotificationType,
  PageResponse,
  StatisticsResponse,
} from '../types/api';

export const notificationsApi = {
  list: (params: { type?: NotificationType | ''; page?: number; size?: number } = {}) => {
    const search = new URLSearchParams();
    if (params.type) search.set('type', params.type);
    search.set('page', String(params.page ?? 0));
    search.set('size', String(params.size ?? 20));
    return apiRequest<PageResponse<NotificationResponse>>(`/notifications?${search.toString()}`);
  },

  markAsRead: (id: string) =>
    apiRequest<NotificationResponse>(`/notifications/${id}/read`, { method: 'PATCH' }),

  getStats: () => apiRequest<StatisticsResponse>('/stats'),
};
