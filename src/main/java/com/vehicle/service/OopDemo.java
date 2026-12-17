package com.vehicle.service;

import com.vehicle.dto.OopDemoResponse;
import com.vehicle.model.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * // OOP CONCEPT: Comprehensive Module 3 OOP Demonstration Runner
 * Runnable standalone via `main(String[] args)` AND exposed via `/api/oop-demo`.
 * Demonstrates:
 *  1. Constructor Execution Order in Multilevel Inheritance (Vehicle -> MotorVehicle -> FourWheeler -> Car)
 *  2. Dynamic Method Dispatch using superclass `Vehicle` reference over mixed subclass objects
 *  3. Interface Polymorphism (Maintainable, Insurable)
 *  4. `final` Class, `final` Method, and `final` Variable rules
 *  5. Static Utility Methods (`VehicleUtils`)
 */
@Service
public class OopDemo {

    public static void main(String[] args) {
        OopDemo demo = new OopDemo();
        OopDemoResponse response = demo.runAllDemonstrations();
        System.out.println(response.getConsoleTranscript());
    }

    public OopDemoResponse runAllDemonstrations() {
        StringBuilder console = new StringBuilder();
        console.append("=================================================================\n");
        console.append("  SMART VEHICLE MANAGEMENT SYSTEM - JAVA OOP (MODULE 3) DEMO\n");
        console.append("=================================================================\n\n");

        // 1. Constructor Execution Order in Multilevel Inheritance (Vehicle -> MotorVehicle -> FourWheeler -> Car)
        console.append("[1] CONSTRUCTOR EXECUTION ORDER (Multilevel Inheritance: Vehicle -> MotorVehicle -> FourWheeler -> Car)\n");
        Vehicle.startConstructorTrace();
        Car demoCar = new Car(
                "KA01AB2026", "Honda", "City ZX", 2024, "Pearl White",
                1550000.0, 12400.0, 1498, "Petrol", 18.4,
                4, 5, "Automatic", "Sedan", true, 6
        );
        List<String> constructorSteps = Vehicle.stopConstructorTrace();
        for (String step : constructorSteps) {
            console.append("    -> ").append(step).append("\n");
        }
        console.append("\n");

        // 2. Dynamic Method Dispatch (Runtime Polymorphism)
        // OOP CONCEPT: Dynamic Method Dispatch - Superclass `Vehicle` reference holding diverse subclass objects
        console.append("[2] DYNAMIC METHOD DISPATCH (Vehicle[] reference iterating over mixed subclasses)\n");
        Vehicle[] fleet = new Vehicle[] {
                new TwoWheeler("KA05MN4411", "Royal Enfield", "Classic 350", 2023, "Stealth Black", 215000.0, 8200.0, true, "Cruiser", 349),
                new FourWheeler("KA03CD7788", "Mahindra", "Bolero Neo", 2022, "Silver", 1080000.0, 31500.0, 1493, "Diesel", 17.2, 5, 7, "Manual"),
                demoCar,
                new ElectricVehicle("KA01EV9001", "Tata", "Nexon EV Max", 2025, "Teal Blue", 1899000.0, 6400.0, 40.5, 453, 6.5),
                new CommercialVehicle("KA02TR5500", "Ashok Leyland", "Ecomet 1215", 2021, "Commercial Yellow", 2450000.0, 92000.0, 8.5, 2, "National Permit")
        };

        List<Map<String, Object>> dispatchResults = new ArrayList<>();
        for (Vehicle v : fleet) {
            // JVM resolves the overridden methods at RUNTIME based on actual object type, not reference type `Vehicle`
            double maintCost = v.calculateMaintenanceCost();
            double premium = v.calculateAnnualPremium();
            String details = v.displayDetails();
            String schedule = v.getMaintenanceScheduleSummary();

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("referenceType", "Vehicle");
            item.put("runtimeClass", v.getClass().getSimpleName());
            item.put("categoryLabel", v.getVehicleCategoryLabel());
            item.put("registrationBadge", v.getRegistrationBadge());
            item.put("calculatedMaintenanceCost", maintCost);
            item.put("calculatedAnnualPremium", premium);
            item.put("displayDetails", details);
            item.put("maintenanceScheduleSummary", schedule);
            dispatchResults.add(item);

            console.append("    Runtime Class: ").append(v.getClass().getSimpleName())
                   .append(" | Maint Cost: ").append(VehicleUtils.formatCurrency(maintCost))
                   .append(" | Premium: ").append(VehicleUtils.formatCurrency(premium))
                   .append("\n      ").append(details).append("\n");
        }
        console.append("\n");

        // 3. Interface Polymorphism (Maintainable & Insurable)
        console.append("[3] INTERFACE POLYMORPHISM (Maintainable & Insurable contracts)\n");
        List<String> interfaceLogs = new ArrayList<>();
        for (Vehicle v : fleet) {
            Maintainable m = v; // Vehicle implements Maintainable
            Insurable ins = v;  // Vehicle implements Insurable
            String log = String.format("Maintainable[%s] -> cost=%s | Insurable -> premium=%s, zeroDep=%s",
                    v.getClass().getSimpleName(),
                    VehicleUtils.formatCurrency(m.calculateMaintenanceCost()),
                    VehicleUtils.formatCurrency(ins.calculateAnnualPremium()),
                    ins.isEligibleForZeroDepreciation());
            interfaceLogs.add(log);
            console.append("    ").append(log).append("\n");
        }
        console.append("\n");

        // 4. `final` Keyword Demonstration
        console.append("[4] FINAL KEYWORD (final class, final method, final variable)\n");
        FinalCompliancePolicy policy = new FinalCompliancePolicy();
        Map<String, Object> finalDemo = new LinkedHashMap<>();
        finalDemo.put("finalClass", "FinalCompliancePolicy (cannot be extended/subclassed)");
        finalDemo.put("finalMethod", "Vehicle.getRegistrationBadge() & FinalCompliancePolicy.evaluateCompliance(Vehicle)");
        finalDemo.put("finalConstants", Map.of(
                "Vehicle.MAX_SPEED_LIMIT_KMH", Vehicle.MAX_SPEED_LIMIT_KMH,
                "FinalCompliancePolicy.MAX_COMMERCIAL_AGE_YEARS", FinalCompliancePolicy.MAX_COMMERCIAL_AGE_YEARS,
                "FinalCompliancePolicy.MAX_PASSENGER_AGE_YEARS", FinalCompliancePolicy.MAX_PASSENGER_AGE_YEARS
        ));
        List<String> complianceEvaluations = new ArrayList<>();
        for (Vehicle v : fleet) {
            String eval = policy.evaluateCompliance(v);
            complianceEvaluations.add(eval);
            console.append("    ").append(eval).append("\n");
        }
        finalDemo.put("evaluations", complianceEvaluations);
        console.append("\n");

        // 5. Static Utility Methods (VehicleUtils)
        console.append("[5] STATIC UTILITY METHODS (VehicleUtils)\n");
        Map<String, Object> staticDemo = new LinkedHashMap<>();
        staticDemo.put("validSampleReg", VehicleUtils.isValidRegistrationNumber("KA01AB2026"));
        staticDemo.put("invalidSampleReg", VehicleUtils.isValidRegistrationNumber("INVALID-123"));
        staticDemo.put("formattedReg", VehicleUtils.formatRegistrationNumber("ka01ev9001"));
        staticDemo.put("vehicleAge2021", VehicleUtils.calculateVehicleAge(2021));
        staticDemo.put("depreciationPercent2021", VehicleUtils.calculateDepreciationPercent(2021));
        staticDemo.put("formattedCurrency", VehicleUtils.formatCurrency(1899000.0));

        console.append("    isValidRegistrationNumber('KA01AB2026') = ").append(staticDemo.get("validSampleReg")).append("\n");
        console.append("    isValidRegistrationNumber('INVALID-123') = ").append(staticDemo.get("invalidSampleReg")).append("\n");
        console.append("    formatRegistrationNumber('ka01ev9001') = ").append(staticDemo.get("formattedReg")).append("\n");
        console.append("    calculateVehicleAge(2021) = ").append(staticDemo.get("vehicleAge2021")).append(" years\n");
        console.append("    calculateDepreciationPercent(2021) = ").append(staticDemo.get("depreciationPercent2021")).append("%\n");
        console.append("    formatCurrency(1899000.0) = ").append(staticDemo.get("formattedCurrency")).append("\n");

        OopDemoResponse response = new OopDemoResponse();
        response.setConstructorExecutionOrder(constructorSteps);
        response.setDynamicMethodDispatch(dispatchResults);
        response.setInterfacePolymorphism(interfaceLogs);
        response.setFinalKeywordDemo(finalDemo);
        response.setStaticUtilityDemo(staticDemo);
        response.setConsoleTranscript(console.toString());
        return response;
    }
}
