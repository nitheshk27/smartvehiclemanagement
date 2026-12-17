# Smart Vehicle Management System — Project Documentation
**Course:** VTU 25BCS302 — Object Oriented Programming with Java (Module 3)  
**Tech Stack:** Java 21, Spring Boot 3.3.5, Spring Security (JWT + BCrypt), Spring Data JPA, Hibernate, MySQL 8, OpenPDF, Apache Commons CSV, Bootstrap 5, Chart.js

---

## 1. Abstract
The **Smart Vehicle Management System (AutoSphere)** is an enterprise-grade, database-backed web application designed to manage vehicles, owners, categories, maintenance histories, insurance policies, automated expiry alerts, and analytical reports. Built explicitly to demonstrate **Module 3 Object-Oriented Programming concepts in Java 21**, the system pairs an authentic polymorphic domain hierarchy (`Vehicle`, `MotorVehicle`, `TwoWheeler`, `FourWheeler`, `Car`, `ElectricVehicle`, `CommercialVehicle`) with Spring Data JPA single-table inheritance, stateless JWT role-based security (`ADMIN` and `OWNER`), and a responsive SaaS dashboard.

---

## 2. Introduction
Fleet operators, transport departments, and individual multi-vehicle owners face recurring challenges in tracking periodic maintenance, preventing insurance lapses, and calculating vehicle-specific service and premium costs. Traditional spreadsheet-based workflows lack centralized validation, automated alerts, and role-based access isolation. This project solves these gaps with a unified Java 21 + MySQL 8 web platform.

---

## 3. Problem Statement
Manual and disconnected vehicle tracking results in:
- Missed insurance renewals leading to regulatory penalties and lapsed coverage.
- Unscheduled or overdue maintenance causing higher repair bills and downtime.
- Inability to apply distinct cost/premium formulas dynamically across two-wheelers, passenger cars, EVs, and heavy commercial trucks.
- Lack of role-based isolation where owners can view/manage only their own vehicles while administrators oversee the entire fleet.

---

## 4. Objectives
1. Design and implement a normalized MySQL 8 database (`smart_vehicle_management`) with 7 interrelated tables.
2. Apply all VTU 25BCS302 Module 3 OOP concepts—abstract classes, multilevel inheritance, `super`, constructor execution order, method overriding, dynamic method dispatch, `final` class/method/variable, interfaces, and static utilities—directly in working production code.
3. Build secure RESTful APIs using Spring Boot 3, Spring Security (JWT + BCrypt), Bean Validation, and global `@RestControllerAdvice` error handling.
4. Automate 30-day insurance expiry detection using a Spring `@Scheduled` job that persists user notifications.
5. Deliver PDF (OpenPDF) and CSV report downloads via an interface-driven `ReportGenerator` strategy.
6. Provide a responsive, commercial-grade SaaS UI (Bootstrap 5 + Chart.js) including a live **OOP Concepts Demo** runner.

---

## 5. Existing vs Proposed System

| Aspect | Existing Manual / Legacy Systems | Proposed Smart Vehicle Management System |
|--------|----------------------------------|------------------------------------------|
| **Data Storage** | Spreadsheets / paper logbooks | Normalized MySQL 8 relational schema with FKs & unique constraints |
| **Security** | Shared passwords or no access control | Stateless JWT + BCrypt hashing + Role-based Admin/Owner isolation |
| **Cost Estimation** | Static manual formulas | Dynamic method dispatch across 5 polymorphic `Vehicle` subclasses |
| **Insurance Alerts** | Manual calendar reminders | Automated `@Scheduled` 30-day expiry scanner & live notification bell |
| **Reporting** | Manual copy-paste | Instant authenticated PDF & CSV downloads via `ReportGenerator` |
| **OOP Transparency** | Theoretical console scripts only | Integrated `OopDemo` runnable class + `/api/oop-demo` + live UI page |

---

## 6. Software & Hardware Requirements

### Software Requirements
- **OS:** Windows 10/11, Linux, or macOS
- **JDK:** Java 21 (LTS)
- **Framework:** Spring Boot 3.3.5 (Web, JPA, Security, Validation)
- **Build Tool:** Apache Maven 3.9+
- **Database:** MySQL 8.0+ (or MariaDB 10.4+)
- **Frontend:** HTML5, CSS3, Vanilla JS, Bootstrap 5.3, Chart.js 4.4, Font Awesome 6.5
- **Testing:** JUnit 5, Mockito, Spring Boot Test, H2 (test profile), Postman

