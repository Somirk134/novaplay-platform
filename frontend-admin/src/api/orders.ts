import { request } from "@/api/http";
import type { OrderDetail, OrderSearchParams, OrderSearchResult } from "@/types/order";

export function searchOrders(params: OrderSearchParams) {
  return request<OrderSearchResult>({
    url: "/v1/admin/orders/search",
    method: "GET",
    params
  });
}

export function getOrderDetail(orderId: number) {
  return request<OrderDetail>({
    url: `/v1/admin/orders/${orderId}`,
    method: "GET"
  });
}

export function closeOrder(orderId: number, reason: string) {
  return request<void>({
    url: `/v1/admin/orders/${orderId}/close`,
    method: "POST",
    params: { reason }
  });
}
