import { http } from '#/api/http';

export interface DownloadOptions {
  fileName?: string;
  params?: Record<string, unknown>;
  url: string;
}

export async function downloadFile(options: DownloadOptions): Promise<void> {
  const { url, fileName, params } = options;
  const response = await http.get<Blob>(url, {
    params,
    responseType: 'blob',
  });

  const blob = new Blob([response.data]);
  const objectUrl = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = objectUrl;
  link.download = fileName || 'download';
  document.body.append(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(objectUrl);
}
