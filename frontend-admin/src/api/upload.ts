import type { AxiosProgressEvent } from 'axios';

import { requestClient } from '#/api/request';
import { uploadConfig } from '#/config';

export interface UploadOptions {
  extraData?: Record<string, string>;
  file: File;
  onProgress?: (percent: number, event: AxiosProgressEvent) => void;
}

export interface UploadResult {
  fileName: string;
  fileSize: number;
  url: string;
}

export async function uploadFile(options: UploadOptions): Promise<UploadResult> {
  const { file, onProgress, extraData } = options;

  if (file.size > uploadConfig.maxSize) {
    throw new Error(`File size exceeds limit of ${uploadConfig.maxSize} bytes`);
  }

  if (!uploadConfig.accept.includes(file.type)) {
    throw new Error(`File type ${file.type} is not allowed`);
  }

  return requestClient.upload<UploadResult>(
    '/upload',
    {
      file,
      ...extraData,
    },
    {
      onUploadProgress: (event) => {
        if (!event.total) {
          return;
        }
        const percent = Math.round((event.loaded / event.total) * 100);
        onProgress?.(percent, event);
      },
    },
  );
}
