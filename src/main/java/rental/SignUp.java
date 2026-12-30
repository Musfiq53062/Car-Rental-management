package rental;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

@SuppressWarnings("serial")
final class SignUp extends JPanel {
    SignUp(Nav nav, AuthService auth) {
        setLayout(new BorderLayout());setBackground(Ui.BG);
        JPanel page=Ui.page("Car Rental Management","Create a demo account","Choose a synthetic username. Do not use real personal information.");
        JPanel card=Ui.card();JTextField user=new JTextField();JPasswordField pw=new JPasswordField(), confirm=new JPasswordField();
        card.add(Ui.label("Register",23,Font.BOLD,Ui.NAVY));card.add(Box.createVerticalStrut(10));
        Ui.field(card,"Username (3–24 characters)",user);Ui.field(card,"Password (8–128 characters)",pw);Ui.field(card,"Confirm password",confirm);
        JLabel status=Ui.status();card.add(status);card.add(Box.createVerticalStrut(7));
        JButton register=Ui.button("Create account",true),back=Ui.button("Back",false);card.add(Ui.actions(register,back));
        register.addActionListener(e->{
            final char[] secret=pw.getPassword(),repeat=confirm.getPassword();final String username=user.getText();
            pw.setText("");confirm.setText("");boolean match=Arrays.equals(secret,repeat);Arrays.fill(repeat,'\0');
            if(!match){Arrays.fill(secret,'\0');Ui.status(status,"Passwords do not match.",true);return;}
            register.setEnabled(false);back.setEnabled(false);Ui.status(status,"Creating demo account…",false);
            new SwingWorker<Void,Void>(){
                @Override protected Void doInBackground() throws Exception {try{auth.register(username,secret);return null;}finally{Arrays.fill(secret,'\0');}}
                @Override protected void done(){register.setEnabled(true);back.setEnabled(true);try{get();nav.signIn();}
                    catch(ExecutionException ex){
                        Throwable cause=ex.getCause();
                        Ui.status(status,cause instanceof IllegalArgumentException?cause.getMessage():"Unable to save account. No account was created.",true);
                    }catch(InterruptedException ex){Thread.currentThread().interrupt();Ui.status(status,"Registration interrupted.",true);}
                }
            }.execute();
        });
        back.addActionListener(e->nav.signIn());page.add(Ui.centered(card),BorderLayout.CENTER);add(page);
    }
}
