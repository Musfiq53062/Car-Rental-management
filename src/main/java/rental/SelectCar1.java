package rental;

import javax.swing.*;
import java.awt.*;

@SuppressWarnings("serial")
final class SelectCar1 extends JPanel {
    SelectCar1(Nav nav) {
        setLayout(new BorderLayout());setBackground(Ui.BG);
        JPanel page=Ui.page("Catalog","Select a vehicle","Choose one of six vehicles. Rates are illustrative, not live market prices.");
        JPanel grid=new JPanel(new GridLayout(2,3,13,13));grid.setOpaque(false);
        int index=0;
        for(Car car:Car.CATALOGUE){
            JPanel card=Ui.card();card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210,221,232)),new javax.swing.border.EmptyBorder(12,16,12,16)));JComponent art=Ui.vehicleArt(index++);art.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(art);
            card.add(Box.createVerticalStrut(5));card.add(Ui.label(car.name(),17,Font.BOLD,Ui.NAVY));
            card.add(Ui.label(car.type()+" · "+car.seats()+" seats",13,Font.PLAIN,Ui.MUTED));
            card.add(Box.createVerticalStrut(6));card.add(Ui.label(Ui.money(car.dailyRate())+" / day",15,Font.BOLD,Ui.TEAL));
            card.add(Box.createVerticalGlue());JButton detail=Ui.button("View details",true);detail.addActionListener(e->nav.car(car));
            card.add(Box.createVerticalStrut(6));card.add(detail);grid.add(card);
        }
        JScrollPane scroll=new JScrollPane(grid);scroll.setBorder(null);scroll.getViewport().setOpaque(false);scroll.setOpaque(false);
        page.add(scroll,BorderLayout.CENTER);
        JButton my=Ui.button("My reservations",false),logout=Ui.button("Sign out",false);
        my.addActionListener(e->nav.bookings());logout.addActionListener(e->nav.signOut());
        page.add(Ui.actions(my,logout),BorderLayout.SOUTH);add(page);
    }
}
