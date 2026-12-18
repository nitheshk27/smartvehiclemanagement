const State = {
    user: null,
    currentView: 'dashboard',
    vehicles: [],
    owners: [],
    categories: [],
    maintenance: [],
    insurance: [],
    notifications: [],
    vehiclePage: 1,
    pageSize: 8,
    editingVehicleId: null
};

document.addEventListener('DOMContentLoaded', () => {
    bindAuthHandlers();
    updateBackendStatusBadge();
    initSession();
});

function initSession() {
    const token = API.getToken();
    const user = API.getUser();
    if (token && user) {
        State.user = user;
        showAppShell();
    } else {
        showAuthScreen();
    }
}

function showAuthScreen() {
    document.getElementById('authScreen').classList.remove('d-none');
    document.getElementById('appShell').classList.add('d-none');
}

async function showAppShell() {
    document.getElementById('authScreen').classList.add('d-none');
    document.getElementById('appShell').classList.remove('d-none');

    document.getElementById('sidebarUserName').textContent = State.user.fullName || State.user.username;
    document.getElementById('sidebarUserRole').textContent = State.user.role;

    const isAdmin = State.user.role === 'ADMIN';
    document.getElementById('navCategoriesBtn').classList.toggle('d-none', !isAdmin);

    await refreshNotificationsBadge();
    navigate('dashboard');
}

function switchAuthTab(tab) {
    const isLogin = tab === 'login';
    document.getElementById('loginForm').classList.toggle('d-none', !isLogin);
    document.getElementById('registerForm').classList.toggle('d-none', isLogin);
    document.getElementById('tabLoginBtn').classList.toggle('active', isLogin);
    document.getElementById('tabRegisterBtn').classList.toggle('active', !isLogin);
}

function fillDemoLogin(username, password) {
    document.getElementById('loginUsername').value = username;
    document.getElementById('loginPassword').value = password;
    document.getElementById('loginForm').dispatchEvent(new Event('submit'));
}

function bindAuthHandlers() {
    document.getElementById('loginForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        try {
            const auth = await API.request('/api/auth/login', {
                method: 'POST',
                body: JSON.stringify({
                    usernameOrEmail: document.getElementById('loginUsername').value,
                    password: document.getElementById('loginPassword').value
                })
            });
            API.setSession(auth);
            State.user = auth;
            showToast(`Welcome back, ${auth.fullName}!`, 'success');
            await showAppShell();
        } catch (err) {
            showToast(err.message, 'danger');
        }
    });

    document.getElementById('registerForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        try {
            const auth = await API.request('/api/auth/register', {
                method: 'POST',
                body: JSON.stringify({
                    fullName: document.getElementById('regFullName').value,
                    username: document.getElementById('regUsername').value,
                    phone: document.getElementById('regPhone').value,
                    email: document.getElementById('regEmail').value,
                    licenseNumber: document.getElementById('regLicense').value,
                    city: document.getElementById('regCity').value,
                    address: document.getElementById('regAddress').value,
                    password: document.getElementById('regPassword').value
                })
            });
            API.setSession(auth);
            State.user = auth;
            showToast('Account created successfully!', 'success');
            await showAppShell();
        } catch (err) {
            showToast(err.message, 'danger');
        }
    });
}

function logout() {
    API.clearSession();
    State.user = null;
    showAuthScreen();
    showToast('Signed out successfully.', 'info');
}

function toggleSidebar(open) {
    document.getElementById('sidebar').classList.toggle('open', open);
    document.getElementById('sidebarBackdrop').classList.toggle('show', open);
}

const VIEW_META = {
    dashboard: ['Dashboard', 'Real-time fleet overview & predictive analytics'],
    vehicles: ['Vehicle Management', 'Search, filter and manage registered fleet vehicles'],
    'add-vehicle': ['Add / Edit Vehicle', 'Register a new vehicle across 5 OOP vehicle classes'],
    owners: ['Owner Management', 'Registered vehicle owners & driver licenses'],
    categories: ['Vehicle Categories', 'Manage category classification & base rates'],
    maintenance: ['Maintenance Management', 'Service logs, upcoming schedules & cost tracking'],
    insurance: ['Insurance Management', 'Active policies, 30-day expiry alerts & renewals'],
    reports: ['Reports & Exports', 'Download authenticated PDF & CSV fleet reports'],
    'oop-demo': ['OOP Concepts Demo (VTU 25BCS302)', 'Live execution of Module 3 Java OOP concepts'],
    profile: ['My Profile', 'Account details and linked owner record'],
    settings: ['Platform Settings', 'Security, password & alert configuration']
};

async function navigate(view, params = {}) {
    State.currentView = view;
    if (window.innerWidth < 992) toggleSidebar(false);

    document.querySelectorAll('.sidebar-link').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.view === view);
    });

    const [title, sub] = VIEW_META[view] || ['Dashboard', ''];
    document.getElementById('pageTitle').textContent = title;
    document.getElementById('pageSubtitle').textContent = sub;

    const container = document.getElementById('viewContainer');
    container.innerHTML = `<div class="text-center py-5 text-muted"><div class="spinner-border text-primary mb-2"></div><div>Loading ${title}...</div></div>`;

    try {
        switch (view) {
            case 'dashboard': await renderDashboard(container); break;
            case 'vehicles': await renderVehicles(container); break;
            case 'add-vehicle': await renderAddVehicle(container, params.vehicleId || null); break;
            case 'owners': await renderOwners(container); break;
            case 'categories': await renderCategories(container); break;
            case 'maintenance': await renderMaintenance(container); break;
            case 'insurance': await renderInsurance(container); break;
            case 'reports': renderReports(container); break;
            case 'oop-demo': await renderOopDemo(container); break;
            case 'profile': await renderProfile(container); break;
            case 'settings': renderSettings(container); break;
        }
    } catch (err) {
        container.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
        showToast(err.message, 'danger');
    }
}

// ==================== DASHBOARD ====================
async function renderDashboard(container) {
    const stats = await API.request('/api/dashboard/stats');
    const alerts = await API.request('/api/insurance/status');
    const upcoming = await API.request('/api/maintenance/upcoming');

    container.innerHTML = `
        <div class="row g-3 mb-4">
            ${statCard('Total Vehicles', stats.totalVehicles, 'fa-car', 'primary')}
            ${statCard('Active Fleet', stats.activeVehicles, 'fa-circle-check', 'success')}
            ${statCard('Under Maintenance', stats.underMaintenanceVehicles, 'fa-wrench', 'warning')}
            ${statCard('Inactive', stats.inactiveVehicles, 'fa-circle-pause', 'secondary')}
            ${statCard('Registered Owners', stats.totalOwners, 'fa-users', 'info')}
            ${statCard('Insurance Alerts', stats.insuranceAlerts, 'fa-triangle-exclamation', 'danger')}
        </div>

        <div class="row g-3 mb-4">
            <div class="col-lg-4">
                <div class="saas-card p-3 h-100">
                    <h6 class="fw-bold mb-3">Fleet by OOP Vehicle Class</h6>
                    <div style="height: 260px;"><canvas id="vehicleTypeChart"></canvas></div>
                </div>
            </div>
            <div class="col-lg-4">
                <div class="saas-card p-3 h-100">
                    <h6 class="fw-bold mb-3">Fleet Status Breakdown</h6>
                    <div style="height: 260px;"><canvas id="vehicleStatusChart"></canvas></div>
                </div>
            </div>
            <div class="col-lg-4">
                <div class="saas-card p-3 h-100">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h6 class="fw-bold mb-0">Maintenance Spend Trend</h6>
                        <span class="badge badge-soft-info">Total: ${formatINR(stats.totalMaintenanceSpend)}</span>
                    </div>
                    <div style="height: 260px;"><canvas id="maintenanceSpendChart"></canvas></div>
                </div>
            </div>
        </div>

        <div class="row g-3">
            <div class="col-lg-6">
                <div class="saas-card p-3 h-100">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h6 class="fw-bold mb-0"><i class="fa-solid fa-shield-halved text-danger me-2"></i>Insurance Expiry Alerts</h6>
                        <button class="btn btn-sm btn-outline-primary" onclick="navigate('insurance')">View All</button>
                    </div>
                    ${alerts.length ? `
                        <div class="table-responsive">
                            <table class="table table-sm table-saas mb-0">
                                <thead><tr><th>Reg. No</th><th>Provider</th><th>Expiry</th><th>Status</th></tr></thead>
                                <tbody>
                                    ${alerts.slice(0, 5).map(a => `
                                        <tr>
                                            <td class="fw-semibold">${escapeHtml(a.registrationNumber)}</td>
                                            <td>${escapeHtml(a.providerName)}</td>
                                            <td>${a.expiryDate} <small class="text-muted">(${a.daysRemaining}d)</small></td>
                                            <td>${statusBadge(a.status)}</td>
                                        </tr>
                                    `).join('')}
                                </tbody>
                            </table>
                        </div>
                    ` : '<div class="text-muted small py-3">All policies are active and healthy.</div>'}
                </div>
            </div>

            <div class="col-lg-6">
                <div class="saas-card p-3 h-100">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h6 class="fw-bold mb-0"><i class="fa-solid fa-calendar-check text-warning me-2"></i>Upcoming / Due Maintenance</h6>
                        <button class="btn btn-sm btn-outline-primary" onclick="navigate('maintenance')">Manage</button>
                    </div>
                    ${upcoming.length ? `
                        <div class="table-responsive">
                            <table class="table table-sm table-saas mb-0">
                                <thead><tr><th>Reg. No</th><th>Service</th><th>Date</th><th>Status</th></tr></thead>
                                <tbody>
                                    ${upcoming.slice(0, 5).map(m => `
                                        <tr>
                                            <td class="fw-semibold">${escapeHtml(m.registrationNumber)}</td>
                                            <td>${escapeHtml(m.serviceType)}</td>
                                            <td>${m.serviceDate}</td>
                                            <td>${statusBadge(m.status)}</td>
                                        </tr>
                                    `).join('')}
                                </tbody>
                            </table>
                        </div>
                    ` : '<div class="text-muted small py-3">No pending maintenance tasks.</div>'}
                </div>
            </div>
        </div>
    `;
    FleetCharts.renderDashboardCharts(stats);
}

