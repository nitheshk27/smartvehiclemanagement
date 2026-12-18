const {
    loadStore,
    saveStore,
    hashPassword,
    verifyPassword,
    signJwt,
    verifyJwt,
    normalizeReg,
    isValidReg,
    formatReg,
    vehicleAge,
    formatINR,
    computeVehicleOopMetrics,
    computeInsuranceStatus
} = require('./_store');

function sendJson(res, status, data) {
    res.statusCode = status;
    res.setHeader('Content-Type', 'application/json; charset=utf-8');
    res.end(JSON.stringify(data));
}

function sendError(res, status, error, message, path, validationErrors = null) {
    sendJson(res, status, {
        timestamp: new Date().toISOString(),
        status,
        error,
        message,
        path,
        validationErrors
    });
}

async function readBody(req) {
    if (req.body && typeof req.body === 'object') return req.body;
    if (typeof req.body === 'string') {
        try { return JSON.parse(req.body); } catch { return {}; }
    }
    const chunks = [];
    for await (const chunk of req) chunks.push(chunk);
    const raw = Buffer.concat(chunks).toString('utf8');
    if (!raw) return {};
    try { return JSON.parse(raw); } catch { return {}; }
}

function getBearerToken(req) {
    const auth = req.headers.authorization || req.headers.Authorization || '';
    if (auth.startsWith('Bearer ')) return auth.slice(7).trim();
    const url = new URL(req.url, 'http://localhost');
    return url.searchParams.get('token') || null;
}

function getAuthUser(req, store) {
    const claims = verifyJwt(getBearerToken(req));
    if (!claims || !claims.sub) return null;
    return store.users.find(u => u.username === claims.sub) || null;
}

function mapVehicle(v, store) {
    const owner = store.owners.find(o => o.id === v.ownerId) || null;
    const cat = store.categories.find(c => c.id === v.categoryId) || null;
    const metrics = computeVehicleOopMetrics(v);
    return {
        ...v,
        ...metrics,
        ownerName: owner ? owner.fullName : null,
        ownerEmail: owner ? owner.email : null,
        categoryName: cat ? cat.name : null
    };
}

function mapMaintenance(m, store) {
    const v = store.vehicles.find(x => x.id === m.vehicleId) || {};
    const owner = store.owners.find(o => o.id === v.ownerId) || null;
    return {
        ...m,
        registrationNumber: formatReg(v.registrationNumber || ''),
        vehicleLabel: `${v.brand || ''} ${v.model || ''}`.trim(),
        ownerName: owner ? owner.fullName : 'N/A'
    };
}

function mapInsurance(i, store) {
    const v = store.vehicles.find(x => x.id === i.vehicleId) || {};
    const owner = store.owners.find(o => o.id === v.ownerId) || null;
    const st = computeInsuranceStatus(i.expiryDate);
    return {
        ...i,
        registrationNumber: formatReg(v.registrationNumber || ''),
        vehicleLabel: `${v.brand || ''} ${v.model || ''}`.trim(),
        ownerName: owner ? owner.fullName : 'N/A',
        daysRemaining: st.daysRemaining,
        status: st.status
    };
}

