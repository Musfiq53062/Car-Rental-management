package rental;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import javax.swing.*;
import java.awt.*;

@SuppressWarnings("try")
public final class RentalTests {
    private static int passes;
    private static final Clock CLOCK=Clock.fixed(Instant.parse("2026-12-30T12:00:00Z"),ZoneOffset.UTC);
    private static final LocalDate DAY=LocalDate.now(CLOCK);
    private static final char[] DEMO_TEST_PASSWORD="demo-test-only!42".toCharArray();
    @FunctionalInterface interface Checked {void run() throws Exception;}
    private static void test(String name,Checked action) throws Exception {action.run();passes++;System.out.println("PASS "+name);}
    private static void check(boolean good){if(!good)throw new AssertionError("Assertion failed.");}
    private static void reject(Class<? extends Throwable> type,Checked action) throws Exception {
        try{action.run();}catch(Throwable t){if(type.isInstance(t))return;throw t;}throw new AssertionError("Expected "+type.getSimpleName());
    }
    private static char[] password(){return DEMO_TEST_PASSWORD.clone();}
    public static void main(String[] args) throws Exception {
        Path dir=Files.createTempDirectory("rental-tests-");UUID[] first=new UUID[1];
        try(RentalStore store=new RentalStore(dir)){
            AuthService auth=new AuthService(store);RentalService service=new RentalService(store,CLOCK);
            test("six catalogue vehicles",()->check(Car.CATALOGUE.size()==6));
            test("unknown vehicle rejected",()->reject(IllegalArgumentException.class,()->Car.find("X")));
            test("invalid username rejected",()->reject(IllegalArgumentException.class,()->auth.register("a!",password())));
            test("short password rejected",()->reject(IllegalArgumentException.class,()->auth.register("alpha","short".toCharArray())));
            test("valid registration",()->auth.register("Alpha",password()));
            test("duplicate normalized username rejected",()->reject(IllegalArgumentException.class,()->auth.register("alpha",password())));
            test("second user registration",()->auth.register("beta",password()));
            test("correct password",()->check("alpha".equals(auth.authenticate("ALPHA",password()))));
            test("wrong password rejected",()->check(auth.authenticate("alpha","not-the-demo-password".toCharArray())==null));
            test("password absent from stored data",()->check(!Files.readString(dir.resolve("rental.properties")).contains(new String(DEMO_TEST_PASSWORD))));
            test("per-user unique salt",()->check(!Objects.equals(store.credential("alpha"),store.credential("beta"))));
            test("stored hash validation",()->check(PasswordHasher.validRecord(store.credential("alpha"))));
            test("malformed hash rejected",()->check(!PasswordHasher.validRecord("broken")));
            test("accurate quote",()->check(service.quote("C01",DAY,DAY.plusDays(3)).compareTo(new BigDecimal("6600.00"))==0));
            test("past date rejected",()->reject(IllegalArgumentException.class,()->service.quote("C01",DAY.minusDays(1),DAY)));
            test("same date rejected",()->reject(IllegalArgumentException.class,()->service.quote("C01",DAY,DAY)));
            test("30-day limit",()->reject(IllegalArgumentException.class,()->service.quote("C01",DAY,DAY.plusDays(31))));
            test("explicit confirmation required",()->reject(IllegalArgumentException.class,()->service.reserve("alpha","C01",DAY,DAY.plusDays(2),false)));
            test("unknown user rejected",()->reject(IllegalArgumentException.class,()->service.reserve("ghost","C01",DAY,DAY.plusDays(2),true)));
            test("confirmed reservation",()->{Reservation r=service.reserve("alpha","C01",DAY,DAY.plusDays(2),true);first[0]=r.id();check(r.status()==Reservation.Status.CONFIRMED&&r.days()==2);});
            test("overlap rejected across users",()->reject(IllegalArgumentException.class,()->service.reserve("beta","C01",DAY.plusDays(1),DAY.plusDays(3),true)));
            test("adjacent date range allowed",()->service.reserve("beta","C01",DAY.plusDays(2),DAY.plusDays(3),true));
            test("different vehicle same dates allowed",()->service.reserve("beta","C02",DAY,DAY.plusDays(2),true));
            test("account-isolated history",()->check(service.list("alpha").size()==1&&service.list("beta").size()==2));
            test("cross-account cancellation denied",()->reject(IllegalArgumentException.class,()->service.cancel("beta",first[0])));
            test("owner cancellation",()->{service.cancel("alpha",first[0]);check(service.list("alpha").get(0).status()==Reservation.Status.CANCELLED);});
            test("repeat cancellation rejected",()->reject(IllegalArgumentException.class,()->service.cancel("alpha",first[0])));
            test("cancelled dates are available",()->service.reserve("beta","C01",DAY,DAY.plusDays(2),true));
            test("concurrent store lock",()->reject(IOException.class,()->{try(RentalStore ignored=new RentalStore(dir)) {}}));
            test("UI panel construction and rendering on EDT",()->SwingUtilities.invokeAndWait(()->{
                Nav nav=new Nav(){public void signIn(){}public void signUp(){}public void signedIn(String u){}public void cars(){}public void car(Car c){}public void bookings(){}public void signOut(){}public String username(){return "beta";}};
                for(JPanel panel:java.util.List.of(new SignIn(nav,auth),new SignUp(nav,auth),new SelectCar1(nav),new Car6(nav,service),new MyBookings(nav,service))){
                    panel.setSize(1040,710);layout(panel);
                    var image=new java.awt.image.BufferedImage(1040,710,java.awt.image.BufferedImage.TYPE_INT_RGB);Graphics g=image.getGraphics();panel.printAll(g);g.dispose();check(panel.getComponentCount()>0);
                }
            }));
        }
        try(RentalStore reopened=new RentalStore(dir)){
            AuthService auth=new AuthService(reopened);RentalService service=new RentalService(reopened,CLOCK);
            test("account survives restart",()->check("alpha".equals(auth.authenticate("alpha",password()))));
            test("status and bookings survive restart",()->check(service.list("alpha").get(0).status()==Reservation.Status.CANCELLED&&service.list("beta").size()==3));
        }
        test("corrupt store fails closed",()->{Path invalid=Files.createTempDirectory("invalid-rental-");Path target=invalid.resolve("rental.properties");Files.writeString(target,"format=unknown");reject(IOException.class,()->{try(RentalStore ignored=new RentalStore(invalid)) {}});check(Files.readString(target).equals("format=unknown"));});
        System.out.println("All "+passes+" checks passed.");
    }
    static void layout(Container c){c.doLayout();for(Component child:c.getComponents())if(child instanceof Container inner)layout(inner);}
}
