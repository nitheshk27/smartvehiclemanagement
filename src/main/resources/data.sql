-- Smart Vehicle Management System - Sample Seed Data
-- Default passwords:
--   Admins: admin1 / Admin@123, admin2 / Admin@123
--   Owners: arjun, priya, rahul, sneha, vikram / Owner@123

INSERT IGNORE INTO users (id, full_name, email, username, password_hash, role, phone, active, created_at) VALUES
(1, 'Dr. Suresh Kulkarni', 'admin1@autosphere.in', 'admin1', '$2a$10$wK.HLxcTBBs70heKi1aGee.EafzOmZlmicyxbJQcl1SJih/k6tNnS', 'ADMIN', '+91-9845011001', TRUE, NOW()),
(2, 'Ananya Deshmukh', 'admin2@autosphere.in', 'admin2', '$2a$10$wK.HLxcTBBs70heKi1aGee.EafzOmZlmicyxbJQcl1SJih/k6tNnS', 'ADMIN', '+91-9845011002', TRUE, NOW()),
(3, 'Arjun Sharma', 'arjun.sharma@gmail.com', 'arjun', '$2a$10$zzKtsMd5vluV.gfVxPrMI.PVCJkDY3VOojARwF8G78ECkD8tOCZXK', 'OWNER', '+91-9880123401', TRUE, NOW()),
(4, 'Priya Nair', 'priya.nair@gmail.com', 'priya', '$2a$10$zzKtsMd5vluV.gfVxPrMI.PVCJkDY3VOojARwF8G78ECkD8tOCZXK', 'OWNER', '+91-9880123402', TRUE, NOW()),
(5, 'Rahul Verma', 'rahul.verma@gmail.com', 'rahul', '$2a$10$zzKtsMd5vluV.gfVxPrMI.PVCJkDY3VOojARwF8G78ECkD8tOCZXK', 'OWNER', '+91-9880123403', TRUE, NOW()),
(6, 'Sneha Patil', 'sneha.patil@gmail.com', 'sneha', '$2a$10$zzKtsMd5vluV.gfVxPrMI.PVCJkDY3VOojARwF8G78ECkD8tOCZXK', 'OWNER', '+91-9880123404', TRUE, NOW()),
(7, 'Vikram Gowda', 'vikram.gowda@gmail.com', 'vikram', '$2a$10$zzKtsMd5vluV.gfVxPrMI.PVCJkDY3VOojARwF8G78ECkD8tOCZXK', 'OWNER', '+91-9880123405', TRUE, NOW());

INSERT IGNORE INTO vehicle_categories (id, name, description, base_maintenance_rate, active) VALUES
(1, 'Two-Wheeler', 'Motorcycles, cruisers, and commuter scooters', 900.0, TRUE),
(2, 'Passenger Car', 'Sedans, hatchbacks, and premium passenger cars', 2500.0, TRUE),
(3, 'Electric Vehicle', 'Zero-emission battery electric cars and SUVs', 1800.0, TRUE),
(4, 'Commercial Fleet', 'Heavy trucks, delivery vans, and logistics carriers', 4800.0, TRUE),
(5, 'Utility Four-Wheeler', 'Multi-utility vehicles, pickups, and off-road 4x4s', 3200.0, TRUE);

INSERT IGNORE INTO owners (id, user_id, full_name, email, phone, address, license_number, city, created_at) VALUES
(1, 3, 'Arjun Sharma', 'arjun.sharma@gmail.com', '+91-9880123401', '42, 12th Main, Indiranagar', 'KA01-2019004512', 'Bengaluru', NOW()),
(2, 4, 'Priya Nair', 'priya.nair@gmail.com', '+91-9880123402', '18, Koramangala 4th Block', 'KA03-2020007821', 'Bengaluru', NOW()),
(3, 5, 'Rahul Verma', 'rahul.verma@gmail.com', '+91-9880123403', '77, Gokulam 3rd Stage', 'KA09-2018003344', 'Mysuru', NOW()),
(4, 6, 'Sneha Patil', 'sneha.patil@gmail.com', '+91-9880123404', '105, Vidyanagar Cross', 'KA25-2021009911', 'Hubballi', NOW()),
(5, 7, 'Vikram Gowda', 'vikram.gowda@gmail.com', '+91-9880123405', '9, Malleswaram 8th Cross', 'KA02-2017005566', 'Bengaluru', NOW());