function statCard(label, value, icon, tone) {
    const bgMap = {
        primary: 'bg-primary-subtle text-primary',
        success: 'bg-success-subtle text-success',
        warning: 'bg-warning-subtle text-warning',
        secondary: 'bg-secondary-subtle text-secondary',
        info: 'bg-info-subtle text-info',
        danger: 'bg-danger-subtle text-danger'
    };
    return `
        <div class="col-6 col-md-4 col-xl-2">
            <div class="saas-card stat-card h-100">
                <div class="d-flex justify-content-between align-items-start mb-2">
                    <div class="stat-icon ${bgMap[tone]}"><i class="fa-solid ${icon}"></i></div>
                </div>
                <div class="stat-value">${value ?? 0}</div>
                <div class="stat-label">${label}</div>
            </div>
        </div>
    `;
}

// ==================== VEHICLES ====================
async function renderVehicles(container) {
    State.categories = await API.request('/api/categories');
    container.innerHTML = `
        <div class="saas-card p-3 mb-3">
            <div class="row g-2 align-items-end">
                <div class="col-md-4">
                    <label class="form-label small fw-semibold mb-1">Search</label>
                    <input type="text" id="vSearchInput" class="form-control" placeholder="Reg no, brand, model, owner...">
                </div>
                <div class="col-md-2">
                    <label class="form-label small fw-semibold mb-1">OOP Type</label>
                    <select id="vTypeFilter" class="form-select">
                        <option value="">All Types</option>
                        <option value="TWO_WHEELER">TwoWheeler</option>
                        <option value="FOUR_WHEELER">FourWheeler</option>
                        <option value="CAR">Car</option>
                        <option value="ELECTRIC_VEHICLE">ElectricVehicle</option>
                        <option value="COMMERCIAL_VEHICLE">CommercialVehicle</option>
                    </select>
                </div>
                <div class="col-md-2">
                    <label class="form-label small fw-semibold mb-1">Status</label>
                    <select id="vStatusFilter" class="form-select">
                        <option value="">All Status</option>
                        <option value="ACTIVE">Active</option>
                        <option value="UNDER_MAINTENANCE">Under Maintenance</option>
                        <option value="INACTIVE">Inactive</option>
                    </select>
                </div>
                <div class="col-md-2">
                    <label class="form-label small fw-semibold mb-1">Category</label>
                    <select id="vCategoryFilter" class="form-select">
                        <option value="">All Categories</option>
                        ${State.categories.map(c => `<option value="${c.id}">${escapeHtml(c.name)}</option>`).join('')}
                    </select>
                </div>
                <div class="col-md-2 d-flex gap-2">
                    <button class="btn btn-primary w-100" onclick="loadVehicleRows(1)"><i class="fa-solid fa-filter me-1"></i>Filter</button>
                    <button class="btn btn-outline-secondary" onclick="resetVehicleFilters()" title="Reset"><i class="fa-solid fa-rotate-left"></i></button>
                </div>
            </div>
        </div>

        <div class="saas-card">
            <div class="d-flex justify-content-between align-items-center p-3 border-bottom">
                <div class="fw-bold"><span id="vehicleCountLabel">0</span> Vehicles Found</div>
                <button class="btn btn-primary btn-sm fw-semibold" onclick="navigate('add-vehicle')">
                    <i class="fa-solid fa-plus me-1"></i>Add Vehicle
                </button>
            </div>
            <div class="table-responsive">
                <table class="table table-saas mb-0">
                    <thead>
                        <tr>
                            <th>Reg. Number</th>
                            <th>Vehicle</th>
                            <th>OOP Class</th>
                            <th>Owner</th>
                            <th>Est. Maint. (Dispatch)</th>
                            <th>Status</th>
                            <th class="text-end">Actions</th>
                        </tr>
                    </thead>
                    <tbody id="vehiclesTableBody"></tbody>
                </table>
            </div>
            <div class="d-flex justify-content-between align-items-center p-3 border-top" id="vehiclesPagination"></div>
        </div>
    `;

    document.getElementById('vSearchInput').addEventListener('keyup', (e) => {
        if (e.key === 'Enter') loadVehicleRows(1);
    });
    await loadVehicleRows(1);
}

function resetVehicleFilters() {
    document.getElementById('vSearchInput').value = '';
    document.getElementById('vTypeFilter').value = '';
    document.getElementById('vStatusFilter').value = '';
    document.getElementById('vCategoryFilter').value = '';
    loadVehicleRows(1);
}

async function loadVehicleRows(page = 1) {
    State.vehiclePage = page;
    const params = new URLSearchParams();
    const search = document.getElementById('vSearchInput')?.value?.trim();
    const type = document.getElementById('vTypeFilter')?.value;
    const status = document.getElementById('vStatusFilter')?.value;
    const categoryId = document.getElementById('vCategoryFilter')?.value;

    if (search) params.set('search', search);
    if (type) params.set('type', type);
    if (status) params.set('status', status);
    if (categoryId) params.set('categoryId', categoryId);

    State.vehicles = await API.request(`/api/vehicles?${params.toString()}`);
    document.getElementById('vehicleCountLabel').textContent = State.vehicles.length;

    const totalPages = Math.max(1, Math.ceil(State.vehicles.length / State.pageSize));
    if (State.vehiclePage > totalPages) State.vehiclePage = totalPages;
    const start = (State.vehiclePage - 1) * State.pageSize;
    const pageItems = State.vehicles.slice(start, start + State.pageSize);

    const tbody = document.getElementById('vehiclesTableBody');
    if (!pageItems.length) {
        tbody.innerHTML = `<tr><td colspan="7" class="text-center py-4 text-muted">No vehicles match your filters.</td></tr>`;
    } else {
        tbody.innerHTML = pageItems.map(v => `
            <tr>
                <td>
                    <div class="fw-bold text-primary">${escapeHtml(v.formattedRegistration)}</div>
                    <small class="text-muted">${v.manufactureYear} &bull; ${escapeHtml(v.color)}</small>
                </td>
                <td>
                    <div class="fw-semibold">${escapeHtml(v.brand)} ${escapeHtml(v.model)}</div>
                    <small class="text-muted">${Number(v.odometerKm || 0).toLocaleString()} km</small>
                </td>
                <td><span class="badge badge-soft-info">${escapeHtml(v.categoryLabel)}</span></td>
                <td>${escapeHtml(v.ownerName || '-')}</td>
                <td class="fw-semibold">${formatINR(v.estimatedMaintenanceCost)}</td>
                <td>${statusBadge(v.status)}</td>
                <td class="text-end text-nowrap">
                    <button class="btn btn-sm btn-light" onclick="viewVehicleDetails(${v.id})" title="Details"><i class="fa-solid fa-eye text-primary"></i></button>
                    <button class="btn btn-sm btn-light" onclick="navigate('add-vehicle', {vehicleId: ${v.id}})" title="Edit"><i class="fa-solid fa-pen text-secondary"></i></button>
                    <button class="btn btn-sm btn-light" onclick="deleteVehicle(${v.id})" title="Delete"><i class="fa-solid fa-trash text-danger"></i></button>
                </td>
            </tr>
        `).join('');
    }

    const pag = document.getElementById('vehiclesPagination');
    pag.innerHTML = `
        <div class="small text-muted">Page ${State.vehiclePage} of ${totalPages}</div>
        <div class="btn-group btn-group-sm">
            <button class="btn btn-outline-secondary" ${State.vehiclePage <= 1 ? 'disabled' : ''} onclick="loadVehicleRows(${State.vehiclePage - 1})">Prev</button>
            <button class="btn btn-outline-secondary" ${State.vehiclePage >= totalPages ? 'disabled' : ''} onclick="loadVehicleRows(${State.vehiclePage + 1})">Next</button>
        </div>
    `;
}

