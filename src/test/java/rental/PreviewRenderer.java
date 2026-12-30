package rental;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.time.Clock;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Reproducible screenshots from real Swing panels using synthetic UI state only. */
public final class PreviewRenderer {
    private PreviewRenderer(){}
    public static void main(String[] args) throws Exception {
        if(args.length!=1)throw new IllegalArgumentException("Provide an output directory.");
        Path output=Path.of(args[0]);Files.createDirectories(output);
        try(RentalStore store=new RentalStore(Files.createTempDirectory("rental-preview-"))){
            AuthService auth=new AuthService(store); RentalService service=new RentalService(store,Clock.systemDefaultZone());
            Nav nav=new Nav(){public void signIn(){}public void signUp(){}public void signedIn(String u){}public void cars(){}public void car(Car c){}public void bookings(){}public void signOut(){}public String username(){return "preview-demo";}};
            SwingUtilities.invokeAndWait(()->{
                try {
                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                    render(new SignIn(nav,auth),output.resolve("sign-in.png"));
                    render(new SelectCar1(nav),output.resolve("vehicle-catalogue.png"));
                    render(new Car6(nav,service),output.resolve("vehicle-details.png"));
                } catch(Exception e){throw new IllegalStateException(e);}
            });
        }
    }
    private static void render(JPanel panel,Path file) throws java.io.IOException {
        panel.setSize(1040,710);RentalTests.layout(panel);
        BufferedImage image=new BufferedImage(1040,710,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics(); panel.printAll(g);g.dispose();ImageIO.write(image,"png",file.toFile());
    }
}
