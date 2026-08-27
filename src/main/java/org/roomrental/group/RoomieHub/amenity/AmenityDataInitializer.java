package org.roomrental.group.RoomieHub.amenity;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class AmenityDataInitializer implements CommandLineRunner {

    private final AmenityRepository amenityRepository;

    @Override
    @Transactional
    public void run(String... args) {

        log.info("Checking default RoomieHub amenities...");

        createIfMissing(
                "Hair dryer",
                "Hair dryer available in the bathroom.",
                "hair-dryer",
                "Bathroom"
        );

        createIfMissing(
                "Shampoo",
                "Shampoo provided for guests.",
                "shampoo",
                "Bathroom"
        );

        createIfMissing(
                "Hot water",
                "Hot water is available.",
                "hot-water",
                "Bathroom"
        );

        createIfMissing(
                "Shower gel",
                "Shower gel provided for guests.",
                "shower-gel",
                "Bathroom"
        );

        createIfMissing(
                "TV",
                "Television available in the property.",
                "tv",
                "Entertainment"
        );

        createIfMissing(
                "Entertainment",
                "Entertainment facilities are available.",
                "entertainment",
                "Entertainment"
        );

        createIfMissing(
                "Air conditioning",
                "Air conditioning is available.",
                "air-conditioning",
                "Heating and cooling"
        );

        createIfMissing(
                "Heating",
                "Heating is available.",
                "heating",
                "Heating and cooling"
        );

        createIfMissing(
                "Lock on bedroom door",
                "Bedroom has a lock for additional privacy.",
                "lock",
                "Privacy and safety"
        );

        createIfMissing(
                "Fire extinguisher",
                "Fire extinguisher available on the property.",
                "fire-extinguisher",
                "Privacy and safety"
        );

        createIfMissing(
                "Smoke alarm",
                "Smoke alarm is installed on the property.",
                "smoke-alarm",
                "Privacy and safety"
        );

        createIfMissing(
                "Carbon monoxide alarm",
                "Carbon monoxide alarm is installed on the property.",
                "carbon-monoxide-alarm",
                "Privacy and safety"
        );

        createIfMissing(
                "Exterior security cameras on property",
                "Security cameras are installed on the exterior of the property.",
                "security-camera",
                "Privacy and safety"
        );

        createIfMissing(
                "Wifi",
                "Wireless internet access is available.",
                "wifi",
                "Internet and office"
        );

        createIfMissing(
                "Dedicated workspace",
                "A dedicated workspace is available for guests.",
                "workspace",
                "Internet and office"
        );

        createIfMissing(
                "Kitchen",
                "Guests have access to a kitchen.",
                "kitchen",
                "Kitchen and laundry"
        );

        createIfMissing(
                "Washer",
                "Washing machine is available.",
                "washer",
                "Kitchen and laundry"
        );

        createIfMissing(
                "Dryer",
                "Clothes dryer is available.",
                "dryer",
                "Kitchen and laundry"
        );

        createIfMissing(
                "Essentials",
                "Towels, bed sheets, soap and toilet paper are provided.",
                "essentials",
                "Kitchen and laundry"
        );

        createIfMissing(
                "Outdoor dining area",
                "An outdoor dining area is available.",
                "outdoor-dining",
                "Outdoor"
        );

        createIfMissing(
                "Exercise equipment",
                "Exercise equipment is available for guests.",
                "exercise",
                "Fitness"
        );

        log.info(
                "Default RoomieHub amenities check completed. Total amenities: {}",
                amenityRepository.count()
        );
    }

    private void createIfMissing(
            String name,
            String description,
            String iconClass,
            String category
    ) {

        if (amenityRepository.existsByName(name)) {
            log.debug(
                    "Amenity already exists: {}",
                    name
            );
            return;
        }

        Amenity amenity = new Amenity();

        amenity.setName(name);
        amenity.setDescription(description);
        amenity.setIconClass(iconClass);
        amenity.setCategory(category);
        amenity.setIsActive(true);

        Amenity saved =
                amenityRepository.save(amenity);

        log.info(
                "Created default amenity: {} (id={})",
                saved.getName(),
                saved.getAmenityId()
        );
    }
}