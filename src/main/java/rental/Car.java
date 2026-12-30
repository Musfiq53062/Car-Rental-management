package rental;

import java.math.BigDecimal;
import java.util.List;

/** Immutable synthetic catalogue. No personal data or third-party vehicle assets. */
public record Car(String id, String name, String type, int seats, BigDecimal dailyRate) {
    public static final List<Car> CATALOGUE = List.of(
        new Car("C01", "City Compact", "Hatchback", 4, new BigDecimal("2200.00")),
        new Car("C02", "Comfort Sedan", "Sedan", 5, new BigDecimal("3000.00")),
        new Car("C03", "Urban Crossover", "Crossover", 5, new BigDecimal("3500.00")),
        new Car("C04", "Family Van", "MPV", 7, new BigDecimal("4200.00")),
        new Car("C05", "Touring SUV", "SUV", 5, new BigDecimal("4800.00")),
        new Car("C06", "Premium SUV", "SUV", 7, new BigDecimal("5500.00"))
    );
    public static Car find(String id) {
        return CATALOGUE.stream().filter(c -> c.id.equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown vehicle."));
    }
}
