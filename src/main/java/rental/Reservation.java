package rental;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public record Reservation(UUID id, String username, String carId, LocalDate start,
                          LocalDate end, BigDecimal total, Status status) {
    public enum Status { CONFIRMED, CANCELLED }
    public long days() { return ChronoUnit.DAYS.between(start, end); }
    public boolean overlaps(LocalDate from, LocalDate to) {
        return status == Status.CONFIRMED && start.isBefore(to) && from.isBefore(end);
    }
    public Reservation cancel() {
        return new Reservation(id, username, carId, start, end, total, Status.CANCELLED);
    }
}
