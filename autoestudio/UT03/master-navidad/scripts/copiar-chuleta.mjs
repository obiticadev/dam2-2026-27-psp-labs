import { copyFileSync } from 'node:fs';
copyFileSync(new URL('../../chuleta-psp.html', import.meta.url), new URL('../public/chuleta.html', import.meta.url));