async function viewVehicleDetails(id) {
    try {
        const [v, maint, ins] = await Promise.all([
            API.request(`/api/vehicles/${id}`),
            API.request(`/api/maintenance/${id}`),
            API.request(`/api/insurance/vehicle/${id}`)
        ]);
        document.getElementById('vehicleDetailsBody').innerHTML = `
            <div class="d-flex justify-content-between align-items-start flex-wrap gap-2 mb-3">
                <div>
                    <span class="badge bg-dark mb-1">${escapeHtml(v.registrationBadge)}</span>
                    <h4 class="fw-bold mb-0">${escapeHtml(v.brand)} ${escapeHtml(v.model)} (${v.manufactureYear})</h4>
                    <div class="text-muted small">${escapeHtml(v.categoryLabel)} &bull; Owner: ${escapeHtml(v.ownerName)}</div>
                </div>
                <div>${statusBadge(v.status)}</div>
            </div>

            <div class="alert alert-primary py-2 small">
                <strong>Polymorphic <code>displayDetails()</code>:</strong><br>
                ${escapeHtml(v.displayDetails)}
            </div>
            <div class="alert alert-light border py-2 small">
                <strong>Final Compliance Check:</strong> ${escapeHtml(v.complianceStatus)}<br>
                <strong>Maintenance Schedule:</strong> ${escapeHtml(v.maintenanceScheduleSummary)}
            </div>

            <div class="row g-2 mb-3">
                <div class="col-md-4"><div class="p-2 bg-light rounded">
                    <div class="small text-muted">Purchase Price</div>
                    <div class="fw-bold">${formatINR(v.purchasePrice)}</div>
                </div></div>
                <div class="col-md-4"><div class="p-2 bg-light rounded">
                    <div class="small text-muted">Estimated Maint. (OOP)</div>
                    <div class="fw-bold text-primary">${formatINR(v.estimatedMaintenanceCost)}</div>
                </div></div>
                <div class="col-md-4"><div class="p-2 bg-light rounded">
                    <div class="small text-muted">Estimated Premium (Insurable)</div>
                    <div class="fw-bold text-success">${formatINR(v.estimatedAnnualPremium)}</div>
                </div></div>
            </div>

            <h6 class="fw-bold mt-3">Maintenance History (${maint.length})</h6>
            ${maint.length ? `<ul class="list-group list-group-flush mb-3">${maint.map(m => `
                <li class="list-group-item d-flex justify-content-between px-0 small">
                    <span><strong>${escapeHtml(m.serviceType)}</strong> (${m.serviceDate}) - ${escapeHtml(m.serviceCenter)}</span>
                    <span>${formatINR(m.cost)} ${statusBadge(m.status)}</span>
                </li>`).join('')}</ul>` : '<p class="text-muted small">No maintenance logs yet.</p>'}

            <h6 class="fw-bold">Insurance Policies (${ins.length})</h6>
            ${ins.length ? `<ul class="list-group list-group-flush">${ins.map(i => `
                <li class="list-group-item d-flex justify-content-between px-0 small">
                    <span><strong>${escapeHtml(i.policyNumber)}</strong> (${escapeHtml(i.providerName)}) - Exp: ${i.expiryDate}</span>
                    <span>${formatINR(i.premiumAmount)} ${statusBadge(i.status)}</span>
                </li>`).join('')}</ul>` : '<p class="text-muted small">No insurance policies yet.</p>'}
        `;
        new bootstrap.Modal(document.getElementById('vehicleDetailsModal')).show();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

async function deleteVehicle(id) {
    if (!confirm('Are you sure you want to delete this vehicle and its linked records?')) return;
    try {
        await API.request(`/api/vehicles/${id}`, { method: 'DELETE' });
        showToast('Vehicle deleted successfully.', 'success');
        await loadVehicleRows(State.vehiclePage);
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

// ==================== ADD / EDIT VEHICLE ====================
async function renderAddVehicle(container, vehicleId = null) {
    State.editingVehicleId = vehicleId;
    const [categories, owners] = await Promise.all([
        API.request('/api/categories'),
        API.request('/api/owners')
    ]);
    const existing = vehicleId ? await API.request(`/api/vehicles/${vehicleId}`) : null;
    const isAdmin = State.user.role === 'ADMIN';

    container.innerHTML = `
        <div class="saas-card p-4" style="max-width: 920px;">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h5 class="fw-bold mb-0">${existing ? 'Edit Vehicle #' + existing.id : 'Register New Vehicle'}</h5>
                <button class="btn btn-sm btn-outline-secondary" onclick="navigate('vehicles')">Back to Vehicles</button>
            </div>
            <form id="vehicleForm">
                <div class="row g-3">
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">OOP Vehicle Class *</label>
                        <select id="vfType" class="form-select" ${existing ? 'disabled' : ''} onchange="toggleSubtypeFields()">
                            <option value="CAR">Car (Multilevel: Vehicle→Motor→4W→Car)</option>
                            <option value="TWO_WHEELER">TwoWheeler</option>
                            <option value="FOUR_WHEELER">FourWheeler</option>
                            <option value="ELECTRIC_VEHICLE">ElectricVehicle</option>
                            <option value="COMMERCIAL_VEHICLE">CommercialVehicle</option>
                        </select>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Registration Number *</label>
                        <input type="text" id="vfReg" class="form-control" placeholder="KA01AB1234" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Category *</label>
                        <select id="vfCategory" class="form-select" required>
                            ${categories.map(c => `<option value="${c.id}">${escapeHtml(c.name)}</option>`).join('')}
                        </select>
                    </div>

                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Brand *</label>
                        <input type="text" id="vfBrand" class="form-control" placeholder="Honda / Tata / Royal Enfield" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Model *</label>
                        <input type="text" id="vfModel" class="form-control" placeholder="City ZX / Nexon EV" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Manufacture Year *</label>
                        <input type="number" id="vfYear" class="form-control" value="2024" min="1980" max="2030" required>
                    </div>

                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Color *</label>
                        <input type="text" id="vfColor" class="form-control" value="Pearl White" required>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Purchase Price (INR) *</label>
                        <input type="number" id="vfPrice" class="form-control" value="1250000" min="1000" step="100" required>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Odometer (km)</label>
                        <input type="number" id="vfOdo" class="form-control" value="5000" min="0" step="10">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">Status</label>
                        <select id="vfStatus" class="form-select">
                            <option value="ACTIVE">ACTIVE</option>
                            <option value="UNDER_MAINTENANCE">UNDER_MAINTENANCE</option>
                            <option value="INACTIVE">INACTIVE</option>
                        </select>
                    </div>

                    ${isAdmin ? `
                    <div class="col-md-6">
                        <label class="form-label small fw-semibold">Assign Owner *</label>
                        <select id="vfOwner" class="form-select" required>
                            ${owners.map(o => `<option value="${o.id}">${escapeHtml(o.fullName)} (${escapeHtml(o.city || '')})</option>`).join('')}
                        </select>
                    </div>` : ''}
                </div>

                <hr class="my-4">
                <h6 class="fw-bold text-primary mb-3"><i class="fa-solid fa-sliders me-2"></i>Subclass-Specific Attributes</h6>
                <div id="subtypeFieldsBox" class="row g-3"></div>

                <div class="mt-4 d-flex gap-2">
                    <button type="submit" class="btn btn-primary px-4 fw-semibold">
                        <i class="fa-solid fa-floppy-disk me-2"></i>${existing ? 'Update Vehicle' : 'Save Vehicle'}
                    </button>
                    <button type="button" class="btn btn-light" onclick="navigate('vehicles')">Cancel</button>
                </div>
            </form>
        </div>
    `;

    if (existing) {
        document.getElementById('vfType').value = existing.vehicleType;
        document.getElementById('vfReg').value = existing.registrationNumber;
        document.getElementById('vfCategory').value = existing.categoryId;
        document.getElementById('vfBrand').value = existing.brand;
        document.getElementById('vfModel').value = existing.model;
        document.getElementById('vfYear').value = existing.manufactureYear;
        document.getElementById('vfColor').value = existing.color;
        document.getElementById('vfPrice').value = existing.purchasePrice;
        document.getElementById('vfOdo').value = existing.odometerKm;
        document.getElementById('vfStatus').value = existing.status;
        if (isAdmin && document.getElementById('vfOwner')) {
            document.getElementById('vfOwner').value = existing.ownerId;
        }
    }

    toggleSubtypeFields(existing);

    document.getElementById('vehicleForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const type = document.getElementById('vfType').value;
        const payload = {
            vehicleType: type,
            registrationNumber: document.getElementById('vfReg').value,
            categoryId: Number(document.getElementById('vfCategory').value),
            brand: document.getElementById('vfBrand').value,
            model: document.getElementById('vfModel').value,
            manufactureYear: Number(document.getElementById('vfYear').value),
            color: document.getElementById('vfColor').value,
            purchasePrice: Number(document.getElementById('vfPrice').value),
            odometerKm: Number(document.getElementById('vfOdo').value || 0),
            status: document.getElementById('vfStatus').value,
            ownerId: isAdmin ? Number(document.getElementById('vfOwner').value) : State.user.ownerId
        };

        if (type === 'TWO_WHEELER') {
            payload.twoWheelerCc = Number(document.getElementById('sfTwoCc')?.value || 150);
            payload.bikeType = document.getElementById('sfBikeType')?.value || 'Commuter';
            payload.hasGear = document.getElementById('sfHasGear')?.value === 'true';
        } else if (type === 'FOUR_WHEELER' || type === 'CAR') {
            payload.engineCapacityCc = Number(document.getElementById('sfEngineCc')?.value || 1498);
            payload.fuelType = document.getElementById('sfFuel')?.value || 'Petrol';
            payload.mileageKmpl = Number(document.getElementById('sfMileage')?.value || 18);
            payload.numberOfDoors = Number(document.getElementById('sfDoors')?.value || 4);
            payload.seatingCapacity = Number(document.getElementById('sfSeats')?.value || 5);
            payload.transmissionType = document.getElementById('sfTrans')?.value || 'Automatic';
            if (type === 'CAR') {
                payload.bodyType = document.getElementById('sfBodyType')?.value || 'Sedan';
                payload.hasSunroof = document.getElementById('sfSunroof')?.value === 'true';
                payload.airbagCount = Number(document.getElementById('sfAirbags')?.value || 6);
            }
        } else if (type === 'ELECTRIC_VEHICLE') {
            payload.batteryCapacityKwh = Number(document.getElementById('sfBattery')?.value || 40.5);
            payload.rangePerChargeKm = Number(document.getElementById('sfRange')?.value || 420);
            payload.chargingTimeHours = Number(document.getElementById('sfChargeHrs')?.value || 6.5);
        } else if (type === 'COMMERCIAL_VEHICLE') {
            payload.payloadCapacityTons = Number(document.getElementById('sfPayload')?.value || 6.5);
            payload.axleCount = Number(document.getElementById('sfAxles')?.value || 2);
            payload.permitType = document.getElementById('sfPermit')?.value || 'National Permit';
        }

        try {
            if (existing) {
                await API.request(`/api/vehicles/${existing.id}`, { method: 'PUT', body: JSON.stringify(payload) });
                showToast('Vehicle updated successfully!', 'success');
            } else {
                await API.request('/api/vehicles', { method: 'POST', body: JSON.stringify(payload) });
                showToast('Vehicle registered successfully!', 'success');
            }
            navigate('vehicles');
        } catch (err) {
            showToast(err.message, 'danger');
        }
    });
}

function toggleSubtypeFields(existing = null) {
    const type = document.getElementById('vfType')?.value;
    const box = document.getElementById('subtypeFieldsBox');
    if (!box) return;

    if (type === 'TWO_WHEELER') {
        box.innerHTML = `
            <div class="col-md-4"><label class="form-label small">Engine CC</label><input id="sfTwoCc" type="number" class="form-control" value="${existing?.twoWheelerCc ?? 350}"></div>
            <div class="col-md-4"><label class="form-label small">Bike Type</label><input id="sfBikeType" class="form-control" value="${existing?.bikeType ?? 'Cruiser'}"></div>
            <div class="col-md-4"><label class="form-label small">Has Gear</label><select id="sfHasGear" class="form-select"><option value="true" ${existing?.hasGear !== false ? 'selected' : ''}>Yes</option><option value="false" ${existing?.hasGear === false ? 'selected' : ''}>No (Scooter)</option></select></div>
        `;
    } else if (type === 'FOUR_WHEELER' || type === 'CAR') {
        box.innerHTML = `
            <div class="col-md-4"><label class="form-label small">Engine CC (MotorVehicle)</label><input id="sfEngineCc" type="number" class="form-control" value="${existing?.engineCapacityCc ?? 1498}"></div>
            <div class="col-md-4"><label class="form-label small">Fuel Type (MotorVehicle)</label><select id="sfFuel" class="form-select"><option ${existing?.fuelType==='Petrol'?'selected':''}>Petrol</option><option ${existing?.fuelType==='Diesel'?'selected':''}>Diesel</option><option ${existing?.fuelType==='CNG'?'selected':''}>CNG</option></select></div>
            <div class="col-md-4"><label class="form-label small">Mileage km/L</label><input id="sfMileage" type="number" step="0.1" class="form-control" value="${existing?.mileageKmpl ?? 18.4}"></div>
            <div class="col-md-4"><label class="form-label small">Doors (FourWheeler)</label><input id="sfDoors" type="number" class="form-control" value="${existing?.numberOfDoors ?? 4}"></div>
            <div class="col-md-4"><label class="form-label small">Seats (FourWheeler)</label><input id="sfSeats" type="number" class="form-control" value="${existing?.seatingCapacity ?? 5}"></div>
            <div class="col-md-4"><label class="form-label small">Transmission</label><select id="sfTrans" class="form-select"><option ${existing?.transmissionType==='Automatic'?'selected':''}>Automatic</option><option ${existing?.transmissionType==='Manual'?'selected':''}>Manual</option></select></div>
            ${type === 'CAR' ? `
                <div class="col-md-4"><label class="form-label small">Body Type (Car)</label><select id="sfBodyType" class="form-select"><option ${existing?.bodyType==='Sedan'?'selected':''}>Sedan</option><option ${existing?.bodyType==='SUV'?'selected':''}>SUV</option><option ${existing?.bodyType==='Hatchback'?'selected':''}>Hatchback</option></select></div>
                <div class="col-md-4"><label class="form-label small">Sunroof (Car)</label><select id="sfSunroof" class="form-select"><option value="true" ${existing?.hasSunroof?'selected':''}>Yes</option><option value="false" ${!existing?.hasSunroof?'selected':''}>No</option></select></div>
                <div class="col-md-4"><label class="form-label small">Airbags (Car)</label><input id="sfAirbags" type="number" class="form-control" value="${existing?.airbagCount ?? 6}"></div>
            ` : ''}
        `;
    } else if (type === 'ELECTRIC_VEHICLE') {
        box.innerHTML = `
            <div class="col-md-4"><label class="form-label small">Battery (kWh)</label><input id="sfBattery" type="number" step="0.1" class="form-control" value="${existing?.batteryCapacityKwh ?? 40.5}"></div>
            <div class="col-md-4"><label class="form-label small">Range per Charge (km)</label><input id="sfRange" type="number" class="form-control" value="${existing?.rangePerChargeKm ?? 430}"></div>
            <div class="col-md-4"><label class="form-label small">Charging Time (hrs)</label><input id="sfChargeHrs" type="number" step="0.5" class="form-control" value="${existing?.chargingTimeHours ?? 6.5}"></div>
        `;
    } else if (type === 'COMMERCIAL_VEHICLE') {
        box.innerHTML = `
            <div class="col-md-4"><label class="form-label small">Payload (Tons)</label><input id="sfPayload" type="number" step="0.1" class="form-control" value="${existing?.payloadCapacityTons ?? 7.5}"></div>
            <div class="col-md-4"><label class="form-label small">Axle Count</label><input id="sfAxles" type="number" class="form-control" value="${existing?.axleCount ?? 2}"></div>
            <div class="col-md-4"><label class="form-label small">Permit Type</label><input id="sfPermit" class="form-control" value="${existing?.permitType ?? 'National Permit'}"></div>
        `;
    }
}

// ==================== OWNERS ====================
async function renderOwners(container) {
    const owners = await API.request('/api/owners');
    State.owners = owners;
    const isAdmin = State.user.role === 'ADMIN';

    container.innerHTML = `
        <div class="saas-card">
            <div class="d-flex justify-content-between align-items-center p-3 border-bottom flex-wrap gap-2">
                <h6 class="fw-bold mb-0">${isAdmin ? 'All Registered Vehicle Owners' : 'My Owner Record'} (${owners.length})</h6>
                ${isAdmin ? `<button class="btn btn-primary btn-sm" onclick="openOwnerModal()"><i class="fa-solid fa-user-plus me-1"></i>Add Owner</button>` : ''}
            </div>
            <div class="table-responsive">
                <table class="table table-saas mb-0">
                    <thead><tr><th>Name</th><th>Email / Phone</th><th>License No</th><th>City</th><th>Vehicles</th><th class="text-end">Actions</th></tr></thead>
                    <tbody>
                        ${owners.map(o => `
                            <tr>
                                <td class="fw-semibold">${escapeHtml(o.fullName)}<div class="small text-muted">@${escapeHtml(o.username || '-')}</div></td>
                                <td>${escapeHtml(o.email)}<div class="small text-muted">${escapeHtml(o.phone)}</div></td>
                                <td><code>${escapeHtml(o.licenseNumber)}</code></td>
                                <td>${escapeHtml(o.city || '-')}</td>
                                <td><span class="badge badge-soft-info">${o.vehicleCount}</span></td>
                                <td class="text-end">
                                    <button class="btn btn-sm btn-light" onclick="openOwnerModal(${o.id})"><i class="fa-solid fa-pen"></i></button>
                                    ${isAdmin ? `<button class="btn btn-sm btn-light text-danger" onclick="deleteOwner(${o.id})"><i class="fa-solid fa-trash"></i></button>` : ''}
                                </td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            </div>
        </div>
    `;
}

function openOwnerModal(ownerId = null) {
    const o = ownerId ? State.owners.find(x => x.id === ownerId) : null;
    document.getElementById('entityModalTitle').textContent = o ? 'Edit Owner' : 'Create New Owner';
    document.getElementById('entityModalBody').innerHTML = `
        <form id="ownerForm">
            <div class="row g-3">
                <div class="col-md-6"><label class="form-label small">Full Name *</label><input id="ofName" class="form-control" value="${escapeHtml(o?.fullName || '')}" required></div>
                <div class="col-md-6"><label class="form-label small">Email *</label><input id="ofEmail" type="email" class="form-control" value="${escapeHtml(o?.email || '')}" required></div>
                <div class="col-md-6"><label class="form-label small">Phone *</label><input id="ofPhone" class="form-control" value="${escapeHtml(o?.phone || '')}" required></div>
                <div class="col-md-6"><label class="form-label small">License No *</label><input id="ofLic" class="form-control" value="${escapeHtml(o?.licenseNumber || '')}" required></div>
                <div class="col-md-6"><label class="form-label small">City</label><input id="ofCity" class="form-control" value="${escapeHtml(o?.city || 'Bengaluru')}"></div>
                <div class="col-md-6"><label class="form-label small">Address *</label><input id="ofAddr" class="form-control" value="${escapeHtml(o?.address || '')}" required></div>
                ${!o ? `
                    <div class="col-md-6"><label class="form-label small">Username</label><input id="ofUser" class="form-control" placeholder="Auto from email if blank"></div>
                    <div class="col-md-6"><label class="form-label small">Password</label><input id="ofPass" type="password" class="form-control" placeholder="Default: Owner@123"></div>
                ` : ''}
            </div>
            <button class="btn btn-primary mt-3 w-100">Save Owner</button>
        </form>
    `;
    const modal = new bootstrap.Modal(document.getElementById('entityModal'));
    modal.show();

    document.getElementById('ownerForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            fullName: document.getElementById('ofName').value,
            email: document.getElementById('ofEmail').value,
            phone: document.getElementById('ofPhone').value,
            licenseNumber: document.getElementById('ofLic').value,
            city: document.getElementById('ofCity').value,
            address: document.getElementById('ofAddr').value
        };
        if (!o) {
            payload.username = document.getElementById('ofUser').value;
            payload.password = document.getElementById('ofPass').value;
        }
        try {
            if (o) {
                await API.request(`/api/owners/${o.id}`, { method: 'PUT', body: JSON.stringify(payload) });
            } else {
                await API.request('/api/owners', { method: 'POST', body: JSON.stringify(payload) });
            }
            modal.hide();
            showToast('Owner saved successfully.', 'success');
            navigate('owners');
        } catch (err) {
            showToast(err.message, 'danger');
        }
    });
}

async function deleteOwner(id) {
    if (!confirm('Delete this owner and all their vehicles?')) return;
    try {
        await API.request(`/api/owners/${id}`, { method: 'DELETE' });
        showToast('Owner deleted.', 'success');
        navigate('owners');
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

// ==================== CATEGORIES ====================
async function renderCategories(container) {
    State.categories = await API.request('/api/categories');
    container.innerHTML = `
        <div class="saas-card">
            <div class="d-flex justify-content-between align-items-center p-3 border-bottom">
                <h6 class="fw-bold mb-0">Vehicle Categories (${State.categories.length})</h6>
                <button class="btn btn-primary btn-sm" onclick="openCategoryModal()"><i class="fa-solid fa-plus me-1"></i>Add Category</button>
            </div>
            <div class="table-responsive">
                <table class="table table-saas mb-0">
                    <thead><tr><th>Name</th><th>Description</th><th>Base Maint. Rate</th><th>Status</th><th class="text-end">Actions</th></tr></thead>
                    <tbody>
                        ${State.categories.map(c => `
                            <tr>
                                <td class="fw-semibold">${escapeHtml(c.name)}</td>
                                <td>${escapeHtml(c.description || '-')}</td>
                                <td>${formatINR(c.baseMaintenanceRate)}</td>
                                <td>${c.active ? '<span class="badge badge-soft-success">ACTIVE</span>' : '<span class="badge badge-soft-slate">INACTIVE</span>'}</td>
                                <td class="text-end">
                                    <button class="btn btn-sm btn-light" onclick="openCategoryModal(${c.id})"><i class="fa-solid fa-pen"></i></button>
                                    <button class="btn btn-sm btn-light text-danger" onclick="deleteCategory(${c.id})"><i class="fa-solid fa-trash"></i></button>
                                </td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            </div>
        </div>
    `;
}

function openCategoryModal(catId = null) {
    const c = catId ? State.categories.find(x => x.id === catId) : null;
    document.getElementById('entityModalTitle').textContent = c ? 'Edit Category' : 'Add Category';
    document.getElementById('entityModalBody').innerHTML = `
        <form id="catForm">
            <div class="mb-3"><label class="form-label small">Category Name *</label><input id="cfName" class="form-control" value="${escapeHtml(c?.name || '')}" required></div>
            <div class="mb-3"><label class="form-label small">Description</label><input id="cfDesc" class="form-control" value="${escapeHtml(c?.description || '')}"></div>
            <div class="mb-3"><label class="form-label small">Base Maintenance Rate (INR) *</label><input id="cfRate" type="number" class="form-control" value="${c?.baseMaintenanceRate ?? 1500}" required></div>
            <button class="btn btn-primary w-100">Save Category</button>
        </form>
    `;
    const modal = new bootstrap.Modal(document.getElementById('entityModal'));
    modal.show();
    document.getElementById('catForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            name: document.getElementById('cfName').value,
            description: document.getElementById('cfDesc').value,
            baseMaintenanceRate: Number(document.getElementById('cfRate').value),
            active: true
        };
        try {
            if (c) await API.request(`/api/categories/${c.id}`, { method: 'PUT', body: JSON.stringify(payload) });
            else await API.request('/api/categories', { method: 'POST', body: JSON.stringify(payload) });
            modal.hide();
            showToast('Category saved.', 'success');
            navigate('categories');
        } catch (err) { showToast(err.message, 'danger'); }
    });
}

async function deleteCategory(id) {
    if (!confirm('Delete this category?')) return;
    try {
        await API.request(`/api/categories/${id}`, { method: 'DELETE' });
        showToast('Category deleted.', 'success');
        navigate('categories');
    } catch (err) { showToast(err.message, 'danger'); }
}

// ==================== MAINTENANCE ====================
async function renderMaintenance(container) {
    const [records, vehicles] = await Promise.all([
        API.request('/api/maintenance'),
        API.request('/api/vehicles')
    ]);
    State.maintenance = records;
    State.vehicles = vehicles;

    container.innerHTML = `
        <div class="saas-card">
            <div class="d-flex justify-content-between align-items-center p-3 border-bottom flex-wrap gap-2">
                <h6 class="fw-bold mb-0">Maintenance Logs (${records.length})</h6>
                <button class="btn btn-primary btn-sm" onclick="openMaintenanceModal()"><i class="fa-solid fa-plus me-1"></i>Schedule / Log Service</button>
            </div>
            <div class="table-responsive">
                <table class="table table-saas mb-0">
                    <thead><tr><th>Vehicle</th><th>Service Type</th><th>Service Date</th><th>Next Due</th><th>Center</th><th>Cost</th><th>Status</th><th class="text-end">Actions</th></tr></thead>
                    <tbody>
                        ${records.map(m => `
                            <tr>
                                <td><div class="fw-semibold">${escapeHtml(m.registrationNumber)}</div><small class="text-muted">${escapeHtml(m.vehicleLabel)}</small></td>
                                <td>${escapeHtml(m.serviceType)}<div class="small text-muted text-truncate" style="max-width:220px;">${escapeHtml(m.description)}</div></td>
                                <td>${m.serviceDate}</td>
                                <td>${m.nextServiceDate || '-'}</td>
                                <td>${escapeHtml(m.serviceCenter)}</td>
                                <td class="fw-semibold">${formatINR(m.cost)}</td>
                                <td>${statusBadge(m.status)}</td>
                                <td class="text-end">
                                    <button class="btn btn-sm btn-light" onclick="openMaintenanceModal(${m.id})"><i class="fa-solid fa-pen"></i></button>
                                    <button class="btn btn-sm btn-light text-danger" onclick="deleteMaintenance(${m.id})"><i class="fa-solid fa-trash"></i></button>
                                </td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            </div>
        </div>
    `;
}

function openMaintenanceModal(id = null) {
    const m = id ? State.maintenance.find(x => x.id === id) : null;
    document.getElementById('entityModalTitle').textContent = m ? 'Update Maintenance Record' : 'Log / Schedule Maintenance';
    document.getElementById('entityModalBody').innerHTML = `
        <form id="maintForm">
            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label small">Vehicle *</label>
                    <select id="mfVehicle" class="form-select" ${m ? 'disabled' : ''} required>
                        ${State.vehicles.map(v => `<option value="${v.id}" ${m?.vehicleId === v.id ? 'selected' : ''}>${escapeHtml(v.formattedRegistration)} - ${escapeHtml(v.brand)} ${escapeHtml(v.model)}</option>`).join('')}
                    </select>
                </div>
                <div class="col-md-6"><label class="form-label small">Service Type *</label><input id="mfType" class="form-control" value="${escapeHtml(m?.serviceType || 'Periodic Service')}" required></div>
                <div class="col-md-4"><label class="form-label small">Service Date *</label><input id="mfDate" type="date" class="form-control" value="${m?.serviceDate || new Date().toISOString().slice(0,10)}" required></div>
                <div class="col-md-4"><label class="form-label small">Next Service Date</label><input id="mfNextDate" type="date" class="form-control" value="${m?.nextServiceDate || ''}"></div>
                <div class="col-md-4"><label class="form-label small">Cost (INR) *</label><input id="mfCost" type="number" step="0.01" class="form-control" value="${m?.cost ?? 3500}" required></div>
                <div class="col-md-6"><label class="form-label small">Service Center *</label><input id="mfCenter" class="form-control" value="${escapeHtml(m?.serviceCenter || 'Authorised Fleet Service Hub')}" required></div>
                <div class="col-md-6"><label class="form-label small">Status</label>
                    <select id="mfStatus" class="form-select">
                        ${['SCHEDULED','IN_PROGRESS','COMPLETED','OVERDUE'].map(s => `<option ${m?.status===s?'selected':''}>${s}</option>`).join('')}
                    </select>
                </div>
                <div class="col-12"><label class="form-label small">Description *</label><textarea id="mfDesc" class="form-control" rows="2" required>${escapeHtml(m?.description || 'Routine inspection and fluid replacement')}</textarea></div>
            </div>
            <button class="btn btn-primary w-100 mt-3">Save Record</button>
        </form>
    `;
    const modal = new bootstrap.Modal(document.getElementById('entityModal'));
    modal.show();
    document.getElementById('maintForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            vehicleId: Number(document.getElementById('mfVehicle').value),
            serviceType: document.getElementById('mfType').value,
            serviceDate: document.getElementById('mfDate').value,
            nextServiceDate: document.getElementById('mfNextDate').value || null,
            cost: Number(document.getElementById('mfCost').value),
            serviceCenter: document.getElementById('mfCenter').value,
            status: document.getElementById('mfStatus').value,
            description: document.getElementById('mfDesc').value
        };
        try {
            if (m) await API.request(`/api/maintenance/${m.id}`, { method: 'PUT', body: JSON.stringify(payload) });
            else await API.request('/api/maintenance', { method: 'POST', body: JSON.stringify(payload) });
            modal.hide();
            showToast('Maintenance record saved.', 'success');
            navigate('maintenance');
        } catch (err) { showToast(err.message, 'danger'); }
    });
}

async function deleteMaintenance(id) {
    if (!confirm('Delete this maintenance record?')) return;
    try {
        await API.request(`/api/maintenance/${id}`, { method: 'DELETE' });
        showToast('Maintenance record deleted.', 'success');
        navigate('maintenance');
    } catch (err) { showToast(err.message, 'danger'); }
}

// ==================== INSURANCE ====================
async function renderInsurance(container) {
    const [policies, vehicles] = await Promise.all([
        API.request('/api/insurance'),
        API.request('/api/vehicles')
    ]);
    State.insurance = policies;
    State.vehicles = vehicles;

    container.innerHTML = `
        <div class="saas-card">
            <div class="d-flex justify-content-between align-items-center p-3 border-bottom flex-wrap gap-2">
                <h6 class="fw-bold mb-0">Insurance Policies (${policies.length})</h6>
                <div class="d-flex gap-2">
                    <button class="btn btn-outline-warning btn-sm fw-semibold" onclick="triggerExpiryCheck()"><i class="fa-solid fa-bell me-1"></i>Scan 30-Day Expiry Alerts</button>
                    <button class="btn btn-primary btn-sm" onclick="openInsuranceModal()"><i class="fa-solid fa-plus me-1"></i>Add Policy</button>
                </div>
            </div>
            <div class="table-responsive">
                <table class="table table-saas mb-0">
                    <thead><tr><th>Vehicle</th><th>Policy No</th><th>Provider</th><th>Type</th><th>Premium</th><th>Expiry</th><th>Status</th><th class="text-end">Actions</th></tr></thead>
                    <tbody>
                        ${policies.map(i => `
                            <tr>
                                <td><div class="fw-semibold">${escapeHtml(i.registrationNumber)}</div><small class="text-muted">${escapeHtml(i.vehicleLabel)}</small></td>
                                <td><code>${escapeHtml(i.policyNumber)}</code></td>
                                <td>${escapeHtml(i.providerName)}</td>
                                <td><span class="badge badge-soft-slate">${escapeHtml(i.policyType)}</span></td>
                                <td class="fw-semibold">${formatINR(i.premiumAmount)}</td>
                                <td>${i.expiryDate} <small class="text-muted">(${i.daysRemaining}d)</small></td>
                                <td>${statusBadge(i.status)}</td>
                                <td class="text-end">
                                    <button class="btn btn-sm btn-light" onclick="openInsuranceModal(${i.id})"><i class="fa-solid fa-pen"></i></button>
                                    <button class="btn btn-sm btn-light text-danger" onclick="deleteInsurance(${i.id})"><i class="fa-solid fa-trash"></i></button>
                                </td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            </div>
        </div>
    `;
}

function openInsuranceModal(id = null) {
    const i = id ? State.insurance.find(x => x.id === id) : null;
    const today = new Date().toISOString().slice(0, 10);
    const nextYear = new Date(Date.now() + 365 * 86400000).toISOString().slice(0, 10);

    document.getElementById('entityModalTitle').textContent = i ? 'Update Insurance Policy' : 'Add Insurance Policy';
    document.getElementById('entityModalBody').innerHTML = `
        <form id="insForm">
            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label small">Vehicle *</label>
                    <select id="ifVehicle" class="form-select" ${i ? 'disabled' : ''} required>
                        ${State.vehicles.map(v => `<option value="${v.id}" ${i?.vehicleId === v.id ? 'selected' : ''}>${escapeHtml(v.formattedRegistration)} - ${escapeHtml(v.brand)} ${escapeHtml(v.model)}</option>`).join('')}
                    </select>
                </div>
                <div class="col-md-6"><label class="form-label small">Policy Number *</label><input id="ifPolicy" class="form-control" value="${escapeHtml(i?.policyNumber || 'POL-' + Date.now().toString().slice(-6))}" required></div>
                <div class="col-md-6"><label class="form-label small">Provider *</label><input id="ifProvider" class="form-control" value="${escapeHtml(i?.providerName || 'ICICI Lombard')}" required></div>
                <div class="col-md-6"><label class="form-label small">Policy Type *</label>
                    <select id="ifType" class="form-select">
                        ${['COMPREHENSIVE','THIRD_PARTY','ZERO_DEPRECIATION'].map(t => `<option ${i?.policyType===t?'selected':''}>${t}</option>`).join('')}
                    </select>
                </div>
                <div class="col-md-6"><label class="form-label small">Premium (INR) *</label><input id="ifPremium" type="number" class="form-control" value="${i?.premiumAmount ?? 18500}" required></div>
                <div class="col-md-6"><label class="form-label small">Coverage (INR) *</label><input id="ifCoverage" type="number" class="form-control" value="${i?.coverageAmount ?? 1000000}" required></div>
                <div class="col-md-6"><label class="form-label small">Start Date *</label><input id="ifStart" type="date" class="form-control" value="${i?.startDate || today}" required></div>
                <div class="col-md-6"><label class="form-label small">Expiry Date *</label><input id="ifExpiry" type="date" class="form-control" value="${i?.expiryDate || nextYear}" required></div>
            </div>
            <button class="btn btn-primary w-100 mt-3">Save Policy</button>
        </form>
    `;
    const modal = new bootstrap.Modal(document.getElementById('entityModal'));
    modal.show();
    document.getElementById('insForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            vehicleId: Number(document.getElementById('ifVehicle').value),
            policyNumber: document.getElementById('ifPolicy').value,
            providerName: document.getElementById('ifProvider').value,
            policyType: document.getElementById('ifType').value,
            premiumAmount: Number(document.getElementById('ifPremium').value),
            coverageAmount: Number(document.getElementById('ifCoverage').value),
            startDate: document.getElementById('ifStart').value,
            expiryDate: document.getElementById('ifExpiry').value
        };
        try {
            if (i) await API.request(`/api/insurance/${i.id}`, { method: 'PUT', body: JSON.stringify(payload) });
            else await API.request('/api/insurance', { method: 'POST', body: JSON.stringify(payload) });
            modal.hide();
            showToast('Insurance policy saved.', 'success');
            navigate('insurance');
        } catch (err) { showToast(err.message, 'danger'); }
    });
}

async function deleteInsurance(id) {
    if (!confirm('Delete this insurance policy?')) return;
    try {
        await API.request(`/api/insurance/${id}`, { method: 'DELETE' });
        showToast('Insurance policy deleted.', 'success');
        navigate('insurance');
    } catch (err) { showToast(err.message, 'danger'); }
}

// ==================== REPORTS ====================
function renderReports(container) {
    const cards = [
        { type: 'vehicles', title: 'Fleet Vehicles Report', desc: 'Complete inventory with polymorphic OOP maintenance & premium estimates.', icon: 'fa-car' },
        { type: 'maintenance', title: 'Maintenance History Report', desc: 'Service logs, service centers, schedules and total maintenance spend.', icon: 'fa-screwdriver-wrench' },
        { type: 'insurance', title: 'Insurance Compliance Report', desc: 'Policy coverage, premiums, expiry dates and 30-day alert status.', icon: 'fa-file-shield' }
    ];

    container.innerHTML = `
        <div class="row g-3">
            ${cards.map(c => `
                <div class="col-md-4">
                    <div class="saas-card p-4 h-100 d-flex flex-column justify-content-between">
                        <div>
                            <div class="stat-icon bg-primary-subtle text-primary mb-3"><i class="fa-solid ${c.icon}"></i></div>
                            <h5 class="fw-bold">${c.title}</h5>
                            <p class="text-muted small">${c.desc}</p>
                        </div>
                        <div class="d-flex gap-2 mt-3">
                            <button class="btn btn-primary flex-fill" onclick="downloadReport('${c.type}', 'pdf')"><i class="fa-solid fa-file-pdf me-1"></i>PDF</button>
                            <button class="btn btn-outline-primary flex-fill" onclick="downloadReport('${c.type}', 'csv')"><i class="fa-solid fa-file-csv me-1"></i>CSV</button>
                        </div>
                    </div>
                </div>
            `).join('')}
        </div>
    `;
}

async function downloadReport(type, format) {
    try {
        await API.downloadReport(type, format);
        showToast(`Downloaded ${type} ${format.toUpperCase()} report.`, 'success');
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

// ==================== OOP CONCEPTS DEMO ====================
async function renderOopDemo(container) {
    const data = await API.request('/api/oop-demo');
    container.innerHTML = `
        <div class="saas-card p-3 mb-3 d-flex justify-content-between align-items-center flex-wrap gap-2">
            <div>
                <h5 class="fw-bold mb-1"><i class="fa-solid fa-cubes text-primary me-2"></i>Live Java OOP Module 3 Execution</h5>
                <div class="small text-muted">Fetched live from <code>GET /api/oop-demo</code> executing <code>OopDemo.runAllDemonstrations()</code></div>
            </div>
            <button class="btn btn-primary btn-sm fw-semibold" onclick="navigate('oop-demo')"><i class="fa-solid fa-play me-1"></i>Re-Run Live Demo</button>
        </div>

        <div class="row g-3 mb-3">
            <div class="col-lg-6">
                <div class="saas-card p-3 h-100">
                    <h6 class="fw-bold mb-3">1. Multilevel Inheritance & Constructor Execution Order</h6>
                    <div class="small text-muted mb-2"><code>Vehicle &rarr; MotorVehicle &rarr; FourWheeler &rarr; Car</code> via <code>super()</code></div>
                    <div class="d-flex flex-column gap-2">
                        ${data.constructorExecutionOrder.map(step => `<div class="step-pill">${escapeHtml(step)}</div>`).join('')}
                    </div>
                </div>
            </div>
            <div class="col-lg-6">
                <div class="saas-card p-3 h-100">
                    <h6 class="fw-bold mb-3">2. <code>final</code> Keyword & Static Utility Methods</h6>
                    <div class="mb-2 small"><strong>final Class:</strong> <code>${escapeHtml(data.finalKeywordDemo.finalClass)}</code></div>
                    <div class="mb-2 small"><strong>final Method:</strong> <code>${escapeHtml(data.finalKeywordDemo.finalMethod)}</code></div>
                    <div class="mb-2 small"><strong>Static Utility Checks (<code>VehicleUtils</code>):</strong>
                        <ul class="mb-0 mt-1">
                            <li><code>isValidRegistrationNumber("KA01AB2026")</code> = <strong>${data.staticUtilityDemo.validSampleReg}</strong></li>
                            <li><code>formatRegistrationNumber("ka01ev9001")</code> = <strong>${escapeHtml(data.staticUtilityDemo.formattedReg)}</strong></li>
                            <li><code>calculateVehicleAge(2021)</code> = <strong>${data.staticUtilityDemo.vehicleAge2021} yrs</strong> (Dep: ${data.staticUtilityDemo.depreciationPercent2021}%)</li>
                        </ul>
                    </div>
                </div>
            </div>
        </div>

        <div class="saas-card p-3 mb-3">
            <h6 class="fw-bold mb-3">3. Dynamic Method Dispatch (<code>Vehicle[]</code> Runtime Polymorphism)</h6>
            <div class="table-responsive">
                <table class="table table-saas mb-0">
                    <thead><tr><th>Reference Type</th><th>Runtime Class</th><th>Registration Badge (<code>final</code>)</th><th>Overridden Maint. Cost</th><th>Overridden Premium</th></tr></thead>
                    <tbody>
                        ${data.dynamicMethodDispatch.map(row => `
                            <tr>
                                <td><code>${escapeHtml(row.referenceType)}</code></td>
                                <td><span class="badge badge-soft-info">${escapeHtml(row.runtimeClass)}</span></td>
                                <td class="small fw-semibold">${escapeHtml(row.registrationBadge)}</td>
                                <td class="fw-bold text-primary">${formatINR(row.calculatedMaintenanceCost)}</td>
                                <td class="fw-bold text-success">${formatINR(row.calculatedAnnualPremium)}</td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            </div>
        </div>

        <div class="saas-card p-3">
            <h6 class="fw-bold mb-2">4. Live JVM Console Output Transcript</h6>
            <pre class="oop-console mb-0">${escapeHtml(data.consoleTranscript)}</pre>
        </div>
    `;
}

// ==================== PROFILE & SETTINGS ====================
async function renderProfile(container) {
    const profile = await API.request('/api/auth/me');
    container.innerHTML = `
        <div class="saas-card p-4" style="max-width: 640px;">
            <h5 class="fw-bold mb-3">Account Profile</h5>
            <form id="profileForm">
                <div class="row g-3">
                    <div class="col-md-6"><label class="form-label small">Username</label><input class="form-control" value="${escapeHtml(profile.username)}" disabled></div>
                    <div class="col-md-6"><label class="form-label small">Role</label><input class="form-control" value="${escapeHtml(profile.role)}" disabled></div>
                    <div class="col-12"><label class="form-label small">Full Name *</label><input id="pfName" class="form-control" value="${escapeHtml(profile.fullName)}" required></div>
                    <div class="col-md-6"><label class="form-label small">Email *</label><input id="pfEmail" type="email" class="form-control" value="${escapeHtml(profile.email)}" required></div>
                    <div class="col-md-6"><label class="form-label small">Phone</label><input id="pfPhone" class="form-control" value="${escapeHtml(profile.phone || '')}"></div>
                </div>
                <button class="btn btn-primary mt-3">Update Profile</button>
            </form>
        </div>
    `;
    document.getElementById('profileForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        try {
            const updated = await API.request('/api/auth/profile', {
                method: 'PUT',
                body: JSON.stringify({
                    fullName: document.getElementById('pfName').value,
                    email: document.getElementById('pfEmail').value,
                    phone: document.getElementById('pfPhone').value
                })
            });
            State.user = { ...State.user, ...updated };
            localStorage.setItem('svms_user', JSON.stringify(State.user));
            document.getElementById('sidebarUserName').textContent = State.user.fullName;
            showToast('Profile updated!', 'success');
        } catch (err) { showToast(err.message, 'danger'); }
    });
}

function renderSettings(container) {
    container.innerHTML = `
        <div class="row g-3">
            <div class="col-lg-6">
                <div class="saas-card p-4">
                    <h5 class="fw-bold mb-3">Change Password</h5>
                    <form id="pwdForm">
                        <div class="mb-3"><label class="form-label small">Current Password</label><input id="curPwd" type="password" class="form-control" required></div>
                        <div class="mb-3"><label class="form-label small">New Password (min 6 chars)</label><input id="newPwd" type="password" class="form-control" minlength="6" required></div>
                        <button class="btn btn-primary">Update Password</button>
                    </form>
                </div>
            </div>
            <div class="col-lg-6">
                <div class="saas-card p-4">
                    <h5 class="fw-bold mb-3">System & Compliance Scheduler</h5>
                    <p class="text-muted small">Trigger an immediate scan across all insurance policies expiring within 30 days and generate alerts.</p>
                    <button class="btn btn-outline-primary" onclick="triggerExpiryCheck()"><i class="fa-solid fa-rotate me-2"></i>Run Insurance Expiry Job Now</button>
                </div>
            </div>
        </div>
    `;
    document.getElementById('pwdForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        try {
            await API.request('/api/auth/password', {
                method: 'PUT',
                body: JSON.stringify({
                    currentPassword: document.getElementById('curPwd').value,
                    newPassword: document.getElementById('newPwd').value
                })
            });
            document.getElementById('pwdForm').reset();
            showToast('Password updated successfully!', 'success');
        } catch (err) { showToast(err.message, 'danger'); }
    });
}

// ==================== NOTIFICATIONS ====================
async function refreshNotificationsBadge() {
    try {
        const list = await API.request('/api/notifications');
        State.notifications = list;
        const unread = list.filter(n => !n.read).length;
        const badge = document.getElementById('notifBadge');
        badge.textContent = unread;
        badge.classList.toggle('d-none', unread === 0);
    } catch { /* ignore */ }
}

async function openNotificationsModal() {
    await refreshNotificationsBadge();
    const body = document.getElementById('notificationsBody');
    body.innerHTML = State.notifications.length ? `
        <div class="list-group list-group-flush">
            ${State.notifications.map(n => `
                <div class="list-group-item d-flex justify-content-between align-items-start ${n.read ? 'opacity-75' : 'bg-light'}">
                    <div>
                        <div class="fw-bold small">${escapeHtml(n.title)} ${!n.read ? '<span class="badge bg-primary ms-1">NEW</span>' : ''}</div>
                        <div class="small text-muted">${escapeHtml(n.message)}</div>
                    </div>
                    ${!n.read ? `<button class="btn btn-sm btn-outline-primary" onclick="markNotifRead(${n.id})">Mark Read</button>` : ''}
                </div>
            `).join('')}
        </div>
    ` : '<div class="text-muted text-center py-4">No notifications found.</div>';
    new bootstrap.Modal(document.getElementById('notificationsModal')).show();
}

async function markNotifRead(id) {
    await API.request(`/api/notifications/${id}/read`, { method: 'PUT' });
    await refreshNotificationsBadge();
    bootstrap.Modal.getInstance(document.getElementById('notificationsModal'))?.hide();
    openNotificationsModal();
}

async function markAllNotificationsRead() {
    await API.request('/api/notifications/read-all', { method: 'PUT' });
    await refreshNotificationsBadge();
    showToast('All notifications marked as read.', 'success');
    bootstrap.Modal.getInstance(document.getElementById('notificationsModal'))?.hide();
}

async function triggerExpiryCheck() {
    try {
        const res = await API.request('/api/notifications/check-expiry', { method: 'POST' });
        await refreshNotificationsBadge();
        showToast(`Expiry scan completed (${res.generatedNotifications} new alerts generated).`, 'info');
    } catch (err) { showToast(err.message, 'danger'); }
}

// ==================== HELPERS ====================
function statusBadge(status) {
    const map = {
        ACTIVE: 'badge-soft-success',
        COMPLETED: 'badge-soft-success',
        UNDER_MAINTENANCE: 'badge-soft-warning',
        EXPIRING_SOON: 'badge-soft-warning',
        IN_PROGRESS: 'badge-soft-info',
        SCHEDULED: 'badge-soft-info',
        INACTIVE: 'badge-soft-slate',
        EXPIRED: 'badge-soft-danger',
        OVERDUE: 'badge-soft-danger'
    };
    return `<span class="badge ${map[status] || 'badge-soft-slate'}">${escapeHtml(status || '-')}</span>`;
}

function formatINR(val) {
    return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(val || 0);
}

function escapeHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str).replace(/[&<>"']/g, m => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[m]));
}

function showToast(message, type = 'info') {
    const el = document.createElement('div');
    el.className = `toast align-items-center text-bg-${type} border-0 show shadow`;
    el.innerHTML = `<div class="d-flex"><div class="toast-body fw-medium">${escapeHtml(message)}</div><button type="button" class="btn-close btn-close-white me-2 m-auto" onclick="this.closest('.toast').remove()"></button></div>`;
    document.getElementById('toastContainer').appendChild(el);
    setTimeout(() => el.remove(), 4500);
}

// ==================== BACKEND API URL CONFIGURATION (VERCEL / SPLIT HOSTING) ====================
function updateBackendStatusBadge() {
    const el = document.getElementById('backendStatusText');
    if (!el) return;
    const base = API.getBaseUrl();
    if (base) {
        el.innerHTML = `API: <strong class="text-success">${escapeHtml(base)}</strong>`;
    } else if (window.location.hostname !== 'localhost' && window.location.hostname !== '127.0.0.1') {
        el.innerHTML = `API: <strong class="text-success">Vercel Serverless (/api)</strong>`;
    } else {
        el.textContent = 'API: Local (same origin)';
    }
}

window.openBackendConfigModal = function() {
    const input = document.getElementById('backendUrlInput');
    if (input) input.value = API.getBaseUrl();
    const modalEl = document.getElementById('backendConfigModal');
    if (modalEl) bootstrap.Modal.getOrCreateInstance(modalEl).show();
};

async function saveBackendConfig(e) {
    e.preventDefault();
    const raw = document.getElementById('backendUrlInput').value.trim().replace(/\/+$/, '');
    const btn = document.getElementById('saveBackendBtn');
    if (!raw) {
        API.setBaseUrl('');
        updateBackendStatusBadge();
        bootstrap.Modal.getInstance(document.getElementById('backendConfigModal'))?.hide();
        showToast('Reset to same-origin API.', 'info');
        return;
    }

    btn.disabled = true;
    btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Testing...';
    try {
        const res = await fetch(`${raw}/api/oop-demo`);
        if (!res.ok) throw new Error(`Backend responded with HTTP ${res.status}`);
        const data = await res.json();
        if (!data || !data.dynamicMethodDispatch) {
            throw new Error('URL did not return a valid Smart Vehicle Management API response.');
        }
        API.setBaseUrl(raw);
        updateBackendStatusBadge();
        bootstrap.Modal.getInstance(document.getElementById('backendConfigModal'))?.hide();
        showToast(`Connected to backend: ${raw}`, 'success');
    } catch (err) {
        showToast(`Connection failed: ${err.message}`, 'danger');
    } finally {
        btn.disabled = false;
        btn.innerHTML = '<i class="fa-solid fa-plug-circle-check me-1"></i>Test &amp; Connect';
    }
}

function resetBackendConfig() {
    document.getElementById('backendUrlInput').value = '';
    API.setBaseUrl('');
    updateBackendStatusBadge();
    bootstrap.Modal.getInstance(document.getElementById('backendConfigModal'))?.hide();
    showToast('Backend URL cleared (using same origin).', 'info');
}
