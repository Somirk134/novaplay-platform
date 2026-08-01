import type { App } from 'vue';

import { registerAccessDirective } from '@vben/access';

export function setupDirectives(app: App): void {
  registerAccessDirective(app);
}
