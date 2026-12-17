# Hosting Smart Vehicle Management System on Vercel

This repository is **directly compatible with Vercel** out of the box and supports two modes:

1. **Zero-Config Standalone Vercel Mode (Works Immediately on Deploy):**
   - When you deploy this repository to Vercel without setting `BACKEND_API_URL`, Vercel automatically deploys `vercel-dist/` (static UI) **plus** the Node.js Serverless API in `api/[...path].js`.
   - Login, Registration, Dashboard charts, Vehicle CRUD, Maintenance, Insurance, 30-day expiry alerts, PDF/CSV downloads, and the live OOP Concepts Demo all work immediately on your `*.vercel.app` domain (using warm serverless `/tmp` storage seeded with the 22 sample vehicles, 5 owners, 2 admins, etc.).

2. **Full Java 21 + Spring Boot + MySQL 8 Proxy Mode (For Production / Viva Persistence):**
   - Deploy the Java 21 Spring Boot backend using `Dockerfile` / `render.yaml` on Render, Railway, or Koyeb connected to a MySQL 8 database.
   - In **Vercel → Project Settings → Environment Variables**, set `BACKEND_API_URL` = `https://<your-spring-boot-url>` (or enter it in the **Backend URL** modal on the login screen).
   - `api/[...path].js` automatically proxies all `/api/*` requests directly to your Java 21 + Spring Boot + MySQL 8 backend on the same origin with zero CORS issues!

---

## Step 1: Provision a Cloud MySQL 8 Database
Create a free MySQL 8 instance (for example on **Aiven** or **Railway**) and note:
- `DB_URL` (e.g. `jdbc:mysql://<host>:<port>/smart_vehicle_management?createDatabaseIfNotExist=true&useSSL=true&requireSSL=true`)
- `DB_USERNAME`
- `DB_PASSWORD`

---

## Step 2: Deploy the Java 21 Spring Boot Backend (Render / Railway / Koyeb)
1. Push this repository to GitHub.
2. On **Render**, choose **New → Blueprint** (uses `render.yaml`) or **New → Web Service** (uses `Dockerfile`).
3. Set Environment Variables on the backend service:
   - `DB_URL`
   - `DB_USERNAME`
   - `DB_PASSWORD`
   - `JWT_SECRET` (any 32+ character secret)
   - `CORS_ALLOWED_ORIGINS` = `https://*.vercel.app,http://localhost:8080`
4. Wait for the backend to start and note its public URL, e.g. `https://smart-vehicle-management-api.onrender.com`.
5. Verify `https://<your-backend-url>/api/oop-demo` returns JSON.

> **Quick Viva Shortcut (No Cloud Backend Needed):**  
> During your college viva, you can run Spring Boot + XAMPP MySQL locally on port `8080`, expose it via `cloudflared tunnel --url http://localhost:8080` or `ngrok http 8080`, and use that HTTPS tunnel URL as `BACKEND_API_URL` in Vercel!

---

## Step 3: Deploy the Frontend on Vercel
1. Go to [vercel.com/new](https://vercel.com/new) and import your GitHub repository.
2. Vercel automatically detects `vercel.json`:
   - **Build Command:** `node scripts/build-vercel.mjs`
   - **Output Directory:** `vercel-dist`
3. Under **Environment Variables**, add:
   - `BACKEND_API_URL` = `https://smart-vehicle-management-api.onrender.com` *(no trailing slash)*
4. Click **Deploy**.

### Testing the Vercel Build Locally
```powershell
$env:BACKEND_API_URL="http://localhost:8080"
npm run build
```
This outputs the ready-to-deploy static bundle into `vercel-dist/`.
