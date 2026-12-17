import fs from 'node:fs';
import path from 'node:path';

const root = process.cwd();
const staticDir = path.join(root, 'src', 'main', 'resources', 'static');
const outDir = path.join(root, 'vercel-dist');

fs.rmSync(outDir, { recursive: true, force: true });
fs.cpSync(staticDir, outDir, { recursive: true });

// Keep SVMS_API_BASE empty by default so Vercel routes /api/* to api/[...path].js
// (which either proxies to BACKEND_API_URL or runs Vercel serverless standalone mode).
const directUrl = (process.env.FORCE_DIRECT_API === 'true' ? (process.env.BACKEND_API_URL || '') : '').trim().replace(/\/+$/, '');
const envConfigContent = `// Generated at build time for Vercel deployment
window.SVMS_API_BASE = ${JSON.stringify(directUrl)};
`;

fs.writeFileSync(path.join(outDir, 'js', 'env-config.js'), envConfigContent, 'utf8');

console.log(`[vercel-build] Copied static assets to ${outDir}`);
console.log(`[vercel-build] API mode = ${process.env.BACKEND_API_URL ? 'Vercel /api proxy -> ' + process.env.BACKEND_API_URL : 'Vercel standalone serverless /api'}`);