-- 22 Vehicles across all 5 OOP subclasses
INSERT IGNORE INTO vehicles (
    id, vehicle_type, registration_number, brand, model, manufacture_year, color, purchase_price, odometer_km, status, owner_id, category_id, created_at,
    engine_capacity_cc, fuel_type, mileage_kmpl,
    has_gear, bike_type, two_wheeler_cc,
    number_of_doors, seating_capacity, transmission_type,
    body_type, has_sunroof, airbag_count,
    battery_capacity_kwh, range_per_charge_km, charging_time_hours,
    payload_capacity_tons, axle_count, permit_type
) VALUES
-- TwoWheelers (5)
(1, 'TWO_WHEELER', 'KA01AB1001', 'Royal Enfield', 'Classic 350', 2023, 'Stealth Black', 215000.0, 8400.0, 'ACTIVE', 1, 1, NOW(), NULL, NULL, NULL, TRUE, 'Cruiser', 349, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
(2, 'TWO_WHEELER', 'KA03BC2045', 'Honda', 'Activa 6G', 2022, 'Pearl White', 89000.0, 14200.0, 'ACTIVE', 2, 1, NOW(), NULL, NULL, NULL, FALSE, 'Scooter', 110, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
(3, 'TWO_WHEELER', 'KA09CD3312', 'Yamaha', 'MT-15 V2', 2024, 'Racing Blue', 172000.0, 4100.0, 'ACTIVE', 3, 1, NOW(), NULL, NULL, NULL, TRUE, 'Sports', 155, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
(4, 'TWO_WHEELER', 'KA25DE4408', 'TVS', 'Apache RTR 200', 2021, 'Matte Red', 148000.0, 22600.0, 'UNDER_MAINTENANCE', 4, 1, NOW(), NULL, NULL, NULL, TRUE, 'Sports', 198, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
(5, 'TWO_WHEELER', 'KA02EF5519', 'Suzuki', 'Access 125', 2020, 'Metallic Grey', 84000.0, 27500.0, 'INACTIVE', 5, 1, NOW(), NULL, NULL, NULL, FALSE, 'Scooter', 124, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),

-- FourWheelers (4)
(6, 'FOUR_WHEELER', 'KA01FG6011', 'Mahindra', 'Bolero Neo', 2022, 'Diamond White', 1090000.0, 34200.0, 'ACTIVE', 1, 5, NOW(), 1493, 'Diesel', 17.2, NULL, NULL, NULL, 5, 7, 'Manual', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
(7, 'FOUR_WHEELER', 'KA03GH7122', 'Toyota', 'Innova Crysta', 2021, 'Silver Metallic', 2250000.0, 48900.0, 'ACTIVE', 2, 5, NOW(), 2393, 'Diesel', 14.5, NULL, NULL, NULL, 5, 7, 'Automatic', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
(8, 'FOUR_WHEELER', 'KA09HJ8233', 'Force', 'Gurkha 4x4', 2023, 'Jungle Green', 1650000.0, 15400.0, 'UNDER_MAINTENANCE', 3, 5, NOW(), 2596, 'Diesel', 12.8, NULL, NULL, NULL, 3, 4, 'Manual', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
(9, 'FOUR_WHEELER', 'KA25JK9344', 'Maruti Suzuki', 'Ertiga ZXI', 2024, 'Magma Grey', 1180000.0, 9200.0, 'ACTIVE', 4, 5, NOW(), 1462, 'Petrol', 20.5, NULL, NULL, NULL, 5, 7, 'Automatic', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),

-- Cars (Multilevel: Vehicle -> MotorVehicle -> FourWheeler -> Car) (5)
(10, 'CAR', 'KA01KL1122', 'Honda', 'City ZX', 2024, 'Radiant Red', 1580000.0, 11200.0, 'ACTIVE', 1, 2, NOW(), 1498, 'Petrol', 18.4, NULL, NULL, NULL, 4, 5, 'Automatic', 'Sedan', TRUE, 6, NULL, NULL, NULL, NULL, NULL, NULL),
(11, 'CAR', 'KA03LM2233', 'Hyundai', 'Creta SX(O)', 2023, 'Abyss Black', 1820000.0, 19800.0, 'ACTIVE', 2, 2, NOW(), 1497, 'Petrol', 17.4, NULL, NULL, NULL, 5, 5, 'Automatic', 'SUV', TRUE, 6, NULL, NULL, NULL, NULL, NULL, NULL),
(12, 'CAR', 'KA09MN3344', 'Maruti Suzuki', 'Baleno Alpha', 2022, 'Nexa Blue', 940000.0, 26100.0, 'ACTIVE', 3, 2, NOW(), 1197, 'Petrol', 22.3, NULL, NULL, NULL, 5, 5, 'Manual', 'Hatchback', FALSE, 6, NULL, NULL, NULL, NULL, NULL, NULL),
(13, 'CAR', 'KA25NP4455', 'Skoda', 'Slavia Monte Carlo', 2024, 'Tornado Red', 1760000.0, 7400.0, 'ACTIVE', 4, 2, NOW(), 1498, 'Petrol', 19.2, NULL, NULL, NULL, 4, 5, 'Automatic', 'Sedan', TRUE, 6, NULL, NULL, NULL, NULL, NULL, NULL),
(14, 'CAR', 'KA02PQ5566', 'Volkswagen', 'Virtus GT', 2023, 'Carbon Steel', 1890000.0, 16500.0, 'INACTIVE', 5, 2, NOW(), 1498, 'Petrol', 18.8, NULL, NULL, NULL, 4, 5, 'Automatic', 'Sedan', TRUE, 6, NULL, NULL, NULL, NULL, NULL, NULL),

-- ElectricVehicles (4)
(15, 'ELECTRIC_VEHICLE', 'KA01EV1010', 'Tata', 'Nexon EV Max', 2024, 'Intensi Teal', 1899000.0, 9800.0, 'ACTIVE', 1, 3, NOW(), NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 40.5, 453, 6.5, NULL, NULL, NULL),
(16, 'ELECTRIC_VEHICLE', 'KA03EV2020', 'MG', 'ZS EV Exclusive', 2023, 'Glaze Red', 2450000.0, 18400.0, 'ACTIVE', 2, 3, NOW(), NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 50.3, 461, 8.5, NULL, NULL, NULL),
(17, 'ELECTRIC_VEHICLE', 'KA09EV3030', 'Mahindra', 'XUV400 EL Pro', 2024, 'Arctic Blue', 1749000.0, 6200.0, 'ACTIVE', 3, 3, NOW(), NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 39.4, 456, 6.5, NULL, NULL, NULL),
(18, 'ELECTRIC_VEHICLE', 'KA02EV4040', 'BYD', 'Atto 3', 2025, 'Surf Blue', 3399000.0, 3100.0, 'ACTIVE', 5, 3, NOW(), NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 60.5, 521, 9.5, NULL, NULL, NULL),

-- CommercialVehicles (4)
(19, 'COMMERCIAL_VEHICLE', 'KA01TR9001', 'Tata', 'Ultra T.7', 2022, 'Commercial White', 1780000.0, 74500.0, 'ACTIVE', 1, 4, NOW(), NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4.5, 2, 'State Permit'),
(20, 'COMMERCIAL_VEHICLE', 'KA03TR9002', 'Ashok Leyland', 'Ecomet 1215', 2021, 'Highway Yellow', 2450000.0, 96200.0, 'UNDER_MAINTENANCE', 2, 4, NOW(), NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 8.5, 2, 'National Permit'),
(21, 'COMMERCIAL_VEHICLE', 'KA25TR9003', 'BharatBenz', '1617R', 2023, 'Fleet Blue', 2890000.0, 51300.0, 'ACTIVE', 4, 4, NOW(), NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 10.5, 3, 'National Permit'),
(22, 'COMMERCIAL_VEHICLE', 'KA02TR9004', 'Mahindra', 'Furio 14', 2020, 'Silver', 2140000.0, 118000.0, 'ACTIVE', 5, 4, NOW(), NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 7.8, 2, 'Interstate Permit');

-- Maintenance Records
INSERT IGNORE INTO maintenance_records (id, vehicle_id, service_type, description, service_date, next_service_date, cost, service_center, status, odometer_at_service, created_at) VALUES
(1, 1, 'Periodic Service', 'Engine oil change, chain lubrication and brake pad inspection', DATE_SUB(CURDATE(), INTERVAL 45 DAY), DATE_ADD(CURDATE(), INTERVAL 135 DAY), 2850.0, 'RE Authorised Hub Indiranagar', 'COMPLETED', 8000.0, NOW()),
(2, 4, 'Engine Overhaul', 'Clutch plate replacement and coolant flush', DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 180 DAY), 6400.0, 'TVS Race Service Hubballi', 'IN_PROGRESS', 22600.0, NOW()),
(3, 6, '50k Major Service', 'Diesel fuel filter, suspension bushes and alignment', DATE_SUB(CURDATE(), INTERVAL 70 DAY), DATE_ADD(CURDATE(), INTERVAL 15 DAY), 8900.0, 'Mahindra First Choice Bengaluru', 'COMPLETED', 33000.0, NOW()),
(4, 8, '4x4 Differential Check', 'Front axle seal replacement and transfer case oil change', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 90 DAY), 11200.0, 'Force Motors Mysuru', 'IN_PROGRESS', 15400.0, NOW()),
(5, 10, 'Annual Scheduled Service', 'Synthetic oil, cabin HEPA filter and sunroof rail lubrication', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 150 DAY), 7200.0, 'Magnum Honda Whitefield', 'COMPLETED', 10500.0, NOW()),
(6, 11, 'Brake & Tyre Rotation', '4-wheel alignment, balancing and brake fluid top-up', DATE_ADD(CURDATE(), INTERVAL 7 DAY), DATE_ADD(CURDATE(), INTERVAL 187 DAY), 4500.0, 'Advaith Hyundai Koramangala', 'SCHEDULED', 19800.0, NOW()),
(7, 15, 'EV Battery Thermal Scan', 'HV battery cooling loop check and software BMS update', DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_ADD(CURDATE(), INTERVAL 160 DAY), 3100.0, 'Tata EV Studio Bengaluru', 'COMPLETED', 9400.0, NOW()),
(8, 16, '15k EV Inspection', 'Regenerative braking calibration and AC filter replacement', DATE_ADD(CURDATE(), INTERVAL 12 DAY), DATE_ADD(CURDATE(), INTERVAL 192 DAY), 3600.0, 'MG EV Service Electronic City', 'SCHEDULED', 18400.0, NOW()),
(9, 19, 'Commercial Fitness Check', 'Leaf spring inspection, air brake calibration and emission test', DATE_SUB(CURDATE(), INTERVAL 90 DAY), DATE_ADD(CURDATE(), INTERVAL 20 DAY), 9400.0, 'Tata Commercial Hub Peenya', 'COMPLETED', 71000.0, NOW()),
(10, 20, 'Heavy Axle & Gearbox Repair', 'Dual axle bearing replacement and transmission fluid overhaul', DATE_SUB(CURDATE(), INTERVAL 1 DAY), DATE_ADD(CURDATE(), INTERVAL 120 DAY), 18500.0, 'Ashok Leyland Fleet Care', 'IN_PROGRESS', 96200.0, NOW()),
(11, 12, 'Periodic 25k Service', 'Spark plugs, air filter and throttle body cleaning', DATE_SUB(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 170 DAY), 5400.0, 'Nexa Service Mysuru', 'OVERDUE', 26100.0, NOW()),
(12, 21, 'National Permit Preventive Check', 'Turbocharger inspection and hydraulic lift servicing', DATE_ADD(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 100 DAY), 14200.0, 'BharatBenz Highway Hub', 'SCHEDULED', 51300.0, NOW());

-- Insurance Records (mix of ACTIVE, EXPIRING_SOON within 30 days, and EXPIRED)
INSERT IGNORE INTO insurance_records (id, vehicle_id, policy_number, provider_name, policy_type, premium_amount, coverage_amount, start_date, expiry_date, status, created_at) VALUES
(1, 1, 'POL-RE-2026-1001', 'ICICI Lombard', 'COMPREHENSIVE', 5200.0, 210000.0, DATE_SUB(CURDATE(), INTERVAL 345 DAY), DATE_ADD(CURDATE(), INTERVAL 20 DAY), 'EXPIRING_SOON', NOW()),
(2, 2, 'POL-HN-2026-1002', 'HDFC ERGO', 'THIRD_PARTY', 2400.0, 500000.0, DATE_SUB(CURDATE(), INTERVAL 120 DAY), DATE_ADD(CURDATE(), INTERVAL 245 DAY), 'ACTIVE', NOW()),
(3, 4, 'POL-TV-2025-1004', 'Bajaj Allianz', 'COMPREHENSIVE', 3800.0, 140000.0, DATE_SUB(CURDATE(), INTERVAL 375 DAY), DATE_SUB(CURDATE(), INTERVAL 10 DAY), 'EXPIRED', NOW()),
(4, 6, 'POL-MH-2026-1006', 'New India Assurance', 'COMPREHENSIVE', 24500.0, 950000.0, DATE_SUB(CURDATE(), INTERVAL 350 DAY), DATE_ADD(CURDATE(), INTERVAL 15 DAY), 'EXPIRING_SOON', NOW()),
(5, 7, 'POL-TY-2026-1007', 'Tata AIG', 'ZERO_DEPRECIATION', 48000.0, 2100000.0, DATE_SUB(CURDATE(), INTERVAL 100 DAY), DATE_ADD(CURDATE(), INTERVAL 265 DAY), 'ACTIVE', NOW()),
(6, 10, 'POL-HC-2026-1010', 'HDFC ERGO', 'ZERO_DEPRECIATION', 34200.0, 1550000.0, DATE_SUB(CURDATE(), INTERVAL 60 DAY), DATE_ADD(CURDATE(), INTERVAL 305 DAY), 'ACTIVE', NOW()),
(7, 11, 'POL-HY-2026-1011', 'ICICI Lombard', 'COMPREHENSIVE', 38500.0, 1750000.0, DATE_SUB(CURDATE(), INTERVAL 340 DAY), DATE_ADD(CURDATE(), INTERVAL 25 DAY), 'EXPIRING_SOON', NOW()),
(8, 12, 'POL-MS-2026-1012', 'Reliance General', 'COMPREHENSIVE', 19800.0, 880000.0, DATE_SUB(CURDATE(), INTERVAL 358 DAY), DATE_ADD(CURDATE(), INTERVAL 7 DAY), 'EXPIRING_SOON', NOW()),
(9, 15, 'POL-EV-2026-1015', 'Tata AIG', 'ZERO_DEPRECIATION', 36900.0, 1850000.0, DATE_SUB(CURDATE(), INTERVAL 90 DAY), DATE_ADD(CURDATE(), INTERVAL 275 DAY), 'ACTIVE', NOW()),
(10, 16, 'POL-MG-2026-1016', 'ACKO General', 'COMPREHENSIVE', 44200.0, 2350000.0, DATE_SUB(CURDATE(), INTERVAL 338 DAY), DATE_ADD(CURDATE(), INTERVAL 27 DAY), 'EXPIRING_SOON', NOW()),
(11, 19, 'POL-TR-2026-1019', 'Oriental Insurance', 'COMPREHENSIVE', 52000.0, 1700000.0, DATE_SUB(CURDATE(), INTERVAL 180 DAY), DATE_ADD(CURDATE(), INTERVAL 185 DAY), 'ACTIVE', NOW()),
(12, 20, 'POL-AL-2025-1020', 'United India Insurance', 'COMPREHENSIVE', 68000.0, 2300000.0, DATE_SUB(CURDATE(), INTERVAL 370 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'EXPIRED', NOW());

-- Initial Notifications
INSERT IGNORE INTO notifications (id, user_id, vehicle_id, title, message, type, is_read, created_at) VALUES
(1, 3, 1, 'Insurance Expiring Soon: KA-01-AB-1001', 'Policy POL-RE-2026-1001 (ICICI Lombard) expires in 20 days. Please renew on time.', 'INSURANCE_EXPIRY', FALSE, NOW()),
(2, 6, 4, 'Insurance EXPIRED: KA-25-DE-4408', 'Policy POL-TV-2025-1004 (Bajaj Allianz) expired 10 days ago. Renew immediately.', 'INSURANCE_EXPIRY', FALSE, NOW()),
(3, 5, 12, 'Maintenance Overdue: KA-09-MN-3344', 'Periodic 25k Service at Nexa Service Mysuru is marked OVERDUE.', 'MAINTENANCE_DUE', FALSE, NOW()),
(4, 4, 20, 'Insurance EXPIRED: KA-03-TR-9002', 'Commercial policy POL-AL-2025-1020 expired 5 days ago.', 'INSURANCE_EXPIRY', FALSE, NOW());
