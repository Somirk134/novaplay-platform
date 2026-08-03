export type OrderStatus =
  | "CREATED"
  | "PENDING_PAYMENT"
  | "PAID"
  | "PENDING_ACCEPT"
  | "ACCEPTED"
  | "IN_SERVICE"
  | "PENDING_CONFIRM"
  | "PENDING_REVIEW"
  | "COMPLETED"
  | "CANCELLED"
  | "REFUNDING"
  | "REFUNDED"
  | "REJECTED"
  | "DISPUTING"
  | "CLOSED"
  | "EXPIRED";

export interface OrderListItem {
  orderId: number;
  orderNo: string;
  userId: number;
  companionId: number;
  studioId: number;
  status: OrderStatus | string;
  payAmount: number;
  gameName: string;
  serviceTitle: string;
  createdAt: string;
}

export interface OrderSearchParams {
  userId?: number | string;
  companionId?: number | string;
  studioId?: number | string;
  status?: string;
  orderNo?: string;
  page: number;
  size: number;
}

export interface OrderSearchResult {
  total: number;
  items: OrderListItem[];
}

export interface OrderStatusLog {
  id: number;
  fromStatus?: string;
  toStatus: string;
  operatorType?: string;
  operatorId?: number;
  changeReason?: string;
  createdAt?: string;
}

export interface OrderDetail {
  orderId: number;
  orderNo: string;
  userId: number;
  companionId: number;
  studioId: number;
  gameId: number;
  serviceId: number;
  fulfillType: string;
  status: OrderStatus | string;
  pricingType: string;
  quantity: number;
  unitPrice: number;
  totalAmount: number;
  discountAmount: number;
  payAmount: number;
  platformFee: number;
  userRemark?: string;
  rejectReason?: string;
  paidAt?: string;
  acceptedAt?: string;
  serviceStartAt?: string;
  serviceEndAt?: string;
  completedAt?: string;
  cancelledAt?: string;
  expirePayAt?: string;
  expireAcceptAt?: string;
  createdAt?: string;
  snapshot?: unknown;
  statusLogs?: OrderStatusLog[];
}
