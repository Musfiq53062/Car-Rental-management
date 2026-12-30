package rental;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

@SuppressWarnings("serial")
final class SignIn extends JPanel {
    SignIn(Nav nav, AuthService auth) {
        setLayout(new BorderLayout()); setBackground(Ui.BG);
        JPanel page=Ui.page("Car Rental Management", "Find your next ride", "Local desktop demo · six synthetic vehicles");
        JPanel card=Ui.card(); JLabel title=Ui.label("Sign in",23,Font.BOLD,Ui.NAVY);
        card.add(title);card.add(Box.createVerticalStrut(10));
        JTextField user=new JTextField(); JPasswordField password=new JPasswordField();
        Ui.field(card,"Username",user); Ui.field(card,"Password",password);
        JButton submit=Ui.button("Sign in",true), signup=Ui.button("Create account",false);
        JLabel status=Ui.status();card.add(status);card.add(Box.createVerticalStrut(7));
        card.add(Ui.actions(submit,signup));
        Runnable login=()->{
            final String username=user.getText();char[] secret=password.getPassword();password.setText("");submit.setEnabled(false);signup.setEnabled(false);
            Ui.status(status,"Checking your credentials…",false);
            new SwingWorker<String,Void>(){
                @Override protected String doInBackground(){try{return auth.authenticate(username,secret);}finally{Arrays.fill(secret,'\0');}}
                @Override protected void done(){submit.setEnabled(true);signup.setEnabled(true);try {
                    String session=get(); if(session!=null)nav.signedIn(session);else Ui.status(status,"Username or password is incorrect.",true);
                }catch(Exception ex){Ui.status(status,"Sign-in unavailable. Try again.",true);}}
            }.execute();
        };
        submit.addActionListener(e->login.run());password.addActionListener(e->{if(submit.isEnabled())login.run();});
        signup.addActionListener(e->nav.signUp());page.add(Ui.centered(card),BorderLayout.CENTER);add(page);
    }
}
