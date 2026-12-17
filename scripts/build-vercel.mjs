import fs from 'node:fs';
import path from 'node:path';

const root = process.cwd();
const staticDir = path.join(root, 'src', 'main', 'resources', 'static');
const outDir = path.join(root, 'vercel-dist');

fs.rmSync(outDir, { recursive: true, force: true });
fs.cpSync(staticDir, outDir, { recursive: true });

const backendUrl = (process.env.BACKEND_API_URL || process.env.VITE_API_URL || '').trim().replace(/\/+$/, '');
const envConfigContent = `// Generated at build time for Vercel deployment
window.SVMS_API_BASE = ${JSON.stringify(backendUrl)};
`;

fs.writeFileSync(path.join(outDir, 'js', 'env-config.js'), envConfigContent, 'utf8');

console.log(`[vercel-build] Copied static assets to ${outDir}`);
console.log(`[vercel-build] SVMS_API_BASE = ${backendUrl || '(empty — set BACKEND_API_URL env var on Vercel)'}`);
