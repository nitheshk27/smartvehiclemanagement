package com.vehicle;

import com.vehicle.dto.VehicleRequest;
import com.vehicle.dto.VehicleResponse;
import com.vehicle.exception.DuplicateResourceException;
import com.vehicle.exception.InvalidOperationException;
import com.vehicle.exception.UnauthorizedAccessException;
import com.vehicle.model.*;
import com.vehicle.repository.OwnerRepository;
import com.vehicle.repository.VehicleCategoryRepository;
import com.vehicle.repository.VehicleRepository;
import com.vehicle.service.VehicleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock private VehicleRepository vehicleRepository;
    @Mock private OwnerRepository ownerRepository;
    @Mock private VehicleCategoryRepository categoryRepository;

    @InjectMocks
    private VehicleServiceImpl vehicleService;

    private User adminUser;
    private User ownerUser;
    private User otherOwnerUser;
    private Owner ownerEntity;
    private VehicleCategory carCategory;

    @BeforeEach
    void setUp() {
        adminUser = new User("Admin", "admin@test.com", "admin", "hash", Role.ADMIN, "9999999999");
        adminUser.setId(1L);

        ownerUser = new User("Arjun", "arjun@test.com", "arjun", "hash", Role.OWNER, "8888888888");
        ownerUser.setId(2L);

        otherOwnerUser = new User("Priya", "priya@test.com", "priya", "hash", Role.OWNER, "7777777777");
        otherOwnerUser.setId(3L);

        ownerEntity = new Owner(ownerUser, "Arjun", "arjun@test.com", "8888888888", "Bengaluru", "KA01-2020", "Bengaluru");
        ownerEntity.setId(10L);

        carCategory = new VehicleCategory("Passenger Car", "Cars", 2500.0);
        carCategory.setId(2L);
    }

    @Test
    void createVehicle_succeedsForValidCar() {
        VehicleRequest req = new VehicleRequest();
        req.setVehicleType("CAR");
        req.setRegistrationNumber("KA01XY9988");
        req.setBrand("Honda");
        req.setModel("City");
        req.setManufactureYear(2024);
        req.setColor("White");
        req.setPurchasePrice(1500000.0);
        req.setCategoryId(2L);
        req.setOwnerId(10L);
        req.setHasSunroof(true);

        when(vehicleRepository.existsByRegistrationNumberIgnoreCase("KA01XY9988")).thenReturn(false);
        when(ownerRepository.findById(10L)).thenReturn(Optional.of(ownerEntity));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(carCategory));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> {
            Vehicle v = inv.getArgument(0);
            v.setId(100L);
            return v;
        });

        VehicleResponse res = vehicleService.createVehicle(adminUser, req);
        assertEquals(100L, res.getId());
        assertEquals("CAR", res.getVehicleType());
        assertTrue(res.getEstimatedMaintenanceCost() > 0);
        verify(vehicleRepository).save(any(Car.class));
    }

    @Test
    void createVehicle_throwsOnInvalidRegistration() {
        VehicleRequest req = new VehicleRequest();
        req.setVehicleType("TWO_WHEELER");
        req.setRegistrationNumber("BAD-REG");
        req.setBrand("Yamaha");
        req.setModel("MT15");
        req.setManufactureYear(2024);
        req.setColor("Blue");
        req.setPurchasePrice(170000.0);
        req.setCategoryId(1L);

        assertThrows(InvalidOperationException.class, () -> vehicleService.createVehicle(adminUser, req));
    }

    @Test
    void createVehicle_throwsOnDuplicateRegistration() {
        VehicleRequest req = new VehicleRequest();
        req.setVehicleType("TWO_WHEELER");
        req.setRegistrationNumber("KA01AB1001");
        req.setBrand("Royal Enfield");
        req.setModel("Classic 350");
        req.setManufactureYear(2023);
        req.setColor("Black");
        req.setPurchasePrice(215000.0);
        req.setCategoryId(1L);

        when(vehicleRepository.existsByRegistrationNumberIgnoreCase("KA01AB1001")).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> vehicleService.createVehicle(adminUser, req));
    }

    @Test
    void getVehicleById_preventsCrossOwnerAccess() {
        Car car = new Car("KA01AB1234", "Honda", "City", 2024, "White", 1400000.0, 5000.0,
                1498, "Petrol", 18.0, 4, 5, "Automatic", "Sedan", false, 6);
        car.setId(50L);
        car.setOwner(ownerEntity);
        car.setCategory(carCategory);

        when(vehicleRepository.findDetailedById(50L)).thenReturn(Optional.of(car));
        assertThrows(UnauthorizedAccessException.class, () -> vehicleService.getVehicleById(otherOwnerUser, 50L));
    }
}
