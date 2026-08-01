export const uploadConfig = {
  maxSize: 10 * 1024 * 1024,
  accept: ['image/jpeg', 'image/png', 'image/webp', 'application/pdf'],
  chunkSize: 2 * 1024 * 1024,
  concurrent: 3,
};
