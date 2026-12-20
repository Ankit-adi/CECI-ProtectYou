export type MarketCode = 'UK' | 'IE' | 'DE' | 'FR' | 'NL' | 'ES';
export type LineOfBusiness = 'MOTOR' | 'PROPERTY';
export type ClaimStatus =
  | 'SUBMITTED'
  | 'ASSIGNED'
  | 'UNDER_REVIEW'
  | 'ADDITIONAL_INFO_REQUIRED'
  | 'APPROVED'
  | 'REJECTED'
  | 'SETTLED'
  | 'CLOSED';
export type Priority = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
export type DocumentCategory = 'PHOTO' | 'ESTIMATE' | 'POLICE_REPORT' | 'POLICY' | 'OTHER';

export interface Money {
  amount: string;
  currency: string;
}

export interface Sla {
  dueAt: string;
  breached: boolean;
  paused: boolean;
  pausedAt: string | null;
  ageHours: number;
}

export interface ClaimSummary {
  id: string;
  claimNumber: string;
  market: MarketCode;
  lineOfBusiness: LineOfBusiness;
  status: ClaimStatus;
  priority: Priority;
  claimantName: string;
  assigneeId: string | null;
  reserve: Money;
  sla: Sla;
  version: number;
  updatedAt: string;
}

export interface ClaimList {
  items: ClaimSummary[];
  total: number;
}

export interface Claimant {
  id: string;
  name: string;
  email: string;
  phone: string;
  address?: string;
}

export interface Policy {
  id: string;
  policyNumber: string;
  market: MarketCode;
  lineOfBusiness: LineOfBusiness;
  claimantId: string;
  currency: string;
}

export interface Repairer {
  id: string;
  name: string;
  market: MarketCode;
}

export interface ClaimDetail extends ClaimSummary {
  claimant: Claimant;
  policy: Policy;
  incidentDate: string;
  description: string;
  location?: string;
  vehicleRegistration?: string | null;
  propertyReference?: string | null;
  repairer?: Repairer | null;
  allowedTransitions: ClaimStatus[];
  createdAt: string;
}

export interface ClaimNote {
  id: string;
  claimId: string;
  authorId: string;
  body: string;
  createdAt: string;
}

export interface ClaimEvent {
  id: string;
  claimId: string;
  type: string;
  actorId: string;
  summary: string;
  createdAt: string;
}

export interface ClaimDocument {
  id: string;
  claimId: string;
  fileName: string;
  contentType: string;
  sizeBytes: number;
  category: DocumentCategory;
  uploadedBy: string;
  uploadedAt: string;
}

export type MessageAuthorRole = 'ADJUSTER' | 'REPAIRER';

export interface ClaimMessage {
  id: string;
  claimId: string;
  authorId: string;
  authorRole: MessageAuthorRole;
  body: string;
  createdAt: string;
}

export interface ExposureBucket {
  market: MarketCode;
  currency: string;
  outstandingReserve: string;
  openClaimCount: number;
}

export interface ExposureSummary {
  generatedAt: string;
  buckets: ExposureBucket[];
  openClaimCount: number;
}

export interface ApiError {
  code: string;
  message: string;
  currentVersion?: number;
}

export interface ClaimFilters {
  market: string;
  lineOfBusiness: string;
  status: string;
  priority: string;
  slaBreached: string;
  assigneeId: string;
  q: string;
  sort: string;
}
