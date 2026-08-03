import { request } from "@/api/http";
import type { AuditWithdrawPayload, WithdrawDetail, WithdrawSearchParams, WithdrawSearchResult } from "@/types/wallet";

export function searchWithdrawals(params: WithdrawSearchParams) {
  return request<WithdrawSearchResult>({
    url: "/v1/admin/wallets/withdraw",
    method: "GET",
    params
  });
}

export function getWithdrawalDetail(withdrawId: number) {
  return request<WithdrawDetail>({
    url: `/v1/admin/wallets/withdraw/${withdrawId}`,
    method: "GET"
  });
}

export function auditWithdrawal(withdrawId: number, payload: AuditWithdrawPayload) {
  return request<void>({
    url: `/v1/admin/wallets/withdraw/${withdrawId}/audit`,
    method: "POST",
    data: payload
  });
}
