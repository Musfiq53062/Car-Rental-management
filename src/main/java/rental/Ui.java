package rental;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;

final class Ui {
    static final Color NAVY = new Color(20, 35, 57), BLUE = new Color(25, 91, 151),
            TEAL = new Color(0, 124, 122), TEXT = new Color(29, 44, 65),
            MUTED = new Color(81, 99, 119), PAPER = Color.WHITE, BG = new Color(234, 240, 247);
    private Ui() {}
    static JPanel page(String eyebrow, String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout(18,18));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(22,26,22,26));
        JPanel header = new JPanel(); header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false); header.add(label(eyebrow.toUpperCase(java.util.Locale.ROOT),13,Font.BOLD,TEAL));
        header.add(Box.createVerticalStrut(5)); header.add(label(title,28,Font.BOLD,NAVY));
        header.add(Box.createVerticalStrut(4)); header.add(label(subtitle,14,Font.PLAIN,MUTED));
        panel.add(header,BorderLayout.NORTH); return panel;
    }
    static JPanel card() {
        JPanel p=new JPanel(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS)); p.setBackground(PAPER);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210,221,232)),
                new EmptyBorder(18,20,18,20)));
        return p;
    }
    static JLabel label(String text, int size, int weight, Color color) {
        JLabel l=new JLabel(text); l.setFont(new Font(Font.SANS_SERIF,weight,size)); l.setForeground(color); return l;
    }
    static JButton button(String text, boolean primary) {
        JButton b=new JButton(text); b.setFont(new Font(Font.SANS_SERIF,Font.BOLD,14));
        b.setBackground(primary?BLUE:PAPER); b.setForeground(primary?Color.WHITE:NAVY);
        b.setFocusPainted(true); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(primary?BLUE:new Color(190,205,218)),
                new EmptyBorder(9,16,9,16)));
        return b;
    }
    static void field(JPanel panel,String title,JTextField field) {
        JLabel label=label(title,13,Font.BOLD,MUTED); label.setLabelFor(field); panel.add(label);
        panel.add(Box.createVerticalStrut(5)); field.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,15));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE,35)); field.setPreferredSize(new Dimension(300,35));
        panel.add(field); panel.add(Box.createVerticalStrut(13));
    }
    static JPanel centered(JPanel card) { return centered(card,440); }
    static JPanel centered(JPanel card,int width) {
        JPanel wrapper=new JPanel(new GridBagLayout()); wrapper.setOpaque(false);
        card.setPreferredSize(new Dimension(width,card.getPreferredSize().height));
        wrapper.add(card);return wrapper;
    }
    static JPanel actions(JButton... buttons) {
        JPanel row=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));row.setOpaque(false);
        for(JButton b:buttons)row.add(b); row.setAlignmentX(Component.LEFT_ALIGNMENT);return row;
    }
    static JLabel status() { return label(" ",13,Font.PLAIN,TEAL); }
    static void status(JLabel l,String s,boolean error) { l.setForeground(error?new Color(171,44,49):TEAL); l.setText(s); }
    static String money(BigDecimal rate) { return "BDT " + rate.setScale(2).toPlainString(); }
    static JComponent vehicleArt(int variation) {
        return new JComponent() {
            { setPreferredSize(new Dimension(170,60)); setMinimumSize(new Dimension(110,52)); setMaximumSize(new Dimension(Integer.MAX_VALUE,68));
              setToolTipText("Synthetic vector illustration; not a photograph."); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D a=(Graphics2D)g.create(); try {
                    a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    int w=getWidth(), h=getHeight(); a.translate(w/2.0,h/2.0);
                    double scale=Math.min(w/180.0,h/76.0);a.scale(scale,scale);
                    a.setColor(new Color(223,234,244));a.fill(new RoundRectangle2D.Double(-78,-32,156,64,16,16));
                    Color body=switch(variation%3){case 0->BLUE;case 1->TEAL;default->NAVY;};
                    a.setColor(body);a.fillRoundRect(-61,-1,122,23,15,15);
                    a.fillPolygon(new int[]{-37,-17,29,48},new int[]{0,-24,-24,0},4);
                    a.setColor(new Color(192,221,237));a.fillPolygon(new int[]{-30,-13,3,3},new int[]{-3,-19,-19,-3},4);
                    a.fillPolygon(new int[]{8,8,25,40},new int[]{-3,-19,-19,-3},4);
                    a.setColor(NAVY);a.fillOval(-47,10,25,25);a.fillOval(22,10,25,25);
                    a.setColor(PAPER);a.fillOval(-40,17,11,11);a.fillOval(29,17,11,11);
                } finally {a.dispose();}
            }
        };
    }
}
