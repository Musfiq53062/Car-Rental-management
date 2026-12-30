package rental;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;

@SuppressWarnings("serial")
class CarDetails extends JPanel {
    CarDetails(Nav nav, RentalService rental, Car car) {
        setLayout(new BorderLayout());setBackground(Ui.BG);
        JPanel page=Ui.page("Vehicle "+car.id(),car.name(),"Reserve a vehicle with a validated pickup and return date.");
        JPanel form=Ui.card();form.add(Ui.label(car.type()+" · "+car.seats()+" seats",16,Font.BOLD,Ui.NAVY));
        form.add(Ui.vehicleArt(Integer.parseInt(car.id().substring(1))));form.add(Box.createVerticalStrut(7));
        form.add(Ui.label(Ui.money(car.dailyRate())+" per day",18,Font.BOLD,Ui.TEAL));form.add(Box.createVerticalStrut(15));
        JTextField from=new JTextField(rental.today().toString()),to=new JTextField(rental.today().plusDays(1).toString());
        Ui.field(form,"Pickup date (YYYY-MM-DD)",from);Ui.field(form,"Return date (exclusive)",to);
        JLabel status=Ui.status();form.add(status);form.add(Box.createVerticalStrut(7));
        JCheckBox confirm=new JCheckBox("I understand this is a simulated booking with no payment.");confirm.setBackground(Ui.PAPER);
        confirm.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,12));form.add(confirm);form.add(Box.createVerticalStrut(10));
        JButton quote=Ui.button("Check price",false),book=Ui.button("Confirm reservation",true),back=Ui.button("Back",false);
        quote.addActionListener(e->{try{BigDecimal price=rental.quote(car.id(),LocalDate.parse(from.getText().strip()),LocalDate.parse(to.getText().strip()));Ui.status(status,"Estimated total: "+Ui.money(price),false);}
            catch(DateTimeParseException ex){Ui.status(status,"Enter dates in YYYY-MM-DD format.",true);}catch(IllegalArgumentException ex){Ui.status(status,ex.getMessage(),true);}});
        book.addActionListener(e->{try{
            Reservation r=rental.reserve(nav.username(),car.id(),LocalDate.parse(from.getText().strip()),LocalDate.parse(to.getText().strip()),confirm.isSelected());
            JOptionPane.showMessageDialog(this,"Demo reservation confirmed. No payment was processed.\nReference: "+r.id().toString().substring(0,8));
            nav.bookings();
        }catch(DateTimeParseException ex){Ui.status(status,"Enter dates in YYYY-MM-DD format.",true);}
        catch(IllegalArgumentException ex){Ui.status(status,ex.getMessage(),true);}catch(IOException ex){Ui.status(status,"Unable to save reservation. Try again.",true);}});
        back.addActionListener(e->nav.cars());form.add(Ui.actions(quote,book,back));page.add(Ui.centered(form,560),BorderLayout.CENTER);add(page);
    }
}
