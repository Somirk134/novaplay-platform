export type WithdrawStatus = "PENDING" | "PROCESSING" | "SUCCESS" | "FAILED" | "CANCELLED";
export type WithdrawAuditStatus = "PENDING" | "APPROVED" | "REJECTED";

export interface WithdrawDetail {
  withdrawId: number;
  withdrawNo: string;
  accountId: number;
  bankAccountId: number;
  amount: number;
  fee: number;
  status: WithdrawStatus | string;
  auditStatus: WithdrawAuditStatus | string;
  createdAt: string;
}

export interface WithdrawSearchParams {
  withdrawNo?: string;
  accountId?: string | number;
  status?: string;
  auditStatus?: string;
  page: number;
  size: number;
}

export interface WithdrawSearchResult {
  total: number;
  items: WithdrawDetail[];
}

export interface AuditWithdrawPayload {
  auditStatus: "APPROVED" | "REJECTED";
  remark: string;
}
