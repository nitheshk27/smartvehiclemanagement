const FleetCharts = {
    instances: {},

    destroy(key) {
        if (this.instances[key]) {
            this.instances[key].destroy();
            delete this.instances[key];
        }
    },

    renderDashboardCharts(stats) {
        this.renderTypeChart(stats.vehiclesByType || {});
        this.renderStatusChart(stats.vehiclesByStatus || {});
        this.renderMaintenanceSpendChart(stats.monthlyMaintenanceCost || {});
    },

    renderTypeChart(byType) {
        this.destroy('typeChart');
        const canvas = document.getElementById('vehicleTypeChart');
        if (!canvas) return;
        const labels = Object.keys(byType).map(k => k.replace(/_/g, ' '));
        const values = Object.values(byType);

        this.instances.typeChart = new Chart(canvas, {
            type: 'doughnut',
            data: {
                labels: labels.length ? labels : ['No Vehicles'],
                datasets: [{
                    data: values.length ? values : [1],
                    backgroundColor: ['#2563eb', '#0ea5e9', '#10b981', '#f59e0b', '#6366f1'],
                    borderWidth: 2,
                    borderColor: '#ffffff'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                cutout: '64%',
                plugins: {
                    legend: { position: 'bottom', labels: { boxWidth: 12, padding: 14 } }
                }
            }
        });
    },

    renderStatusChart(byStatus) {
        this.destroy('statusChart');
        const canvas = document.getElementById('vehicleStatusChart');
        if (!canvas) return;
        this.instances.statusChart = new Chart(canvas, {
            type: 'bar',
            data: {
                labels: ['Active', 'Under Maintenance', 'Inactive'],
                datasets: [{
                    label: 'Vehicles',
                    data: [
                        byStatus.ACTIVE || 0,
                        byStatus.UNDER_MAINTENANCE || 0,
                        byStatus.INACTIVE || 0
                    ],
                    backgroundColor: ['#10b981', '#f59e0b', '#64748b'],
                    borderRadius: 8,
                    maxBarThickness: 48
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: {
                    y: { beginAtZero: true, ticks: { precision: 0 }, grid: { color: '#f1f5f9' } },
                    x: { grid: { display: false } }
                }
            }
        });
    },

    renderMaintenanceSpendChart(monthly) {
        this.destroy('spendChart');
        const canvas = document.getElementById('maintenanceSpendChart');
        if (!canvas) return;
        const labels = Object.keys(monthly);
        const values = Object.values(monthly);

        this.instances.spendChart = new Chart(canvas, {
            type: 'line',
            data: {
                labels: labels.length ? labels : ['No Data'],
                datasets: [{
                    label: 'Maintenance Spend (INR)',
                    data: values.length ? values : [0],
                    borderColor: '#2563eb',
                    backgroundColor: 'rgba(37, 99, 235, 0.12)',
                    fill: true,
                    tension: 0.35,
                    pointRadius: 4,
                    pointBackgroundColor: '#2563eb'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: {
                    y: { beginAtZero: true, grid: { color: '#f1f5f9' } },
                    x: { grid: { display: false } }
                }
            }
        });
    }
};
