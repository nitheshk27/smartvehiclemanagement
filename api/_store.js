const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const crypto = require('node:crypto');

const STORE_PATH = path.join(os.tmpdir(), 'svms-vercel-store.json');
const JWT_SECRET = process.env.JWT_SECRET || 'SmartVehicleManagementSecretKeyForVTU25BCS302OOPJavaProject2026!';

function hashPassword(password) {
    return crypto.createHash('sha256').update(String(password)).digest('hex');
}

function verifyPassword(plain, storedHash) {
    return hashPassword(plain) === storedHash;
}

function signJwt(payload) {
    const header = Buffer.from(JSON.stringify({ alg: 'HS256', typ: 'JWT' })).toString('base64url');
    const body = Buffer.from(JSON.stringify({
        ...payload,
        iat: Math.floor(Date.now() / 1000),
        exp: Math.floor(Date.now() / 1000) + 86400
    })).toString('base64url');
    const sig = crypto.createHmac('sha256', JWT_SECRET).update(`${header}.${body}`).digest('base64url');
    return `${header}.${body}.${sig}`;
}

function verifyJwt(token) {
    if (!token) return null;
    const parts = token.split('.');
    if (parts.length !== 3) return null;
    const [header, body, sig] = parts;
    const expected = crypto.createHmac('sha256', JWT_SECRET).update(`${header}.${body}`).digest('base64url');
    if (sig !== expected) return null;
    const parsed = JSON.parse(Buffer.from(body, 'base64url').toString('utf8'));
    if (parsed.exp && parsed.exp < Math.floor(Date.now() / 1000)) return null;
    return parsed;
}

function daysOffset(offset) {
    const d = new Date(Date.now() + offset * 86400000);
    return d.toISOString().slice(0, 10);
}

function normalizeReg(reg) {
    return String(reg || '').replace(/[\s-]+/g, '').toUpperCase();
}

function isValidReg(reg) {
    return /^[A-Z]{2}[0-9]{1,2}[A-Z]{1,3}[0-9]{4}$/.test(normalizeReg(reg));
}

function formatReg(reg) {
    const clean = normalizeReg(reg);
    if (clean.length >= 9) {
        return `${clean.slice(0, 2)}-${clean.slice(2, 4)}-${clean.slice(4, -4)}-${clean.slice(-4)}`;
    }
    return clean;
}

function vehicleAge(year) {
    return Math.max(0, new Date().getFullYear() - Number(year || 2022));
}

function formatINR(amount) {
    return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(amount || 0);
}