function buildOopDemo() {
    const steps = [
        '1. Vehicle(reg, brand, model, ...) [Abstract Base Class] constructor executed',
        '2. MotorVehicle(engineCc, fuelType, mileage) constructor executed',
        '3. FourWheeler(doors, seats, transmission) constructor executed',
        '4. Car(bodyType, sunroof, airbags) [Level 4 Subclass] constructor executed'
    ];
    const samples = [
        { vehicleType: 'TWO_WHEELER', registrationNumber: 'KA05MN4411', brand: 'Royal Enfield', model: 'Classic 350', manufactureYear: 2023, purchasePrice: 215000, odometerKm: 8200, hasGear: true, bikeType: 'Cruiser', twoWheelerCc: 349, runtimeClass: 'TwoWheeler' },
        { vehicleType: 'FOUR_WHEELER', registrationNumber: 'KA03CD7788', brand: 'Mahindra', model: 'Bolero Neo', manufactureYear: 2022, purchasePrice: 1080000, odometerKm: 31500, engineCapacityCc: 1493, fuelType: 'Diesel', transmissionType: 'Manual', seatingCapacity: 7, runtimeClass: 'FourWheeler' },
        { vehicleType: 'CAR', registrationNumber: 'KA01AB2026', brand: 'Honda', model: 'City ZX', manufactureYear: 2024, purchasePrice: 1550000, odometerKm: 12400, engineCapacityCc: 1498, fuelType: 'Petrol', transmissionType: 'Automatic', seatingCapacity: 5, bodyType: 'Sedan', hasSunroof: true, airbagCount: 6, runtimeClass: 'Car' },
        { vehicleType: 'ELECTRIC_VEHICLE', registrationNumber: 'KA01EV9001', brand: 'Tata', model: 'Nexon EV Max', manufactureYear: 2025, purchasePrice: 1899000, odometerKm: 6400, batteryCapacityKwh: 40.5, rangePerChargeKm: 453, chargingTimeHours: 6.5, runtimeClass: 'ElectricVehicle' },
        { vehicleType: 'COMMERCIAL_VEHICLE', registrationNumber: 'KA02TR5500', brand: 'Ashok Leyland', model: 'Ecomet 1215', manufactureYear: 2021, purchasePrice: 2450000, odometerKm: 92000, payloadCapacityTons: 8.5, axleCount: 2, permitType: 'National Permit', runtimeClass: 'CommercialVehicle' }
    ];

    const dispatch = samples.map(s => {
        const m = computeVehicleOopMetrics(s);
        return {
            referenceType: 'Vehicle',
            runtimeClass: s.runtimeClass,
            categoryLabel: m.categoryLabel,
            registrationBadge: m.registrationBadge,
            calculatedMaintenanceCost: m.estimatedMaintenanceCost,
            calculatedAnnualPremium: m.estimatedAnnualPremium,
            displayDetails: m.displayDetails,
            maintenanceScheduleSummary: m.maintenanceScheduleSummary,
            complianceStatus: m.complianceStatus,
            zeroDepEligible: m.zeroDepEligible
        };
    });

    const lines = [
        '=================================================================',
        '  SMART VEHICLE MANAGEMENT SYSTEM - JAVA OOP (MODULE 3) DEMO',
        '=================================================================',
        '',
        '[1] CONSTRUCTOR EXECUTION ORDER (Multilevel Inheritance: Vehicle -> MotorVehicle -> FourWheeler -> Car)',
        ...steps.map(s => `    -> ${s}`),
        '',
        '[2] DYNAMIC METHOD DISPATCH (Vehicle[] reference iterating over mixed subclasses)',
        ...dispatch.map(d => `    Runtime Class: ${d.runtimeClass} | Maint Cost: ${formatINR(d.calculatedMaintenanceCost)} | Premium: ${formatINR(d.calculatedAnnualPremium)}\n      ${d.displayDetails}`),
        '',
        '[3] INTERFACE POLYMORPHISM (Maintainable & Insurable contracts)',
        ...dispatch.map(d => `    Maintainable[${d.runtimeClass}] -> cost=${formatINR(d.calculatedMaintenanceCost)} | Insurable -> premium=${formatINR(d.calculatedAnnualPremium)}, zeroDep=${d.zeroDepEligible}`),
        '',
        '[4] FINAL KEYWORD (final class, final method, final variable)',
        ...dispatch.map(d => `    ${d.complianceStatus}`),
        '',
        '[5] STATIC UTILITY METHODS (VehicleUtils)',
        `    isValidRegistrationNumber('KA01AB2026') = ${isValidReg('KA01AB2026')}`,
        `    isValidRegistrationNumber('INVALID-123') = ${isValidReg('INVALID-123')}`,
        `    formatRegistrationNumber('ka01ev9001') = ${formatReg('ka01ev9001')}`,
        `    calculateVehicleAge(2021) = ${vehicleAge(2021)} years`,
        `    formatCurrency(1899000.0) = ${formatINR(1899000)}`
    ];

    return {
        constructorExecutionOrder: steps,
        dynamicMethodDispatch: dispatch,
        interfacePolymorphism: dispatch.map(d => `Maintainable[${d.runtimeClass}] -> cost=${formatINR(d.calculatedMaintenanceCost)} | Insurable -> premium=${formatINR(d.calculatedAnnualPremium)}, zeroDep=${d.zeroDepEligible}`),
        finalKeywordDemo: {
            finalClass: 'FinalCompliancePolicy (cannot be extended/subclassed)',
            finalMethod: 'Vehicle.getRegistrationBadge() & FinalCompliancePolicy.evaluateCompliance(Vehicle)',
            finalConstants: { MAX_SPEED_LIMIT_KMH: 120, MAX_COMMERCIAL_AGE_YEARS: 15, MAX_PASSENGER_AGE_YEARS: 20 },
            evaluations: dispatch.map(d => d.complianceStatus)
        },
        staticUtilityDemo: {
            validSampleReg: isValidReg('KA01AB2026'),
            invalidSampleReg: isValidReg('INVALID-123'),
            formattedReg: formatReg('ka01ev9001'),
            vehicleAge2021: vehicleAge(2021),
            depreciationPercent2021: 50.0,
            formattedCurrency: formatINR(1899000)
        },
        consoleTranscript: lines.join('\n')
    };
}

function buildCsv(headers, rows) {
    const esc = (v) => `"${String(v ?? '').replace(/"/g, '""')}"`;
    return [headers.map(esc).join(','), ...rows.map(r => r.map(esc).join(','))].join('\r\n');
}

