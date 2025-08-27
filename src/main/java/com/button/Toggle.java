package com.button;

import javax.swing.JToggleButton;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

public class Toggle extends JToggleButton {
    private Color background = new Color(186, 255, 201);
    private Color switchColor = Color.GREEN;
    private Color backgroundDis = new Color(214, 214, 214);
    private Color switchDis = new Color(136, 136, 136);
    private String text = "";
    private Font font = new Font("",Font.PLAIN,12);
    private Color foreground = Color.BLACK;

    public Toggle(boolean selected) {
        this();
        setSelected(selected);
    }

    public Toggle(String text, boolean selected) {
        this();
        this.text = text;
        FontMetrics fontMetrics = getFontMetrics(this.font);
        int textWidth = fontMetrics.stringWidth(text)+55;
        setPreferredSize(new Dimension(textWidth,20));
        setSelected(selected);
    }

    public Toggle() {
        setContentAreaFilled(false);
        setFocusable(true);
        setBorderPainted(false);
        setPreferredSize(new Dimension(40,20));
    }
    public void setSelectedColor(Color background,Color switchColor){
       this.background = background;
       this.switchColor = switchColor;
    }
    public void setFont(Font f){
      this.font = f;
    }
     public void setFregroundText(Color c){
      this.foreground = c;
    }

    @Override
    public void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        if (isSelected()) {
            g2.setColor(background);
            final RoundRectangle2D r = new RoundRectangle2D.Double(2, 3, 32, 14, 10, 10);
            g2.fill(r);
            g2.setColor(switchColor);
            g2.fillOval(16, 0, 20, 20);
        } else {
            g2.setColor(backgroundDis);
            final RoundRectangle2D r = new RoundRectangle2D.Double(2, 3, 34, 14, 10, 10);
            g2.fill(r);
            g2.setColor(switchDis);
            g2.fillOval(0, 0, 20, 20);
        }
        g2.setFont(this.font);
        g2.setColor(this.foreground);
        g2.drawString(text, 40,14);

        g2.dispose();

    }
}