function computeVehicleOopMetrics(v) {
    const age = vehicleAge(v.manufactureYear);
    const price = Number(v.purchasePrice || 0);
    const odo = Number(v.odometerKm || 0);
    const badge = `[VTU-SVM-2026] ${formatReg(v.registrationNumber)}`;
    let maintCost = 1500;
    let premium = 3000;
    let categoryLabel = 'Vehicle';
    let details = '';
    let schedule = 'Standard inspection every 10,000 km or 6 months (Base fee: ₹1,500.00)';
    let zeroDep = age <= 5;

    if (v.vehicleType === 'TWO_WHEELER') {
        const cc = Number(v.twoWheelerCc || 150);
        maintCost = 1500 * 0.55 + cc * 2.5 + (v.hasGear !== false ? 250 : 120) + age * 150;
        premium = 1200 + price * 0.018;
        categoryLabel = 'Two-Wheeler';
        details = `${badge} | TwoWheeler: ${v.brand} ${v.model} (${v.manufactureYear}, ${cc} cc, ${v.bikeType || 'Commuter'}, ${v.hasGear !== false ? 'Geared' : 'Gearless'}) | Est. Maint: ${formatINR(maintCost)}`;
    } else if (v.vehicleType === 'FOUR_WHEELER' || v.vehicleType === 'CAR') {
        const cc = Number(v.engineCapacityCc || 1498);
        const mult = String(v.transmissionType || 'Manual').toLowerCase() === 'automatic' ? 1.25 : 1.0;
        maintCost = (2200 + cc * 1.8 + age * 400) * mult;
        premium = 3500 + price * 0.024;
        schedule = `${schedule.replace('1,500.00', '2,200.00')} | Engine oil & filter service (${v.fuelType || 'Petrol'}, ${cc} cc)`;
        if (v.vehicleType === 'CAR') {
            maintCost += (v.hasSunroof ? 650 : 0) + (String(v.bodyType).toUpperCase() === 'SUV' ? 850 : 300);
            if (Number(v.airbagCount || 0) >= 6) premium *= 0.92;
            categoryLabel = 'Passenger Car';
            details = `${badge} | FourWheeler: ${v.brand} ${v.model} (${v.manufactureYear}, ${cc} cc ${v.fuelType || 'Petrol'}, ${v.transmissionType || 'Manual'}, ${v.seatingCapacity || 5} seats) | ${schedule} | Est. Maint: ${formatINR(maintCost)} | Car Specs: [${v.bodyType || 'Sedan'}, Sunroof=${v.hasSunroof ? 'Yes' : 'No'}, Airbags=${v.airbagCount || 6}]`;
        } else {
            categoryLabel = 'Four-Wheeler';
            details = `${badge} | FourWheeler: ${v.brand} ${v.model} (${v.manufactureYear}, ${cc} cc ${v.fuelType || 'Petrol'}, ${v.transmissionType || 'Manual'}, ${v.seatingCapacity || 5} seats) | ${schedule} | Est. Maint: ${formatINR(maintCost)}`;
        }
    } else if (v.vehicleType === 'ELECTRIC_VEHICLE') {
        const kwh = Number(v.batteryCapacityKwh || 40.5);
        maintCost = 1500 * 0.70 + kwh * 32.0 + age * 200;
        premium = 2800 + price * 0.019;
        categoryLabel = 'Electric Vehicle';
        schedule = 'EV HV-Battery health scan & regenerative brake inspection every 15,000 km';
        details = `${badge} | ElectricVehicle: ${v.brand} ${v.model} (${v.manufactureYear}, ${kwh.toFixed(1)} kWh, ${v.rangePerChargeKm || 350} km range, ${Number(v.chargingTimeHours || 6.5).toFixed(1)} hr charge) | Est. Maint: ${formatINR(maintCost)}`;
    } else if (v.vehicleType === 'COMMERCIAL_VEHICLE') {
        const payload = Number(v.payloadCapacityTons || 5.0);
        const axles = Number(v.axleCount || 2);
        maintCost = 1500 * 2.5 + payload * 750 + axles * 900 + Math.min(4000, odo * 0.04);
        premium = 6500 + price * 0.028 + payload * 450;
        categoryLabel = 'Commercial Vehicle';
        zeroDep = age <= 3;
        details = `${badge} | CommercialVehicle: ${v.brand} ${v.model} (${v.manufactureYear}, ${payload.toFixed(1)}T payload, ${axles} axles, ${v.permitType || 'National Permit'}) | Est. Maint: ${formatINR(maintCost)}`;
    }

    const limit = v.vehicleType === 'COMMERCIAL_VEHICLE' ? 15 : 20;
    const complianceStatus = age > limit
        ? `[RTO-KA-2026-v1] NON-COMPLIANT: Age ${age} yrs exceeds ${limit}-yr RTO limit.`
        : `[RTO-KA-2026-v1] COMPLIANT: ${formatReg(v.registrationNumber)} (${age} yrs old, within ${limit}-yr limit).`;

    return {
        categoryLabel,
        formattedRegistration: formatReg(v.registrationNumber),
        registrationBadge: badge,
        vehicleAgeYears: age,
        estimatedMaintenanceCost: Math.round(maintCost * 100) / 100,
        estimatedAnnualPremium: Math.round(premium * 100) / 100,
        zeroDepEligible: zeroDep,
        displayDetails: details,
        maintenanceScheduleSummary: schedule,
        complianceStatus
    };
}

function computeInsuranceStatus(expiryDate) {
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const exp = new Date(expiryDate);
    const diffDays = Math.round((exp - today) / 86400000);
    if (diffDays < 0) return { status: 'EXPIRED', daysRemaining: diffDays };
    if (diffDays <= 30) return { status: 'EXPIRING_SOON', daysRemaining: diffDays };
    return { status: 'ACTIVE', daysRemaining: diffDays };
}

