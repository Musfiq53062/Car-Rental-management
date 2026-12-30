package rental;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;

@SuppressWarnings("serial")
public final class App extends JFrame implements Nav {
    private final RentalStore store;
    private final AuthService auth;
    private final RentalService rental;
    private String session;
    private App(RentalStore store) {
        super("Car Rental Management — Desktop Demo");
        this.store=store;auth=new AuthService(store);rental=new RentalService(store,Clock.systemDefaultZone());
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(960,660));setSize(1040,710);setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter(){@Override public void windowClosing(WindowEvent event){try{store.close();dispose();}catch(IOException ex){
            JOptionPane.showMessageDialog(App.this,"Unable to close the local data store.","Storage error",JOptionPane.ERROR_MESSAGE);}}});
        signIn();
    }
    private void display(JPanel p) {setContentPane(p);revalidate();repaint();}
    @Override public void signIn(){session=null;display(new SignIn(this,auth));}
    @Override public void signUp(){session=null;display(new SignUp(this,auth));}
    @Override public void signedIn(String username){session=username;cars();}
    @Override public void cars(){if(session==null){signIn();return;}display(new SelectCar1(this));}
    @Override public void car(Car car){if(session==null){signIn();return;}display(car.id().equals("C06")?new Car6(this,rental):new CarDetails(this,rental,car));}
    @Override public void bookings(){if(session==null){signIn();return;}display(new MyBookings(this,rental));}
    @Override public void signOut(){signIn();}
    @Override public String username(){return session;}
    public static void main(String[] args){
        if(args.length!=0 && (args.length!=2 || !args[0].equals("--data-dir"))){
            System.err.println("Usage: java -jar car-rental.jar [--data-dir <directory>]");return;
        }
        Path home=args.length==2?Path.of(args[1]):Path.of(System.getProperty("user.home"),".car-rental-management-demo");
        if(GraphicsEnvironment.isHeadless()){System.err.println("The desktop application requires a graphical environment.");return;}
        final RentalStore store;
        try{store=new RentalStore(home);}catch(IOException e){JOptionPane.showMessageDialog(null,"The local data store is unavailable or already open.","Unable to start",JOptionPane.ERROR_MESSAGE);return;}
        SwingUtilities.invokeLater(()->{try{
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());new App(store).setVisible(true);
        }catch(Exception e){try{store.close();}catch(IOException ignored){}JOptionPane.showMessageDialog(null,"Unable to start the desktop interface.","Startup error",JOptionPane.ERROR_MESSAGE);}});
    }
}