### Hardware Requirements
- **Processor:** Dual-core 2.0 GHz or higher (Intel Core i3 / AMD Ryzen 3+)
- **RAM:** Minimum 4 GB (8 GB recommended)
- **Storage:** 1 GB free disk space

---

## 7. System Architecture

```mermaid
flowchart LR
    UI["Browser UI (Bootstrap 5 + Chart.js)"] -->|REST + JWT Bearer| SEC["Spring Security Filter Chain (JwtAuthenticationFilter)"]
    SEC --> CTRL["REST Controllers (com.vehicle.controller)"]
    CTRL -->|DTOs + Bean Validation| SVC["Service Layer (com.vehicle.service)"]
    SVC -->|Polymorphic OOP Domain| MODEL["OOP Domain Model (com.vehicle.model)"]
    SVC --> REPO["Spring Data JPA Repositories (com.vehicle.repository)"]
    REPO -->|Hibernate ORM| DB[("MySQL 8: smart_vehicle_management")]
    SCHED["@Scheduled Expiry Job"] --> SVC
```

---

## 8. UML Class Diagram (Module 3 OOP Hierarchy)

```mermaid
classDiagram
    class Maintainable {
        <<interface>>
        +calculateMaintenanceCost() double
        +getMaintenanceScheduleSummary() String
    }
    class Insurable {
        <<interface>>
        +calculateAnnualPremium() double
        +isEligibleForZeroDepreciation() boolean
    }
    class Vehicle {
        <<abstract>>
        +MAX_SPEED_LIMIT_KMH: int = 120
        #baseServiceCharge: double
        #registrySystemCode: String
        +calculateMaintenanceCost()* double
        +displayDetails()* String
        +getVehicleCategoryLabel()* String
        +getRegistrationBadge() String
    }
    class MotorVehicle {
        <<abstract>>
        -engineCapacityCc: Integer
        -fuelType: String
        -mileageKmpl: Double
        +getMaintenanceScheduleSummary() String
    }
    class TwoWheeler {
        -hasGear: Boolean
        -bikeType: String
        -twoWheelerCc: Integer
        +calculateMaintenanceCost() double
        +displayDetails() String
    }
    class FourWheeler {
        -numberOfDoors: Integer
        -seatingCapacity: Integer
        -transmissionType: String
        +calculateMaintenanceCost() double
        +displayDetails() String
    }
    class Car {
        -bodyType: String
        -hasSunroof: Boolean
        -airbagCount: Integer
        +calculateMaintenanceCost() double
        +displayDetails() String
    }
    class ElectricVehicle {
        -batteryCapacityKwh: Double
        -rangePerChargeKm: Integer
        -chargingTimeHours: Double
        +calculateMaintenanceCost() double
        +displayDetails() String
    }
    class CommercialVehicle {
        -payloadCapacityTons: Double
        -axleCount: Integer
        -permitType: String
        +calculateMaintenanceCost() double
        +displayDetails() String
    }
    class FinalCompliancePolicy {
        <<final>>
        +MAX_COMMERCIAL_AGE_YEARS: int = 15
        +MAX_PASSENGER_AGE_YEARS: int = 20
        +evaluateCompliance(Vehicle) String
    }

    Maintainable <|.. Vehicle
    Insurable <|.. Vehicle
    Vehicle <|-- TwoWheeler
    Vehicle <|-- ElectricVehicle
    Vehicle <|-- CommercialVehicle
    Vehicle <|-- MotorVehicle
    MotorVehicle <|-- FourWheeler
    FourWheeler <|-- Car
    FinalCompliancePolicy ..> Vehicle : evaluates
```

---

## 9. Use Case Diagram

```mermaid
flowchart TB
    ADMIN(["Admin"])
    OWNER(["Vehicle Owner"])

    subgraph SVMS["Smart Vehicle Management System"]
        UC1["Login / JWT Auth"]
        UC2["Register Owner Account"]
        UC3["Manage All Vehicles (CRUD)"]
        UC4["Manage Own Vehicles (CRUD)"]
        UC5["Manage Owners & Categories"]
        UC6["Log & Schedule Maintenance"]
        UC7["Manage Insurance & Expiry Scan"]
        UC8["Download PDF / CSV Reports"]
        UC9["Run Live OOP Module 3 Demo"]
    end

    ADMIN --> UC1
    ADMIN --> UC3
    ADMIN --> UC5
    ADMIN --> UC6
    ADMIN --> UC7
    ADMIN --> UC8
    ADMIN --> UC9

    OWNER --> UC1
    OWNER --> UC2
    OWNER --> UC4
    OWNER --> UC6
    OWNER --> UC7
    OWNER --> UC8
    OWNER --> UC9
```

