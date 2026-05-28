export interface AssetResponse {
  id: number;
  userId: number;
  assetTitle: string;
  assetCategory: string;
  description?: string;
  sensitiveData: string;
  actionType: string; // TRANSFER, DELETE
  filePath?: string;
  nomineeId?: number;
  nomineeName?: string;
  createdAt: string;
  updatedAt: string;
}

export interface NomineeRequestResponse {
  id: number;
  userId: number;
  userFullName: string;
  userEmail: string;
  nomineeName: string;
  email: string;
  phone: string;
  relationshipType: string;
  nocFilePath?: string;
  status: string; // PENDING, APPROVED, REJECTED
  remarks?: string;
  createdAt: string;
  updatedAt: string;
}

export interface NomineeResponse {
  id: number;
  userId: number;
  userEmail: string;
  nomineeName: string;
  email: string;
  phone: string;
  relationshipType: string;
  nomineeStatus: string;
}

export interface VoteResponse {
  id: number;
  nomineeUserId: number;
  nomineeEmail: string;
  nomineeFullName: string;
  vote: string; // APPROVE, REJECT
  comments?: string;
  timestamp: string;
}

export interface DeathVerificationRequestResponse {
  id: number;
  userId: number;
  userEmail: string;
  userFullName: string;
  nomineeUserId: number;
  nomineeEmail: string;
  nomineeFullName: string;
  deathCertificatePath: string;
  status: string; // PENDING, APPROVED, REJECTED, EXECUTED
  votingStatus: string; // VOTING_IN_PROGRESS, APPROVED, REJECTED
  votes: VoteResponse[];
  totalNominees: number;
  approvedVotes: number;
  rejectedVotes: number;
  createdAt: string;
  updatedAt: string;
}

export interface Notification {
  id: number;
  title: string;
  message: string;
  eventType: string;
  isRead: boolean;
  timestamp: string;
}

export interface AuditLog {
  id: number;
  actorRole: string;
  actorId?: number;
  actionPerformed: string;
  timestamp: string;
  remarks?: string;
  ipAddress?: string;
}

export interface HeartbeatLog {
  id: number;
  timestamp: string;
  ipAddress?: string;
  status: string;
}

export interface SuccessionLog {
  id: number;
  deceasedUserEmail: string;
  executedByAdminEmail: string;
  timestamp: string;
  remarks: string;
}

export interface MessageResponse {
  message: string;
}
