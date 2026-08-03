export type CompanionApplyStatus = "PENDING" | "APPROVED" | "REJECTED" | "CANCELLED";

export interface CompanionApplyListItem {
  applyId: number;
  applyNo: string;
  userId: number;
  companionId?: number;
  applyReason: string;
  realNameVerified: boolean;
  status: CompanionApplyStatus | string;
  rejectReason?: string;
  materialCount: number;
}

export interface CompanionMaterial {
  materialId: number;
  materialType: string;
  fileUrl?: string;
  fileName?: string;
  fileSize?: number;
  auditStatus: string;
}

export interface CompanionApplyDetail extends Omit<CompanionApplyListItem, "materialCount"> {
  approvedAt?: string;
  rejectedAt?: string;
  materials: CompanionMaterial[];
}

export interface CompanionApplySearchParams {
  status?: string;
  userId?: string | number;
  applyNo?: string;
  page: number;
  size: number;
}

export interface CompanionApplySearchResult {
  total: number;
  items: CompanionApplyListItem[];
}

export interface AuditCompanionPayload {
  applyId: number;
  approved: boolean;
  rejectReason?: string;
  auditorId: number;
}