---

## 10. Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    USERS ||--o| OWNERS : "linked_to"
    OWNERS ||--o{ VEHICLES : "owns"
    VEHICLE_CATEGORIES ||--o{ VEHICLES : "classifies"
    VEHICLES ||--o{ MAINTENANCE_RECORDS : "has"
    VEHICLES ||--o{ INSURANCE_RECORDS : "covered_by"
    USERS ||--o{ NOTIFICATIONS : "receives"
    VEHICLES ||--o{ NOTIFICATIONS : "triggers"

    USERS {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password_hash
        varchar role
    }
    OWNERS {
        bigint id PK
        bigint user_id FK
        varchar full_name
        varchar email UK
        varchar license_number UK
    }
    VEHICLE_CATEGORIES {
        bigint id PK
        varchar name UK
        double base_maintenance_rate
    }
    VEHICLES {
        bigint id PK
        varchar vehicle_type
        varchar registration_number UK
        varchar brand
        varchar model
        bigint owner_id FK
        bigint category_id FK
    }
    MAINTENANCE_RECORDS {
        bigint id PK
        bigint vehicle_id FK
        varchar service_type
        date service_date
        double cost
        varchar status
    }
    INSURANCE_RECORDS {
        bigint id PK
        bigint vehicle_id FK
        varchar policy_number UK
        date expiry_date
        varchar status
    }
    NOTIFICATIONS {
        bigint id PK
        bigint user_id FK
        bigint vehicle_id FK
        varchar title
        boolean is_read
    }
```

---

## 11. Explanation of Module 3 OOP Concepts with Code References

1. **Abstract Class & Abstract Methods** (`com.vehicle.model.Vehicle`):
   - `Vehicle` is declared `public abstract class Vehicle` and defines abstract methods `calculateMaintenanceCost()`, `displayDetails()`, and `getVehicleCategoryLabel()`, forcing every concrete vehicle type to supply specialized behavior.
2. **Inheritance & JPA Polymorphism** (`TwoWheeler`, `ElectricVehicle`, `CommercialVehicle`, `FourWheeler`, `Car`):
   - Mapped to a single `vehicles` table via `@Inheritance(strategy = InheritanceType.SINGLE_TABLE)` and `@DiscriminatorColumn(name = "vehicle_type")`.
3. **Multilevel Inheritance** (`Vehicle -> MotorVehicle -> FourWheeler -> Car`):
   - `Car` extends `FourWheeler`, which extends abstract `MotorVehicle`, which extends abstract `Vehicle`—a 4-level hierarchy.
4. **Constructor Execution Order & `super()`** (`Vehicle.java`, `MotorVehicle.java`, `FourWheeler.java`, `Car.java`, `OopDemo.java`):
   - Instantiating `new Car(...)` triggers `super(...)` up the chain so constructors execute strictly top-down: `1. Vehicle -> 2. MotorVehicle -> 3. FourWheeler -> 4. Car`.
5. **`super.variable` and `super.method()`**:
   - `MotorVehicle` updates `super.baseServiceCharge = 2200.0;` and calls `super.getMaintenanceScheduleSummary()`.
   - `Car` calls `super.calculateMaintenanceCost()` and `super.displayDetails()`.
6. **Method Overriding & Dynamic Method Dispatch** (`OopDemo.java`, `VehicleServiceImpl.java`):
   - Iterating `for (Vehicle v : fleet)` invokes `v.calculateMaintenanceCost()`, `v.calculateAnnualPremium()`, and `v.displayDetails()`, resolved at runtime by the JVM based on the actual subclass instance.
7. **`final` Variable, `final` Method, `final` Class** (`Vehicle.java`, `FinalCompliancePolicy.java`):
   - `Vehicle.MAX_SPEED_LIMIT_KMH` (`static final`), `Vehicle.registrySystemCode` (`final`), `Vehicle.getRegistrationBadge()` (`final` method cannot be overridden), and `public final class FinalCompliancePolicy` (`final` class cannot be extended).
8. **Interfaces** (`Maintainable`, `Insurable`, `VehicleService`, `ReportGenerator`):
   - `Vehicle` implements both `Maintainable` and `Insurable` (multiple interface implementation).
   - `VehicleServiceImpl` implements `VehicleService`.
   - `PdfReportGenerator` and `CsvReportGenerator` implement `ReportGenerator` (polymorphic selection in `ReportController`).
9. **Static Utility Methods** (`com.vehicle.model.VehicleUtils`):
   - Provides stateless static methods `isValidRegistrationNumber()`, `formatRegistrationNumber()`, `calculateVehicleAge()`, `calculateDepreciationPercent()`, and `formatCurrency()`.

---

## 12. Module Descriptions
- **Authentication & Security (`com.vehicle.config`, `AuthService`)**: Stateless JWT authentication, BCrypt password encoding, and Owner/Admin role guards.
- **Fleet & Owner Management (`VehicleServiceImpl`, `OwnerService`, `CategoryService`)**: Full CRUD with search, type/status/category filtering, and cross-owner access prevention.
- **Maintenance & Insurance (`MaintenanceService`, `InsuranceService`, `NotificationService`)**: Tracks service lifecycles, upcoming services, policy expiry countdowns, and automated 30-day scheduled notifications.
- **Reporting (`PdfReportGenerator`, `CsvReportGenerator`, `ReportController`)**: Generates downloadable PDF (OpenPDF) and CSV exports scoped to Admin (entire fleet) or Owner (own fleet).

---

## 13. Testing Documentation
- **`OopCoreTest`**: Verifies 4-level constructor execution order, dynamic dispatch across 5 subclasses, `final` modifiers via Java reflection, and `VehicleUtils`.
- **`VehicleServiceTest`**: Mockito unit tests verifying valid creation, invalid registration rejection, duplicate registration conflict (`409`), and cross-owner `UnauthorizedAccessException` (`403`).
- **`RepositoryIntegrationTest`**: `@DataJpaTest` verifying polymorphic persistence & retrieval of `Car` and `ElectricVehicle` entities.
- **`ApiSecurityIntegrationTest`**: Full `MockMvc` integration tests for `/api/oop-demo`, JWT registration/login, protected route `401` enforcement, vehicle creation, Bean Validation `400` JSON responses, and PDF/CSV report downloads.
- **Postman Collection**: `postman/Smart_Vehicle_Management.postman_collection.json`.

---

## 14. Screenshots Checklist (Viva Presentation)
1. Login & Registration screen with demo credential chips
2. Admin Dashboard with 6 KPI stat cards and 3 Chart.js charts
3. Vehicle Management table with search, filters, and pagination
4. Add/Edit Vehicle form showing dynamic subclass fields
5. Vehicle Details modal showing polymorphic `displayDetails()` and compliance check
6. Maintenance & Insurance pages with 30-day expiry alerts
7. Reports download page (PDF & CSV)
8. Live **OOP Concepts Demo** page showing constructor order & dynamic dispatch

---

## 15. Conclusion & Future Enhancements
The Smart Vehicle Management System successfully unifies core Java Module 3 OOP principles with a production-ready Spring Boot 3 and MySQL 8 architecture.  
**Future Enhancements:** GPS/OBD-II live telematics integration, email/SMS notification dispatch via SMTP/Twilio, automated OCR RC/insurance document parsing, and multi-tenant fleet billing.

---

## 16. 15 Likely VTU Viva Questions & Answers

1. **Q: Why is `Vehicle` an abstract class instead of a regular class or interface?**  
   **A:** A generic "Vehicle" should never be instantiated directly without a concrete subtype, yet all vehicles share common state (`registrationNumber`, `brand`, `owner`) and partial implementations (`getRegistrationBadge()`). An abstract class holds shared fields/constructors while enforcing abstract methods (`calculateMaintenanceCost()`, `displayDetails()`).
2. **Q: How is multilevel inheritance demonstrated in your project?**  
   **A:** Via the 4-level chain `Vehicle` → `MotorVehicle` → `FourWheeler` → `Car`, where each level adds specialized attributes and behaviors and chains constructors via `super(...)`.
3. **Q: What is the constructor execution order when `new Car(...)` is called?**  
   **A:** Top-down from base to most derived: `Vehicle()` → `MotorVehicle()` → `FourWheeler()` → `Car()`, because every subclass constructor implicitly or explicitly invokes `super(...)` as its first statement.
4. **Q: How does Dynamic Method Dispatch work in `OopDemo` and `VehicleServiceImpl`?**  
   **A:** A superclass `Vehicle` reference holds objects of `TwoWheeler`, `FourWheeler`, `Car`, `ElectricVehicle`, and `CommercialVehicle`. Calling `v.calculateMaintenanceCost()` resolves at runtime (not compile time) to the overridden method of the actual object type on the heap.
5. **Q: Explain all three uses of the `super` keyword in your code.**  
   **A:** (1) `super(...)` invokes the parent constructor (`Car` → `FourWheeler`); (2) `super.baseServiceCharge` accesses the protected variable defined in `Vehicle`/`MotorVehicle`; (3) `super.displayDetails()` and `super.calculateMaintenanceCost()` invoke parent method logic before extending it in `Car`.
6. **Q: What happens if someone tries to extend `FinalCompliancePolicy` or override `getRegistrationBadge()`?**  
   **A:** Both result in compile-time errors because `FinalCompliancePolicy` is declared `final` (cannot be subclassed) and `Vehicle.getRegistrationBadge()` is a `final` method (cannot be overridden).
7. **Q: Why use interfaces (`Maintainable`, `Insurable`, `ReportGenerator`) alongside inheritance?**  
   **A:** Java does not support multiple class inheritance, so interfaces allow `Vehicle` to adopt multiple behavioral contracts (`Maintainable` and `Insurable`) and enable strategy polymorphism (`ReportGenerator` implemented by `PdfReportGenerator` and `CsvReportGenerator`).
8. **Q: How does Hibernate map your Java inheritance hierarchy to MySQL?**  
   **A:** Using `@Inheritance(strategy = InheritanceType.SINGLE_TABLE)` with `@DiscriminatorColumn(name = "vehicle_type")`. All subclasses share the `vehicles` table, and Hibernate instantiates the exact Java subclass (`Car`, `ElectricVehicle`, etc.) when reading rows back.
9. **Q: Why are methods in `VehicleUtils` declared `static`?**  
   **A:** Operations like `isValidRegistrationNumber()` and `calculateVehicleAge()` are stateless utility functions that belong to the class rather than an object instance and can be called without instantiating `VehicleUtils`.
10. **Q: How does Spring Security enforce Owner data isolation?**  
    **A:** Every authenticated request extracts the JWT principal, resolves the `User` entity, and for `Role.OWNER`, service methods filter queries by the linked `Owner` ID and throw `UnauthorizedAccessException` (`403 Forbidden`) if an owner requests another user's vehicle, maintenance, or insurance ID.
11. **Q: How are passwords stored securely in MySQL?**  
    **A:** Using `BCryptPasswordEncoder`, which applies adaptive salted hashing (`$2a$10$...`), never storing plaintext passwords.
12. **Q: How are validation and runtime exceptions handled globally?**  
    **A:** Bean Validation annotations (`@NotBlank`, `@Positive`, `@Email`) on DTOs trigger `MethodArgumentNotValidException`, which along with custom exceptions (`ResourceNotFoundException`, `DuplicateResourceException`, `UnauthorizedAccessException`) are caught by `@RestControllerAdvice` (`GlobalExceptionHandler`) to return consistent `ApiErrorResponse` JSON payloads.
13. **Q: How do automated insurance expiry notifications work?**  
    **A:** `InsuranceService.checkAndGenerateExpiryNotifications()` is annotated with `@Scheduled` and periodically scans `insurance_records` whose `expiry_date <= today + 30 days`, updates policy statuses (`EXPIRING_SOON` / `EXPIRED`), and inserts non-duplicate `Notification` rows.
14. **Q: How does the frontend download authenticated PDF and CSV reports?**  
    **A:** `API.downloadReport()` sends an authenticated `fetch` request with the `Authorization: Bearer <token>` header to `/api/reports/{type}?format=pdf|csv`, converts the response to a `Blob`, and triggers a browser file download.
15. **Q: What is the difference between `compile-time` and `runtime` polymorphism in this project?**  
    **A:** Method overloading (e.g., multiple constructors in `Vehicle`) is resolved at compile time, whereas method overriding (`calculateMaintenanceCost()` across `Vehicle` subclasses) is resolved at runtime via dynamic method dispatch.