function createInitialStore() {
    const adminHash = hashPassword('Admin@123');
    const ownerHash = hashPassword('Owner@123');
    const now = new Date().toISOString();

    return {
        seq: { user: 8, owner: 6, category: 6, vehicle: 23, maintenance: 13, insurance: 13, notification: 5 },
        users: [
            { id: 1, fullName: 'Dr. Suresh Kulkarni', email: 'admin1@autosphere.in', username: 'admin1', passwordHash: adminHash, role: 'ADMIN', phone: '+91-9845011001', active: true, createdAt: now },
            { id: 2, fullName: 'Ananya Deshmukh', email: 'admin2@autosphere.in', username: 'admin2', passwordHash: adminHash, role: 'ADMIN', phone: '+91-9845011002', active: true, createdAt: now },
            { id: 3, fullName: 'Arjun Sharma', email: 'arjun.sharma@gmail.com', username: 'arjun', passwordHash: ownerHash, role: 'OWNER', phone: '+91-9880123401', active: true, createdAt: now },
            { id: 4, fullName: 'Priya Nair', email: 'priya.nair@gmail.com', username: 'priya', passwordHash: ownerHash, role: 'OWNER', phone: '+91-9880123402', active: true, createdAt: now },
            { id: 5, fullName: 'Rahul Verma', email: 'rahul.verma@gmail.com', username: 'rahul', passwordHash: ownerHash, role: 'OWNER', phone: '+91-9880123403', active: true, createdAt: now },
            { id: 6, fullName: 'Sneha Patil', email: 'sneha.patil@gmail.com', username: 'sneha', passwordHash: ownerHash, role: 'OWNER', phone: '+91-9880123404', active: true, createdAt: now },
            { id: 7, fullName: 'Vikram Gowda', email: 'vikram.gowda@gmail.com', username: 'vikram', passwordHash: ownerHash, role: 'OWNER', phone: '+91-9880123405', active: true, createdAt: now }
        ],
        categories: [
            { id: 1, name: 'Two-Wheeler', description: 'Motorcycles, cruisers, and commuter scooters', baseMaintenanceRate: 900.0, active: true },
            { id: 2, name: 'Passenger Car', description: 'Sedans, hatchbacks, and premium passenger cars', baseMaintenanceRate: 2500.0, active: true },
            { id: 3, name: 'Electric Vehicle', description: 'Zero-emission battery electric cars and SUVs', baseMaintenanceRate: 1800.0, active: true },
            { id: 4, name: 'Commercial Fleet', description: 'Heavy trucks, delivery vans, and logistics carriers', baseMaintenanceRate: 4800.0, active: true },
            { id: 5, name: 'Utility Four-Wheeler', description: 'Multi-utility vehicles, pickups, and off-road 4x4s', baseMaintenanceRate: 3200.0, active: true }
        ],
        owners: [
            { id: 1, userId: 3, fullName: 'Arjun Sharma', email: 'arjun.sharma@gmail.com', phone: '+91-9880123401', address: '42, 12th Main, Indiranagar', licenseNumber: 'KA01-2019004512', city: 'Bengaluru', createdAt: now },
            { id: 2, userId: 4, fullName: 'Priya Nair', email: 'priya.nair@gmail.com', phone: '+91-9880123402', address: '18, Koramangala 4th Block', licenseNumber: 'KA03-2020007821', city: 'Bengaluru', createdAt: now },
            { id: 3, userId: 5, fullName: 'Rahul Verma', email: 'rahul.verma@gmail.com', phone: '+91-9880123403', address: '77, Gokulam 3rd Stage', licenseNumber: 'KA09-2018003344', city: 'Mysuru', createdAt: now },
            { id: 4, userId: 6, fullName: 'Sneha Patil', email: 'sneha.patil@gmail.com', phone: '+91-9880123404', address: '105, Vidyanagar Cross', licenseNumber: 'KA25-2021009911', city: 'Hubballi', createdAt: now },
            { id: 5, userId: 7, fullName: 'Vikram Gowda', email: 'vikram.gowda@gmail.com', phone: '+91-9880123405', address: '9, Malleswaram 8th Cross', licenseNumber: 'KA02-2017005566', city: 'Bengaluru', createdAt: now }
        ],
        vehicles: [
            { id: 1, vehicleType: 'TWO_WHEELER', registrationNumber: 'KA01AB1001', brand: 'Royal Enfield', model: 'Classic 350', manufactureYear: 2023, color: 'Stealth Black', purchasePrice: 215000, odometerKm: 8400, status: 'ACTIVE', ownerId: 1, categoryId: 1, hasGear: true, bikeType: 'Cruiser', twoWheelerCc: 349, createdAt: now },
            { id: 2, vehicleType: 'TWO_WHEELER', registrationNumber: 'KA03BC2045', brand: 'Honda', model: 'Activa 6G', manufactureYear: 2022, color: 'Pearl White', purchasePrice: 89000, odometerKm: 14200, status: 'ACTIVE', ownerId: 2, categoryId: 1, hasGear: false, bikeType: 'Scooter', twoWheelerCc: 110, createdAt: now },
            { id: 3, vehicleType: 'TWO_WHEELER', registrationNumber: 'KA09CD3312', brand: 'Yamaha', model: 'MT-15 V2', manufactureYear: 2024, color: 'Racing Blue', purchasePrice: 172000, odometerKm: 4100, status: 'ACTIVE', ownerId: 3, categoryId: 1, hasGear: true, bikeType: 'Sports', twoWheelerCc: 155, createdAt: now },
            { id: 4, vehicleType: 'TWO_WHEELER', registrationNumber: 'KA25DE4408', brand: 'TVS', model: 'Apache RTR 200', manufactureYear: 2021, color: 'Matte Red', purchasePrice: 148000, odometerKm: 22600, status: 'UNDER_MAINTENANCE', ownerId: 4, categoryId: 1, hasGear: true, bikeType: 'Sports', twoWheelerCc: 198, createdAt: now },
            { id: 5, vehicleType: 'TWO_WHEELER', registrationNumber: 'KA02EF5519', brand: 'Suzuki', model: 'Access 125', manufactureYear: 2020, color: 'Metallic Grey', purchasePrice: 84000, odometerKm: 27500, status: 'INACTIVE', ownerId: 5, categoryId: 1, hasGear: false, bikeType: 'Scooter', twoWheelerCc: 124, createdAt: now },
            { id: 6, vehicleType: 'FOUR_WHEELER', registrationNumber: 'KA01FG6011', brand: 'Mahindra', model: 'Bolero Neo', manufactureYear: 2022, color: 'Diamond White', purchasePrice: 1090000, odometerKm: 34200, status: 'ACTIVE', ownerId: 1, categoryId: 5, engineCapacityCc: 1493, fuelType: 'Diesel', mileageKmpl: 17.2, numberOfDoors: 5, seatingCapacity: 7, transmissionType: 'Manual', createdAt: now },
            { id: 7, vehicleType: 'FOUR_WHEELER', registrationNumber: 'KA03GH7122', brand: 'Toyota', model: 'Innova Crysta', manufactureYear: 2021, color: 'Silver Metallic', purchasePrice: 2250000, odometerKm: 48900, status: 'ACTIVE', ownerId: 2, categoryId: 5, engineCapacityCc: 2393, fuelType: 'Diesel', mileageKmpl: 14.5, numberOfDoors: 5, seatingCapacity: 7, transmissionType: 'Automatic', createdAt: now },
            { id: 8, vehicleType: 'FOUR_WHEELER', registrationNumber: 'KA09HJ8233', brand: 'Force', model: 'Gurkha 4x4', manufactureYear: 2023, color: 'Jungle Green', purchasePrice: 1650000, odometerKm: 15400, status: 'UNDER_MAINTENANCE', ownerId: 3, categoryId: 5, engineCapacityCc: 2596, fuelType: 'Diesel', mileageKmpl: 12.8, numberOfDoors: 3, seatingCapacity: 4, transmissionType: 'Manual', createdAt: now },
            { id: 9, vehicleType: 'FOUR_WHEELER', registrationNumber: 'KA25JK9344', brand: 'Maruti Suzuki', model: 'Ertiga ZXI', manufactureYear: 2024, color: 'Magma Grey', purchasePrice: 1180000, odometerKm: 9200, status: 'ACTIVE', ownerId: 4, categoryId: 5, engineCapacityCc: 1462, fuelType: 'Petrol', mileageKmpl: 20.5, numberOfDoors: 5, seatingCapacity: 7, transmissionType: 'Automatic', createdAt: now },
            { id: 10, vehicleType: 'CAR', registrationNumber: 'KA01KL1122', brand: 'Honda', model: 'City ZX', manufactureYear: 2024, color: 'Radiant Red', purchasePrice: 1580000, odometerKm: 11200, status: 'ACTIVE', ownerId: 1, categoryId: 2, engineCapacityCc: 1498, fuelType: 'Petrol', mileageKmpl: 18.4, numberOfDoors: 4, seatingCapacity: 5, transmissionType: 'Automatic', bodyType: 'Sedan', hasSunroof: true, airbagCount: 6, createdAt: now },
            { id: 11, vehicleType: 'CAR', registrationNumber: 'KA03LM2233', brand: 'Hyundai', model: 'Creta SX(O)', manufactureYear: 2023, color: 'Abyss Black', purchasePrice: 1820000, odometerKm: 19800, status: 'ACTIVE', ownerId: 2, categoryId: 2, engineCapacityCc: 1497, fuelType: 'Petrol', mileageKmpl: 17.4, numberOfDoors: 5, seatingCapacity: 5, transmissionType: 'Automatic', bodyType: 'SUV', hasSunroof: true, airbagCount: 6, createdAt: now },
            { id: 12, vehicleType: 'CAR', registrationNumber: 'KA09MN3344', brand: 'Maruti Suzuki', model: 'Baleno Alpha', manufactureYear: 2022, color: 'Nexa Blue', purchasePrice: 940000, odometerKm: 26100, status: 'ACTIVE', ownerId: 3, categoryId: 2, engineCapacityCc: 1197, fuelType: 'Petrol', mileageKmpl: 22.3, numberOfDoors: 5, seatingCapacity: 5, transmissionType: 'Manual', bodyType: 'Hatchback', hasSunroof: false, airbagCount: 6, createdAt: now },
            { id: 13, vehicleType: 'CAR', registrationNumber: 'KA25NP4455', brand: 'Skoda', model: 'Slavia Monte Carlo', manufactureYear: 2024, color: 'Tornado Red', purchasePrice: 1760000, odometerKm: 7400, status: 'ACTIVE', ownerId: 4, categoryId: 2, engineCapacityCc: 1498, fuelType: 'Petrol', mileageKmpl: 19.2, numberOfDoors: 4, seatingCapacity: 5, transmissionType: 'Automatic', bodyType: 'Sedan', hasSunroof: true, airbagCount: 6, createdAt: now },
            { id: 14, vehicleType: 'CAR', registrationNumber: 'KA02PQ5566', brand: 'Volkswagen', model: 'Virtus GT', manufactureYear: 2023, color: 'Carbon Steel', purchasePrice: 1890000, odometerKm: 16500, status: 'INACTIVE', ownerId: 5, categoryId: 2, engineCapacityCc: 1498, fuelType: 'Petrol', mileageKmpl: 18.8, numberOfDoors: 4, seatingCapacity: 5, transmissionType: 'Automatic', bodyType: 'Sedan', hasSunroof: true, airbagCount: 6, createdAt: now },
            { id: 15, vehicleType: 'ELECTRIC_VEHICLE', registrationNumber: 'KA01EV1010', brand: 'Tata', model: 'Nexon EV Max', manufactureYear: 2024, color: 'Intensi Teal', purchasePrice: 1899000, odometerKm: 9800, status: 'ACTIVE', ownerId: 1, categoryId: 3, batteryCapacityKwh: 40.5, rangePerChargeKm: 453, chargingTimeHours: 6.5, createdAt: now },
            { id: 16, vehicleType: 'ELECTRIC_VEHICLE', registrationNumber: 'KA03EV2020', brand: 'MG', model: 'ZS EV Exclusive', manufactureYear: 2023, color: 'Glaze Red', purchasePrice: 2450000, odometerKm: 18400, status: 'ACTIVE', ownerId: 2, categoryId: 3, batteryCapacityKwh: 50.3, rangePerChargeKm: 461, chargingTimeHours: 8.5, createdAt: now },
            { id: 17, vehicleType: 'ELECTRIC_VEHICLE', registrationNumber: 'KA09EV3030', brand: 'Mahindra', model: 'XUV400 EL Pro', manufactureYear: 2024, color: 'Arctic Blue', purchasePrice: 1749000, odometerKm: 6200, status: 'ACTIVE', ownerId: 3, categoryId: 3, batteryCapacityKwh: 39.4, rangePerChargeKm: 456, chargingTimeHours: 6.5, createdAt: now },
            { id: 18, vehicleType: 'ELECTRIC_VEHICLE', registrationNumber: 'KA02EV4040', brand: 'BYD', model: 'Atto 3', manufactureYear: 2025, color: 'Surf Blue', purchasePrice: 3399000, odometerKm: 3100, status: 'ACTIVE', ownerId: 5, categoryId: 3, batteryCapacityKwh: 60.5, rangePerChargeKm: 521, chargingTimeHours: 9.5, createdAt: now },
            { id: 19, vehicleType: 'COMMERCIAL_VEHICLE', registrationNumber: 'KA01TR9001', brand: 'Tata', model: 'Ultra T.7', manufactureYear: 2022, color: 'Commercial White', purchasePrice: 1780000, odometerKm: 74500, status: 'ACTIVE', ownerId: 1, categoryId: 4, payloadCapacityTons: 4.5, axleCount: 2, permitType: 'State Permit', createdAt: now },
            { id: 20, vehicleType: 'COMMERCIAL_VEHICLE', registrationNumber: 'KA03TR9002', brand: 'Ashok Leyland', model: 'Ecomet 1215', manufactureYear: 2021, color: 'Highway Yellow', purchasePrice: 2450000, odometerKm: 96200, status: 'UNDER_MAINTENANCE', ownerId: 2, categoryId: 4, payloadCapacityTons: 8.5, axleCount: 2, permitType: 'National Permit', createdAt: now },
            { id: 21, vehicleType: 'COMMERCIAL_VEHICLE', registrationNumber: 'KA25TR9003', brand: 'BharatBenz', model: '1617R', manufactureYear: 2023, color: 'Fleet Blue', purchasePrice: 2890000, odometerKm: 51300, status: 'ACTIVE', ownerId: 4, categoryId: 4, payloadCapacityTons: 10.5, axleCount: 3, permitType: 'National Permit', createdAt: now },
            { id: 22, vehicleType: 'COMMERCIAL_VEHICLE', registrationNumber: 'KA02TR9004', brand: 'Mahindra', model: 'Furio 14', manufactureYear: 2020, color: 'Silver', purchasePrice: 2140000, odometerKm: 118000, status: 'ACTIVE', ownerId: 5, categoryId: 4, payloadCapacityTons: 7.8, axleCount: 2, permitType: 'Interstate Permit', createdAt: now }
        ],
        maintenance: [
            { id: 1, vehicleId: 1, serviceType: 'Periodic Service', description: 'Engine oil change, chain lubrication and brake pad inspection', serviceDate: daysOffset(-45), nextServiceDate: daysOffset(135), cost: 2850, serviceCenter: 'RE Authorised Hub Indiranagar', status: 'COMPLETED', odometerAtService: 8000, createdAt: now },
            { id: 2, vehicleId: 4, serviceType: 'Engine Overhaul', description: 'Clutch plate replacement and coolant flush', serviceDate: daysOffset(-2), nextServiceDate: daysOffset(180), cost: 6400, serviceCenter: 'TVS Race Service Hubballi', status: 'IN_PROGRESS', odometerAtService: 22600, createdAt: now },
            { id: 3, vehicleId: 6, serviceType: '50k Major Service', description: 'Diesel fuel filter, suspension bushes and alignment', serviceDate: daysOffset(-70), nextServiceDate: daysOffset(15), cost: 8900, serviceCenter: 'Mahindra First Choice Bengaluru', status: 'COMPLETED', odometerAtService: 33000, createdAt: now },
            { id: 4, vehicleId: 8, serviceType: '4x4 Differential Check', description: 'Front axle seal replacement and transfer case oil change', serviceDate: daysOffset(0), nextServiceDate: daysOffset(90), cost: 11200, serviceCenter: 'Force Motors Mysuru', status: 'IN_PROGRESS', odometerAtService: 15400, createdAt: now },
            { id: 5, vehicleId: 10, serviceType: 'Annual Scheduled Service', description: 'Synthetic oil, cabin HEPA filter and sunroof rail lubrication', serviceDate: daysOffset(-30), nextServiceDate: daysOffset(150), cost: 7200, serviceCenter: 'Magnum Honda Whitefield', status: 'COMPLETED', odometerAtService: 10500, createdAt: now },
            { id: 6, vehicleId: 11, serviceType: 'Brake & Tyre Rotation', description: '4-wheel alignment, balancing and brake fluid top-up', serviceDate: daysOffset(7), nextServiceDate: daysOffset(187), cost: 4500, serviceCenter: 'Advaith Hyundai Koramangala', status: 'SCHEDULED', odometerAtService: 19800, createdAt: now },
            { id: 7, vehicleId: 15, serviceType: 'EV Battery Thermal Scan', description: 'HV battery cooling loop check and software BMS update', serviceDate: daysOffset(-20), nextServiceDate: daysOffset(160), cost: 3100, serviceCenter: 'Tata EV Studio Bengaluru', status: 'COMPLETED', odometerAtService: 9400, createdAt: now },
            { id: 8, vehicleId: 16, serviceType: '15k EV Inspection', description: 'Regenerative braking calibration and AC filter replacement', serviceDate: daysOffset(12), nextServiceDate: daysOffset(192), cost: 3600, serviceCenter: 'MG EV Service Electronic City', status: 'SCHEDULED', odometerAtService: 18400, createdAt: now },
            { id: 9, vehicleId: 19, serviceType: 'Commercial Fitness Check', description: 'Leaf spring inspection, air brake calibration and emission test', serviceDate: daysOffset(-90), nextServiceDate: daysOffset(20), cost: 9400, serviceCenter: 'Tata Commercial Hub Peenya', status: 'COMPLETED', odometerAtService: 71000, createdAt: now },
            { id: 10, vehicleId: 20, serviceType: 'Heavy Axle & Gearbox Repair', description: 'Dual axle bearing replacement and transmission fluid overhaul', serviceDate: daysOffset(-1), nextServiceDate: daysOffset(120), cost: 18500, serviceCenter: 'Ashok Leyland Fleet Care', status: 'IN_PROGRESS', odometerAtService: 96200, createdAt: now },
            { id: 11, vehicleId: 12, serviceType: 'Periodic 25k Service', description: 'Spark plugs, air filter and throttle body cleaning', serviceDate: daysOffset(-10), nextServiceDate: daysOffset(170), cost: 5400, serviceCenter: 'Nexa Service Mysuru', status: 'OVERDUE', odometerAtService: 26100, createdAt: now },
            { id: 12, vehicleId: 21, serviceType: 'National Permit Preventive Check', description: 'Turbocharger inspection and hydraulic lift servicing', serviceDate: daysOffset(10), nextServiceDate: daysOffset(100), cost: 14200, serviceCenter: 'BharatBenz Highway Hub', status: 'SCHEDULED', odometerAtService: 51300, createdAt: now }
        ],
        insurance: [
            { id: 1, vehicleId: 1, policyNumber: 'POL-RE-2026-1001', providerName: 'ICICI Lombard', policyType: 'COMPREHENSIVE', premiumAmount: 5200, coverageAmount: 210000, startDate: daysOffset(-345), expiryDate: daysOffset(20), createdAt: now },
            { id: 2, vehicleId: 2, policyNumber: 'POL-HN-2026-1002', providerName: 'HDFC ERGO', policyType: 'THIRD_PARTY', premiumAmount: 2400, coverageAmount: 500000, startDate: daysOffset(-120), expiryDate: daysOffset(245), createdAt: now },
            { id: 3, vehicleId: 4, policyNumber: 'POL-TV-2025-1004', providerName: 'Bajaj Allianz', policyType: 'COMPREHENSIVE', premiumAmount: 3800, coverageAmount: 140000, startDate: daysOffset(-375), expiryDate: daysOffset(-10), createdAt: now },
            { id: 4, vehicleId: 6, policyNumber: 'POL-MH-2026-1006', providerName: 'New India Assurance', policyType: 'COMPREHENSIVE', premiumAmount: 24500, coverageAmount: 950000, startDate: daysOffset(-350), expiryDate: daysOffset(15), createdAt: now },
            { id: 5, vehicleId: 7, policyNumber: 'POL-TY-2026-1007', providerName: 'Tata AIG', policyType: 'ZERO_DEPRECIATION', premiumAmount: 48000, coverageAmount: 2100000, startDate: daysOffset(-100), expiryDate: daysOffset(265), createdAt: now },
            { id: 6, vehicleId: 10, policyNumber: 'POL-HC-2026-1010', providerName: 'HDFC ERGO', policyType: 'ZERO_DEPRECIATION', premiumAmount: 34200, coverageAmount: 1550000, startDate: daysOffset(-60), expiryDate: daysOffset(305), createdAt: now },
            { id: 7, vehicleId: 11, policyNumber: 'POL-HY-2026-1011', providerName: 'ICICI Lombard', policyType: 'COMPREHENSIVE', premiumAmount: 38500, coverageAmount: 1750000, startDate: daysOffset(-340), expiryDate: daysOffset(25), createdAt: now },
            { id: 8, vehicleId: 12, policyNumber: 'POL-MS-2026-1012', providerName: 'Reliance General', policyType: 'COMPREHENSIVE', premiumAmount: 19800, coverageAmount: 880000, startDate: daysOffset(-358), expiryDate: daysOffset(7), createdAt: now },
            { id: 9, vehicleId: 15, policyNumber: 'POL-EV-2026-1015', providerName: 'Tata AIG', policyType: 'ZERO_DEPRECIATION', premiumAmount: 36900, coverageAmount: 1850000, startDate: daysOffset(-90), expiryDate: daysOffset(275), createdAt: now },
            { id: 10, vehicleId: 16, policyNumber: 'POL-MG-2026-1016', providerName: 'ACKO General', policyType: 'COMPREHENSIVE', premiumAmount: 44200, coverageAmount: 2350000, startDate: daysOffset(-338), expiryDate: daysOffset(27), createdAt: now },
            { id: 11, vehicleId: 19, policyNumber: 'POL-TR-2026-1019', providerName: 'Oriental Insurance', policyType: 'COMPREHENSIVE', premiumAmount: 52000, coverageAmount: 1700000, startDate: daysOffset(-180), expiryDate: daysOffset(185), createdAt: now },
            { id: 12, vehicleId: 20, policyNumber: 'POL-AL-2025-1020', providerName: 'United India Insurance', policyType: 'COMPREHENSIVE', premiumAmount: 68000, coverageAmount: 2300000, startDate: daysOffset(-370), expiryDate: daysOffset(-5), createdAt: now }
        ],
        notifications: [
            { id: 1, userId: 3, vehicleId: 1, title: 'Insurance Expiring Soon: KA-01-AB-1001', message: 'Policy POL-RE-2026-1001 (ICICI Lombard) expires in 20 days. Please renew on time.', type: 'INSURANCE_EXPIRY', read: false, createdAt: now },
            { id: 2, userId: 6, vehicleId: 4, title: 'Insurance EXPIRED: KA-25-DE-4408', message: 'Policy POL-TV-2025-1004 (Bajaj Allianz) expired 10 days ago. Renew immediately.', type: 'INSURANCE_EXPIRY', read: false, createdAt: now },
            { id: 3, userId: 5, vehicleId: 12, title: 'Maintenance Overdue: KA-09-MN-3344', message: 'Periodic 25k Service at Nexa Service Mysuru is marked OVERDUE.', type: 'MAINTENANCE_DUE', read: false, createdAt: now },
            { id: 4, userId: 4, vehicleId: 20, title: 'Insurance EXPIRED: KA-03-TR-9002', message: 'Commercial policy POL-AL-2025-1020 expired 5 days ago.', type: 'INSURANCE_EXPIRY', read: false, createdAt: now }
        ]
    };
}

function loadStore() {
    try {
        if (fs.existsSync(STORE_PATH)) {
            return JSON.parse(fs.readFileSync(STORE_PATH, 'utf8'));
        }
    } catch {
        // Re-initialize on corrupt cache
    }
    const fresh = createInitialStore();
    saveStore(fresh);
    return fresh;
}

function saveStore(store) {
    try {
        fs.writeFileSync(STORE_PATH, JSON.stringify(store), 'utf8');
    } catch {
        // Ignore if read-only outside /tmp
    }
}

module.exports = {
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
};
