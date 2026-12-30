package rental;

/** Dedicated sixth vehicle screen, sharing the verified booking workflow. */
@SuppressWarnings("serial")
final class Car6 extends CarDetails {
    Car6(Nav nav, RentalService service) { super(nav,service,Car.find("C06")); }
}
