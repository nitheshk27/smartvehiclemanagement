# Smart Vehicle Management System (AutoSphere)
**VTU 25BCS302 — Object Oriented Programming with Java (Module 3)**

A production-style, full-stack web platform built with **Java 21, Spring Boot 3, Spring Security (JWT + BCrypt), Spring Data JPA, Hibernate, MySQL 8, Bootstrap 5, Chart.js, and OpenPDF** for managing vehicles, owners, categories, maintenance logs, insurance policies, automated expiry notifications, and PDF/CSV analytics.

---

## Prerequisites
- **Java 21 (JDK 21)**
- **Apache Maven 3.9+**
- **MySQL 8** (or MariaDB 10.4+ via XAMPP on port `3306`)

---

## Database Setup
1. Start your local MySQL server on port `3306`.
2. By default, `application.properties` uses:
   - `DB_URL`: `jdbc:mysql://localhost:3306/smart_vehicle_management?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
   - `DB_USERNAME`: `root`
   - `DB_PASSWORD`: *(empty by default)*
3. If your MySQL `root` user has a password, set environment variables before running:
   ```powershell
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="your_mysql_password"
   ```
4. `schema.sql` and `data.sql` automatically initialize all 7 tables and seed **2 admins, 5 owners, 5 categories, 22 vehicles, 12 maintenance records, 12 insurance records, and notifications** on startup.

---

## Running the Application
```powershell
mvn spring-boot:run
```
Then open **http://localhost:8080** in your browser.

### Running the Standalone OOP Console Demo
```powershell
mvn compile
java -cp target/classes com.vehicle.service.OopDemo
```

### Running Tests
```powershell
mvn test
```

---

## Default Login Credentials

| Role | Username | Password | Scope |
|------|----------|----------|-------|
| **ADMIN** | `admin1` | `Admin@123` | Full access to all 22 vehicles, 5 owners, categories, maintenance, insurance, reports |
| **ADMIN** | `admin2` | `Admin@123` | Full admin access |
| **OWNER** | `arjun` | `Owner@123` | Arjun Sharma's own vehicles, maintenance, insurance & reports |
| **OWNER** | `priya` | `Owner@123` | Priya Nair's own vehicles & records |
| **OWNER** | `rahul` | `Owner@123` | Rahul Verma's own vehicles & records |
| **OWNER** | `sneha` | `Owner@123` | Sneha Patil's own vehicles & records |
| **OWNER** | `vikram` | `Owner@123` | Vikram Gowda's own vehicles & records |

---

## Key Features & Module 3 OOP Coverage
- **Abstract Class & Methods**: `Vehicle` (`calculateMaintenanceCost()`, `displayDetails()`, `getVehicleCategoryLabel()`)
- **Inheritance & JPA Polymorphism**: `TwoWheeler`, `ElectricVehicle`, `CommercialVehicle` extend `Vehicle` (`SINGLE_TABLE` with `vehicle_type` discriminator)
- **Multilevel Inheritance**: `Vehicle` → `MotorVehicle` → `FourWheeler` → `Car`
- **`super` Keyword**: `super()` constructor chaining, `super.baseServiceCharge`, `super.displayDetails()`, `super.calculateMaintenanceCost()`
- **Dynamic Method Dispatch**: `Vehicle[]` loop executing runtime-resolved overridden methods (live in UI via **OOP Concepts Demo** & `GET /api/oop-demo`)
- **`final` Keyword**: `final class FinalCompliancePolicy`, `final method Vehicle.getRegistrationBadge()`, `final` constants
- **Interfaces**: `Maintainable`, `Insurable`, `VehicleService`, `ReportGenerator` (`PdfReportGenerator`, `CsvReportGenerator`)
- **Static Utilities**: `VehicleUtils` (RTO registration validation, formatting, age & depreciation calculation, INR formatting)

---

## Pushing to GitHub
```bash
git init
git add .
git commit -m "Initial commit: Smart Vehicle Management System (VTU 25BCS302)"
git branch -M main
git remote add origin https://github.com/<your-username>/smart-vehicle-management.git
git push -u origin main
```

---

## Hosting on Vercel
Vercel hosts the frontend (`vercel.json` + `scripts/build-vercel.mjs`) while the Java 21 Spring Boot backend deploys via `Dockerfile` / `render.yaml` (or a local tunnel for viva demos). See [docs/VERCEL_DEPLOYMENT.md](docs/VERCEL_DEPLOYMENT.md) for full step-by-step instructions.
