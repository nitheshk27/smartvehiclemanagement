const API = {
    getBaseUrl() {
        const params = new URLSearchParams(window.location.search);
        const queryApi = params.get('api');
        if (queryApi && /^https?:\/\//i.test(queryApi.trim())) {
            const clean = queryApi.trim().replace(/\/+$/, '');
            localStorage.setItem('svms_api_base', clean);
            return clean;
        }
        const raw = (window.SVMS_API_BASE || localStorage.getItem('svms_api_base') || '').trim();
        return raw.replace(/\/+$/, '');
    },
    setBaseUrl(url) {
        const clean = (url || '').trim().replace(/\/+$/, '');
        if (clean) {
            localStorage.setItem('svms_api_base', clean);
        } else {
            localStorage.removeItem('svms_api_base');
        }
        return clean;
    },
    buildUrl(path) {
        const base = this.getBaseUrl();
        return base ? `${base}${path}` : path;
    },
    getToken() {
        return localStorage.getItem('svms_token');
    },
    setSession(auth) {
        localStorage.setItem('svms_token', auth.token);
        localStorage.setItem('svms_user', JSON.stringify(auth));
    },
    clearSession() {
        localStorage.removeItem('svms_token');
        localStorage.removeItem('svms_user');
    },
    getUser() {
        try {
            return JSON.parse(localStorage.getItem('svms_user') || 'null');
        } catch {
            return null;
        }
    },

    async request(path, options = {}) {
        const token = this.getToken();
        const headers = {
            'Content-Type': 'application/json',
            ...(options.headers || {})
        };
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        let res;
        try {
            res = await fetch(this.buildUrl(path), { ...options, headers });
        } catch (networkErr) {
            const base = this.getBaseUrl();
            if (!base && window.location.hostname !== 'localhost' && window.location.hostname !== '127.0.0.1') {
                if (typeof window.openBackendConfigModal === 'function') {
                    window.openBackendConfigModal();
                }
                throw new Error('Backend API URL is not configured. Please connect your Spring Boot backend URL.');
            }
            throw new Error(`Unable to reach backend API${base ? ' (' + base + ')' : ''}. Check that Spring Boot is running.`);
        }

        if (res.status === 401 && !path.includes('/api/auth/login')) {
            this.clearSession();
            window.location.reload();
            throw new Error('Session expired. Please sign in again.');
        }

        const contentType = res.headers.get('content-type') || '';
        const payload = contentType.includes('application/json') ? await res.json() : await res.text();

        if (!res.ok) {
            if (res.status === 404 && typeof payload === 'string' && payload.includes('NOT_FOUND')) {
                if (typeof window.openBackendConfigModal === 'function') {
                    window.openBackendConfigModal();
                }
                throw new Error('Vercel frontend cannot find /api/* because BACKEND_API_URL is not configured yet. Connect your Spring Boot backend URL in the popup.');
            }
            if (payload && typeof payload === 'object') {
                const detail = payload.validationErrors
                    ? Object.entries(payload.validationErrors).map(([k, v]) => `${k}: ${v}`).join(' | ')
                    : '';
                throw new Error(detail || payload.message || `Request failed (${res.status})`);
            }
            throw new Error(payload || `Request failed (${res.status})`);
        }
        return payload;
    },

    async downloadReport(reportType, format) {
        const token = this.getToken();
        const res = await fetch(this.buildUrl(`/api/reports/${reportType}?format=${format}`), {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        if (!res.ok) {
            throw new Error(`Failed to download ${format.toUpperCase()} report (${res.status})`);
        }
        const blob = await res.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `svms-${reportType}-report.${format}`;
        document.body.appendChild(a);
        a.click();
        a.remove();
        window.URL.revokeObjectURL(url);
    }
};