function buildMinimalPdf(title, lines) {
    const pdfEscape = (s) => String(s).replace(/[^\x20-\x7E]/g, ' ').replace(/\\/g, '\\\\').replace(/\(/g, '\\(').replace(/\)/g, '\\)');
    const ops = ['BT', '/F1 13 Tf', '40 790 Td', `(${pdfEscape(title)}) Tj`, '/F1 8.5 Tf', '0 -22 Td'];
    for (const line of lines.slice(0, 42)) {
        ops.push(`(${pdfEscape(line)}) Tj`, '0 -16 Td');
    }
    ops.push('ET');
    const stream = ops.join('\n');
    const objs = [
        '1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj',
        '2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj',
        '3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj',
        `4 0 obj << /Length ${Buffer.byteLength(stream, 'utf8')} >> stream\n${stream}\nendstream endobj`,
        '5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj'
    ];
    let pdf = '%PDF-1.4\n';
    const offsets = [0];
    for (const o of objs) {
        offsets.push(Buffer.byteLength(pdf, 'utf8'));
        pdf += o + '\n';
    }
    const xrefStart = Buffer.byteLength(pdf, 'utf8');
    pdf += `xref\n0 ${objs.length + 1}\n0000000000 65535 f \n`;
    for (let i = 1; i < offsets.length; i++) {
        pdf += String(offsets[i]).padStart(10, '0') + ' 00000 n \n';
    }
    pdf += `trailer << /Size ${objs.length + 1} /Root 1 0 R >>\nstartxref\n${xrefStart}\n%%EOF`;
    return Buffer.from(pdf, 'utf8');
}

function resolveApiPath(reqUrl) {
    const urlObj = new URL(reqUrl || '/', 'http://localhost');
    const rewritePath = urlObj.searchParams.get('__path');
    let pathname = urlObj.pathname;
    if (rewritePath && (pathname === '/api/index' || pathname === '/api/index.js' || pathname === '/api')) {
        pathname = '/api/' + rewritePath.replace(/^\/+/, '');
    } else if (!pathname.startsWith('/api')) {
        pathname = '/api/' + pathname.replace(/^\/+/, '');
    }
    urlObj.searchParams.delete('__path');
    const qs = urlObj.searchParams.toString();
    return {
        pathname,
        urlObj,
        fullPath: pathname + (qs ? `?${qs}` : '')
    };
}

async function proxyToBackend(req, res, backendBase, fullPath) {
    const targetUrl = `${backendBase.replace(/\/+$/, '')}${fullPath}`;
    const headers = {};
    if (req.headers.authorization) headers.authorization = req.headers.authorization;
    if (req.headers['content-type']) headers['content-type'] = req.headers['content-type'];
    const init = { method: req.method, headers };
    if (!['GET', 'HEAD'].includes(req.method)) {
        const body = await readBody(req);
        if (Object.keys(body).length > 0) init.body = JSON.stringify(body);
    }
    const upstream = await fetch(targetUrl, init);
    res.statusCode = upstream.status;
    res.setHeader('X-SVMS-Runtime', 'spring-boot-proxy');
    for (const h of ['content-type', 'content-disposition']) {
        const val = upstream.headers.get(h);
        if (val) res.setHeader(h, val);
    }
    const buf = Buffer.from(await upstream.arrayBuffer());
    res.end(buf);
}

