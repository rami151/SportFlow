export type Role = 'ADMIN' | 'ORGANIZER' | 'COACH' | 'ATHLETE';

export interface AuthResponse {
  token: string;
  tokenType: string;
  username: string;
  email: string;
  role: Role;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  role?: Role;
}

export interface TokenValidationResponse {
  valid: boolean;
  username: string;
  role: string;
}

export interface ErrorResponse {
  timestamp?: string;
  status: number;
  message: string;
  details?: string[];
}

export interface ClubRequest {
  name: string;
  city: string;
  sport: string;
  foundedYear: number | null;
  email: string | null;
}

export interface ClubResponse {
  id: number;
  name: string;
  city: string;
  sport: string;
  foundedYear: number | null;
  email: string | null;
  createdAt: string;
}

export interface CoachRequest {
  firstName: string;
  lastName: string;
  specialty: string;
  email: string;
}

export interface CoachResponse {
  id: number;
  firstName: string;
  lastName: string;
  specialty: string;
  email: string;
  clubId: number;
  clubName: string;
  createdAt: string;
}

export type AgeCategory = 'JUNIOR' | 'SENIOR' | 'VETERAN';
export type WeightCategory = 'LIGHTWEIGHT' | 'MIDDLEWEIGHT' | 'HEAVYWEIGHT';

export interface AthleteRequest {
  firstName: string;
  lastName: string;
  age: number;
  weight: number;
  licenseNumber: string;
  clubId: number;
}

export interface AthleteResponse {
  id: number;
  firstName: string;
  lastName: string;
  age: number;
  weight: number;
  licenseNumber: string;
  clubId: number;
  ageCategory: AgeCategory;
  weightCategory: WeightCategory;
  createdAt: string;
}

export type CompetitionStatus = 'OPEN' | 'CLOSED' | 'FINISHED';

export interface CompetitionCreateRequest {
  name: string;
  sport: string;
  location: string;
  date: string;
  category: string;
  maxParticipants: number;
}

export interface CompetitionUpdateRequest extends CompetitionCreateRequest {
  status: CompetitionStatus;
}

export interface CompetitionResponse {
  id: string;
  name: string;
  sport: string;
  location: string;
  date: string;
  category: string;
  maxParticipants: number;
  status: CompetitionStatus;
  currentParticipants: number;
  createdAt: string;
}

export type RegistrationStatus = 'PENDING' | 'ACCEPTED' | 'REJECTED';

export interface RegistrationCreateRequest {
  athleteId: string;
  athleteAge: number;
  athleteWeight: number;
  licenseNumber: string;
  category: string;
}

export interface RegistrationResponse {
  id: string;
  competitionId: string;
  athleteId: string;
  athleteAge: number;
  athleteWeight: number;
  licenseNumber: string;
  category: string;
  status: RegistrationStatus;
  rejectionReason: string | null;
  createdAt: string;
}

export type LiveEventType = 'START' | 'SCORE_UPDATE' | 'END';

export interface LiveEventResponse {
  id: string;
  competitionId: string;
  eventType: LiveEventType;
  athleteA: string;
  athleteB: string;
  scoreA: number;
  scoreB: number;
  eventTimestamp: number;
  createdAt: string;
}

export interface MatchStartRequest {
  athleteA: string;
  athleteB: string;
}

export interface ScoreUpdateRequest {
  athleteA: string;
  athleteB: string;
  scoreA: number;
  scoreB: number;
}

export type MatchEndRequest = ScoreUpdateRequest;

export type NotificationType =
  | 'COMPETITION_CREATED'
  | 'REGISTRATION_CREATED'
  | 'REGISTRATION_REJECTED'
  | 'MATCH_FINISHED';

export interface NotificationResponse {
  id: string;
  type: NotificationType;
  routingKey: string;
  message: string;
  payload: string;
  createdAt: string;
  read: boolean;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}

export interface StatisticsResponse {
  competitionsCreated: number;
  registrationsCreated: number;
  registrationsRejected: number;
  matchesFinished: number;
  updatedAt: string;
}
