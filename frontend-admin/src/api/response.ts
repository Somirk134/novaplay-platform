import type { Result } from '#/types/api';

import { requestConfig } from '#/config';

export function isSuccessResponse<T>(response: Result<T>): boolean {
  return response[requestConfig.codeField as keyof Result<T>] === requestConfig.successCode;
}

export function unwrapResponse<T>(response: Result<T>): T {
  if (!isSuccessResponse(response)) {
    throw new Error(String(response[requestConfig.messageField as keyof Result<T>]));
  }
  return response[requestConfig.dataField as keyof Result<T>] as T;
}

export function createSuccessResult<T>(data: T, message = 'success'): Result<T> {
  return {
    code: requestConfig.successCode,
    data,
    message,
  };
}

export function createErrorResult(message: string, code = -1): Result<null> {
  return {
    code,
    data: null,
    message,
  };
}
