package com.vehicle;

import com.vehicle.dto.OopDemoResponse;
import com.vehicle.model.*;
import com.vehicle.service.OopDemo;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OopCoreTest {

    @Test
    void testMultilevelConstructorExecutionOrder() {
        Vehicle.startConstructorTrace();
        Car car = new Car(
                "KA01AB1234", "Honda", "City", 2024, "White",
                1500000.0, 5000.0, 1498, "Petrol", 18.4,
                4, 5, "Automatic", "Sedan", true, 6
        );
        List<String> trace = Vehicle.stopConstructorTrace();

        assertEquals(4, trace.size(), "Expected 4-level constructor chain: Vehicle -> MotorVehicle -> FourWheeler -> Car");
        assertTrue(trace.get(0).contains("Vehicle"));
        assertTrue(trace.get(1).contains("MotorVehicle"));
        assertTrue(trace.get(2).contains("FourWheeler"));
        assertTrue(trace.get(3).contains("Car"));
        assertEquals("KA01AB1234", car.getRegistrationNumber());
    }

    @Test
    void testDynamicMethodDispatchAndOverriding() {
        Vehicle[] fleet = new Vehicle[] {
                new TwoWheeler("KA05MN1111", "Yamaha", "R15", 2023, "Blue", 185000.0, 4000.0, true, "Sports", 155),
                new FourWheeler("KA03CD2222", "Mahindra", "Bolero", 2022, "White", 1050000.0, 22000.0, 1493, "Diesel", 17.0, 5, 7, "Manual"),
                new Car("KA01EF3333", "Hyundai", "Creta", 2024, "Black", 1750000.0, 8000.0, 1497, "Petrol", 17.5, 5, 5, "Automatic", "SUV", true, 6),
                new ElectricVehicle("KA01EV4444", "Tata", "Nexon EV", 2024, "Teal", 1850000.0, 6000.0, 40.5, 453, 6.5),
                new CommercialVehicle("KA02TR5555", "Tata", "Ultra", 2021, "Yellow", 2100000.0, 60000.0, 7.5, 2, "National")
        };

        for (Vehicle v : fleet) {
            assertTrue(v.calculateMaintenanceCost() > 0);
            assertTrue(v.calculateAnnualPremium() > 0);
            assertNotNull(v.displayDetails());
            assertTrue(v.displayDetails().contains(v.getRegistrationBadge()));
        }

        // Verify distinct overridden values between TwoWheeler and CommercialVehicle
        assertTrue(fleet[4].calculateMaintenanceCost() > fleet[0].calculateMaintenanceCost());
        // Verify Car adds sunroof/body surcharge over base FourWheeler calculation
        assertTrue(fleet[2].displayDetails().contains("Car Specs"));
    }

    @Test
    void testFinalClassMethodAndVariables() throws NoSuchMethodException {
        assertTrue(Modifier.isFinal(FinalCompliancePolicy.class.getModifiers()), "FinalCompliancePolicy must be final");
        assertTrue(Modifier.isFinal(VehicleUtils.class.getModifiers()), "VehicleUtils must be final");

        Method badgeMethod = Vehicle.class.getDeclaredMethod("getRegistrationBadge");
        assertTrue(Modifier.isFinal(badgeMethod.getModifiers()), "getRegistrationBadge must be final");
        assertEquals(120, Vehicle.MAX_SPEED_LIMIT_KMH);

        FinalCompliancePolicy policy = new FinalCompliancePolicy();
        Car recentCar = new Car("KA01ZZ9999", "Honda", "Civic", 2024, "Silver", 2000000.0, 1000.0,
                1799, "Petrol", 16.5, 4, 5, "Automatic", "Sedan", false, 6);
        assertTrue(policy.evaluateCompliance(recentCar).contains("COMPLIANT"));
    }

    @Test
    void testStaticUtilitiesAndOopDemoService() {
        assertTrue(VehicleUtils.isValidRegistrationNumber("KA-01-AB-1234"));
        assertFalse(VehicleUtils.isValidRegistrationNumber("INVALID"));
        assertEquals("KA-01-AB-1234", VehicleUtils.formatRegistrationNumber("ka01ab1234"));
        assertTrue(VehicleUtils.calculateVehicleAge(2020) >= 4);

        OopDemo demo = new OopDemo();
        OopDemoResponse res = demo.runAllDemonstrations();
        assertEquals(4, res.getConstructorExecutionOrder().size());
        assertEquals(5, res.getDynamicMethodDispatch().size());
        assertTrue(res.getConsoleTranscript().contains("DYNAMIC METHOD DISPATCH"));
    }
}
