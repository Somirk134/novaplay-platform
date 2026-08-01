export interface Result<T = unknown> {
  code: number;
  data: T;
  message: string;
}

export interface PageParam {
  pageNo: number;
  pageSize: number;
}

export interface PageQuery extends PageParam {
  keyword?: string;
  orderBy?: string;
  orderDirection?: 'asc' | 'desc';
}

export interface PageResult<T = unknown> {
  list: T[];
  pageNo: number;
  pageSize: number;
  total: number;
}

export interface RequestConfig {
  baseURL: string;
  codeField: string;
  dataField: string;
  enableCancelDuplicate: boolean;
  enableRefreshToken: boolean;
  enableRequestLog: boolean;
  messageField: string;
  successCode: number;
  timeout: number;
  withCredentials: boolean;
}

export type RequestMethod = 'DELETE' | 'GET' | 'PATCH' | 'POST' | 'PUT';

export interface RequestOptions {
  data?: unknown;
  headers?: Record<string, string>;
  method?: RequestMethod;
  params?: Record<string, unknown>;
  responseType?: 'arraybuffer' | 'blob' | 'json' | 'text';
  showLoading?: boolean;
  timeout?: number;
  url: string;
  withToken?: boolean;
}
