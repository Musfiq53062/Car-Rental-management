package rental;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.List;

@SuppressWarnings("serial")
final class MyBookings extends JPanel {
    MyBookings(Nav nav,RentalService rental) {
        setLayout(new BorderLayout());setBackground(Ui.BG);
        JPanel page=Ui.page("Reservations","My reservations","Confirmed and cancelled reservations for this demo account.");
        List<Reservation> rows=rental.list(nav.username());
        DefaultTableModel model=new DefaultTableModel(new String[]{"Vehicle","Pickup","Return","Days","Total (BDT)","Status"},0){
            @Override public boolean isCellEditable(int row,int column){return false;}
        };
        for(Reservation r:rows)model.addRow(new Object[]{Car.find(r.carId()).name(),r.start(),r.end(),r.days(),r.total().toPlainString(),r.status()});
        JTable table=new JTable(model);table.setRowHeight(31);table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);table.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,13));
        table.setFillsViewportHeight(true);table.getTableHeader().setFont(new Font(Font.SANS_SERIF,Font.BOLD,13));
        page.add(new JScrollPane(table),BorderLayout.CENTER);
        JButton cancel=Ui.button("Cancel selected",true),back=Ui.button("Back to vehicles",false),out=Ui.button("Sign out",false);
        JLabel status=Ui.status();
        JPanel bottom=new JPanel(new BorderLayout(0,10));bottom.setOpaque(false);bottom.add(status,BorderLayout.NORTH);
        if(rows.isEmpty())Ui.status(status,"No reservations yet. Choose a vehicle to create one.",false);
        cancel.addActionListener(e->{int view=table.getSelectedRow();if(view<0){Ui.status(status,"Select a reservation.",true);return;}
            Reservation r=rows.get(table.convertRowIndexToModel(view));
            if(JOptionPane.showConfirmDialog(this,"Cancel this demo reservation?","Confirm cancellation",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
            try{rental.cancel(nav.username(),r.id());nav.bookings();}
            catch(IllegalArgumentException ex){Ui.status(status,ex.getMessage(),true);}
            catch(IOException ex){Ui.status(status,"Cancellation could not be saved.",true);}
        });back.addActionListener(e->nav.cars());out.addActionListener(e->nav.signOut());
        bottom.add(Ui.actions(cancel,back,out),BorderLayout.SOUTH);page.add(bottom,BorderLayout.SOUTH);add(page);
    }
}
