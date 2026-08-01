import { defineConfig } from '@vben/eslint-config';

export default defineConfig([
  {
    files: ['pnpm-workspace.yaml'],
    rules: {
      'pnpm/yaml-no-unused-catalog-item': 'off',
    },
  },
  {
    files: ['**/package.json'],
    rules: {
      'jsonc/sort-keys': 'off',
    },
  },
]);
