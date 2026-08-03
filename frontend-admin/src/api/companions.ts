import { request } from "@/api/http";
import type {
  AuditCompanionPayload,
  CompanionApplyDetail,
  CompanionApplySearchParams,
  CompanionApplySearchResult
} from "@/types/companion";

export function searchCompanionApplications(params: CompanionApplySearchParams) {
  return request<CompanionApplySearchResult>({
    url: "/v1/admin/companions/applications",
    method: "GET",
    params
  });
}

export function getCompanionApplicationDetail(applyId: number) {
  return request<CompanionApplyDetail>({
    url: `/v1/admin/companions/applications/${applyId}`,
    method: "GET"
  });
}

export function auditCompanionApplication(payload: AuditCompanionPayload) {
  return request<void>({
    url: "/v1/admin/companions/audit",
    method: "POST",
    data: payload
  });
}
