package com.vehicle;

import com.vehicle.model.*;
import com.vehicle.repository.OwnerRepository;
import com.vehicle.repository.UserRepository;
import com.vehicle.repository.VehicleCategoryRepository;
import com.vehicle.repository.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase(replace = org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE)
class RepositoryIntegrationTest {

    @Autowired private UserRepository userRepository;
    @Autowired private OwnerRepository ownerRepository;
    @Autowired private VehicleCategoryRepository categoryRepository;
    @Autowired private VehicleRepository vehicleRepository;

    @Test
    void persistsAndRetrievesPolymorphicVehicleSubclasses() {
        User u = userRepository.save(new User("Test Owner", "owner@repo.test", "repotest", "hash", Role.OWNER, "9900001111"));
        Owner owner = ownerRepository.save(new Owner(u, "Test Owner", "owner@repo.test", "9900001111", "Bengaluru", "KA01-999", "Bengaluru"));
        VehicleCategory cat = categoryRepository.save(new VehicleCategory("General", "All vehicles", 1500.0));

        Car car = new Car("KA01AA1111", "Honda", "City", 2024, "White", 1500000.0, 4000.0,
                1498, "Petrol", 18.0, 4, 5, "Automatic", "Sedan", true, 6);
        car.setOwner(owner);
        car.setCategory(cat);

        ElectricVehicle ev = new ElectricVehicle("KA01EV2222", "Tata", "Nexon EV", 2024, "Teal", 1850000.0, 2000.0,
                40.5, 453, 6.5);
        ev.setOwner(owner);
        ev.setCategory(cat);

        vehicleRepository.saveAll(List.of(car, ev));

        List<Vehicle> fetched = vehicleRepository.findByOwnerId(owner.getId());
        assertEquals(2, fetched.size());
        assertTrue(fetched.stream().anyMatch(v -> v instanceof Car));
        assertTrue(fetched.stream().anyMatch(v -> v instanceof ElectricVehicle));
    }
}