module.exports = async (req, res) => {
    const { pathname, urlObj, fullPath } = resolveApiPath(req.url);
    const backendBase = (process.env.BACKEND_API_URL || '').trim();
    if (backendBase) {
        try {
            return await proxyToBackend(req, res, backendBase, fullPath);
        } catch (err) {
            return sendError(res, 502, 'Bad Gateway', `Upstream Spring Boot backend unreachable: ${err.message}`, pathname);
        }
    }

    res.setHeader('X-SVMS-Runtime', 'vercel-serverless');
    const method = req.method.toUpperCase();
    const store = loadStore();

    try {
        if (method === 'OPTIONS') {
            res.statusCode = 200;
            return res.end();
        }

        // Public OOP Demo endpoint
        if (pathname === '/api/oop-demo' && method === 'GET') {
            return sendJson(res, 200, buildOopDemo());
        }

        // Auth: Login
        if (pathname === '/api/auth/login' && method === 'POST') {
            const body = await readBody(req);
            const idf = String(body.usernameOrEmail || '').trim().toLowerCase();
            const user = store.users.find(u => u.username.toLowerCase() === idf || u.email.toLowerCase() === idf);
            if (!user || !verifyPassword(body.password, user.passwordHash)) {
                return sendError(res, 401, 'Unauthorized', 'Invalid username/email or password.', pathname);
            }
            const owner = store.owners.find(o => o.userId === user.id);
            const token = signJwt({ sub: user.username, role: user.role });
            return sendJson(res, 200, {
                token,
                tokenType: 'Bearer',
                userId: user.id,
                ownerId: owner ? owner.id : null,
                username: user.username,
                fullName: user.fullName,
                email: user.email,
                phone: user.phone,
                role: user.role
            });
        }

        // Auth: Register
        if (pathname === '/api/auth/register' && method === 'POST') {
            const body = await readBody(req);
            const username = String(body.username || '').trim();
            const email = String(body.email || '').trim().toLowerCase();
            if (!body.fullName || !username || !email || !body.password || String(body.password).length < 6) {
                return sendError(res, 400, 'Validation Failed', 'All required registration fields must be valid (password >= 6 chars).', pathname);
            }
            if (store.users.some(u => u.username.toLowerCase() === username.toLowerCase())) {
                return sendError(res, 409, 'Conflict', `Username '${username}' is already taken.`, pathname);
            }
            if (store.users.some(u => u.email.toLowerCase() === email)) {
                return sendError(res, 409, 'Conflict', `Email '${email}' is already registered.`, pathname);
            }
            const user = {
                id: store.seq.user++,
                fullName: body.fullName.trim(),
                email,
                username,
                passwordHash: hashPassword(body.password),
                role: 'OWNER',
                phone: String(body.phone || '+91-9800000000').trim(),
                active: true,
                createdAt: new Date().toISOString()
            };
            const owner = {
                id: store.seq.owner++,
                userId: user.id,
                fullName: user.fullName,
                email,
                phone: user.phone,
                address: body.address || 'Bengaluru, Karnataka',
                licenseNumber: String(body.licenseNumber || `KA-DL-${Date.now().toString().slice(-6)}`).toUpperCase(),
                city: body.city || 'Bengaluru',
                createdAt: new Date().toISOString()
            };
            store.users.push(user);
            store.owners.push(owner);
            saveStore(store);
            const token = signJwt({ sub: user.username, role: user.role });
            return sendJson(res, 201, {
                token, tokenType: 'Bearer', userId: user.id, ownerId: owner.id,
                username: user.username, fullName: user.fullName, email: user.email, phone: user.phone, role: user.role
            });
        }

        // Require Auth for all remaining /api/* routes
        const currentUser = getAuthUser(req, store);
        if (!currentUser) {
            return sendError(res, 401, 'Unauthorized', 'Authentication required.', pathname);
        }
        const isAdmin = currentUser.role === 'ADMIN';
        const currentOwner = store.owners.find(o => o.userId === currentUser.id) || null;
        const ownerScopeId = isAdmin ? null : (currentOwner ? currentOwner.id : -1);

        // Auth Profile & Password
        if (pathname === '/api/auth/me' && method === 'GET') {
            return sendJson(res, 200, {
                userId: currentUser.id, ownerId: currentOwner ? currentOwner.id : null,
                username: currentUser.username, fullName: currentUser.fullName,
                email: currentUser.email, phone: currentUser.phone, role: currentUser.role
            });
        }
        if (pathname === '/api/auth/profile' && method === 'PUT') {
            const body = await readBody(req);
            currentUser.fullName = String(body.fullName || currentUser.fullName).trim();
            currentUser.email = String(body.email || currentUser.email).trim().toLowerCase();
            if (body.phone) currentUser.phone = body.phone.trim();
            if (currentOwner) {
                currentOwner.fullName = currentUser.fullName;
                currentOwner.email = currentUser.email;
                currentOwner.phone = currentUser.phone;
            }
            saveStore(store);
            return sendJson(res, 200, {
                userId: currentUser.id, ownerId: currentOwner ? currentOwner.id : null,
                username: currentUser.username, fullName: currentUser.fullName,
                email: currentUser.email, phone: currentUser.phone, role: currentUser.role
            });
        }
        if (pathname === '/api/auth/password' && method === 'PUT') {
            const body = await readBody(req);
            if (!verifyPassword(body.currentPassword, currentUser.passwordHash)) {
                return sendError(res, 400, 'Bad Request', 'Current password is incorrect.', pathname);
            }
            currentUser.passwordHash = hashPassword(body.newPassword);
            saveStore(store);
            return sendJson(res, 200, { message: 'Password updated successfully.' });
        }

        // Dashboard stats
        if (pathname === '/api/dashboard/stats' && method === 'GET') {
            const scopedVehicles = isAdmin ? store.vehicles : store.vehicles.filter(v => v.ownerId === ownerScopeId);
            const scopedIds = new Set(scopedVehicles.map(v => v.id));
            const scopedMaint = store.maintenance.filter(m => scopedIds.has(m.vehicleId));
            const scopedIns = store.insurance.filter(i => scopedIds.has(i.vehicleId));
            const scopedNotifs = isAdmin ? store.notifications : store.notifications.filter(n => n.userId === currentUser.id);

            const byType = {};
            for (const v of scopedVehicles) byType[v.vehicleType] = (byType[v.vehicleType] || 0) + 1;

            const activeVehicles = scopedVehicles.filter(v => v.status === 'ACTIVE').length;
            const underMaintenanceVehicles = scopedVehicles.filter(v => v.status === 'UNDER_MAINTENANCE').length;
            const inactiveVehicles = scopedVehicles.filter(v => v.status === 'INACTIVE').length;

            const monthly = {};
            for (const m of [...scopedMaint].sort((a, b) => a.serviceDate.localeCompare(b.serviceDate))) {
                const dt = new Date(m.serviceDate);
                const key = dt.toLocaleString('en-US', { month: 'short', year: 'numeric' });
                monthly[key] = (monthly[key] || 0) + Number(m.cost || 0);
            }

            return sendJson(res, 200, {
                totalVehicles: scopedVehicles.length,
                activeVehicles,
                inactiveVehicles,
                underMaintenanceVehicles,
                totalOwners: isAdmin ? store.owners.length : 1,
                insuranceAlerts: scopedIns.filter(i => computeInsuranceStatus(i.expiryDate).status !== 'ACTIVE').length,
                unreadNotifications: scopedNotifs.filter(n => !n.read).length,
                upcomingMaintenanceCount: scopedMaint.filter(m => m.status !== 'COMPLETED').length,
                totalMaintenanceSpend: scopedMaint.reduce((s, m) => s + Number(m.cost || 0), 0),
                vehiclesByType: byType,
                vehiclesByStatus: { ACTIVE: activeVehicles, UNDER_MAINTENANCE: underMaintenanceVehicles, INACTIVE: inactiveVehicles },
                monthlyMaintenanceCost: monthly
            });
        }

        // Vehicles CRUD
        if (pathname === '/api/vehicles' && method === 'GET') {
            const search = (urlObj.searchParams.get('search') || '').trim().toLowerCase();
            const type = (urlObj.searchParams.get('type') || '').trim().toUpperCase();
            const status = (urlObj.searchParams.get('status') || '').trim().toUpperCase();
            const categoryId = urlObj.searchParams.get('categoryId') ? Number(urlObj.searchParams.get('categoryId')) : null;

            const list = store.vehicles
                .filter(v => isAdmin || v.ownerId === ownerScopeId)
                .filter(v => !type || v.vehicleType === type)
                .filter(v => !status || v.status === status)
                .filter(v => !categoryId || v.categoryId === categoryId)
                .map(v => mapVehicle(v, store))
                .filter(v => !search || [v.registrationNumber, v.brand, v.model, v.ownerName].some(x => String(x || '').toLowerCase().includes(search)))
                .sort((a, b) => b.id - a.id);

            return sendJson(res, 200, list);
        }
        if (pathname === '/api/vehicles' && method === 'POST') {
            const body = await readBody(req);
            const reg = normalizeReg(body.registrationNumber);
            if (!isValidReg(reg)) {
                return sendError(res, 400, 'Bad Request', `Invalid registration number format. Expected RTO format like KA01AB1234 (got: ${body.registrationNumber})`, pathname);
            }
            if (store.vehicles.some(v => normalizeReg(v.registrationNumber) === reg)) {
                return sendError(res, 409, 'Conflict', `A vehicle with registration number ${reg} already exists.`, pathname);
            }
            const targetOwnerId = isAdmin ? Number(body.ownerId) : ownerScopeId;
            const vehicle = {
                ...body,
                id: store.seq.vehicle++,
                registrationNumber: reg,
                ownerId: targetOwnerId,
                categoryId: Number(body.categoryId),
                status: body.status || 'ACTIVE',
                createdAt: new Date().toISOString()
            };
            store.vehicles.push(vehicle);
            saveStore(store);
            return sendJson(res, 201, mapVehicle(vehicle, store));
        }
        const vehicleMatch = pathname.match(/^\/api\/vehicles\/(\d+)$/);
        if (vehicleMatch) {
            const id = Number(vehicleMatch[1]);
            const idx = store.vehicles.findIndex(v => v.id === id);
            if (idx === -1) return sendError(res, 404, 'Not Found', `Vehicle not found with ID: ${id}`, pathname);
            const existing = store.vehicles[idx];
            if (!isAdmin && existing.ownerId !== ownerScopeId) {
                return sendError(res, 403, 'Forbidden', 'Access denied: you can only manage your own vehicles.', pathname);
            }
            if (method === 'GET') return sendJson(res, 200, mapVehicle(existing, store));
            if (method === 'PUT') {
                const body = await readBody(req);
                const reg = normalizeReg(body.registrationNumber || existing.registrationNumber);
                if (!isValidReg(reg)) return sendError(res, 400, 'Bad Request', 'Invalid registration number format.', pathname);
                const updated = {
                    ...existing,
                    ...body,
                    id,
                    vehicleType: existing.vehicleType,
                    registrationNumber: reg,
                    ownerId: isAdmin && body.ownerId ? Number(body.ownerId) : existing.ownerId,
                    categoryId: body.categoryId ? Number(body.categoryId) : existing.categoryId
                };
                store.vehicles[idx] = updated;
                saveStore(store);
                return sendJson(res, 200, mapVehicle(updated, store));
            }
            if (method === 'DELETE') {
                store.vehicles.splice(idx, 1);
                store.maintenance = store.maintenance.filter(m => m.vehicleId !== id);
                store.insurance = store.insurance.filter(i => i.vehicleId !== id);
                saveStore(store);
                return sendJson(res, 200, { message: 'Vehicle deleted successfully.' });
            }
        }

        // Owners CRUD
        if (pathname === '/api/owners' && method === 'GET') {
            const list = (isAdmin ? store.owners : store.owners.filter(o => o.id === ownerScopeId)).map(o => {
                const u = store.users.find(x => x.id === o.userId);
                return { ...o, username: u ? u.username : null, vehicleCount: store.vehicles.filter(v => v.ownerId === o.id).length };
            });
            return sendJson(res, 200, list);
        }
        if (pathname === '/api/owners' && method === 'POST') {
            if (!isAdmin) return sendError(res, 403, 'Forbidden', 'Only Admins can create new vehicle owners.', pathname);
            const body = await readBody(req);
            const email = String(body.email || '').trim().toLowerCase();
            if (store.owners.some(o => o.email.toLowerCase() === email)) {
                return sendError(res, 409, 'Conflict', `Email '${email}' already exists.`, pathname);
            }
            const u = {
                id: store.seq.user++, fullName: body.fullName, email,
                username: body.username || email.split('@')[0],
                passwordHash: hashPassword(body.password || 'Owner@123'), role: 'OWNER', phone: body.phone, active: true, createdAt: new Date().toISOString()
            };
            const o = {
                id: store.seq.owner++, userId: u.id, fullName: body.fullName, email,
                phone: body.phone, address: body.address, licenseNumber: String(body.licenseNumber || '').toUpperCase(),
                city: body.city || 'Bengaluru', createdAt: new Date().toISOString()
            };
            store.users.push(u);
            store.owners.push(o);
            saveStore(store);
            return sendJson(res, 201, { ...o, username: u.username, vehicleCount: 0 });
        }
        const ownerMatch = pathname.match(/^\/api\/owners\/(\d+)$/);
        if (ownerMatch) {
            const id = Number(ownerMatch[1]);
            const idx = store.owners.findIndex(o => o.id === id);
            if (idx === -1) return sendError(res, 404, 'Not Found', `Owner not found: ${id}`, pathname);
            if (!isAdmin && id !== ownerScopeId) return sendError(res, 403, 'Forbidden', 'Access denied.', pathname);
            if (method === 'PUT') {
                const body = await readBody(req);
                store.owners[idx] = { ...store.owners[idx], ...body, id };
                saveStore(store);
                return sendJson(res, 200, store.owners[idx]);
            }
            if (method === 'DELETE') {
                if (!isAdmin) return sendError(res, 403, 'Forbidden', 'Only Admins can delete owners.', pathname);
                store.owners.splice(idx, 1);
                store.vehicles = store.vehicles.filter(v => v.ownerId !== id);
                saveStore(store);
                return sendJson(res, 200, { message: 'Owner deleted successfully.' });
            }
        }

        // Categories CRUD
        if (pathname === '/api/categories' && method === 'GET') {
            return sendJson(res, 200, store.categories);
        }
        if (pathname === '/api/categories' && method === 'POST') {
            if (!isAdmin) return sendError(res, 403, 'Forbidden', 'Admin role required.', pathname);
            const body = await readBody(req);
            const cat = { id: store.seq.category++, name: body.name, description: body.description, baseMaintenanceRate: Number(body.baseMaintenanceRate || 1500), active: true };
            store.categories.push(cat);
            saveStore(store);
            return sendJson(res, 201, cat);
        }
        const catMatch = pathname.match(/^\/api\/categories\/(\d+)$/);
        if (catMatch) {
            if (!isAdmin) return sendError(res, 403, 'Forbidden', 'Admin role required.', pathname);
            const id = Number(catMatch[1]);
            const idx = store.categories.findIndex(c => c.id === id);
            if (idx === -1) return sendError(res, 404, 'Not Found', 'Category not found.', pathname);
            if (method === 'PUT') {
                const body = await readBody(req);
                store.categories[idx] = { ...store.categories[idx], ...body, id };
                saveStore(store);
                return sendJson(res, 200, store.categories[idx]);
            }
            if (method === 'DELETE') {
                store.categories.splice(idx, 1);
                saveStore(store);
                return sendJson(res, 200, { message: 'Category deleted.' });
            }
        }

        // Maintenance
        if (pathname === '/api/maintenance' && method === 'GET') {
            const allowedIds = new Set(store.vehicles.filter(v => isAdmin || v.ownerId === ownerScopeId).map(v => v.id));
            return sendJson(res, 200, store.maintenance.filter(m => allowedIds.has(m.vehicleId)).map(m => mapMaintenance(m, store)).sort((a, b) => b.serviceDate.localeCompare(a.serviceDate)));
        }
        if (pathname === '/api/maintenance/upcoming' && method === 'GET') {
            const allowedIds = new Set(store.vehicles.filter(v => isAdmin || v.ownerId === ownerScopeId).map(v => v.id));
            return sendJson(res, 200, store.maintenance.filter(m => allowedIds.has(m.vehicleId) && m.status !== 'COMPLETED').map(m => mapMaintenance(m, store)));
        }
        if (pathname === '/api/maintenance' && method === 'POST') {
            const body = await readBody(req);
            const v = store.vehicles.find(x => x.id === Number(body.vehicleId));
            if (!v) return sendError(res, 404, 'Not Found', 'Vehicle not found.', pathname);
            if (!isAdmin && v.ownerId !== ownerScopeId) return sendError(res, 403, 'Forbidden', 'Access denied.', pathname);
            const rec = { ...body, id: store.seq.maintenance++, vehicleId: v.id, status: body.status || 'SCHEDULED', createdAt: new Date().toISOString() };
            if (rec.status === 'IN_PROGRESS') v.status = 'UNDER_MAINTENANCE';
            store.maintenance.push(rec);
            saveStore(store);
            return sendJson(res, 201, mapMaintenance(rec, store));
        }
        const maintMatch = pathname.match(/^\/api\/maintenance\/(\d+)$/);
        if (maintMatch) {
            const id = Number(maintMatch[1]);
            if (method === 'GET') {
                const v = store.vehicles.find(x => x.id === id);
                if (!v) return sendError(res, 404, 'Not Found', 'Vehicle not found.', pathname);
                if (!isAdmin && v.ownerId !== ownerScopeId) return sendError(res, 403, 'Forbidden', 'Access denied.', pathname);
                return sendJson(res, 200, store.maintenance.filter(m => m.vehicleId === id).map(m => mapMaintenance(m, store)));
            }
            const idx = store.maintenance.findIndex(m => m.id === id);
            if (idx === -1) return sendError(res, 404, 'Not Found', 'Maintenance record not found.', pathname);
            const v = store.vehicles.find(x => x.id === store.maintenance[idx].vehicleId);
            if (!isAdmin && (!v || v.ownerId !== ownerScopeId)) return sendError(res, 403, 'Forbidden', 'Access denied.', pathname);
            if (method === 'PUT') {
                const body = await readBody(req);
                store.maintenance[idx] = { ...store.maintenance[idx], ...body, id };
                saveStore(store);
                return sendJson(res, 200, mapMaintenance(store.maintenance[idx], store));
            }
            if (method === 'DELETE') {
                store.maintenance.splice(idx, 1);
                saveStore(store);
                return sendJson(res, 200, { message: 'Maintenance record deleted.' });
            }
        }

        // Insurance
        if (pathname === '/api/insurance' && method === 'GET') {
            const allowedIds = new Set(store.vehicles.filter(v => isAdmin || v.ownerId === ownerScopeId).map(v => v.id));
            return sendJson(res, 200, store.insurance.filter(i => allowedIds.has(i.vehicleId)).map(i => mapInsurance(i, store)));
        }
        if (pathname === '/api/insurance/status' && method === 'GET') {
            const allowedIds = new Set(store.vehicles.filter(v => isAdmin || v.ownerId === ownerScopeId).map(v => v.id));
            return sendJson(res, 200, store.insurance.filter(i => allowedIds.has(i.vehicleId)).map(i => mapInsurance(i, store)).filter(i => i.status !== 'ACTIVE'));
        }
        const insVehMatch = pathname.match(/^\/api\/insurance\/vehicle\/(\d+)$/);
        if (insVehMatch && method === 'GET') {
            const vid = Number(insVehMatch[1]);
            const v = store.vehicles.find(x => x.id === vid);
            if (!v) return sendError(res, 404, 'Not Found', 'Vehicle not found.', pathname);
            if (!isAdmin && v.ownerId !== ownerScopeId) return sendError(res, 403, 'Forbidden', 'Access denied.', pathname);
            return sendJson(res, 200, store.insurance.filter(i => i.vehicleId === vid).map(i => mapInsurance(i, store)));
        }
        if (pathname === '/api/insurance' && method === 'POST') {
            const body = await readBody(req);
            const v = store.vehicles.find(x => x.id === Number(body.vehicleId));
            if (!v) return sendError(res, 404, 'Not Found', 'Vehicle not found.', pathname);
            if (!isAdmin && v.ownerId !== ownerScopeId) return sendError(res, 403, 'Forbidden', 'Access denied.', pathname);
            const rec = { ...body, id: store.seq.insurance++, vehicleId: v.id, policyNumber: String(body.policyNumber).toUpperCase(), createdAt: new Date().toISOString() };
            store.insurance.push(rec);
            saveStore(store);
            return sendJson(res, 201, mapInsurance(rec, store));
        }
        const insMatch = pathname.match(/^\/api\/insurance\/(\d+)$/);
        if (insMatch) {
            const id = Number(insMatch[1]);
            const idx = store.insurance.findIndex(i => i.id === id);
            if (idx === -1) return sendError(res, 404, 'Not Found', 'Insurance record not found.', pathname);
            const v = store.vehicles.find(x => x.id === store.insurance[idx].vehicleId);
            if (!isAdmin && (!v || v.ownerId !== ownerScopeId)) return sendError(res, 403, 'Forbidden', 'Access denied.', pathname);
            if (method === 'PUT') {
                const body = await readBody(req);
                store.insurance[idx] = { ...store.insurance[idx], ...body, id };
                saveStore(store);
                return sendJson(res, 200, mapInsurance(store.insurance[idx], store));
            }
            if (method === 'DELETE') {
                store.insurance.splice(idx, 1);
                saveStore(store);
                return sendJson(res, 200, { message: 'Insurance record deleted.' });
            }
        }

        // Notifications
        if (pathname === '/api/notifications' && method === 'GET') {
            const list = (isAdmin ? store.notifications : store.notifications.filter(n => n.userId === currentUser.id))
                .map(n => {
                    const v = store.vehicles.find(x => x.id === n.vehicleId);
                    return { ...n, registrationNumber: v ? formatReg(v.registrationNumber) : null };
                })
                .sort((a, b) => b.id - a.id);
            return sendJson(res, 200, list);
        }
        const notifReadMatch = pathname.match(/^\/api\/notifications\/(\d+)\/read$/);
        if (notifReadMatch && method === 'PUT') {
            const n = store.notifications.find(x => x.id === Number(notifReadMatch[1]));
            if (!n) return sendError(res, 404, 'Not Found', 'Notification not found.', pathname);
            n.read = true;
            saveStore(store);
            return sendJson(res, 200, n);
        }
        if (pathname === '/api/notifications/read-all' && method === 'PUT') {
            for (const n of store.notifications) {
                if (isAdmin || n.userId === currentUser.id) n.read = true;
            }
            saveStore(store);
            return sendJson(res, 200, { message: 'All notifications marked as read.' });
        }
        if (pathname === '/api/notifications/check-expiry' && method === 'POST') {
            let generated = 0;
            for (const i of store.insurance) {
                const st = computeInsuranceStatus(i.expiryDate);
                if (st.status !== 'ACTIVE') {
                    const v = store.vehicles.find(x => x.id === i.vehicleId);
                    const o = v ? store.owners.find(x => x.id === v.ownerId) : null;
                    const reg = v ? formatReg(v.registrationNumber) : 'UNKNOWN';
                    const title = st.status === 'EXPIRED' ? `Insurance EXPIRED: ${reg}` : `Insurance Expiring Soon: ${reg}`;
                    if (!store.notifications.some(n => n.vehicleId === i.vehicleId && n.title === title)) {
                        store.notifications.push({
                            id: store.seq.notification++,
                            userId: o ? o.userId : null,
                            vehicleId: i.vehicleId,
                            title,
                            message: `Policy ${i.policyNumber} (${i.providerName}) expiry date: ${i.expiryDate}.`,
                            type: 'INSURANCE_EXPIRY',
                            read: false,
                            createdAt: new Date().toISOString()
                        });
                        generated++;
                    }
                }
            }
            saveStore(store);
            return sendJson(res, 200, { generatedNotifications: generated });
        }

        // Reports (CSV & PDF)
        const reportMatch = pathname.match(/^\/api\/reports\/(vehicles|maintenance|insurance)$/);
        if (reportMatch && method === 'GET') {
            const type = reportMatch[1];
            const format = (urlObj.searchParams.get('format') || 'pdf').toLowerCase();
            const scopedVehicles = store.vehicles.filter(v => isAdmin || v.ownerId === ownerScopeId).map(v => mapVehicle(v, store));
            const scopedIds = new Set(scopedVehicles.map(v => v.id));

            let headers = [];
            let rows = [];
            if (type === 'vehicles') {
                headers = ['ID', 'Registration', 'Type', 'Brand', 'Model', 'Year', 'Owner', 'EstMaintINR', 'EstPremINR', 'Status'];
                rows = scopedVehicles.map(v => [v.id, v.formattedRegistration, v.categoryLabel, v.brand, v.model, v.manufactureYear, v.ownerName, v.estimatedMaintenanceCost, v.estimatedAnnualPremium, v.status]);
            } else if (type === 'maintenance') {
                headers = ['ID', 'Registration', 'Vehicle', 'ServiceType', 'Date', 'CostINR', 'Center', 'Status'];
                rows = store.maintenance.filter(m => scopedIds.has(m.vehicleId)).map(m => mapMaintenance(m, store)).map(m => [m.id, m.registrationNumber, m.vehicleLabel, m.serviceType, m.serviceDate, m.cost, m.serviceCenter, m.status]);
            } else {
                headers = ['ID', 'Registration', 'PolicyNo', 'Provider', 'Type', 'PremiumINR', 'ExpiryDate', 'Status'];
                rows = store.insurance.filter(i => scopedIds.has(i.vehicleId)).map(i => mapInsurance(i, store)).map(i => [i.id, i.registrationNumber, i.policyNumber, i.providerName, i.policyType, i.premiumAmount, i.expiryDate, i.status]);
            }

            if (format === 'csv') {
                res.statusCode = 200;
                res.setHeader('Content-Type', 'text/csv; charset=utf-8');
                res.setHeader('Content-Disposition', `attachment; filename="svms-${type}-report.csv"`);
                return res.end(buildCsv(headers, rows));
            }
            if (format === 'pdf') {
                const lines = [headers.join(' | '), '-'.repeat(80), ...rows.map(r => r.join(' | '))];
                const pdfBuf = buildMinimalPdf(`Smart Vehicle Management - ${type.toUpperCase()} REPORT`, lines);
                res.statusCode = 200;
                res.setHeader('Content-Type', 'application/pdf');
                res.setHeader('Content-Disposition', `attachment; filename="svms-${type}-report.pdf"`);
                return res.end(pdfBuf);
            }
            return sendError(res, 400, 'Bad Request', `Unsupported format: ${format}`, pathname);
        }

        return sendError(res, 404, 'Not Found', `API route not found: ${pathname}`, pathname);
    } catch (err) {
        return sendError(res, 500, 'Internal Server Error', err.message || 'Unexpected error', pathname);
    }
};
