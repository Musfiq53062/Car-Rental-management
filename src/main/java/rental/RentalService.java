package rental;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

final class RentalService {
    private final RentalStore store;
    private final Clock clock;
    RentalService(RentalStore store, Clock clock) { this.store = store; this.clock = clock; }

    BigDecimal quote(String carId, LocalDate start, LocalDate end) {
        Car car = Car.find(carId);
        if (start == null || end == null || start.isBefore(LocalDate.now(clock)) || !end.isAfter(start))
            throw new IllegalArgumentException("Choose today or a later pickup date and a later return date.");
        long days = ChronoUnit.DAYS.between(start, end);
        if (days > 30) throw new IllegalArgumentException("Choose a rental of at most 30 days.");
        return car.dailyRate().multiply(BigDecimal.valueOf(days));
    }

    Reservation reserve(String username, String carId, LocalDate start, LocalDate end, boolean simulationConfirmed) throws IOException {
        if (!simulationConfirmed) throw new IllegalArgumentException("Confirm the simulated booking first.");
        BigDecimal total = quote(carId, start, end);
        Reservation result = new Reservation(UUID.randomUUID(), username, carId, start, end, total,
                Reservation.Status.CONFIRMED);
        store.addReservation(result);
        return result;
    }

    List<Reservation> list(String user) {
        if (!store.exists(user)) throw new IllegalArgumentException("Sign in first.");
        return store.reservations().stream().filter(r -> r.username().equals(user))
                .sorted(Comparator.comparing(Reservation::start).thenComparing(Reservation::id)).toList();
    }

    void cancel(String username, UUID id) throws IOException { store.cancel(username, id); }
    LocalDate today() { return LocalDate.now(clock); }
}
